package service.result

import model.User

sealed class UserResult {
    data class Success(val user: User) : UserResult()
    data class NotFound(val id: Long) : UserResult()
    data class Conflict(val message: String) : UserResult()
    data class Error(val message: String, val cause: Throwable? = null) : UserResult()
}