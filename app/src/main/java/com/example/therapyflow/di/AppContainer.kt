package com.example.therapyflow.di

import android.content.Context
import androidx.room.Room
import com.example.therapyflow.data.datasource.TherapyFlowDatabase
import com.example.therapyflow.data.repository.AuthRepositoryImpl
import com.example.therapyflow.domain.repository.AuthRepository
import com.example.therapyflow.domain.usecase.LoginUseCase

class AppContainer(context: Context) {
    private val database: TherapyFlowDatabase = Room.databaseBuilder(
        context.applicationContext,
        TherapyFlowDatabase::class.java,
        "therapyflow.db"
    ).build()

    private val authRepository: AuthRepository = AuthRepositoryImpl(
        userDao = database.userDao()
    )

    val loginUseCase: LoginUseCase = LoginUseCase(authRepository)
    val seedDefaultUserUseCase: suspend () -> Unit = authRepository::ensureDefaultUser
}
