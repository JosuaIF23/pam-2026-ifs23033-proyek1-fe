package org.delcom.pam_ifs23033_proyek1.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun CustomSnackbar(snackbarData: SnackbarData, onDismiss: () -> Unit) {
    val rawMessage = snackbarData.visuals.message
    val splitMessage = rawMessage.split("|", limit = 2)
    val type = splitMessage.getOrNull(0) ?: "info"
    val message = splitMessage.getOrNull(1) ?: rawMessage

    val (icon, iconColor, bgColor) = when (type) {
        "warning" -> Triple(Icons.Default.Warning, Color(0xFFFFAE1F), Color(0xFFFFF5E3))
        "error" -> Triple(Icons.Default.Error, Color(0xFFFA896B), Color(0xFFFFF1ED))
        "success" -> Triple(Icons.Default.CheckCircle, Color(0xFF13DEB9), Color(0xFFE2FBF7))
        else -> Triple(Icons.Default.Info, Color(0xFF539BFF), Color(0xFFEAF3FF))
    }

    Surface(color = bgColor, shape = RoundedCornerShape(8.dp), tonalElevation = 6.dp, modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(16.dp)) {
            Icon(icon, null, tint = iconColor)
            Spacer(modifier = Modifier.width(16.dp))
            Text(message, color = Color(0xFF383A42), modifier = Modifier.weight(1f))
            IconButton(onClick = onDismiss) { Icon(Icons.Default.Close, "Close", tint = Color(0xFF383A42)) }
        }
    }
}