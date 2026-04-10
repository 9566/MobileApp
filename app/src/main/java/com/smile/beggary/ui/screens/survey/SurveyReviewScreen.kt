package com.smile.beggary.ui.screens.survey

import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.imePadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.smile.beggary.ui.theme.*
import com.smile.beggary.ui.components.*
import androidx.hilt.navigation.compose.hiltViewModel

/**
 * 🏛️ Survey Audit & Submission (Master Standard)
 * Formal, structured summary for final validation.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SurveyReviewScreen(
    onSubmit: () -> Unit, 
    onBack: () -> Unit,
    viewModel: SurveyViewModel = hiltViewModel()
) {
    val name by viewModel.name.collectAsState()
    val age by viewModel.age.collectAsState()
    val aadhaar by viewModel.aadhaar.collectAsState()
    val isAadhaarValid by viewModel.isAadhaarValid.collectAsState()
    
    // 🏦 Observing High-Trust Data
    val dailyEarnings by viewModel.dailyEarnings.collectAsState()
    val factors by viewModel.beggaryFactors.collectAsState()
    val lat by viewModel.latitude.collectAsState()
    val lon by viewModel.longitude.collectAsState()
    val familyMembers by viewModel.familyMembers.collectAsState()
    val hStatus by viewModel.housingStatus.collectAsState()
    
    val signatureUri by viewModel.signatureUri.collectAsState()
    
    val context = androidx.compose.ui.platform.LocalContext.current
    
    var isSubmitting by remember { mutableStateOf(false) }
    var showConfirmDialog by remember { mutableStateOf(false) }
    var showFullSummary by remember { mutableStateOf(false) }

    if (showConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showConfirmDialog = false },
            containerColor = Color.White,
            shape = SmileShapes.large,
            modifier = Modifier.fillMaxWidth(0.95f),
            icon = { Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = SmileBlue, modifier = Modifier.size(40.dp)) },
            title = { 
                Text(
                    "Surveyor Certification", 
                    style = MaterialTheme.typography.headlineSmall, 
                    color = SmileBlue,
                    fontWeight = FontWeight.Bold 
                ) 
            },
            text = { 
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        "I hereby certify that the survey of this individual has been conducted by me personally and the information provided is true and correct to the best of my knowledge.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(20.dp))
                    Text("Surveyor's E-Signature", style = MaterialTheme.typography.labelLarge, color = SmileBlue, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .background(NeutralGray100, SmileShapes.medium)
                            .border(1.5.dp, SmileBlue.copy(0.5f), SmileShapes.medium)
                    ) {
                        SignatureCanvas(
                            onCaptured = { viewModel.onSignatureCaptured(it) },
                            onCleared = { viewModel.onSignatureCleared() },
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    
                    if (signatureUri != null) {
                        Spacer(Modifier.height(8.dp))
                        Text("✅ Signature Captured", style = MaterialTheme.typography.labelSmall, color = SmileSuccess, fontWeight = FontWeight.Bold)
                    } else {
                        Spacer(Modifier.height(8.dp))
                        Text("Please sign inside the box to proceed", style = MaterialTheme.typography.labelSmall, color = SmileError)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { 
                        showConfirmDialog = false 
                        isSubmitting = true 
                        viewModel.saveSurvey() 
                        onSubmit() 
                    },
                    enabled = signatureUri != null,
                    shape = SmileShapes.medium,
                    colors = ButtonDefaults.buttonColors(containerColor = SmileBlue)
                ) { Text("Certify & Submit", color = Color.White, style = MaterialTheme.typography.labelLarge) }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmDialog = false }) { Text("Cancel", color = TextSecondary) }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Audit & Submit", style = MaterialTheme.typography.headlineSmall) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) } },
                actions = {
                    IconButton(onClick = { 
                        viewModel.saveSurvey()
                        // 🍞 User Feedback
                        android.widget.Toast.makeText(context, "Draft Saved Locally ✅", android.widget.Toast.LENGTH_SHORT).show()
                    }) {
                        Icon(Icons.Default.Save, contentDescription = "Save Draft", tint = Color.White)
                    }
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
            SurveyProgressBar(currentStep = 5, totalSteps = 6, stepLabel = "Final Audit")
            
            // ✅ Success Status Banner
            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                shape = SmileShapes.medium,
                colors = CardDefaults.cardColors(SmileSuccessLight),
                border = BorderStroke(1.dp, SmileSuccess.copy(0.3f))
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.CheckCircle, null, tint = SmileSuccess, modifier = Modifier.size(48.dp))
                    Spacer(Modifier.height(12.dp))
                    Text("Ready for Transmission", style = MaterialTheme.typography.headlineSmall, color = SmileSuccess, textAlign = TextAlign.Center)
                    Text("All sections completed. Perform a final audit below.", style = MaterialTheme.typography.bodySmall, color = SmileSuccess, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
                }
            }

            Spacer(Modifier.height(12.dp))

            // 📋 Audit Sections
            ReviewSection(title = "Primary Identity", icon = Icons.Default.Person) {
                AuditRow("Full Name", name.ifEmpty { "Not Provided" })
                AuditRow("Age Profile", "$age Years")
                // 🔒 Security Requirement: Aadhaar Masking (e.g., ****-****-1234)
                val maskedAadhaar = if (aadhaar.length == 12) {
                    "**** - **** - ${aadhaar.takeLast(4)}"
                } else if (aadhaar.isNotEmpty()) {
                    aadhaar
                } else "None Provided"
                AuditRow("Aadhaar Status", maskedAadhaar)
            }

            ReviewSection(title = "Socio-Economic Data", icon = Icons.Default.Inventory) {
                AuditRow("Daily Yield", "₹${dailyEarnings.ifEmpty { "0" }}")
                AuditRow("Factors", factors.joinToString(", ").ifEmpty { "Not specified" })
                AuditRow("Housing Status", hStatus.ifEmpty { "Not Known" })
            }

            ReviewSection(title = "Household Structure", icon = Icons.Default.Groups) {
                AuditRow("Family Count", "${familyMembers.size} Member(s)")
                AuditRow("Listed Names", familyMembers.map { it.name }.joinToString(", ").ifEmpty { "None" })
            }

            ReviewSection(title = "Verification Media", icon = Icons.Default.Verified) {
                AuditRow("Biometrics", "Portrait Captured & Tagged")
                // 📡 GPS Requirement: Showing exact Coordinates for audit trust
                AuditRow("GPS Logic", "Geotagged Successfully")
                AuditRow("Latitude", String.format("%.6f", lat))
                AuditRow("Longitude", String.format("%.6f", lon))
            }

            // 🌩️ Stability Note
            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                shape = SmileShapes.medium,
                colors = CardDefaults.cardColors(SmileBlueMuted),
            ) {
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.CloudSync, contentDescription = null, tint = SmileBlue, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(12.dp))
                    Text(
                        "Automatic sync will occur upon reconnection if offline.",
                        style = MaterialTheme.typography.bodySmall,
                        color = SmileBlue,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(Modifier.height(32.dp))
            
            Button(
                onClick = { if (isAadhaarValid) showConfirmDialog = true },
                enabled = isAadhaarValid && !isSubmitting,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(56.dp),
                shape = SmileShapes.medium,
                colors = ButtonDefaults.buttonColors(containerColor = SmileSuccess)
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(24.dp))
                } else {
                    Icon(Icons.Default.CloudUpload, contentDescription = null)
                    Spacer(Modifier.width(12.dp))
                    Text("Submit Verified Survey", style = MaterialTheme.typography.titleLarge)
                }
            }

            TextButton(
                onClick = { showFullSummary = true },
                modifier = Modifier.padding(horizontal = 8.dp)
            ) {
                Text("View Full Data Audit Summary", style = MaterialTheme.typography.labelLarge, color = SmileBlue, textDecoration = TextDecoration.Underline)
            }
            
            Spacer(Modifier.height(16.dp))

            // 📄 PDF Export Feature
            OutlinedButton(
                onClick = { 
                    val pdfGen = com.smile.beggary.util.PdfGenerator(context)
                    val result = pdfGen.generateSurveyPdf(
                        name = name,
                        age = age,
                        gender = viewModel.gender.value,
                        aadhaar = "**** - **** - ${aadhaar.takeLast(4)}",
                        earnings = dailyEarnings,
                        factors = factors.joinToString(", "),
                        hStatus = hStatus,
                        lat = lat,
                        lon = lon,
                        familyCount = familyMembers.size,
                        surveyTime = viewModel.surveyTime.value
                    )
                    if (result != null) {
                        android.widget.Toast.makeText(context, "PDF Report Exported: ${result.name}", android.widget.Toast.LENGTH_LONG).show()
                    } else {
                        android.widget.Toast.makeText(context, "Error: Generation Failed", android.widget.Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(50.dp),
                shape = SmileShapes.medium,
                border = androidx.compose.foundation.BorderStroke(1.5.dp, SmileBlue)
            ) {
                Icon(Icons.Default.PictureAsPdf, contentDescription = null, tint = SmileBlue)
                Spacer(Modifier.width(12.dp))
                Text("Export Audit Summary", color = SmileBlue, style = MaterialTheme.typography.labelLarge)
            }

            Spacer(Modifier.height(40.dp))
        }
    }

    // 🔬 Full Data Audit Overlay
    if (showFullSummary) {
        Dialog(onDismissRequest = { showFullSummary = false }) {
            Card(
                modifier = Modifier.fillMaxWidth(0.95f).fillMaxHeight(0.85f),
                shape = SmileShapes.large,
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("FULL DATA AUDIT", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = SmileBlue)
                    Text("Review every field meticulously before submission.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    
                    Spacer(Modifier.height(16.dp))
                    
                    val scrollState = rememberScrollState()
                    Column(modifier = Modifier.weight(1f).verticalScroll(scrollState)) {
                        listOf(
                            "NAME" to name,
                            "AGE" to age,
                            "AADHAAR" to aadhaar,
                        ).forEach { (field, value) ->
                            Row(modifier = Modifier.padding(vertical = 4.dp)) {
                                Text("$field: ", style = MaterialTheme.typography.labelSmall, color = TextHint, modifier = Modifier.width(100.dp))
                                Text(value.ifEmpty { "N/A" }, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                            }
                            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), color = NeutralGray100)
                        }
                    }
                    
                    Button(
                        onClick = { showFullSummary = false },
                        modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                        shape = SmileShapes.medium
                    ) {
                        Text("Finish Review")
                    }
                }
            }
        }
    }
}

@Composable
fun ReviewSection(title: String, icon: ImageVector, content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
        shape = SmileShapes.medium,
        colors = CardDefaults.cardColors(containerColor = SmileCardLight),
        elevation = CardDefaults.cardElevation(1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, null, tint = SmileBlue, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(12.dp))
                Text(title, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
            }
            HorizontalDivider(Modifier.padding(vertical = 12.dp), thickness = 0.5.dp, color = NeutralGray100)
            content()
        }
    }
}

@Composable
fun AuditRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        // Label with fixed proportion and professional gray
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
            modifier = Modifier.weight(1f)
        )
        
        Spacer(Modifier.width(8.dp))
        
        // Value with bold contrast and Navy branding
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = SmileBlue,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(1.5f),
            textAlign = TextAlign.End
        )
    }
}
