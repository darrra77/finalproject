package dto.request

import jakarta.validation.constraints.FutureOrPresent
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Size
import java.time.LocalDate

data class CreateTaskRequest(
    @field:NotBlank(message = "Title is required")
    @field:Size(min = 3, max = 200, message = "Title must be 3-200 characters")
    val title: String,

    @field:Size(max = 1000, message = "Description too long")
    val description: String? = null,

    @field:FutureOrPresent(message = "Deadline cannot be in the past")
    val deadline: LocalDate? = null,

    @field:NotNull(message = "userId is required")
    val userId: Long
)