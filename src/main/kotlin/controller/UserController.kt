package com.example.controller

import dto.request.CreateUserRequest
import dto.response.UserResponse
import extensions.toResponse
import org.example.service.UserService
import service.result.UserResult
import jakarta.validation.Valid
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/users")
class UserController(
    private val userService: UserService
) {

    @PostMapping
    suspend fun createUser(
        @Valid @RequestBody request: CreateUserRequest
    ): ResponseEntity<Any> = withContext(Dispatchers.IO) {
        when (val result = userService.createUser(request)) {
            is UserResult.Success ->
                ResponseEntity.created("/api/users/${result.user.id}")
                    .body(result.user.toResponse())
            is UserResult.Conflict ->
                ResponseEntity.badRequest().body(mapOf("error" to result.message))
            is UserResult.NotFound ->
                ResponseEntity.notFound().build()
            is UserResult.Error ->
                ResponseEntity.internalServerError().body(mapOf("error" to result.message))
            else -> ResponseEntity.badRequest().build() // <-- добавлено для exhaustiveness
        }
    }

    @GetMapping("/{id}")
    suspend fun getUser(@PathVariable id: Long): ResponseEntity<Any> {
        return when (val result = userService.getUserById(id)) {
            is UserResult.Success ->
                ResponseEntity.ok(result.user.toResponse())
            is UserResult.NotFound ->
                ResponseEntity.notFound().build()
            is UserResult.Error ->
                ResponseEntity.internalServerError().body(mapOf("error" to result.message))
            else -> ResponseEntity.badRequest().build() // <-- добавлено
        }
    }

    @GetMapping("/{id}/dashboard")
    suspend fun getDashboard(@PathVariable id: Long): ResponseEntity<Any> {
        return try {
            ResponseEntity.ok(userService.getDashboard(id))
        } catch (e: Exception) {
            ResponseEntity.internalServerError()
                .body(mapOf("error" to "Dashboard error", "message" to e.message))
        }
    }
}