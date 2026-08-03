package com.example

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.addCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.R
import com.example.databinding.*
import com.example.data.model.Job
import com.example.data.model.User
import com.example.ui.adapter.ExpertAdapter
import com.example.ui.adapter.JobAdapter
import com.example.ui.viewmodel.HunermandViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var viewModel: HunermandViewModel

    private var currentScreen = "splash"
    private val navigationHistory = mutableListOf<String>()

    private val specialties = arrayOf("Plumber", "Electrician", "Carpenter", "Mason", "Painter", "Tailor", "Gardener")
    private val locations = arrayOf("Jamshoro", "Hyderabad", "Karachi", "Matiari", "Hala", "Sakrand", "Nawabshah", "Mirpurkhas", "Sukkur", "Larkana")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { _, insets ->
            val systemBars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            binding.containerRoot.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                systemBars.bottom
            )
            insets
        }

        viewModel = ViewModelProvider(this)[HunermandViewModel::class.java]

        // Add back-press callback dispatcher
        onBackPressedDispatcher.addCallback(this) {
            handleBack()
        }

        // Start from splash
        showScreen("splash")
    }

    private fun showScreen(route: String, addToHistory: Boolean = true) {
        if (addToHistory && currentScreen != route && currentScreen != "splash") {
            navigationHistory.add(currentScreen)
        }
        currentScreen = route
        binding.containerRoot.removeAllViews()

        when (route) {
            "splash" -> setupSplashScreen()
            "landing" -> setupLandingScreen()
            "cnic_entry" -> setupCnicEntryScreen()
            "password_entry" -> setupPasswordScreen()
            "register_personal" -> setupRegisterPersonalScreen()
            "register_password_role" -> setupRegisterPasswordRoleScreen()
            "register_expert_specific" -> setupRegisterExpertSpecificScreen()
            "experts_home" -> setupExpertsHomeScreen()
            "jobs_home" -> setupJobsHomeScreen()
            "post_job" -> setupPostJobScreen()
            "profile" -> setupProfileScreen()
            "edit_profile" -> setupEditProfileScreen()
        }
    }

    private fun handleBack() {
        if (navigationHistory.isNotEmpty()) {
            val prev = navigationHistory.removeAt(navigationHistory.size - 1)
            showScreen(prev, addToHistory = false)
        } else {
            finish()
        }
    }

    // --- SCREEN 1: SPLASH SCREEN ---
    private fun setupSplashScreen() {
        val screenBinding = ScreenSplashBinding.inflate(layoutInflater, binding.containerRoot, true)

        var splashTimerFinished = false
        lifecycleScope.launch {
            delay(2000)
            splashTimerFinished = true
            viewModel.splashTarget.value?.let { target ->
                if (currentScreen == "splash") showScreen(target)
            }
        }

        lifecycleScope.launch {
            viewModel.splashTarget.collect { target ->
                if (splashTimerFinished && target != null && currentScreen == "splash") {
                    showScreen(target)
                }
            }
        }
    }

    // --- SCREEN 2: LANDING SCREEN ---
    private fun setupLandingScreen() {
        val screenBinding = ScreenLandingBinding.inflate(layoutInflater, binding.containerRoot, true)

        screenBinding.btnSignInUp.setOnClickListener {
            showScreen("cnic_entry")
        }

        screenBinding.btnFindExperts.setOnClickListener {
            showScreen("experts_home")
        }

        screenBinding.btnFindJobs.setOnClickListener {
            showScreen("jobs_home")
        }
    }

    // --- SCREEN 3: CNIC ENTRY SCREEN ---
    private fun setupCnicEntryScreen() {
        val screenBinding = ScreenAuthCnicBinding.inflate(layoutInflater, binding.containerRoot, true)

        viewModel.clearAuthErrorMessage()

        screenBinding.toolbarCnic.setNavigationOnClickListener {
            handleBack()
        }

        // Fill initial temporary data if exists
        screenBinding.etCnic.setText(viewModel.regCnic.value)

        screenBinding.btnVerifyCnic.setOnClickListener {
            val cnic = screenBinding.etCnic.text.toString().trim()
            viewModel.verifyCnic(
                cnic = cnic,
                onUserExists = {
                    showScreen("password_entry")
                },
                onNewUser = {
                    showScreen("register_personal")
                }
            )
        }

        lifecycleScope.launch {
            viewModel.authError.collect { error ->
                if (error != null) {
                    screenBinding.tvCnicError.text = error
                    screenBinding.tvCnicError.visibility = View.VISIBLE
                } else {
                    screenBinding.tvCnicError.visibility = View.GONE
                }
            }
        }
    }

    // --- SCREEN 4: PASSWORD SCREEN ---
    private fun setupPasswordScreen() {
        val screenBinding = ScreenAuthPasswordBinding.inflate(layoutInflater, binding.containerRoot, true)

        viewModel.clearAuthErrorMessage()

        screenBinding.toolbarPassword.setNavigationOnClickListener {
            handleBack()
        }

        screenBinding.tvPasswordSubtitle.text = "Sign in to account for CNIC: ${viewModel.regCnic.value}"

        screenBinding.btnLogin.setOnClickListener {
            val psw = screenBinding.etPassword.text.toString().trim()
            if (psw.isEmpty()) {
                screenBinding.tvPasswordError.text = "Please enter password."
                screenBinding.tvPasswordError.visibility = View.VISIBLE
                return@setOnClickListener
            }
            viewModel.performSignIn(psw) { targetHome ->
                showScreen(targetHome)
                navigationHistory.clear() // Clear auth path from backstack
            }
        }

        lifecycleScope.launch {
            viewModel.authError.collect { error ->
                if (error != null) {
                    screenBinding.tvPasswordError.text = error
                    screenBinding.tvPasswordError.visibility = View.VISIBLE
                } else {
                    screenBinding.tvPasswordError.visibility = View.GONE
                }
            }
        }
    }

    // --- SCREEN 5: REGISTER DETAILS ---
    private fun setupRegisterPersonalScreen() {
        val screenBinding = ScreenRegisterPersonalBinding.inflate(layoutInflater, binding.containerRoot, true)

        screenBinding.toolbarRegPersonal.setNavigationOnClickListener {
            handleBack()
        }

        screenBinding.etName.setText(viewModel.regName.value)
        screenBinding.etPhone.setText(viewModel.regPhone.value)

        screenBinding.btnContinuePersonal.setOnClickListener {
            val name = screenBinding.etName.text.toString().trim()
            val phone = screenBinding.etPhone.text.toString().trim()

            if (name.length < 3) {
                screenBinding.tvPersonalError.text = "Please enter valid Full Name (min 3 chars)"
                screenBinding.tvPersonalError.visibility = View.VISIBLE
                return@setOnClickListener
            }
            if (phone.length < 11) {
                screenBinding.tvPersonalError.text = "Please enter valid Mobile Number (e.g., 03XXXXXXXXX)"
                screenBinding.tvPersonalError.visibility = View.VISIBLE
                return@setOnClickListener
            }

            viewModel.regName.value = name
            viewModel.regPhone.value = phone
            viewModel.clearAuthErrorMessage()
            showScreen("register_password_role")
        }
    }

    // --- SCREEN 6: SETUP PASSWORD & ROLE ---
    private fun setupRegisterPasswordRoleScreen() {
        val screenBinding = ScreenRegisterPasswordRoleBinding.inflate(layoutInflater, binding.containerRoot, true)

        screenBinding.toolbarRegPasswordRole.setNavigationOnClickListener {
            handleBack()
        }

        var chosenRole = "Zaroratmand"
        screenBinding.cardClient.strokeColor = resources.getColor(R.color.purple_40, theme)
        screenBinding.cardClient.strokeWidth = 6
        screenBinding.cardExpert.strokeColor = resources.getColor(R.color.card_outline, theme)
        screenBinding.cardExpert.strokeWidth = 2

        screenBinding.cardClient.setOnClickListener {
            chosenRole = "Zaroratmand"
            screenBinding.cardClient.strokeColor = resources.getColor(R.color.purple_40, theme)
            screenBinding.cardClient.strokeWidth = 6
            screenBinding.cardExpert.strokeColor = resources.getColor(R.color.card_outline, theme)
            screenBinding.cardExpert.strokeWidth = 2
            screenBinding.btnCompleteRegRole.text = "Complete Registration"
        }

        screenBinding.cardExpert.setOnClickListener {
            chosenRole = "Hunermand"
            screenBinding.cardExpert.strokeColor = resources.getColor(R.color.purple_40, theme)
            screenBinding.cardExpert.strokeWidth = 6
            screenBinding.cardClient.strokeColor = resources.getColor(R.color.card_outline, theme)
            screenBinding.cardClient.strokeWidth = 2
            screenBinding.btnCompleteRegRole.text = "Continue to Expert Details"
        }

        screenBinding.btnCompleteRegRole.setOnClickListener {
            val psw = screenBinding.etChoosePassword.text.toString().trim()
            val confirm = screenBinding.etConfirmPassword.text.toString().trim()

            if (psw.length < 4) {
                screenBinding.tvPasswordRoleError.text = "Password should be at least 4 characters."
                screenBinding.tvPasswordRoleError.visibility = View.VISIBLE
                return@setOnClickListener
            }
            if (psw != confirm) {
                screenBinding.tvPasswordRoleError.text = "Passwords do not match."
                screenBinding.tvPasswordRoleError.visibility = View.VISIBLE
                return@setOnClickListener
            }

            viewModel.regPassword.value = psw
            viewModel.regRole.value = chosenRole

            if (chosenRole == "Zaroratmand") {
                viewModel.performRegisterZaroratmand {
                    showScreen("experts_home")
                    navigationHistory.clear()
                }
            } else {
                showScreen("register_expert_specific")
            }
        }
    }

    // --- SCREEN 7: SPECIFIC SKILLS FORM ---
    private fun setupRegisterExpertSpecificScreen() {
        val screenBinding = ScreenRegisterExpertSpecificBinding.inflate(layoutInflater, binding.containerRoot, true)

        screenBinding.toolbarExpertForm.setNavigationOnClickListener {
            handleBack()
        }

        // Specialties spinner population
        val specSpinnerAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, specialties)
        specSpinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        screenBinding.spinnerSpecialty.adapter = specSpinnerAdapter

        // Locations spinner population
        val locSpinnerAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, locations)
        locSpinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        screenBinding.spinnerLocation.adapter = locSpinnerAdapter

        screenBinding.btnSubmitExpert.setOnClickListener {
            val specialty = screenBinding.spinnerSpecialty.selectedItem.toString()
            val experience = screenBinding.etExperience.text.toString().trim()
            val location = screenBinding.spinnerLocation.selectedItem.toString()
            val bio = screenBinding.etBio.text.toString().trim()
            val certifications = screenBinding.etCertifications.text.toString().trim()

            if (experience.isEmpty() || experience.toIntOrNull() == null) {
                screenBinding.tvExpertFormError.text = "Please enter valid years of experience."
                screenBinding.tvExpertFormError.visibility = View.VISIBLE
                return@setOnClickListener
            }

            viewModel.regExpertSkills.value = specialty
            viewModel.regExpertExperience.value = experience
            viewModel.regExpertLocation.value = location
            viewModel.regExpertBio.value = bio
            viewModel.regExpertCertifications.value = certifications

            viewModel.performRegisterHunermand {
                showScreen("jobs_home")
                navigationHistory.clear()
            }
        }
    }

    // --- SCREEN 8: EXPERTS HOME ---
    private fun setupExpertsHomeScreen() {
        val screenBinding = ScreenExpertsHomeBinding.inflate(layoutInflater, binding.containerRoot, true)

        // Tab selection coloring
        screenBinding.tabExperts.setOnClickListener {}
        screenBinding.tabJobs.setOnClickListener { showScreen("jobs_home") }
        screenBinding.tabProfile.setOnClickListener { showScreen("profile") }
        screenBinding.btnToolbarProfile.setOnClickListener { showScreen("profile") }

        // Setup user avatar and welcome info
        lifecycleScope.launch {
            viewModel.currentUser.collect { user ->
                if (user != null) {
                    val initials = if (user.name.length >= 2) user.name.substring(0, 2).uppercase() else "HM"
                    screenBinding.tvToolbarAvatarInitials.text = initials
                    screenBinding.tvExpertsUserAssistingDesc.text = "Assisting ${user.name}"
                } else {
                    screenBinding.tvToolbarAvatarInitials.text = "G"
                    screenBinding.tvExpertsUserAssistingDesc.text = "Guest Mode - Browse Services"
                }
            }
        }

        // Setup recycler list
        val expertAdapter = ExpertAdapter { selectedExpert ->
            showExpertDetailDialog(selectedExpert)
        }
        screenBinding.rvExperts.layoutManager = LinearLayoutManager(this)
        screenBinding.rvExperts.adapter = expertAdapter

        lifecycleScope.launch {
            viewModel.expertsList.collect { list ->
                expertAdapter.submitList(list)
                if (list.isEmpty()) {
                    screenBinding.layoutExpertsEmptyState.visibility = View.VISIBLE
                    screenBinding.rvExperts.visibility = View.GONE
                } else {
                    screenBinding.layoutExpertsEmptyState.visibility = View.GONE
                    screenBinding.rvExperts.visibility = View.VISIBLE
                }
            }
        }

        // Rebuld Horizontal scrolling chips dynamically reflecting active items
        lifecycleScope.launch {
            viewModel.selectedExpertCategory.collect { selectedCategory ->
                buildCategoryChips(screenBinding.layoutExpertCategoryChips, selectedCategory) { picked ->
                    viewModel.selectExpertCategory(picked)
                }
            }
        }

        // Search text actions
        screenBinding.etExpertSearch.setText(viewModel.expertSearchQuery.value)
        screenBinding.etExpertSearch.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                viewModel.updateExpertSearch(s?.toString() ?: "")
            }
            override fun afterTextChanged(s: android.text.Editable?) {}
        })
    }

    // --- SCREEN 9: JOBS HOME ---
    private fun setupJobsHomeScreen() {
        val screenBinding = ScreenJobsHomeBinding.inflate(layoutInflater, binding.containerRoot, true)

        screenBinding.tabExpertsJobs.setOnClickListener { showScreen("experts_home") }
        screenBinding.tabJobsJobs.setOnClickListener {}
        screenBinding.tabProfileJobs.setOnClickListener { showScreen("profile") }
        screenBinding.btnToolbarProfileJobs.setOnClickListener { showScreen("profile") }

        // Setup Floating action button iff user is Client ("Zaroratmand")
        lifecycleScope.launch {
            viewModel.currentUser.collect { user ->
                if (user != null) {
                    val initials = if (user.name.length >= 2) user.name.substring(0, 2).uppercase() else "HM"
                    screenBinding.tvToolbarAvatarInitialsJobs.text = initials
                    screenBinding.tvJobsUserAssistingDesc.text = "Assisting ${user.name}"
                    if (user.role == "Zaroratmand") {
                        screenBinding.fabPostJob.visibility = View.VISIBLE
                    } else {
                        screenBinding.fabPostJob.visibility = View.GONE
                    }
                } else {
                    screenBinding.tvToolbarAvatarInitialsJobs.text = "G"
                    screenBinding.tvJobsUserAssistingDesc.text = "Guest Mode - Browse Opportunities"
                    screenBinding.fabPostJob.visibility = View.GONE
                }
            }
        }

        screenBinding.fabPostJob.setOnClickListener {
            showScreen("post_job")
        }

        // Setup recycler list
        val jobAdapter = JobAdapter { selectedJob ->
            showJobDetailDialog(selectedJob)
        }
        screenBinding.rvJobs.layoutManager = LinearLayoutManager(this)
        screenBinding.rvJobs.adapter = jobAdapter

        lifecycleScope.launch {
            viewModel.openJobsList.collect { list ->
                jobAdapter.submitList(list)
                if (list.isEmpty()) {
                    screenBinding.layoutJobsEmptyState.visibility = View.VISIBLE
                    screenBinding.rvJobs.visibility = View.GONE
                } else {
                    screenBinding.layoutJobsEmptyState.visibility = View.GONE
                    screenBinding.rvJobs.visibility = View.VISIBLE
                }
            }
        }

        // Chips
        lifecycleScope.launch {
            viewModel.selectedJobCategory.collect { selectedCategory ->
                buildCategoryChips(screenBinding.layoutJobCategoryChips, selectedCategory) { picked ->
                    viewModel.selectJobCategory(picked)
                }
            }
        }

        // Search text actions
        screenBinding.etJobSearch.setText(viewModel.jobSearchQuery.value)
        screenBinding.etJobSearch.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                viewModel.updateJobSearch(s?.toString() ?: "")
            }
            override fun afterTextChanged(s: android.text.Editable?) {}
        })
    }

    // --- SCREEN 10: POST A JOB ---
    private fun setupPostJobScreen() {
        val screenBinding = ScreenPostJobBinding.inflate(layoutInflater, binding.containerRoot, true)

        screenBinding.toolbarPostJob.setNavigationOnClickListener {
            handleBack()
        }

        // Spinner Setup
        val specAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, specialties)
        specAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        screenBinding.spinnerPostCategory.adapter = specAdapter

        val locAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, locations)
        locAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        screenBinding.spinnerPostLocation.adapter = locAdapter

        // Prefill contact if user available
        val user = viewModel.currentUser.value
        if (user != null) {
            screenBinding.etPostPhone.setText(user.phone)
        }

        screenBinding.btnPublishJob.setOnClickListener {
            val title = screenBinding.etPostTitle.text.toString().trim()
            val category = screenBinding.spinnerPostCategory.selectedItem.toString()
            val location = screenBinding.spinnerPostLocation.selectedItem.toString()
            val budgetRaw = screenBinding.etPostBudget.text.toString().trim()
            val desc = screenBinding.etPostDescription.text.toString().trim()
            val phone = screenBinding.etPostPhone.text.toString().trim()

            if (title.length < 5) {
                screenBinding.tvPostJobError.text = "Please enter valid title (min 5 chars)"
                screenBinding.tvPostJobError.visibility = View.VISIBLE
                return@setOnClickListener
            }
            if (budgetRaw.isEmpty()) {
                screenBinding.tvPostJobError.text = "Please set estimated budget."
                screenBinding.tvPostJobError.visibility = View.VISIBLE
                return@setOnClickListener
            }
            if (desc.length < 15) {
                screenBinding.tvPostJobError.text = "Please specify detailed description (min 15 chars)"
                screenBinding.tvPostJobError.visibility = View.VISIBLE
                return@setOnClickListener
            }
            if (phone.length < 11) {
                screenBinding.tvPostJobError.text = "Please enter contact telephone."
                screenBinding.tvPostJobError.visibility = View.VISIBLE
                return@setOnClickListener
            }

            viewModel.performPostJob(
                title = title,
                category = category,
                location = location,
                budget = "Rs. $budgetRaw",
                desc = desc,
                phone = phone,
                onSuccess = {
                    showScreen("jobs_home")
                }
            )
        }
    }

    // --- SCREEN 11: PROFILE SCREEN ---
    private fun setupProfileScreen() {
        val screenBinding = ScreenProfileBinding.inflate(layoutInflater, binding.containerRoot, true)

        screenBinding.tabExpertsProfile.setOnClickListener { showScreen("experts_home") }
        screenBinding.tabJobsProfile.setOnClickListener { showScreen("jobs_home") }
        screenBinding.tabProfileProfile.setOnClickListener {}

        lifecycleScope.launch {
            viewModel.currentUser.collect { user ->
                if (user != null) {
                    val initials = if (user.name.length >= 2) user.name.substring(0, 2).uppercase() else "HM"
                    screenBinding.tvProfileAvatarInitials.text = initials
                    screenBinding.tvProfileName.text = user.name
                    screenBinding.tvProfilePhone.text = "📞 ${user.phone}"
                    screenBinding.tvProfileCnic.text = "💳 CNIC: ${user.cnic}"
                    screenBinding.tvProfileRoleBadge.text = if (user.role == "Hunermand") "Expert (Hunermand)" else "Client (Zaroratmand)"

                    if (user.role == "Hunermand") {
                        screenBinding.layoutProfileExpertSkills.visibility = View.VISIBLE
                        screenBinding.layoutProfileClientJobs.visibility = View.VISIBLE

                        screenBinding.tvProfileSpecialty.text = "🛠️ Specialty: ${user.skills}"
                        screenBinding.tvProfileExperience.text = "💼 Experience: ${user.experience} Years"
                        screenBinding.tvProfileLocation.text = "📍 Region/City: ${user.location}"
                        screenBinding.tvProfileCertifications.text = "🎓 Trainings: ${user.certifications}"
                        screenBinding.tvProfileBio.text = user.bio
                    } else {
                        screenBinding.layoutProfileExpertSkills.visibility = View.GONE
                        screenBinding.layoutProfileClientJobs.visibility = View.VISIBLE
                    }
                } else {
                    // Not logged in (Guest)
                    screenBinding.tvProfileAvatarInitials.text = "G"
                    screenBinding.tvProfileName.text = "Guest User"
                    screenBinding.tvProfilePhone.text = "Browse Mode Only"
                    screenBinding.tvProfileCnic.text = "Login to release records"
                    screenBinding.tvProfileRoleBadge.text = "Guest Mode"

                    screenBinding.layoutProfileExpertSkills.visibility = View.GONE
                    screenBinding.layoutProfileClientJobs.visibility = View.GONE

                    screenBinding.btnEditProfile.visibility = View.GONE
                }
            }
        }

        // Dynamically observe user's posted jobs in real-time
        lifecycleScope.launch {
            viewModel.myPostedJobs.collect { ownJobs ->
                setupOwnJobsFeed(screenBinding.layoutProfileOwnJobsList, screenBinding.tvProfileNoJobsPlaceholder, ownJobs)
            }
        }

        // Live Firebase Controller integrations
        val pPrefs = getSharedPreferences("firebase_prefs", android.content.Context.MODE_PRIVATE)
        val dUrl = "https://hunermand-sindh-default-rtdb.firebaseio.com/"
        val cUrl = pPrefs.getString("db_url", dUrl) ?: dUrl
        screenBinding.tvFirebaseUrl.text = "Endpoint:\n$cUrl"

        screenBinding.btnConfigureFirebase.setOnClickListener {
            val inputEdit = android.widget.EditText(this).apply {
                setText(pPrefs.getString("db_url", dUrl))
                setHint("https://your-project-id-default-rtdb.firebaseio.com/")
                setPadding(48, 32, 48, 32)
            }
            com.google.android.material.dialog.MaterialAlertDialogBuilder(this)
                .setTitle("Change Firebase Endpoint")
                .setMessage("Enter your custom Firebase Realtime Database URL. The app will sync automatically with this cloud database after restarting.")
                .setView(inputEdit)
                .setPositiveButton("Save & Restart App") { _, _ ->
                    val urlInput = inputEdit.text.toString().trim()
                    if (urlInput.isNotEmpty() && urlInput.startsWith("http")) {
                        pPrefs.edit().putString("db_url", urlInput).apply()
                        android.widget.Toast.makeText(this, "Firebase endpoint updated successfully! Restarting...", android.widget.Toast.LENGTH_LONG).show()
                        // Restart app gracefully to refresh Firebase instance
                        val intent = packageManager.getLaunchIntentForPackage(packageName)
                        intent?.addFlags(android.content.Intent.FLAG_ACTIVITY_CLEAR_TOP)
                        startActivity(intent)
                        finish()
                    } else {
                        android.widget.Toast.makeText(this, "Empty or invalid URL protocols", android.widget.Toast.LENGTH_SHORT).show()
                    }
                }
                .setNegativeButton("Cancel", null)
                .show()
        }

        lifecycleScope.launch {
            viewModel.firebaseConnectionStatus.collect { status ->
                screenBinding.tvFirebaseBadge.text = status
                when (status) {
                    "Connected" -> {
                        screenBinding.cardFirebaseBadge.setCardBackgroundColor(android.graphics.Color.parseColor("#E0F2F1")) // Teal light
                        screenBinding.tvFirebaseBadge.setTextColor(android.graphics.Color.parseColor("#004D40")) // Teal dark
                    }
                    "Offline Mode" -> {
                        screenBinding.cardFirebaseBadge.setCardBackgroundColor(android.graphics.Color.parseColor("#FFF3E0")) // Orange light
                        screenBinding.tvFirebaseBadge.setTextColor(android.graphics.Color.parseColor("#E65100")) // Orange dark
                    }
                    else -> {
                        screenBinding.cardFirebaseBadge.setCardBackgroundColor(android.graphics.Color.parseColor("#FFEBEE")) // Red light
                        screenBinding.tvFirebaseBadge.setTextColor(android.graphics.Color.parseColor("#C62828")) // Red dark
                    }
                }
            }
        }

        screenBinding.btnEditProfile.setOnClickListener {
            showScreen("edit_profile")
        }

        screenBinding.btnLogout.setOnClickListener {
            viewModel.performSignOut {
                showScreen("landing")
                navigationHistory.clear()
            }
        }

        screenBinding.btnDeleteAccount.setOnClickListener {
            val user = viewModel.currentUser.value
            if (user == null) return@setOnClickListener
            com.google.android.material.dialog.MaterialAlertDialogBuilder(this)
                .setTitle("Delete Your Account?")
                .setMessage("This will permanently wipe all active jobs, details and registries linked to ${user.name}.")
                .setPositiveButton("Confirm Deletion") { _, _ ->
                    viewModel.performDeleteAccount {
                        showScreen("landing")
                        navigationHistory.clear()
                    }
                }
                .setNegativeButton("Cancel", null)
                .show()
        }
    }

    // --- SCREEN 12: EDIT PROFILE ---
    private fun setupEditProfileScreen() {
        val screenBinding = ScreenEditProfileBinding.inflate(layoutInflater, binding.containerRoot, true)

        screenBinding.toolbarEditProfile.setNavigationOnClickListener {
            handleBack()
        }

        val user = viewModel.currentUser.value ?: return

        screenBinding.etEditName.setText(user.name)
        screenBinding.etEditPhone.setText(user.phone)

        if (user.role == "Hunermand") {
            screenBinding.layoutEditExpertFieldsBlock.visibility = View.VISIBLE

            // Spinner setup
            val specAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, specialties)
            specAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            screenBinding.spinnerEditSpecialty.adapter = specAdapter
            val specPos = specialties.indexOf(user.skills)
            if (specPos >= 0) screenBinding.spinnerEditSpecialty.setSelection(specPos)

            val locAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, locations)
            locAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            screenBinding.spinnerEditLocation.adapter = locAdapter
            val locPos = locations.indexOf(user.location)
            if (locPos >= 0) screenBinding.spinnerEditLocation.setSelection(locPos)

            screenBinding.etEditExperience.setText(user.experience.toString())
            screenBinding.etEditBio.setText(user.bio)
            screenBinding.etEditCertifications.setText(user.certifications)
        } else {
            screenBinding.layoutEditExpertFieldsBlock.visibility = View.GONE
        }

        screenBinding.btnUpdateProfile.setOnClickListener {
            val name = screenBinding.etEditName.text.toString().trim()
            val phone = screenBinding.etEditPhone.text.toString().trim()

            if (name.length < 3) {
                screenBinding.tvEditProfileError.text = "Please enter valid Full Name."
                screenBinding.tvEditProfileError.visibility = View.VISIBLE
                return@setOnClickListener
            }
            if (phone.length < 11) {
                screenBinding.tvEditProfileError.text = "Please enter valid contact mobile."
                screenBinding.tvEditProfileError.visibility = View.VISIBLE
                return@setOnClickListener
            }

            var exp: String? = null
            var spec: String? = null
            var loc: String? = null
            var bio: String? = null
            var cert: String? = null

            if (user.role == "Hunermand") {
                spec = screenBinding.spinnerEditSpecialty.selectedItem.toString()
                loc = screenBinding.spinnerEditLocation.selectedItem.toString()
                exp = screenBinding.etEditExperience.text.toString().trim()
                bio = screenBinding.etEditBio.text.toString().trim()
                cert = screenBinding.etEditCertifications.text.toString().trim()

                if (exp.isEmpty() || exp.toIntOrNull() == null) {
                    screenBinding.tvEditProfileError.text = "Please specify valid years of experience."
                    screenBinding.tvEditProfileError.visibility = View.VISIBLE
                    return@setOnClickListener
                }
            }

            viewModel.updateProfile(
                name = name,
                phone = phone,
                skills = spec,
                experience = exp,
                location = loc,
                bio = bio,
                certifications = cert,
                profileImageId = user.profileImageId ?: 0,
                onCompleted = {
                    showScreen("profile")
                }
            )
        }
    }


    // --- COMMON HELPERS ---

    private fun buildCategoryChips(container: LinearLayout, selectedCat: String, onSelected: (String) -> Unit) {
        container.removeAllViews()
        val categories = arrayOf("All", "Plumber", "Electrician", "Carpenter", "Mason", "Painter", "Tailor", "Gardener")
        for (cat in categories) {
            val button = com.google.android.material.button.MaterialButton(
                this,
                null,
                com.google.android.material.R.style.Widget_Material3_Button_ElevatedButton
            ).apply {
                text = cat
                textSize = 11f
                setPadding(10, 0, 10, 0)
                cornerRadius = 24
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    marginEnd = 8
                }
                if (cat == selectedCat) {
                    setBackgroundColor(resources.getColor(R.color.purple_40, theme))
                    setTextColor(resources.getColor(R.color.white, theme))
                } else {
                    setBackgroundColor(resources.getColor(R.color.white, theme))
                    setTextColor(resources.getColor(R.color.deep_sienna, theme))
                }
                setOnClickListener {
                    onSelected(cat)
                }
            }
            container.addView(button)
        }
    }

    private fun setupOwnJobsFeed(container: LinearLayout, placeholder: TextView, ownJobs: List<Job>) {
        container.removeAllViews()
        if (ownJobs.isEmpty()) {
            placeholder.visibility = View.VISIBLE
            return
        }
        placeholder.visibility = View.GONE

        for (job in ownJobs) {
            val view = ItemJobCardBinding.inflate(layoutInflater, container, false)
            view.tvJobItemTitle.text = job.title
            view.tvJobItemOwner.text = "Posted by: You"
            view.tvJobItemBudget.text = job.budget
            view.tvJobItemDescription.text = job.description
            view.tvJobItemLocation.text = job.location
            view.tvJobItemCategoryLabel.text = job.category

            val categoryEmoji = when (job.category.lowercase()) {
                "electrician" -> "💡"
                "plumber" -> "🔧"
                "carpenter" -> "🪚"
                "mason" -> "🧱"
                "painter" -> "🎨"
                "tailor" -> "🪡"
                "gardener" -> "🌿"
                else -> "📝"
            }
            view.tvJobItemCategoryEmoji.text = categoryEmoji

            view.root.setOnClickListener {
                showJobDetailDialog(job)
            }
            container.addView(view.root)
        }
    }

    private fun showExpertDetailDialog(expert: User) {
        val builder = com.google.android.material.dialog.MaterialAlertDialogBuilder(this)
        builder.setTitle(expert.name)
        val msg = """
            📍 Region/City: ${expert.location}
            🛠️ Category: ${expert.skills}
            💼 Experience: ${expert.experience} Years
            🎓 Certifications: ${expert.certifications}
            ⭐ Rating: ${String.format("%.1f", expert.rating ?: 5.0f)} / 5.0
            
            📝 Professional Bio: 
            ${expert.bio}
        """.trimIndent()
        builder.setMessage(msg)
        builder.setPositiveButton("Call Now 📞") { _, _ ->
            val intent = Intent(Intent.ACTION_DIAL).apply {
                data = Uri.parse("tel:${expert.phone}")
            }
            startActivity(intent)
        }
        builder.setNeutralButton("WhatsApp 💬") { _, _ ->
            val intent = Intent(Intent.ACTION_VIEW).apply {
                data = Uri.parse("https://api.whatsapp.com/send?phone=${expert.phone}")
            }
            startActivity(intent)
        }
        builder.setNegativeButton("Close", null)
        builder.show()
    }

    private fun showJobDetailDialog(job: Job) {
        val builder = com.google.android.material.dialog.MaterialAlertDialogBuilder(this)
        builder.setTitle(job.title)
        val user = viewModel.currentUser.value
        val msg = """
            Posted by: ${job.postedByUserName}
            📁 Category: ${job.category}
            📍 Location: ${job.location}
            💰 Estimated Budget: ${job.budget}
            
            📝 Requirements:
            ${job.description}
        """.trimIndent()
        builder.setMessage(msg)

        if (user != null && job.postedByUserCnic == user.cnic) {
            builder.setPositiveButton("Delete Job 🗑️") { _, _ ->
                com.google.android.material.dialog.MaterialAlertDialogBuilder(this)
                    .setTitle("Confirm Delete")
                    .setMessage("Are you sure you want to delete this job listing?")
                    .setPositiveButton("Yes, Delete") { _, _ ->
                        viewModel.performDeleteJob(job.id)
                        // Trigger profile refresh if on profile screen
                        if (currentScreen == "profile") {
                            setupProfileScreen()
                        }
                    }
                    .setSecondaryButton("Cancel", null)
                    .show()
            }
        } else {
            builder.setPositiveButton("Call Hirer 📞") { _, _ ->
                val intent = Intent(Intent.ACTION_DIAL).apply {
                    data = Uri.parse("tel:${job.contactPhone}")
                }
                startActivity(intent)
            }
            builder.setNeutralButton("WhatsApp 💬") { _, _ ->
                val intent = Intent(Intent.ACTION_VIEW).apply {
                    data = Uri.parse("https://api.whatsapp.com/send?phone=${job.contactPhone}")
                }
                startActivity(intent)
            }
        }
        builder.setNegativeButton("Close", null)
        builder.show()
    }

    private fun com.google.android.material.dialog.MaterialAlertDialogBuilder.setSecondaryButton(text: String, listener: android.content.DialogInterface.OnClickListener?): com.google.android.material.dialog.MaterialAlertDialogBuilder {
        return this.setNegativeButton(text, listener)
    }
}
