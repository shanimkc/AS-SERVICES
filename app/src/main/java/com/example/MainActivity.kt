package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.AdminRepository
import com.example.ui.AdminViewModel
import com.example.ui.GoogleAuthHelper
import com.example.ui.authStateFlow
import com.example.ui.components.AnimatedGreenAuroraBackground
import com.example.ui.screens.CustomerAuthScreen
import com.example.ui.screens.CustomerShell
import com.example.ui.theme.AsCustomerTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch

/**
 * Dedicated launcher activity for the AS Services Areekode Customer App (White & Green).
 */
class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
      navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
    )

    setContent {
      val context = LocalContext.current
      val scope = rememberCoroutineScope()
      val auth = remember { Firebase.auth }
      val currentUser by remember { auth.authStateFlow() }
        .collectAsStateWithLifecycle(initialValue = auth.currentUser)

      AsCustomerTheme {
        AnimatedGreenAuroraBackground {
          val user = currentUser
          if (user == null) {
            CustomerAuthScreen()
          } else {
            key(user.uid) {
              val repo = remember(user.uid) {
                AdminRepository(context.applicationContext, user.uid, isAdminView = false)
              }
              val sharedViewModel: AdminViewModel = viewModel(
                key = "customer_${user.uid}",
                factory = viewModelFactory {
                  initializer { AdminViewModel(repo) }
                },
              )
              CustomerShell(
                viewModel = sharedViewModel,
                userName = user.displayName.orEmpty(),
                userEmail = user.email.orEmpty(),
                onSignOut = { scope.launch { GoogleAuthHelper.signOut(context) } },
              )
            }
          }
        }
      }
    }
  }
}
