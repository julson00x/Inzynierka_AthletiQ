package com.example.athletiq.core.di

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.athletiq.core.database.AppDatabase
import com.example.athletiq.core.database.DatabaseSeeder
import com.example.athletiq.feature.exercises.data.local.dao.ExerciseDao
import com.example.athletiq.feature.profile.data.local.dao.UserDao
import com.example.athletiq.feature.training.data.local.dao.DailyWellnessDao
import com.example.athletiq.feature.training.data.local.dao.InjuryDao
import com.example.athletiq.feature.training.data.local.dao.WellnessDao
import com.example.athletiq.feature.training.data.local.dao.WorkoutDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Provider
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(
        @ApplicationContext context: Context,
        exerciseDaoProvider: Provider<ExerciseDao>,
        workoutDaoProvider: Provider<WorkoutDao>,
        injuryDaoProvider: Provider<InjuryDao>,
        userDaoProvider: Provider<UserDao>
    ): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "athletiq_db"
        )
        .fallbackToDestructiveMigration()
        .addCallback(object : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
                    DatabaseSeeder.seedExercises(exerciseDaoProvider.get())
                    DatabaseSeeder.seedMockWorkouts(workoutDaoProvider.get())
                    DatabaseSeeder.seedMockInjuries(injuryDaoProvider.get())
                    DatabaseSeeder.seedMockUsers(userDaoProvider.get())
                }
            }

            override fun onOpen(db: SupportSQLiteDatabase) {
                super.onOpen(db)
                CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
                    val exerciseDao = exerciseDaoProvider.get()
                    val workoutDao = workoutDaoProvider.get()
                    val injuryDao = injuryDaoProvider.get()
                    val userDao = userDaoProvider.get()

                    if (exerciseDao.getExerciseCount() != 18) {
                        DatabaseSeeder.seedExercises(exerciseDao)
                    }

                    if (injuryDao.getInjuryCount() == 0) {
                        DatabaseSeeder.seedMockInjuries(injuryDao)
                    }

                    if (workoutDao.getWorkoutCount() == 0) {
                        DatabaseSeeder.seedMockWorkouts(workoutDao)
                    }

                    if (userDao.getUserCount() < 2) {
                        DatabaseSeeder.seedMockUsers(userDao)
                    }
                }
            }
        })
        .build()
    }

    @Provides
    fun provideWorkoutDao(db: AppDatabase): WorkoutDao = db.workoutDao()

    @Provides
    fun provideWellnessDao(db: AppDatabase): WellnessDao = db.wellnessDao()

    @Provides
    fun provideExerciseDao(db: AppDatabase): ExerciseDao = db.exerciseDao()

    @Provides
    fun provideUserDao(db: AppDatabase): UserDao = db.userDao()

    @Provides
    fun provideDailyWellnessDao(db: AppDatabase): DailyWellnessDao = db.dailyWellnessDao()

    @Provides
    fun provideInjuryDao(db: AppDatabase): InjuryDao = db.injuryDao()
}