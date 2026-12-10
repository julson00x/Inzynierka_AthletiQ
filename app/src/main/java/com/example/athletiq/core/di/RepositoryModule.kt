package com.example.athletiq.core.di

import com.example.athletiq.feature.exercises.data.repository.ExerciseRepositoryImpl
import com.example.athletiq.feature.exercises.domain.repository.ExerciseRepository
import com.example.athletiq.feature.training.data.repository.TrainingRepositoryImpl
import com.example.athletiq.feature.training.domain.repository.TrainingRepository
import com.example.athletiq.feature.wellness.data.repository.WellnessRepositoryImpl
import com.example.athletiq.feature.wellness.domain.repository.WellnessRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindTrainingRepository(
        impl: TrainingRepositoryImpl
    ): TrainingRepository

    @Binds
    @Singleton
    abstract fun bindWellnessRepository(
        impl: WellnessRepositoryImpl
    ): WellnessRepository

    @Binds
    @Singleton
    abstract fun bindExerciseRepository(
        impl: ExerciseRepositoryImpl
    ): ExerciseRepository
}