package com.example.athletiq.feature.exercises.data.repository

import com.example.athletiq.feature.exercises.data.local.dao.ExerciseDao
import com.example.athletiq.feature.exercises.data.local.entity.ExerciseCategory
import com.example.athletiq.feature.exercises.data.mapper.toDomain
import com.example.athletiq.feature.exercises.domain.model.Exercise
import com.example.athletiq.feature.exercises.domain.repository.ExerciseRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class ExerciseRepositoryImpl @Inject constructor(
    private val exerciseDao: ExerciseDao
) : ExerciseRepository {
    
    override fun getAllExercises(): Flow<List<Exercise>> {
        return exerciseDao.getAllExercises().map { entities -> entities.map { it.toDomain() } }
    }

    override fun getExercisesByCategory(category: ExerciseCategory): Flow<List<Exercise>> {
        return exerciseDao.getExercisesByCategory(category).map { entities -> entities.map { it.toDomain() } }
    }
}