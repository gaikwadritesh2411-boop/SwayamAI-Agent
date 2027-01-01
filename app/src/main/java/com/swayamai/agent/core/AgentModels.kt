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
