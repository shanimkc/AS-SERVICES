package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.AdminRepository
import com.example.ui.AdminViewModel
import com.example.ui.GoogleAuthHelper
import com.example.ui.authStateFlow
import com.example.ui.components.AnimatedAuroraBackground
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.MainShell
import com.example.ui.theme.AsAdminTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch

/**
 * Dedicated launcher activity for the AS Services Admin Console (Red & White).
 */
class AdminActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
      navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
    )

    val openBookings = intent?.getBooleanExtra(
      com.example.fcm.BookingNotificationHelper.EXTRA_OPEN_BOOKINGS,
      false,
    ) ?: false

    setContent {
      val context = LocalContext.current
      val scope = rememberCoroutineScope()
      val auth = remember { Firebase.auth }
      val currentUser by remember { auth.authStateFlow() }
        .collectAsStateWithLifecycle(initialValue = auth.currentUser)
      val deniedErrorState = remember { androidx.compose.runtime.mutableStateOf<String?>(null) }

      AsAdminTheme {
        AnimatedAuroraBackground {
          val user = currentUser
          if (user == null) {
            AuthScreen(initialError = deniedErrorState.value)
          } else {
            key(user.uid) {
              val isAdminUser = AdminRepository.isVerifiedAdmin(user.email, user.isEmailVerified)
              if (!isAdminUser) {
                androidx.compose.runtime.LaunchedEffect(user.uid) {
                  deniedErrorState.value = "Access denied: ${user.email.orEmpty()} is not authorized."
                  GoogleAuthHelper.signOut(context)
                }
                Box(
                  modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                  contentAlignment = Alignment.Center,
                ) {
                  com.example.ui.components.GlassCard(strong = true) {
                    Text(
                      text = "Access Denied",
                      style = MaterialTheme.typography.titleLarge,
                      color = com.example.ui.theme.CrimsonPrimary,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                      text = "Only authorized admin emails can sign in.",
                      style = MaterialTheme.typography.bodyMedium,
                      color = com.example.ui.theme.InkPrimary,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                      text = user.email.orEmpty(),
                      style = MaterialTheme.typography.bodySmall,
                      color = com.example.ui.theme.InkMuted,
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    com.example.ui.components.PrimaryRedButton(
                      text = "Sign Out",
                      onClick = { scope.launch { GoogleAuthHelper.signOut(context) } },
                      modifier = Modifier.fillMaxWidth(),
                    )
                  }
                }
              } else {
                androidx.compose.runtime.LaunchedEffect(user.uid) {
                  deniedErrorState.value = null
                }
                val repo = remember(user.uid) {
                  AdminRepository(context.applicationContext, user.uid, isAdminView = true)
                }
                val adminViewModel: AdminViewModel = viewModel(
                  key = "admin_${user.uid}",
                  factory = viewModelFactory {
                    initializer { AdminViewModel(repo) }
                  },
                )
                MainShell(
                  viewModel = adminViewModel,
                  adminName = user.displayName.orEmpty(),
                  adminEmail = user.email.orEmpty(),
                  openBookingsOnLaunch = openBookings,
                  onSignOut = { scope.launch { GoogleAuthHelper.signOut(context) } },
                )
              }
            }
          }
        }
      }
    }
  }
}
