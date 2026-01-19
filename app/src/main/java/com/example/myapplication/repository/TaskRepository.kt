package com.example.myapplication.repository

import com.example.myapplication.dao.TaskDao
import com.example.myapplication.entity.Task
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import javax.inject.Inject

class TaskRepository @Inject constructor(
    private val taskDao: TaskDao
) {
    // .distinctUntilChanged() ensures that if the new list is
    // structurally equal to the old one, it won't be emitted.
    val allTasks: Flow<List<Task>> = taskDao.getAllTasks()
        .distinctUntilChanged()

    // why distinct until changed ?
    // We just talked about InvalidationTracker (check TaskDao), there irrespective of any changes made to table the above allTasks
    // will be triggered by InvalidationTracker with latest value. So to avoid it to be triggered only on taskDao.getAllTasks()
    // we apply .distinctUntilChanged()

    suspend fun addTask(title: String) {
        taskDao.insertTask(Task(title = title))
    }
}

/*
If an interviewer asks about Room performance, mentioning this shows you understand:

The InvalidationTracker: That Room doesn't just "know" your data changed; it monitors the whole table.
Structural Equality: That distinctUntilChanged() uses the equals() method of your data class to decide if the UI needs to be updated.
Performance Optimization: You are saving CPU cycles by stopping the "ripple effect" of a database change before it hits the UI layer.*/




