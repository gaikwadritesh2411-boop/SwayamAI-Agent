package com.swayamai.agent

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    AgentHome()
                }
            }
        }
    }
}

@Composable
private fun AgentHome() {
    var brief by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Text("SwayamAI Agent", style = MaterialTheme.typography.headlineMedium)
        Text(
            "तुझा Autonomous AI Graphic Designer",
            style = MaterialTheme.typography.titleMedium
        )
        Text(
            "तू काय डिझाइन बनवू इच्छितोस ते सांग. पुढील आवृत्तीत Agent brief समजून घेऊन PhotoCraft engine वापरून काम करेल."
        )
        TextField(
            value = brief,
            onValueChange = { brief = it },
            modifier = Modifier.fillMaxWidth(),
            minLines = 4,
            label = { Text("डिझाइनची सूचना") },
            placeholder = { Text("उदा. मराठीत प्रोफेशनल वाढदिवस बॅनर तयार कर...") }
        )
        Button(
            onClick = { /* Agent execution is added in a later milestone. */ },
            enabled = brief.isNotBlank(),
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(16.dp)
        ) {
            Text("Agent ला काम द्या")
        }
        Text(
            "प्रारंभिक आवृत्ती — AI execution आणि PhotoCraft integration अजून जोडायचे आहेत.",
            style = MaterialTheme.typography.bodySmall
        )
    }
}
