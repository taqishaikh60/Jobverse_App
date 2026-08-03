package com.example.data.firebase

import android.content.Context
import android.util.Log
import com.example.data.model.User
import com.example.data.model.Job
import com.example.data.repository.UserRepository
import com.example.data.repository.JobRepository
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.google.firebase.database.ChildEventListener
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

object FirebaseSyncManager {
    private const val TAG = "FirebaseSyncManager"
    private var isInitialized = false
    private val coroutineScope = CoroutineScope(Dispatchers.IO)
    
    private val _connectionStatus = MutableStateFlow("Initializing...")
    val connectionStatus: StateFlow<String> = _connectionStatus

    private lateinit var db: FirebaseDatabase
    private lateinit var usersRef: DatabaseReference
    private lateinit var jobsRef: DatabaseReference

    // Initialize Firebase programmatically with dynamic config fallback
    fun initialize(context: Context, userRepository: UserRepository, jobRepository: JobRepository) {
        if (isInitialized) return
        
        try {
            // Attempt to fetch from default google-services.json configuration first
            try {
                db = FirebaseDatabase.getInstance()
                Log.d(TAG, "Firebase initialized via google-services.json")
            } catch (e: Exception) {
                Log.d(TAG, "No default Firebase configuration found, using manual fallback initialization")
                
                // Read customizable Database URL or use default
                val prefs = context.getSharedPreferences("firebase_prefs", Context.MODE_PRIVATE)
                val defaultUrl = "https://hunermand-sindh-default-rtdb.firebaseio.com/"
                val dbUrl = prefs.getString("db_url", defaultUrl) ?: defaultUrl

                val options = FirebaseOptions.Builder()
                    .setApplicationId("1:940486689638:android:e10a2fcdf7b27v7uvxd2g")
                    .setApiKey("AIzaSyB-MockKeyForPakistanExpertsSync")
                    .setDatabaseUrl(dbUrl)
                    .build()
                
                FirebaseApp.initializeApp(context.applicationContext, options)
                db = FirebaseDatabase.getInstance()
                Log.d(TAG, "Firebase programmatically initialized with URL: $dbUrl")
            }

            // Enable SQLite-like disk persistence for flawless offline operation
            try {
                db.setPersistenceEnabled(true)
            } catch (e: Exception) {
                // Persistence might be already set
                Log.w(TAG, "Local persistence disclaimer: ${e.message}")
            }

            usersRef = db.getReference("users")
            jobsRef = db.getReference("jobs")

            // Monitor database connection node in Realtime
            db.getReference(".info/connected").addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val connected = snapshot.getValue(Boolean::class.java) ?: false
                    _connectionStatus.value = if (connected) "Connected" else "Offline Mode"
                    Log.d(TAG, "Firebase Connection Changed: ${_connectionStatus.value}")
                }

                override fun onCancelled(error: DatabaseError) {
                    _connectionStatus.value = "Connection Blocked"
                }
            })

            // Run structural data synchronizers
            setupOfflineSync(userRepository, jobRepository)
            
            isInitialized = true
        } catch (e: Exception) {
            _connectionStatus.value = "Setup Error"
            Log.e(TAG, "Failed initializing Firebase Database Sync", e)
        }
    }

    // Configure the ChildEventListeners to fetch new/modified data in real-time
    private fun setupOfflineSync(userRepository: UserRepository, jobRepository: JobRepository) {
        // 1. Sync Users / Experts node down to Room local database
        usersRef.keepSynced(true)
        usersRef.addChildEventListener(object : ChildEventListener {
            override fun onChildAdded(snapshot: DataSnapshot, previousChildName: String?) {
                val user = snapshot.getValue(User::class.java)
                if (user != null && user.cnic.isNotBlank()) {
                    coroutineScope.launch {
                        try {
                            userRepository.insertUser(user)
                        } catch (e: Exception) {
                            Log.e(TAG, "Failed inserting user ${user.name}", e)
                        }
                    }
                }
            }

            override fun onChildChanged(snapshot: DataSnapshot, previousChildName: String?) {
                val user = snapshot.getValue(User::class.java)
                if (user != null && user.cnic.isNotBlank()) {
                    coroutineScope.launch {
                        try {
                            userRepository.updateUser(user)
                        } catch (e: Exception) {
                            Log.e(TAG, "Failed updating user ${user.name}", e)
                        }
                    }
                }
            }

            override fun onChildRemoved(snapshot: DataSnapshot) {
                val user = snapshot.getValue(User::class.java)
                if (user != null && user.cnic.isNotBlank()) {
                    coroutineScope.launch {
                        try {
                            userRepository.deleteUserByCnic(user.cnic)
                        } catch (e: Exception) {
                            Log.e(TAG, "Failed deleting user ${user.cnic}", e)
                        }
                    }
                }
            }

            override fun onChildMoved(snapshot: DataSnapshot, previousChildName: String?) {}
            override fun onCancelled(error: DatabaseError) {
                Log.w(TAG, "Users fetch cancelled or permission denied: ${error.message}")
            }
        })

        // 2. Sync Jobs node down to Room local database
        jobsRef.keepSynced(true)
        jobsRef.addChildEventListener(object : ChildEventListener {
            override fun onChildAdded(snapshot: DataSnapshot, previousChildName: String?) {
                val job = snapshot.getValue(Job::class.java)
                if (job != null) {
                    coroutineScope.launch {
                        try {
                            jobRepository.insertJob(job)
                        } catch (e: Exception) {
                            Log.e(TAG, "Failed inserting job ${job.title}", e)
                        }
                    }
                }
            }

            override fun onChildChanged(snapshot: DataSnapshot, previousChildName: String?) {
                val job = snapshot.getValue(Job::class.java)
                if (job != null) {
                    coroutineScope.launch {
                        try {
                            jobRepository.insertJob(job)
                        } catch (e: Exception) {
                            Log.e(TAG, "Failed updating job ${job.title}", e)
                        }
                    }
                }
            }

            override fun onChildRemoved(snapshot: DataSnapshot) {
                val job = snapshot.getValue(Job::class.java)
                if (job != null) {
                    coroutineScope.launch {
                        try {
                            jobRepository.deleteJob(job.id)
                        } catch (e: Exception) {
                            Log.e(TAG, "Failed deleting job ID ${job.id}", e)
                        }
                    }
                }
            }

            override fun onChildMoved(snapshot: DataSnapshot, previousChildName: String?) {}
            override fun onCancelled(error: DatabaseError) {
                Log.w(TAG, "Jobs query error: ${error.message}")
            }
        })
    }

    // --- Dynamic database push up functions (Upload updates directly to Firebase) ---

    fun uploadUser(user: User) {
        if (!isInitialized) return
        val safeCnicKey = user.cnic.replace(".", "_").replace("#", "_")
            .replace("$", "_").replace("[", "_").replace("]", "_")
        usersRef.child(safeCnicKey).setValue(user)
            .addOnSuccessListener { Log.d(TAG, "User uploaded successfully to Firebase: ${user.name}") }
            .addOnFailureListener { Log.e(TAG, "User upload failed to Firebase for ${user.name}", it) }
    }

    fun deleteUser(cnic: String) {
        if (!isInitialized) return
        val safeCnicKey = cnic.replace(".", "_").replace("#", "_")
            .replace("$", "_").replace("[", "_").replace("]", "_")
        usersRef.child(safeCnicKey).removeValue()
    }

    fun uploadJob(job: Job) {
        if (!isInitialized) return
        jobsRef.child(job.id.toString()).setValue(job)
            .addOnSuccessListener { Log.d(TAG, "Job uploaded to Firebase successfully: ${job.title}") }
    }

    fun deleteJob(jobId: Int) {
        if (!isInitialized) return
        jobsRef.child(jobId.toString()).removeValue()
    }
}
