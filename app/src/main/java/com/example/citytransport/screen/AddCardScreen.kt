package com.example.citytransport.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.citytransport.screen.state.intent.AddCardIntent
import com.example.citytransport.ui.theme.ShapeMedium
import com.example.citytransport.viewmodel.AddCardViewModel
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun AddCardScreen(
    onDone: () -> Unit,
    viewModel: AddCardViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(state.saved) {
        if (state.saved) onDone()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Додати картку", style = MaterialTheme.typography.headlineSmall)

        OutlinedTextField(
            value = state.number,
            onValueChange = { viewModel.handleIntent(AddCardIntent.NumberChanged(it)) },
            label = { Text("Номер картки") },
            placeholder = { Text("0000 0000 0000 0000") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            shape = ShapeMedium,
            modifier = Modifier.fillMaxWidth()
        )

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedTextField(
                value = state.expiry,
                onValueChange = { viewModel.handleIntent(AddCardIntent.ExpiryChanged(it)) },
                label = { Text("Термін") },
                placeholder = { Text("MM/РР") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                shape = ShapeMedium,
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = state.cvv,
                onValueChange = { viewModel.handleIntent(AddCardIntent.CvvChanged(it)) },
                label = { Text("CVV") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                visualTransformation = PasswordVisualTransformation(),
                singleLine = true,
                shape = ShapeMedium,
                modifier = Modifier.weight(1f)
            )
        }

        state.error?.let {
            Text(
                it, color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall
            )
        }

        Text(
            "Зберігаються лише останні 4 цифри й термін дії. CVV не зберігається.",
            style = MaterialTheme.typography.bodySmall,
            color = Color.Gray
        )

        Spacer(Modifier.weight(1f))

        Button(
            onClick = { viewModel.handleIntent(AddCardIntent.Save) },
            enabled = !state.isSaving,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = ShapeMedium
        ) {
            if (state.isSaving) {
                CircularProgressIndicator(
                    Modifier.size(20.dp),
                    strokeWidth = 2.dp,
                    color = Color.White
                )
            } else {
                Text("Додати картку")
            }
        }
    }
}