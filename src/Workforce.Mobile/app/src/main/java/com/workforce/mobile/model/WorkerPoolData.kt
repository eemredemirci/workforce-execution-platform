package com.workforce.mobile.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.MeetingRoom
import androidx.compose.ui.graphics.vector.ImageVector

data class WorkerPoolModel(
    val title: String,
    val icon: ImageVector,
    val total: Int,
    val assigned: Int,
    val available: Int,
    val isLive: Boolean = false,
)

val mockWorkerPool: List<WorkerPoolModel> = listOf(
    WorkerPoolModel("Operatör", Icons.Default.Engineering, 10, 7, 3, isLive = true),
    WorkerPoolModel("Slinger", Icons.Default.Book, 8, 8, 0),
    WorkerPoolModel("Kaynakçı", Icons.Default.MeetingRoom, 5, 2, 3),
)
