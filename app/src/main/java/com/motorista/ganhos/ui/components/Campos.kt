package com.motorista.ganhos.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType

/**
 * Campo de texto numérico reutilizável (aceita decimais).
 */
@Composable
fun CampoNumerico(
    valor: String,
    aoMudar: (String) -> Unit,
    rotulo: String,
    modifier: Modifier = Modifier,
    prefixo: String? = null,
    sufixo: String? = null,
    apenasInteiro: Boolean = false,
) {
    OutlinedTextField(
        value = valor,
        onValueChange = { texto ->
            val filtrado = if (apenasInteiro) {
                texto.filter { it.isDigit() }
            } else {
                texto.filter { it.isDigit() || it == ',' || it == '.' }
            }
            aoMudar(filtrado)
        },
        label = { Text(rotulo) },
        singleLine = true,
        prefix = prefixo?.let { { Text(it) } },
        suffix = sufixo?.let { { Text(it) } },
        keyboardOptions = KeyboardOptions(
            keyboardType = if (apenasInteiro) KeyboardType.Number else KeyboardType.Decimal
        ),
        modifier = modifier.fillMaxWidth(),
    )
}
