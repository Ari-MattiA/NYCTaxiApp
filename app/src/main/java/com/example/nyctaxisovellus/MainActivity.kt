package com.example.nyctaxisovellus

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.nyctaxisovellus.data.AvgAmountItem
import com.example.nyctaxisovellus.data.PaymentType
import com.example.nyctaxisovellus.data.RetrofitClient
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TaxiApp()
        }
    }
}

@Composable
fun TaxiApp() {
    var screen by remember { mutableStateOf("dashboard") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        Row {
            Button(onClick = { screen = "dashboard" }) {
                Text("Dashboard")
            }

            Spacer(modifier = Modifier.width(8.dp))

            Button(onClick = { screen = "payments" }) {
                Text("Payment Types")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (screen == "dashboard") {
            DashboardScreen()
        } else {
            PaymentTypesScreen()
        }
    }
}

@Composable
fun DashboardScreen() {
    var dateInput by remember { mutableStateOf("1577836800000") }
    var data by remember { mutableStateOf<List<AvgAmountItem>>(emptyList()) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    var selectedStep by remember { mutableStateOf("year") }
    var expanded by remember { mutableStateOf(false) }
    val steps = listOf("year", "month", "day")

    val scope = rememberCoroutineScope()

    fun fetchData() {
        scope.launch {
            loading = true
            error = null
            try {
                data = RetrofitClient.api.getAverageAmounts(dateInput, selectedStep)
            } catch (e: Exception) {
                error = e.message ?: "Tuntematon virhe"
            } finally {
                loading = false
            }
        }
    }

    LaunchedEffect(selectedStep, dateInput) {
        fetchData()
    }

    Text(
        text = "NYC Taxi Dashboard",
        style = MaterialTheme.typography.headlineMedium
    )

    Text(
        text = "Average taxi trip amount by selected time step",
        style = MaterialTheme.typography.bodyMedium
    )

    Spacer(modifier = Modifier.height(16.dp))

    Box {
        Button(onClick = { expanded = true }) {
            Text("Ryhmittely: $selectedStep")
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            steps.forEach { step ->
                DropdownMenuItem(
                    text = { Text(step) },
                    onClick = {
                        selectedStep = step
                        expanded = false
                    }
                )
            }
        }
    }

    Spacer(modifier = Modifier.height(8.dp))

    OutlinedTextField(
        value = dateInput,
        onValueChange = { dateInput = it },
        label = { Text("Timestamp (esim. 1577836800000)") },
        modifier = Modifier.fillMaxWidth()
    )

    Spacer(modifier = Modifier.height(16.dp))

    if (loading) {
        CircularProgressIndicator()
    }

    error?.let {
        Text("Virhe: $it")
    }

    if (data.isNotEmpty()) {
        Text(
            text = "Keskiarvot ($selectedStep)",
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(8.dp))

        BarChart(data)
    }
}

@Composable
fun PaymentTypesScreen() {
    var data by remember { mutableStateOf<List<PaymentType>>(emptyList()) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        scope.launch {
            loading = true
            error = null
            try {
                data = RetrofitClient.api.getPaymentTypes()
            } catch (e: Exception) {
                error = e.message ?: "Tuntematon virhe"
            } finally {
                loading = false
            }
        }
    }

    Text(
        text = "Payment Types",
        style = MaterialTheme.typography.headlineMedium
    )

    Text(
        text = "Taxi trip payment method reference data",
        style = MaterialTheme.typography.bodyMedium
    )

    Spacer(modifier = Modifier.height(16.dp))

    if (loading) {
        CircularProgressIndicator()
    }

    error?.let {
        Text("Virhe: $it")
    }

    data.forEach { item ->
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = item.name ?: "Unknown",
                    style = MaterialTheme.typography.titleMedium
                )
                Text("ID: ${item.id ?: "-"}")
            }
        }
    }
}

@Composable
fun BarChart(data: List<AvgAmountItem>) {
    val maxValue = data.maxOfOrNull { it.avg_amount ?: 0.0 } ?: 1.0
    val safeMaxValue = if (maxValue <= 0.0) 1.0 else maxValue

    Column(modifier = Modifier.fillMaxWidth()) {
        data.forEach { item ->
            val value = item.avg_amount ?: 0.0
            val ratio = (value / safeMaxValue).toFloat().coerceIn(0f, 1f)

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(vertical = 4.dp)
            ) {
                Text(
                    text = item.dt ?: "N/A",
                    modifier = Modifier.width(95.dp)
                )

                Box(
                    modifier = Modifier
                        .height(24.dp)
                        .weight(1f)
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(ratio)
                    ) {}
                }

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = "${"%.1f".format(value)} $",
                    modifier = Modifier.width(60.dp)
                )
            }
        }
    }
}