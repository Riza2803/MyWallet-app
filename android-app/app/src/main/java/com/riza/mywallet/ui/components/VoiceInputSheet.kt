package com.riza.mywallet.ui.components

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.riza.mywallet.ui.theme.LocalMyWalletPalette
import com.riza.mywallet.voice.VoiceInputManager
import com.riza.mywallet.voice.VoiceUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VoiceInputSheet(
    onDismiss: () -> Unit,
    onParseText: (String) -> Unit,
) {
    val context = LocalContext.current
    val palette = LocalMyWalletPalette.current
    var text by remember { mutableStateOf("") }
    var voiceState by remember { mutableStateOf<VoiceUiState>(VoiceUiState.Idle) }

    val voiceManager = remember(context) {
        VoiceInputManager(
            context = context,
            onStateChange = { voiceState = it },
            onResultText = { text = it },
        )
    }

    val permLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            voiceManager.startListening()
        } else {
            voiceState = VoiceUiState.Error("Izin mikrofon ditolak; silakan ketik kalimat di bawah.")
        }
    }

    DisposableEffect(Unit) {
        onDispose { voiceManager.stopListening() }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = palette.surfaceCard,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = "Catat Dengan Suara",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = palette.textMain,
            )

            val isListening = voiceState is VoiceUiState.Listening
            FilledIconButton(
                onClick = {
                    if (isListening) {
                        voiceManager.stopListening()
                    } else {
                        val hasPerm = ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.RECORD_AUDIO,
                        ) == PackageManager.PERMISSION_GRANTED
                        if (hasPerm) {
                            voiceManager.startListening()
                        } else {
                            permLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        }
                    }
                },
                shape = CircleShape,
                colors = IconButtonDefaults.filledIconButtonColors(
                    containerColor = if (isListening) palette.expense else palette.accentPrimary,
                    contentColor = palette.onAccentPrimary,
                ),
                modifier = Modifier.size(68.dp),
            ) {
                Icon(
                    imageVector = if (isListening) Icons.Outlined.Stop else Icons.Outlined.Mic,
                    contentDescription = if (isListening) "Berhenti rekam" else "Mulai rekam suara",
                    modifier = Modifier.size(30.dp),
                )
            }

            if (voiceState is VoiceUiState.Error) {
                Text(
                    text = (voiceState as VoiceUiState.Error).message,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.expense,
                )
            } else if (isListening) {
                Text(
                    text = "Mendengarkan...",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.income,
                )
            }

            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                label = { Text("Hasil suara atau ketik manual") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2,
                maxLines = 3,
            )

            Button(
                onClick = {
                    if (text.isNotBlank()) {
                        onParseText(text.trim())
                        onDismiss()
                    }
                },
                enabled = text.isNotBlank(),
                shape = RoundedCornerShape(999.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.accentPrimary,
                    contentColor = palette.onAccentPrimary,
                ),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Proses ke Konfirmasi", fontWeight = FontWeight.Bold)
            }
        }
    }
}
