package com.example.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.ui.theme.MyApplicationTheme
import kotlin.math.sqrt

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    CalculatorScreen(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun CalculatorScreen(modifier: Modifier = Modifier) {

    var voltageKv by remember { mutableStateOf("") }
    var impedance by remember { mutableStateOf("") }
    var time by remember { mutableStateOf("") }
    var allowedI2t by remember { mutableStateOf("") }
    var resultText by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {

        Text("Калькулятор КЗ", fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(16.dp))

        OutlinedTextField(
            value = voltageKv,
            onValueChange = { voltageKv = it },
            label = { Text("Лінійна напруга U_LL (кВ)") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )
        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = impedance,
            onValueChange = { impedance = it },
            label = { Text("Сумарний опір Z (Ом)") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )
        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = time,
            onValueChange = { time = it },
            label = { Text("Час t (с) для перевірки терміки") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )
        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = allowedI2t,
            onValueChange = { allowedI2t = it },
            label = { Text("Дозволене I²·t (A²·s)") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )
        Spacer(Modifier.height(16.dp))

        Button(onClick = {

            val U_kV = voltageKv.toDoubleOrNull()
            val Z = impedance.toDoubleOrNull()
            val t = time.toDoubleOrNull()
            val allowed = allowedI2t.toDoubleOrNull()

            if (U_kV == null || Z == null || U_kV <= 0.0 || Z <= 0.0) {
                resultText = "Помилка: введіть числові U_LL (кВ) та Z (Ом) > 0"
                return@Button
            }

            val U_ll_V = U_kV * 1000.0

            // 1. Трифазний КЗ
            val ik3A = U_ll_V / (sqrt(3.0) * Z)
            // У кА
            val ik3_kA = ik3A / 1000.0

            // 2. Однофазний КЗ (спрощено як у контрольному прикладі)
            val ik1A = (U_ll_V / sqrt(3.0)) / Z
            val ik1_kA = ik1A / 1000.0

            // 3. Термічна стійкість
            val thermalCheck =
                if (t != null && t > 0 && allowed != null && allowed > 0) {
                    val actualI2t = ik3A * ik3A * t
                    if (actualI2t <= allowed)
                        "Термічно: Стійкий (I²t = %.2e ≤ %.2e)".format(actualI2t, allowed)
                    else
                        "Термічно: НЕ стійкий (I²t = %.2e > %.2e)".format(actualI2t, allowed)
                } else {
                    "Термічна перевірка: введіть t та I²t"
                }

            // 4. Динамічна стійкість
            val kDyn = 1.8
            val I_dyn = ik3A * kDyn
            val I_dyn_kA = I_dyn / 1000

            val dynamicCheck =
                "Динамічна дія: I_dyn = %.2f A (%.2f kA), k = 1.8".format(I_dyn, I_dyn_kA)

            resultText = buildString {
                appendLine("Результати:")
                appendLine("I_k(3φ) = %.2f A (%.3f kA)".format(ik3A, ik3_kA))
                appendLine("I_k(1φ) = %.2f A (%.3f kA)".format(ik1A, ik1_kA))
                appendLine()
                appendLine(thermalCheck)
                appendLine(dynamicCheck)
                appendLine()
            }
        }) {
            Text("Розрахувати")
        }

        Spacer(Modifier.height(20.dp))

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(resultText)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewScreen() {
    MyApplicationTheme {
        CalculatorScreen()
    }
}
