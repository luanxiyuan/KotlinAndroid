package com.example.kotlinandroid.rootdetection

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Root检测提示对话框组件
 */
@Composable
fun RootDetectionDialog(
    showDialog: Boolean,
    onDismiss: () -> Unit,
    onContinue: () -> Unit,
    onExit: () -> Unit,
    config: RootDetectionConfig
) {
    if (showDialog) {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = {
                Text(
                    text = config.dialogTitle,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(
                    modifier = Modifier.padding(vertical = 8.dp)
                ) {
                    Text(
                        text = config.dialogMessage,
                        fontSize = 16.sp
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                }
            },
            confirmButton = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        modifier = Modifier.weight(1f),
                        onClick = onExit
                    ) {
                        Text(config.exitButtonText)
                    }
                    Button(
                        modifier = Modifier.weight(1f),
                        onClick = onContinue
                    ) {
                        Text(config.continueButtonText)
                    }
                }
            },
            modifier = Modifier.padding(16.dp)
        )
    }
}
