package org.delcom.pam_ifs23033_proyek1.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

enum class BottomDialogType { INFO, SUCCESS, WARNING, ERROR }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BottomDialog(
    show: Boolean, onDismiss: () -> Unit, title: String, message: String,
    confirmText: String = "OK", onConfirm: () -> Unit, cancelText: String? = null,
    onCancel: () -> Unit = onDismiss, type: BottomDialogType = BottomDialogType.INFO,
    destructiveAction: Boolean = false, dismissOnConfirm: Boolean = true, dismissOnCancel: Boolean = true
) {
    if (show) {
        ModalBottomSheet(
            onDismissRequest = onDismiss, containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp).padding(bottom = 24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                val (icon, iconColor, iconBackground) = when (type) {
                    BottomDialogType.SUCCESS -> Triple(Icons.Filled.CheckCircle, MaterialTheme.colorScheme.tertiary, MaterialTheme.colorScheme.tertiaryContainer)
                    BottomDialogType.WARNING -> Triple(Icons.Filled.Warning, MaterialTheme.colorScheme.secondary, MaterialTheme.colorScheme.secondaryContainer)
                    BottomDialogType.ERROR -> Triple(Icons.Filled.Error, MaterialTheme.colorScheme.error, MaterialTheme.colorScheme.errorContainer)
                    BottomDialogType.INFO -> Triple(Icons.Filled.Info, MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.primaryContainer)
                }
                Box(modifier = Modifier.size(56.dp).clip(CircleShape).background(iconBackground), contentAlignment = Alignment.Center) {
                    Icon(icon, null, tint = iconColor, modifier = Modifier.size(28.dp))
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(title, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), textAlign = TextAlign.Center)
                Spacer(modifier = Modifier.height(8.dp))
                Text(message, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
                Spacer(modifier = Modifier.height(24.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (cancelText != null) {
                        OutlinedButton(onClick = { onCancel(); if (dismissOnCancel) onDismiss() }, modifier = Modifier.weight(1f)) { Text(cancelText) }
                    }
                    Button(
                        onClick = { onConfirm(); if (dismissOnConfirm) onDismiss() },
                        modifier = if (cancelText == null) Modifier.fillMaxWidth() else Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = if (destructiveAction) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary)
                    ) { Text(confirmText) }
                }
            }
        }
    }
}