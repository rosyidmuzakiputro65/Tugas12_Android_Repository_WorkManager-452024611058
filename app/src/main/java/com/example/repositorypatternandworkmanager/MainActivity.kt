package com.example.repositorypatternandworkmanager

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.work.WorkInfo
import com.example.repositorypatternandworkmanager.ui.blur.BlurViewModel
import com.example.repositorypatternandworkmanager.ui.theme.RepositoryPatternAndWorkManagerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RepositoryPatternAndWorkManagerTheme {
                val viewModel: BlurViewModel = viewModel()
                val context = LocalContext.current
                
                var hasNotificationPermission by remember {
                    mutableStateOf(
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.POST_NOTIFICATIONS
                            ) == PackageManager.PERMISSION_GRANTED
                        } else {
                            true
                        }
                    )
                }

                val permissionLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.RequestPermission()
                ) { isGranted ->
                    hasNotificationPermission = isGranted
                }

                LaunchedEffect(Unit) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasNotificationPermission) {
                        permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                }

                // Menggunakan ic_launcher sebagai gambar sampel default (webp lebih baik daripada vector xml untuk BitmapFactory)
                val imageUri = "android.resource://$packageName/${R.mipmap.ic_launcher}"

                LaunchedEffect(Unit) {
                    viewModel.setImageUri(imageUri)
                }

                val workInfos by viewModel.outputWorkInfos.observeAsState()
                val outputWorkInfo = workInfos?.firstOrNull { it.tags.contains(TAG_OUTPUT) }

                LaunchedEffect(outputWorkInfo) {
                    if (outputWorkInfo?.state == WorkInfo.State.SUCCEEDED) {
                        val outputUri = outputWorkInfo.outputData.getString(KEY_IMAGE_URI)
                        viewModel.setOutputUri(outputUri)
                    }
                }

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    BlurScreen(
                        workInfos = workInfos,
                        onApplyBlur = { level -> viewModel.applyBlur(level) },
                        onCancelWork = { viewModel.cancelWork() },
                        onSeeFile = {
                            viewModel.outputUri?.let { uri ->
                                val intent = Intent(Intent.ACTION_VIEW, uri)
                                intent.flags = Intent.FLAG_GRANT_READ_URI_PERMISSION
                                if (intent.resolveActivity(packageManager) != null) {
                                    startActivity(intent)
                                }
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun BlurScreen(
    workInfos: List<WorkInfo>?,
    onApplyBlur: (Int) -> Unit,
    onCancelWork: () -> Unit,
    onSeeFile: () -> Unit
) {
    var selectedLevel by remember { mutableIntStateOf(1) }
    
    // Check if any work is currently running
    val isWorking = workInfos?.any { !it.state.isFinished } ?: false
    
    // Check if the specific output work has succeeded
    val outputWorkInfo = workInfos?.firstOrNull { it.tags.contains(TAG_OUTPUT) }
    val hasOutputFile = outputWorkInfo?.state == WorkInfo.State.SUCCEEDED

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Blur-O-Matic",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        listOf("Sedikit" to 1, "Sedang" to 2, "Sangat Buram" to 3).forEach { (label, level) ->
            Row(
                Modifier
                    .fillMaxWidth()
                    .selectable(
                        selected = (selectedLevel == level),
                        onClick = { if (!isWorking) selectedLevel = level },
                        role = Role.RadioButton
                    )
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(
                    selected = (selectedLevel == level),
                    onClick = null
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(start = 16.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        if (isWorking) {
            CircularProgressIndicator()
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = onCancelWork,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
            ) {
                Text("Batal Pekerjaan")
            }
        } else {
            Button(
                onClick = { onApplyBlur(selectedLevel) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("GO")
            }
        }

        if (hasOutputFile && !isWorking) {
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = onSeeFile,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Lihat File")
            }
        }
    }
}
