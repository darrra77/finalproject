package repository

import model.Task
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface TaskRepository : JpaRepository<Task, Long> {
    fun countByUserId(userId: Long): Long
    fun countByUserIdAndCompleted(userId: Long, completed: Boolean): Long
    fun findByUserId(userId: Long): List<Task>
}