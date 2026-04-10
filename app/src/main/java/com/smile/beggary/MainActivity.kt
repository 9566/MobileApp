package com.smile.beggary

import android.Manifest
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.navigation.compose.rememberNavController
import com.smile.beggary.navigation.SmileNavGraph
import com.smile.beggary.ui.theme.SmileBeggaryTheme
import dagger.hilt.android.AndroidEntryPoint
import androidx.core.view.WindowCompat
import java.io.File

/**
 * 🏢 SMILE Official Master Terminal
 * High-security entry point with Unified Hardware Access Control.
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        
        enableEdgeToEdge()
        WindowCompat.setDecorFitsSystemWindows(window, false)
        
        // 🛡️ Security Check: Root Detection (TFR-14)
        if (isDeviceRooted()) {
            Toast.makeText(this, "Security Violation: Rooted Device Detected. Terminating.", Toast.LENGTH_LONG).show()
            finish()
            return
        }

        setContent {
            SmileBeggaryTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        val navController = rememberNavController()
                        SmileNavGraph(navController = navController)
                        
                        // Version proof removed as per request
                    }
                }
            }
        }
    }

    private fun isDeviceRooted(): Boolean {
        val paths = arrayOf(
            "/system/app/Superuser.apk",
            "/sbin/su",
            "/system/bin/su",
            "/system/xbin/su",
            "/data/local/xbin/su",
            "/data/local/bin/su",
            "/system/sd/xbin/su",
            "/system/bin/failsafe/su",
            "/data/local/su"
        )
        for (path in paths) {
            if (File(path).exists()) return true
        }
        return false
    }
}
