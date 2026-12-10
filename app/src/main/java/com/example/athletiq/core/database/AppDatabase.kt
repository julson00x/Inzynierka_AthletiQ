package com.example.athletiq.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.athletiq.feature.exercises.data.local.dao.ExerciseDao
import com.example.athletiq.feature.exercises.data.local.entity.ExerciseEntity
import com.example.athletiq.feature.profile.data.local.dao.UserDao
import com.example.athletiq.feature.profile.data.local.entity.UserEntity
import com.example.athletiq.feature.training.data.local.dao.DailyWellnessDao
import com.example.athletiq.feature.training.data.local.dao.InjuryDao
import com.example.athletiq.feature.training.data.local.dao.WellnessDao
import com.example.athletiq.feature.training.data.local.dao.WorkoutDao
import com.example.athletiq.feature.training.data.local.entity.DailyWellnessEntity
import com.example.athletiq.feature.training.data.local.entity.InjuryRecordEntity
import com.example.athletiq.feature.training.data.local.entity.WellnessLogEntity
import com.example.athletiq.feature.training.data.local.entity.WorkoutSessionEntity

@Database(
    entities = [
        WorkoutSessionEntity::class, 
        WellnessLogEntity::class, 
        ExerciseEntity::class,
        UserEntity::class,
        DailyWellnessEntity::class,
        InjuryRecordEntity::class
    ],
    version = 8,
    exportSchema = false
)
@TypeConverters(DateTimeConverters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun workoutDao(): WorkoutDao
    abstract fun wellnessDao(): WellnessDao
    abstract fun exerciseDao(): ExerciseDao
    abstract fun userDao(): UserDao
    abstract fun dailyWellnessDao(): DailyWellnessDao
    abstract fun injuryDao(): InjuryDao
}