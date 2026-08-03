package com.example.data.repository

import com.example.data.database.UserDao
import com.example.data.database.JobDao
import com.example.data.model.User
import com.example.data.model.Job
import kotlinx.coroutines.flow.Flow

class UserRepository(private val userDao: UserDao) {
    suspend fun getUserByCnic(cnic: String): User? = userDao.getUserByCnic(cnic)

    fun getAllExperts(): Flow<List<User>> = userDao.getAllExperts()

    fun searchExperts(query: String): Flow<List<User>> = userDao.searchExperts(query)

    suspend fun insertUser(user: User) = userDao.insertUser(user)

    suspend fun updateUser(user: User) = userDao.updateUser(user)

    suspend fun deleteUserByCnic(cnic: String) = userDao.deleteUserByCnic(cnic)
}

class JobRepository(private val jobDao: JobDao) {
    fun getAllOpenJobs(): Flow<List<Job>> = jobDao.getAllOpenJobs()

    fun searchOpenJobs(query: String): Flow<List<Job>> = jobDao.searchOpenJobs(query)

    fun getJobsByUser(cnic: String): Flow<List<Job>> = jobDao.getJobsByUser(cnic)

    suspend fun insertJob(job: Job) = jobDao.insertJob(job)

    suspend fun deleteJob(jobId: Int) = jobDao.deleteJob(jobId)
}
