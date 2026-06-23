package extensions

import dto.response.TaskResponse
import dto.response.UserResponse
import model.Task
import model.User

fun User.toResponse(): UserResponse = UserResponse(
    id = id,
    name = name,
    email = email,
    createdAt = createdAt
)

fun Task.toResponse(): TaskResponse = TaskResponse(
    id = id,
    title = title,
    description = description,
    deadline = deadline,
    completed = completed,
    userId = user.id,
    createdAt = createdAt
)