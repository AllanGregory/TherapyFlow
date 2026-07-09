package com.example.therapyflow

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.remember
import com.example.therapyflow.di.AppContainer
import com.example.therapyflow.presentation.login.LoginScreen
import com.example.therapyflow.presentation.login.LoginViewModel
import com.example.therapyflow.ui.theme.TherapyFlowTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TherapyFlowTheme {
                val appContainer = remember { AppContainer(applicationContext) }
                val loginViewModel = remember {
                    LoginViewModel(
                        loginUseCase = appContainer.loginUseCase,
                        seedDefaultUser = appContainer.seedDefaultUserUseCase
                    )
                }

                LoginScreen(viewModel = loginViewModel)
            }
        }
    }
}
