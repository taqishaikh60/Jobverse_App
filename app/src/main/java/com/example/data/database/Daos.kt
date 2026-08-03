package com.example.data.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.User
import com.example.data.model.Job
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users WHERE cnic = :cnic LIMIT 1")
    suspend fun getUserByCnic(cnic: String): User?

    @Query("SELECT * FROM users WHERE role = 'Hunermand' ORDER BY rating DESC")
    fun getAllExperts(): Flow<List<User>>

    @Query("SELECT * FROM users WHERE role = 'Hunermand' AND (skills LIKE '%' || :query || '%' OR name LIKE '%' || :query || '%' OR location LIKE '%' || :query || '%') ORDER BY rating DESC")
    fun searchExperts(query: String): Flow<List<User>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: User)

    @Update
    suspend fun updateUser(user: User)

    @Query("DELETE FROM users WHERE cnic = :cnic")
    suspend fun deleteUserByCnic(cnic: String)
}

@Dao
interface JobDao {
    @Query("SELECT * FROM jobs WHERE status = 'Open' ORDER BY timestamp DESC")
    fun getAllOpenJobs(): Flow<List<Job>>

    @Query("SELECT * FROM jobs WHERE status = 'Open' AND (title LIKE '%' || :query || '%' OR category LIKE '%' || :query || '%' OR location LIKE '%' || :query || '%') ORDER BY timestamp DESC")
    fun searchOpenJobs(query: String): Flow<List<Job>>

    @Query("SELECT * FROM jobs WHERE postedByUserCnic = :cnic ORDER BY timestamp DESC")
    fun getJobsByUser(cnic: String): Flow<List<Job>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertJob(job: Job)

    @Query("DELETE FROM jobs WHERE id = :jobId")
    suspend fun deleteJob(jobId: Int)
}
