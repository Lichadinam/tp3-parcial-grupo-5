package ar.edu.ort.vora.progress

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ar.edu.ort.vora.data.repository.MealRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate
import javax.inject.Inject

data class DailyCaloriesPoint(
    val date: LocalDate,
    val dateKey: String,
    val calories: Int
)

sealed interface NutritionProgressUiState {
    data object Loading : NutritionProgressUiState
    data object Empty : NutritionProgressUiState
    data class Error(val message: String) : NutritionProgressUiState
    data class Success(
        val days: List<DailyCaloriesPoint>,
        val totalCalories7Days: Int,
        val averageCalories7Days: Int,
        val daysWithMealsCount: Int
    ) : NutritionProgressUiState
}

@HiltViewModel
class NutritionProgressViewModel @Inject constructor(
    private val mealRepository: MealRepository
) : ViewModel() {

    private val anchorDateFlow = MutableStateFlow(LocalDate.now())

    fun refreshToday() {
        anchorDateFlow.value = LocalDate.now()
    }

    val uiState: StateFlow<NutritionProgressUiState> = anchorDateFlow
        .flatMapLatest { today ->
            val startDate = today.minusDays(6)
            val startKey = formatMealDate(startDate)
            val endKey = formatMealDate(today)

            mealRepository.getMealsBetweenDates(startKey, endKey)
                .map { meals ->
                    if (meals.isEmpty()) {
                        NutritionProgressUiState.Empty
                    } else {
                        val caloriesByDateKey: Map<String, Int> = meals
                            .groupBy { meal -> meal.date }
                            .mapValues { (_, dayMeals) -> dayMeals.sumOf { it.kcal } }

                        val sevenDays = (6 downTo 0).map { offset ->
                            val currentDay = today.minusDays(offset.toLong())
                            val key = formatMealDate(currentDay)
                            val kcal = caloriesByDateKey[key] ?: 0
                            DailyCaloriesPoint(
                                date = currentDay,
                                dateKey = key,
                                calories = kcal
                            )
                        }

                        val totalKcal = sevenDays.sumOf { it.calories }
                        val avgKcal = totalKcal / 7
                        val activeDays = sevenDays.count { it.calories > 0 }

                        NutritionProgressUiState.Success(
                            days = sevenDays,
                            totalCalories7Days = totalKcal,
                            averageCalories7Days = avgKcal,
                            daysWithMealsCount = activeDays
                        )
                    }
                }
                .onStart { emit(NutritionProgressUiState.Loading) }
                .catch { e ->
                    emit(
                        NutritionProgressUiState.Error(
                            e.message ?: "No se pudo cargar el progreso nutricional"
                        )
                    )
                }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = NutritionProgressUiState.Loading
        )

    private fun formatMealDate(date: LocalDate): String {
        return date.toString()
    }
}