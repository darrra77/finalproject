package dto.response

import java.time.LocalDate
import java.time.LocalDateTime

data class TaskResponse(
    val id: Long,
    val title: String,
    val description: String?,
    val deadline: LocalDate?,
    val completed: Boolean,
    val userId: Long,
    val createdAt: LocalDateTime
)