package com.smile.beggary.ui.screens.survey

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.imePadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.smile.beggary.ui.theme.*
import com.smile.beggary.ui.components.*
import androidx.hilt.navigation.compose.hiltViewModel

/**
 * 🏛️ BRD: Photo & Document Capture Screen
 * Handles: Photo of Person, ID Document Photos, Location Photo
 * GPS is now captured on ConsentScreen (Section A-III).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SurveyPhotoCaptureScreen(
    onNext: () -> Unit,
    onBack: () -> Unit,
    viewModel: SurveyViewModel = hiltViewModel()
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val portraitUri by viewModel.portraitUri.collectAsState()
    val locationPhotoUri by viewModel.locationPhotoUri.collectAsState()
    val idDocumentUri by viewModel.idDocumentUri.collectAsState()
    val bankPassbookUri by viewModel.bankPassbookUri.collectAsState()
    val latitude by viewModel.latitude.collectAsState()
    val longitude by viewModel.longitude.collectAsState()
    val isGeotagged by viewModel.isGeotagged.collectAsState()



    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Photo & Document Capture", style = MaterialTheme.typography.headlineSmall) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) } },
                actions = {
                    IconButton(onClick = {
                        viewModel.saveSurvey()
                        android.widget.Toast.makeText(context, "Draft Saved ✅", android.widget.Toast.LENGTH_SHORT).show()
                    }) { Icon(Icons.Default.Save, "Save Draft", tint = Color.White) }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = SmileBlue,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        },
        containerColor = SmileSurface
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
        ) {
            SurveyProgressBar(currentStep = 4, totalSteps = 6, stepLabel = "Evidence Capture")

            Spacer(Modifier.height(8.dp))

            Spacer(Modifier.height(8.dp))

            // ═══════════════════════════════════════════════
            // 37. PHOTO OF PERSON
            // ═══════════════════════════════════════════════
            SurveySection("37. Photo of the Person engaged in the act of Begging. *", "📸") {
                MediaCaptureButton(
                    label = "Capture Photo of the Person",
                    uri = portraitUri,
                    icon = Icons.Default.CameraAlt,
                    onCaptured = { viewModel.onPortraitCaptured(it) }
                )
                if (portraitUri != null) {
                    Spacer(Modifier.height(8.dp))
                    Text("✅ Photo captured successfully", style = MaterialTheme.typography.labelMedium, color = SmileSuccess, fontWeight = FontWeight.Bold)
                }
            }







            // ═══════════════════════════════════════════════
            // VALIDATION SUMMARY
            // ═══════════════════════════════════════════════
            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                shape = SmileShapes.medium,
                colors = CardDefaults.cardColors(SmileBlueMuted),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("📋 Capture Checklist", style = MaterialTheme.typography.titleMedium, color = SmileBlue, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    CaptureCheckItem("Portrait Photo", portraitUri != null, true)
                    CaptureCheckItem("GPS Geotag", isGeotagged, true)
                }
            }

            Spacer(Modifier.height(32.dp))

            // Navigation
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onBack,
                    modifier = Modifier.weight(1f).height(56.dp),
                    shape = SmileShapes.medium,
                    border = BorderStroke(1.5.dp, SmileBlue)
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = SmileBlue)
                    Spacer(Modifier.width(8.dp))
                    Text("Back", color = SmileBlue, style = MaterialTheme.typography.titleLarge)
                }
                Button(
                    onClick = onNext,
                    enabled = portraitUri != null,
                    modifier = Modifier.weight(1f).height(56.dp),
                    shape = SmileShapes.medium,
                    colors = ButtonDefaults.buttonColors(containerColor = SmileBlue)
                ) {
                    Text("Review", style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.width(8.dp))
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, null)
                }
            }

            Spacer(Modifier.height(40.dp))
        }
    }
}

@Composable
private fun CaptureCheckItem(label: String, captured: Boolean, mandatory: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            if (captured) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
            null,
            tint = if (captured) SmileSuccess else if (mandatory) SmileWarning else NeutralGray400,
            modifier = Modifier.size(18.dp)
        )
        Spacer(Modifier.width(10.dp))
        Text(
            "${if (mandatory) "$label *" else label}",
            style = MaterialTheme.typography.bodyMedium,
            color = if (captured) SmileSuccess else TextPrimary,
            fontWeight = if (captured) FontWeight.Bold else FontWeight.Normal
        )
    }
}
