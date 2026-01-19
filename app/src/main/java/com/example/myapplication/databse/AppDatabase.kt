package com.example.myapplication.databse

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.myapplication.dao.TaskDao
import com.example.myapplication.entity.Task

@Database(entities = [Task::class], version = 1)
abstract class AppDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao
}
