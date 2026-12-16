package com.example.brotherprintapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.OutputStreamWriter
import java.net.Socket

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    BrotherPrintScreen()
                }
            }
        }
    }
}

@Composable
fun BrotherPrintScreen() {
    var printerIp by remember { mutableStateOf("192.168.1.100") }
    var printText by remember { mutableStateOf("Brother HL-L1232W Test Yazdirma") }
    var statusMessage by remember { mutableStateOf("Yazici IP adresini girip gonderin.") }
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Brother HL-L1232W Yazdirici",
            style = MaterialTheme.typography.headlineSmall
        )

        OutlinedTextField(
            value = printerIp,
            onValueChange = { printerIp = it },
            label = { Text("Yazici IP Adresi") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = printText,
            onValueChange = { printText = it },
            label = { Text("Yazdirilacak Metin") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(4.dp))

        Button(
            onClick = {
                val targetIp = printerIp.trim()
                val content = printText
                statusMessage = "Gonderiliyor..."
                scope.launch {
                    val result = sendRawPrintJob(targetIp, 9100, content)
                    statusMessage = result
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Yazdir")
        }

        Text(
            text = statusMessage,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

private suspend fun sendRawPrintJob(ip: String, port: Int, text: String): String {
    return withContext(Dispatchers.IO) {
        try {
            Socket(ip, port).use { socket ->
                socket.soTimeout = 5000
                OutputStreamWriter(socket.getOutputStream(), Charsets.ISO_8859_1).use { writer ->
                    writer.write(text)
                    writer.write("\r\n\u000C")
                    writer.flush()
                }
            }
            "Gonderim tamamlandi ($ip:$port)"
        } catch (e: Exception) {
            "Hata: ${e.message ?: "Baglanti kurulamadi"}"
        }
    }
}
