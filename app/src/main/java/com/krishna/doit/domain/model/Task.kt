package com.krishna.doit.domain.model

data class Task(
    val id: Long = 0L,
    val title: String,
    val description: String? = null,
    val urgency: Urgency = Urgency.THIS_WEEK,
    val dueDate: Long? = null,
    val category: Category? = null,
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val sortOrder: Int = 0,
)
