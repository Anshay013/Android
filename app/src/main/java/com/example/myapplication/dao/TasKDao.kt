package com.example.myapplication.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.myapplication.entity.Task
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {
    @Query("SELECT * FROM tasks")
    fun getAllTasks(): Flow<List<Task>> // Reactive observation
    // note if theres a single Flow return type then on any api call in here even if insertTask is called,
    // if someone is collecting the above flow (say some fun in activity) that fun block will be notified. Since observation
    // is done on the whole table instead of a specific row.

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: Task) // Coroutine-powered insert
}


/*
Very important -->

If you are observing a Flow<List<Task>> (from your getAllTasks query), and you call a separate suspend delete() function,
that Flow will emit a new value, even though the delete function didn't return anything.

Why does this happen?
Table-Level Observation: Room’s InvalidationTracker works at the table level, not the row level. It tracks that the "tasks" table has changed.
The Trigger: When your suspend delete() finishes, Room marks the "tasks" table as "dirty."
The Emission: Room sees that your getAllTasks Flow is interested in the "tasks" table. It re-runs the SELECT * query in the background and
pushes the new list (now missing the deleted item) into the Flow.*/
