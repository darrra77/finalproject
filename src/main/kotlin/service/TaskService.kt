package service

import dto.request.CreateTaskRequest
import dto.response.TaskResponse
import model.Task
import repository.TaskRepository
import repository.UserRepository
import service.result.TaskResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class TaskService(
    private val taskRepository: TaskRepository,
    private val userRepository: UserRepository
) {

    @Transactional
    suspend fun createTask(request: CreateTaskRequest): TaskResult = withContext(Dispatchers.IO) {
        val user = userRepository.findById(request.userId).orElse(null)
            ?: return@withContext TaskResult.NotFound(request.userId)

        val task = Task(
            title = request.title,
            description = request.description,
            deadline = request.deadline,
            user = user
        )
        TaskResult.Success(taskRepository.save(task))
    }

    suspend fun getTaskById(id: Long): TaskResult = withContext(Dispatchers.IO) {
        taskRepository.findById(id)
            .map { TaskResult.Success(it) }
            .orElse(TaskResult.NotFound(id))
    }

    @Transactional
    suspend fun completeTask(id: Long): TaskResult = withContext(Dispatchers.IO) {
        val task = taskRepository.findById(id).orElse(null)
            ?: return@withContext TaskResult.NotFound(id)
        if (task.completed) return@withContext TaskResult.Success(task)
        val updated = task.copy(completed = true)
        TaskResult.Success(taskRepository.save(updated))
    }

    @Transactional
    suspend fun deleteTask(id: Long): TaskResult = withContext(Dispatchers.IO) {
        if (!taskRepository.existsById(id)) return@withContext TaskResult.NotFound(id)
        taskRepository.deleteById(id)
        TaskResult.Success(Task(id = id, title = "", user = userRepository.findById(1).orElseThrow()))
    }

    // 🔥 Stats for dashboard (called in parallel)
    suspend fun getUserTaskStats(userId: Long): Pair<Long, Long> = withContext(Dispatchers.IO) {
        val total = taskRepository.countByUserId(userId)
        val completed = taskRepository.countByUserIdAndCompleted(userId, true)
        total to completed
    }

    // 🔥 Flow endpoint for streaming
    fun streamAllTasks(): Flow<TaskResponse> = flow {
        taskRepository.findAll().forEach { task -> emit(task.toResponse()) }
    }.flowOn(Dispatchers.IO)
}