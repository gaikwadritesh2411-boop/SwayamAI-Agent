package com.swayamai.agent.core

import kotlinx.coroutines.CancellationException

/**
 * Provider- and editor-neutral orchestration. Concrete AI and PhotoCraft adapters
 * are injected; this core never embeds credentials or assumes a particular API.
 */
class AgentOrchestrator(
    private val checkpoints: TaskCheckpointStore,
    private val planner: DesignPlanner,
    private val runner: DesignStepRunner,
    private val clock: () -> Long = System::currentTimeMillis
) {
    suspend fun start(taskId: String, brief: DesignBrief): AgentTask {
        val now = clock()
        var task = AgentTask(taskId, brief, createdAtEpochMs = now, updatedAtEpochMs = now)
        checkpoints.save(task)

        task = task.copy(
            status = TaskStatus.PLANNING,
            step = "डिझाइनची योजना तयार करत आहे",
            updatedAtEpochMs = clock()
        )
        checkpoints.save(task)

        return try {
            val plan = planner.createPlan(brief)
            for ((index, step) in plan.steps.withIndex()) {
                task = task.copy(
                    status = TaskStatus.RUNNING,
                    step = "${index + 1}/${plan.steps.size}: $step",
                    updatedAtEpochMs = clock()
                )
                checkpoints.save(task)
                runner.runStep(task, step)
            }
            task.copy(status = TaskStatus.SUCCEEDED, step = "काम पूर्ण", updatedAtEpochMs = clock())
                .also { checkpoints.save(it) }
        } catch (cancelled: CancellationException) {
            task.copy(status = TaskStatus.CANCELLED, step = "काम थांबवले", updatedAtEpochMs = clock())
                .also { checkpoints.save(it) }
            throw cancelled
        } catch (failure: Exception) {
            task.copy(
                status = TaskStatus.FAILED,
                step = "काम अयशस्वी झाले",
                errorMessage = failure.message ?: failure::class.java.simpleName,
                updatedAtEpochMs = clock()
            ).also { checkpoints.save(it) }
        }
    }

    suspend fun resume(taskId: String): AgentTask? {
        val saved = checkpoints.get(taskId) ?: return null
        if (saved.status !in setOf(TaskStatus.PAUSED, TaskStatus.FAILED, TaskStatus.QUEUED)) return saved
        // The current first milestone restarts the plan safely from its beginning.
        // Step-level resume will be enabled when editor operations are checkpointed.
        return start(taskId, saved.brief)
    }
}
