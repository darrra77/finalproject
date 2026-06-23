package service.result

import model.Task

sealed class TaskResult {
    data class Success(val task: Task) : TaskResult()
    data class NotFound(val id: Long) : TaskResult()
    data class ValidationError(val message: String) : TaskResult()
    data class Error(val message: String, val cause: Throwable? = null) : TaskResult()
}