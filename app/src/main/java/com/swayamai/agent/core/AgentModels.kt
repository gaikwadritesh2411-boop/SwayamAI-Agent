package com.swayamai.agent.core

enum class TaskStatus {
    QUEUED, PLANNING, RUNNING, PAUSED, SUCCEEDED, FAILED, CANCELLED
}

data class DesignBrief(
    val prompt: String,
    val referenceImageUri: String? = null,
    val outputWidth: Int = 1080,
    val outputHeight: Int = 1080,
    val language: String = "mr"
) {
    init {
        require(prompt.isNotBlank()) { "Design prompt must not be blank." }
        require(outputWidth in 320..8192) { "Output width is outside the supported range." }
        require(outputHeight in 320..8192) { "Output height is outside the supported range." }
    }
}

data class AgentTask(
    val id: String,
    val brief: DesignBrief,
    val status: TaskStatus = TaskStatus.QUEUED,
    val step: String = "काम रांगेत आहे",
    val attempt: Int = 0,
    val errorMessage: String? = null,
    val createdAtEpochMs: Long,
    val updatedAtEpochMs: Long
)

data class AgentPlan(val steps: List<String>) {
    init {
        require(steps.isNotEmpty()) { "An agent plan must contain at least one step." }
    }
}

interface TaskCheckpointStore {
    suspend fun save(task: AgentTask)
    suspend fun get(taskId: String): AgentTask?
}

interface DesignPlanner {
    suspend fun createPlan(brief: DesignBrief): AgentPlan
}

interface DesignStepRunner {
    suspend fun runStep(task: AgentTask, step: String)
}

/**
 * Provider- and editor-neutral orchestration. Concrete AI and PhotoCraft adapters
 * are deliberately injected; this core never embeds credentials or assumes an API.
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

        task = task.copy(status = TaskStatus.PLANNING, step = "डिझाइनची योजना तयार करत आहे", updatedAtEpochMs = clock())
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
        } catch (cancelled: kotlinx.coroutines.CancellationException) {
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
        return start(taskId, saved.brief)
    }
}
