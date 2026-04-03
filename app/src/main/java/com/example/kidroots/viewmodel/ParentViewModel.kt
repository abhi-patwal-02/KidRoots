package com.example.kidroots.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kidroots.data.ParentRepository
import com.example.kidroots.domain.CommunityPost
import com.example.kidroots.domain.GrowthRecord
import com.example.kidroots.domain.User
import com.example.kidroots.domain.Vaccine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Date
import kotlin.math.pow
import kotlin.math.roundToInt

class ParentViewModel : ViewModel() {
    private val repository = ParentRepository()

    private val _userProfile = MutableStateFlow<User?>(null)
    val userProfile: StateFlow<User?> = _userProfile.asStateFlow()

    private val _growthHistory = MutableStateFlow<List<GrowthRecord>>(emptyList())
    val growthHistory: StateFlow<List<GrowthRecord>> = _growthHistory.asStateFlow()

    private val _communityPosts = MutableStateFlow<List<CommunityPost>>(emptyList())
    val communityPosts: StateFlow<List<CommunityPost>> = _communityPosts.asStateFlow()

    private val _vaccines = MutableStateFlow<List<Vaccine>>(emptyList())
    val vaccines: StateFlow<List<Vaccine>> = _vaccines.asStateFlow()

    init {
        fetchProfile()
        
        viewModelScope.launch {
            repository.getGrowthHistory().collect { records ->
                _growthHistory.value = records
            }
        }
        
        viewModelScope.launch {
            repository.getCommunityPosts().collect { posts ->
                _communityPosts.value = posts
            }
        }
    }

    private fun fetchProfile() {
        viewModelScope.launch {
            _userProfile.value = repository.getCurrentUserProfile()
        }
    }

    fun logout() {
        repository.logout()
    }

    // -- Growth Tracker Logic --
    fun runGrowthTracker(ageYears: Int, heightCm: Double, weightKg: Double, callback: (GrowthRecord) -> Unit) {
        val bmi = ((weightKg / (heightCm / 100).pow(2)) * 100.0).roundToInt() / 100.0
        val heightStandards = mapOf(1 to listOf(70.0, 78.0), 2 to listOf(82.0, 92.0), 5 to listOf(100.0, 115.0))
        val range = heightStandards[ageYears]
        
        var status = "Normal"
        var advice = "All is well — maintain the child's current diet and activity."

        if (range != null) {
            if (heightCm < range[0]) {
                status = "Stunted Growth"
                advice = "Height is below standard. Increase calcium and protein in the diet."
            } else if (bmi > 25) {
                status = "Overweight"
                advice = "Increase physical activity and reduce sugar intake."
            }
        }

        val record = GrowthRecord(
            age = ageYears,
            height = heightCm,
            weight = weightKg,
            bmi = bmi,
            status = status,
            timestamp = null
        )

        viewModelScope.launch {
            repository.saveGrowthRecord(record)
            callback(record.copy(id = "local_result")) // Pass back for immediate UI result
        }
    }

    // -- Vaccine Planner Logic --
    fun runVaccinePlan(dobMillis: Long) {
        val dob = Date(dobMillis)
        val today = Date()

        val scheduleInfo = listOf(
            Triple(0.0, "BCG", "Tuberculosis"),
            Triple(0.0, "Hep B1", "Hepatitis B (Birth dose)"),
            Triple(1.5, "DTaP 1", "Diphtheria / Tetanus / Pertussis"),
            Triple(1.5, "IPV 1", "Polio"),
            Triple(6.0, "Flu", "Influenza (Annual)"),
            Triple(9.0, "MMR 1", "Measles / Mumps / Rubella")
        )

        val plan = scheduleInfo.map { (ageMonths, name, desc) ->
            val cal = Calendar.getInstance()
            cal.time = dob
            cal.add(Calendar.DAY_OF_YEAR, (ageMonths * 30.44).roundToInt())
            val dueDate = cal.time
            Vaccine(
                name = name,
                desc = desc,
                dueDate = dueDate.time,
                done = dueDate.before(today)
            )
        }
        _vaccines.value = plan
    }

    // -- Community Logic --
    fun submitPost(content: String) {
        val name = _userProfile.value?.displayName ?: "Parent"
        viewModelScope.launch {
            repository.createPost(content, name)
        }
    }

    fun toggleLike(post: CommunityPost) {
        viewModelScope.launch {
            repository.toggleLike(post)
        }
    }
}
