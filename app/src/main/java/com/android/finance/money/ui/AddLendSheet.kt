package com.android.finance.money.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.android.finance.ui.components.PremiumButton

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddLendSheet(
    onDismiss: () -> Unit,
    onSave: (friendName: String, amount: Double, note: String?) -> Unit
) {
    var friendName by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        scrimColor = Color.Black.copy(alpha = 0.6f),
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Text(
                text = "Money Lend",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Track money you lend to a friend. Tap it to mark as returned.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            PremiumTextField(
                value = friendName,
                onValueChange = { friendName = it },
                label = "Friend's Name",
                placeholder = "Who did you lend to?"
            )

            PremiumTextField(
                value = amount,
                onValueChange = { amount = it },
                label = "Amount",
                placeholder = "0.00",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )

            PremiumTextField(
                value = note,
                onValueChange = { note = it },
                label = "Note (optional)",
                placeholder = "What was it for?"
            )

            Spacer(modifier = Modifier.height(8.dp))

            PremiumButton(
                text = "Save Lend",
                onClick = {
                    val amountValue = amount.toDoubleOrNull()
                    if (friendName.isNotBlank() && amountValue != null && amountValue > 0) {
                        onSave(friendName.trim(), amountValue, note.takeIf { it.isNotBlank() })
                        onDismiss()
                    }
                }
            )
        }
    }
}
