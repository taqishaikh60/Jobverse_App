package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.database.AppDatabase
import com.example.data.firebase.FirebaseSyncManager
import com.example.data.model.Job
import com.example.data.model.User
import com.example.data.repository.JobRepository
import com.example.data.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HunermandViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val userRepository = UserRepository(db.userDao())
    private val jobRepository = JobRepository(db.jobDao())
    private val sharedPrefs = application.getSharedPreferences("hunermand_prefs", Context.MODE_PRIVATE)

    // Firebase Connection Status Flow
    val firebaseConnectionStatus: StateFlow<String> = FirebaseSyncManager.connectionStatus

    // Current logged-in user state
    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    // Auth status (Loading, Success, Idle, Error)
    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    // Splash navigation target state
    private val _splashTarget = MutableStateFlow<String?>(null)
    val splashTarget: StateFlow<String?> = _splashTarget.asStateFlow()

    // Text search queries
    private val _expertSearchQuery = MutableStateFlow("")
    val expertSearchQuery: StateFlow<String> = _expertSearchQuery.asStateFlow()

    private val _jobSearchQuery = MutableStateFlow("")
    val jobSearchQuery: StateFlow<String> = _jobSearchQuery.asStateFlow()

    // Selected category filters
    private val _selectedExpertCategory = MutableStateFlow("All")
    val selectedExpertCategory: StateFlow<String> = _selectedExpertCategory.asStateFlow()

    private val _selectedJobCategory = MutableStateFlow("All")
    val selectedJobCategory: StateFlow<String> = _selectedJobCategory.asStateFlow()

    // Multi-page temporary registration states
    val regCnic = MutableStateFlow("")
    val regName = MutableStateFlow("")
    val regPhone = MutableStateFlow("")
    val regPassword = MutableStateFlow("")
    val regRole = MutableStateFlow("Zaroratmand") // "Zaroratmand" or "Hunermand"

    // Expert specific details registry
    val regExpertSkills = MutableStateFlow("Plumber")
    val regExpertExperience = MutableStateFlow("1")
    val regExpertLocation = MutableStateFlow("Jamshoro")
    val regExpertBio = MutableStateFlow("")
    val regExpertCertifications = MutableStateFlow("")

    init {
        FirebaseSyncManager.initialize(application, userRepository, jobRepository)
        checkLoggedInUser()
        prepulateDataIfSeedEmpty()
    }

    private fun checkLoggedInUser() {
        viewModelScope.launch {
            val savedCnic = sharedPrefs.getString("logged_in_cnic", null)
            if (savedCnic != null) {
                val user = userRepository.getUserByCnic(savedCnic)
                if (user != null) {
                    _currentUser.value = user
                    _splashTarget.value = if (user.role == "Hunermand") "jobs_home" else "experts_home"
                } else {
                    _splashTarget.value = "landing"
                }
            } else {
                _splashTarget.value = "landing"
            }
        }
    }

    private fun prepulateDataIfSeedEmpty() {
        viewModelScope.launch {
            // Check if we have any users
            val testUser = userRepository.getUserByCnic("11111-1111111-1")
            if (testUser == null) {
                // Let's seed some professional experts & open jobs
                val seedExperts = listOf(
                    User(
                        cnic = "11111-1111111-1",
                        name = "Bilal Ahmed",
                        phone = "03129874561",
                        role = "Hunermand",
                        passwordHash = "123456",
                        skills = "Carpenter",
                        experience = 5,
                        location = "Jamshoro",
                        bio = "Specialist in modern home furniture, door installations, and fine wood designing.",
                        certifications = "Quest Nawabshah Wood Craft Certification",
                        rating = 4.9f,
                        profileImageId = 1
                    ),
                    User(
                        cnic = "22222-2222222-2",
                        name = "Wajid Ali",
                        phone = "03001234567",
                        role = "Hunermand",
                        passwordHash = "123456",
                        skills = "Electrician",
                        experience = 4,
                        location = "Hyderabad",
                        bio = "Solar system specialist, master house wiring installer, and ceiling fan repair expert.",
                        certifications = "Quest Nawabshah Technical Diploma",
                        rating = 4.8f,
                        profileImageId = 2
                    ),
                    User(
                        cnic = "33333-3333333-3",
                        name = "Mr. Zahid Ali",
                        phone = "03215551221",
                        role = "Hunermand",
                        passwordHash = "123456",
                        skills = "Plumber",
                        experience = 8,
                        location = "Karachi",
                        bio = "Over 8 years of industrial piping, standard bathroom fitting installation, and leakage fixing experience.",
                        certifications = "Quest Nawabshah Plumbing Institute Certified",
                        rating = 5.0f,
                        profileImageId = 3
                    ),
                    User(
                        cnic = "44444-4444444-4",
                        name = "Khaistah Khan",
                        phone = "03451122334",
                        role = "Hunermand",
                        passwordHash = "123456",
                        skills = "Mason",
                        experience = 10,
                        location = "Matiari",
                        bio = "Professional home foundation construction, tiling, marble polishing, and concrete structures.",
                        certifications = "Quest Builders Training",
                        rating = 4.7f,
                        profileImageId = 4
                    ),
                    User(
                        cnic = "55555-5555555-5",
                        name = "Afsar Ali",
                        phone = "03134455667",
                        role = "Hunermand",
                        passwordHash = "123456",
                        skills = "Painter",
                        experience = 6,
                        location = "Hala",
                        bio = "Wall design, premium texture painting, exterior weather sheet applications, and modern color combination design.",
                        certifications = "Master Painters Guild",
                        rating = 4.6f,
                        profileImageId = 5
                    ),
                    User(
                        cnic = "66666-6666666-6",
                        name = "Fazal Wahid",
                        phone = "03333998877",
                        role = "Hunermand",
                        passwordHash = "123456",
                        skills = "Tailor",
                        experience = 7,
                        location = "Sakrand",
                        bio = "Custom fits for Shalwar Kameez, Waistcoats, Sherwanis, and formal suits with beautiful embroidery.",
                        certifications = "Quest Nawabshah Fashion Academy",
                        rating = 4.9f,
                        profileImageId = 0
                    )
                )

                for (expert in seedExperts) {
                    userRepository.insertUser(expert)
                }

                // Seed some jobs
                val seedJobs = listOf(
                    Job(
                        title = "Need solar panel inverters configured",
                        category = "Electrician",
                        description = "I have installed 4 new solar panels (Total 1200W). I need an expert electrician in Hyderabad to configure the inverter, sync batteries, and check home wiring.",
                        location = "Hyderabad",
                        budget = "Rs. 2,500",
                        contactPhone = "03001234567",
                        postedByUserCnic = "77777-7777777-7",
                        postedByUserName = "Waqas Mahmood"
                    ),
                    Job(
                        title = "Kitchen pipeline master renovation",
                        category = "Plumber",
                        description = "Hot water pipeline has cracked inside wall. Requires chipping, replacement of PPR pipes, leak checks, and tile replacement. Budget negotiable.",
                        location = "Jamshoro",
                        budget = "Rs. 4,500",
                        contactPhone = "03134455667",
                        postedByUserCnic = "77777-7777777-7",
                        postedByUserName = "Waqas Mahmood"
                    ),
                    Job(
                        title = "New bedroom wooden wardrobe styling",
                        category = "Carpenter",
                        description = "Seeking a local carpenter to construct a 6x7 feet modern plywood sliding cupboard. Materials are already available at site.",
                        location = "Karachi",
                        budget = "Rs. 18,000",
                        contactPhone = "03215551221",
                        postedByUserCnic = "88888-8888888-8",
                        postedByUserName = "Sajid Anwar"
                    ),
                    Job(
                        title = "Boundary wall cement plastering",
                        category = "Mason",
                        description = "Plastering of 150 feet boundary wall. Require mason helper as well. Sand and cement are loaded on site.",
                        location = "Jamshoro",
                        budget = "Rs. 3,500 / day",
                        contactPhone = "03451122334",
                        postedByUserCnic = "11111-1111111-1",
                        postedByUserName = "Bilal Ahmed"
                    )
                )

                for (job in seedJobs) {
                    jobRepository.insertJob(job)
                }
            }
        }
    }

    // Exposed lists of Experts reactively filtered and searched
    val expertsList: StateFlow<List<User>> = combine(
        _expertSearchQuery,
        _selectedExpertCategory,
        _currentUser
    ) { query, category, _ ->
        Pair(query, category)
    }.flatMapLatest { (query, category) ->
        if (query.isBlank()) {
            userRepository.getAllExperts()
        } else {
            userRepository.searchExperts(query)
        }
    }.combine(_selectedExpertCategory) { list, cat ->
        if (cat == "All") {
            list
        } else {
            list.filter { it.skills?.equals(cat, ignoreCase = true) == true }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Exposed lists of open Jobs reactively filtered and searched
    val openJobsList: StateFlow<List<Job>> = combine(
        _jobSearchQuery,
        _selectedJobCategory
    ) { query, category ->
        Pair(query, category)
    }.flatMapLatest { (query, category) ->
        if (query.isBlank()) {
            jobRepository.getAllOpenJobs()
        } else {
            jobRepository.searchOpenJobs(query)
        }
    }.combine(_selectedJobCategory) { list, cat ->
        if (cat == "All") {
            list
        } else {
            list.filter { it.category.equals(cat, ignoreCase = true) }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // User's own posted jobs
    val myPostedJobs: StateFlow<List<Job>> = currentUser.flatMapLatest { user ->
        val cnic = user?.cnic ?: ""
        jobRepository.getJobsByUser(cnic)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun updateExpertSearch(query: String) {
        _expertSearchQuery.value = query
    }

    fun updateJobSearch(query: String) {
        _jobSearchQuery.value = query
    }

    fun selectExpertCategory(category: String) {
        _selectedExpertCategory.value = category
    }

    fun selectJobCategory(category: String) {
        _selectedJobCategory.value = category
    }

    // --- Authentication Actions ---

    fun verifyCnic(cnic: String, onUserExists: () -> Unit, onNewUser: () -> Unit) {
        viewModelScope.launch {
            _authError.value = null
            if (cnic.trim().length < 13) {
                _authError.value = "Please enter a valid CNIC (e.g., 20111-1111111-1)"
                return@launch
            }
            val user = userRepository.getUserByCnic(cnic.trim())
            if (user != null) {
                regCnic.value = user.cnic
                onUserExists()
            } else {
                regCnic.value = cnic.trim()
                onNewUser()
            }
        }
    }

    fun performSignIn(password: String, onCompleted: (String) -> Unit) {
        viewModelScope.launch {
            _authError.value = null
            val cnicVal = regCnic.value
            val user = userRepository.getUserByCnic(cnicVal)
            if (user == null) {
                _authError.value = "User not found."
                return@launch
            }
            if (user.passwordHash == password) {
                _currentUser.value = user
                sharedPrefs.edit().putString("logged_in_cnic", user.cnic).apply()
                _authError.value = null
                onCompleted(if (user.role == "Hunermand") "jobs_home" else "experts_home")
            } else {
                _authError.value = "Incorrect password. Please try again."
            }
        }
    }

    fun performRegisterZaroratmand(onCompleted: () -> Unit) {
        viewModelScope.launch {
            _authError.value = null
            val newUser = User(
                cnic = regCnic.value,
                name = regName.value,
                phone = regPhone.value,
                role = "Zaroratmand",
                passwordHash = regPassword.value,
                profileImageId = (0..5).random()
            )
            userRepository.insertUser(newUser)
            FirebaseSyncManager.uploadUser(newUser)
            _currentUser.value = newUser
            sharedPrefs.edit().putString("logged_in_cnic", newUser.cnic).apply()
            _authError.value = null
            onCompleted()
        }
    }

    fun performRegisterHunermand(onCompleted: () -> Unit) {
        viewModelScope.launch {
            _authError.value = null
            val expYears = regExpertExperience.value.toIntOrNull() ?: 1
            val newUser = User(
                cnic = regCnic.value,
                name = regName.value,
                phone = regPhone.value,
                role = "Hunermand",
                passwordHash = regPassword.value,
                skills = regExpertSkills.value,
                experience = expYears,
                location = regExpertLocation.value,
                bio = regExpertBio.value.ifBlank { "Reliable ${regExpertSkills.value} in ${regExpertLocation.value}." },
                certifications = regExpertCertifications.value.ifBlank { "Experienced Local Professional" },
                profileImageId = (0..5).random(),
                rating = 5.0f
            )
            userRepository.insertUser(newUser)
            FirebaseSyncManager.uploadUser(newUser)
            _currentUser.value = newUser
            sharedPrefs.edit().putString("logged_in_cnic", newUser.cnic).apply()
            _authError.value = null
            onCompleted()
        }
    }

    fun performPostJob(
        title: String,
        category: String,
        location: String,
        budget: String,
        desc: String,
        phone: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            val user = _currentUser.value ?: return@launch
            // Pre-generate a strictly unique positive Integer ID for both SQLite and Firebase Realtime Database compatibility
            val uniqueJobId = ((System.currentTimeMillis() % 100000000).toInt() * 10 + (0..9).random())
            val newJob = Job(
                id = uniqueJobId,
                title = title,
                category = category,
                location = location,
                budget = budget,
                description = desc,
                contactPhone = phone,
                postedByUserCnic = user.cnic,
                postedByUserName = user.name
            )
            jobRepository.insertJob(newJob)
            FirebaseSyncManager.uploadJob(newJob)
            onSuccess()
        }
    }

    fun performDeleteJob(jobId: Int) {
        viewModelScope.launch {
            jobRepository.deleteJob(jobId)
            FirebaseSyncManager.deleteJob(jobId)
        }
    }

    fun updateProfile(
        name: String,
        phone: String,
        skills: String?,
        experience: String?,
        location: String?,
        bio: String?,
        certifications: String?,
        profileImageId: Int,
        onCompleted: () -> Unit
    ) {
        viewModelScope.launch {
            val current = _currentUser.value ?: return@launch
            val updatedUser = current.copy(
                name = name,
                phone = phone,
                skills = skills,
                experience = experience?.toIntOrNull() ?: current.experience,
                location = location,
                bio = bio,
                certifications = certifications,
                profileImageId = profileImageId
            )
            userRepository.updateUser(updatedUser)
            FirebaseSyncManager.uploadUser(updatedUser)
            _currentUser.value = updatedUser
            onCompleted()
        }
    }

    fun performSignOut(onCompleted: () -> Unit) {
        viewModelScope.launch {
            sharedPrefs.edit().remove("logged_in_cnic").apply()
            _currentUser.value = null
            _splashTarget.value = "landing"
            clearFormStates()
            onCompleted()
        }
    }

    fun performDeleteAccount(onCompleted: () -> Unit) {
        viewModelScope.launch {
            val cnic = _currentUser.value?.cnic ?: return@launch
            userRepository.deleteUserByCnic(cnic)
            FirebaseSyncManager.deleteUser(cnic)
            sharedPrefs.edit().remove("logged_in_cnic").apply()
            _currentUser.value = null
            _splashTarget.value = "landing"
            clearFormStates()
            onCompleted()
        }
    }

    private fun clearFormStates() {
        regCnic.value = ""
        regName.value = ""
        regPhone.value = ""
        regPassword.value = ""
        regRole.value = "Zaroratmand"
        regExpertSkills.value = "Plumber"
        regExpertExperience.value = "1"
        regExpertLocation.value = "Jamshoro"
        regExpertBio.value = ""
        regExpertCertifications.value = ""
    }

    fun clearAuthErrorMessage() {
        _authError.value = null
    }

    fun updateAvatar(avatarId: Int) {
        viewModelScope.launch {
            val current = _currentUser.value ?: return@launch
            val updated = current.copy(profileImageId = avatarId)
            userRepository.updateUser(updated)
            _currentUser.value = updated
        }
    }
}
