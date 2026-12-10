package com.example.athletiq.feature.exercises.presentation.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.athletiq.feature.exercises.data.local.entity.ExerciseCategory
import com.example.athletiq.feature.exercises.domain.model.Exercise
import com.example.athletiq.feature.exercises.domain.repository.ExerciseRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import javax.inject.Inject

data class ExerciseLibraryUiState(
    val exercises: List<Exercise> = emptyList(),
    val selectedCategory: ExerciseCategory? = null,
    val searchQuery: String = ""
)

@HiltViewModel
class ExerciseLibraryViewModel @Inject constructor(
    private val exerciseRepository: ExerciseRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    private val _selectedCategory = MutableStateFlow<ExerciseCategory?>(null)

    val uiState: StateFlow<ExerciseLibraryUiState> = combine(
        exerciseRepository.getAllExercises(),
        _selectedCategory,
        _searchQuery
    ) { allExercises, category, query ->
        val filtered = allExercises.filter { exercise ->
            val matchesCategory = category == null || exercise.category == category
            val matchesQuery = query.isBlank() || exercise.title.contains(query, ignoreCase = true)
            matchesCategory && matchesQuery
        }
        ExerciseLibraryUiState(
            exercises = filtered,
            selectedCategory = category,
            searchQuery = query
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ExerciseLibraryUiState()
    )

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectCategory(category: ExerciseCategory?) {
        _selectedCategory.value = category
    }
}