package dto.response

data class DashboardResponse(
    val user: UserResponse?,
    val totalTasks: Long,
    val completedTasks: Long,
    val pendingTasks: Long
)