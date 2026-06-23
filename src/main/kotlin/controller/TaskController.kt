package controller


import dto.request.CreateTaskRequest
import jakarta.validation.Valid
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter
import service.TaskService
import service.result.TaskResult

@RestController
@RequestMapping("/api/tasks")
class TaskController(
    private val taskService: TaskService
) {

    @PostMapping
    suspend fun createTask(
        @Valid @RequestBody request: CreateTaskRequest
    ): ResponseEntity<Any> = withContext(Dispatchers.IO) {
        when (val result = taskService.createTask(request)) {
            is TaskResult.Success ->
                ResponseEntity.created("/api/tasks/${result.task.id}")
                    .body(result.task.toResponse())
            is TaskResult.NotFound ->
                ResponseEntity.badRequest().body(mapOf("error" to "User not found"))
            is TaskResult.ValidationError ->
                ResponseEntity.badRequest().body(mapOf("error" to result.message))
            is TaskResult.Error ->
                ResponseEntity.internalServerError().body(mapOf("error" to result.message))
            else -> ResponseEntity.badRequest().build()
        }
    }

    @GetMapping("/{id}")
    suspend fun getTask(@PathVariable id: Long): ResponseEntity<Any> {
        return when (val result = taskService.getTaskById(id)) {
            is TaskResult.Success ->
                ResponseEntity.ok(result.task.toResponse())
            is TaskResult.NotFound ->
                ResponseEntity.notFound().build()
            else -> ResponseEntity.badRequest().build()
        }
    }

    @PatchMapping("/{id}/complete")
    suspend fun completeTask(@PathVariable id: Long): ResponseEntity<Any> {
        return when (val result = taskService.completeTask(id)) {
            is TaskResult.Success ->
                ResponseEntity.ok(result.task.toResponse())
            is TaskResult.NotFound ->
                ResponseEntity.notFound().build()
            else -> ResponseEntity.badRequest().build()
        }
    }

    @DeleteMapping("/{id}")
    suspend fun deleteTask(@PathVariable id: Long): ResponseEntity<Void> {
        return when (taskService.deleteTask(id)) {
            is TaskResult.Success ->
                ResponseEntity.noContent().build()
            is TaskResult.NotFound ->
                ResponseEntity.notFound().build()
            else -> ResponseEntity.badRequest().build()
        }
    }

    @GetMapping(value = ["/stream"], produces = [MediaType.TEXT_EVENT_STREAM_VALUE])
    suspend fun streamTasks(): ResponseEntity<SseEmitter> {
        val emitter = SseEmitter()
        taskService.streamAllTasks().collect { task ->
            try {
                emitter.send(task)
            } catch (e: Exception) {
                emitter.completeWithError(e)
                return@collect
            }
        }
        emitter.complete()
        return ResponseEntity.ok(emitter)
    }
}