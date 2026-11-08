package edu.iau.cshj.csc402.studyplanner

import kotlinx.coroutines.delay

class `FakeTaskRepository` {
    suspend fun loadTodayTasks(): List<StudyTask> {
        delay(1500L) // This tells the app to pretend to look for files slowly for 1.5 seconds
        return listOf(
            StudyTask(1, "Read Chapter 11", "Mobile Apps"),
            StudyTask(2, "Lab 8 report", "Mobile Apps"),
            StudyTask(3, "Revise SQL joins", "Databases")
        )
    }
    suspend fun setDone(id: Int, done: Boolean) {
        delay(300L) // Pretend to save your checked boxes
    }
}
