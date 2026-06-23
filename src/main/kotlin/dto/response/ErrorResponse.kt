package dto.response

data class ErrorResponse(
    val error: String,
    val message: String? = null,
    val errors: Map<String, String>? = null,
    val timestamp: Long = System.currentTimeMillis()
)