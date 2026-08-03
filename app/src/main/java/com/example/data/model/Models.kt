package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.io.Serializable

@Entity(tableName = "users")
data class User(
    @PrimaryKey val cnic: String = "",
    val name: String = "",
    val phone: String = "",
    val role: String = "", // "Hunermand" (Expert) or "Zaroratmand" (Buyer)
    val passwordHash: String = "",
    // Hunermand-specific details (null if Zaroratmand)
    val skills: String? = null, // e.g., "Plumber", "Electrician"
    val experience: Int? = null,
    val location: String? = null,
    val bio: String? = null,
    val certifications: String? = null,
    val rating: Float = 5.0f,
    val profileImageId: Int = 0 // Used to store index of predefined avatar for simple avatar selection
) : Serializable

@Entity(tableName = "jobs")
data class Job(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String = "",
    val category: String = "",
    val description: String = "",
    val location: String = "",
    val contactPhone: String = "",
    val budget: String = "Negotiable",
    val status: String = "Open", // "Open" or "Closed"
    val postedByUserCnic: String = "",
    val postedByUserName: String = "",
    val timestamp: Long = System.currentTimeMillis()
)
