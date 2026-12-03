package com.example.medication.core.hardware.presentation

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.WindowManager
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.NotificationManagerCompat
import com.example.medication.core.theme.MedicationTheme

/**
 * Pantalla completa de la alarma: se abre a la hora del medicamento (también con el teléfono
 * bloqueado). «Ya la tomé» o «Cerrar» detienen el sonido al quitar la notificación.
 */
class AlarmActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Compatibilidad con Android 7: en 8.1+ lo hacen showWhenLocked/turnScreenOn del manifiesto
        @Suppress("DEPRECATION")
        window.addFlags(
            WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON or
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
        )

        val notificationId = intent.getIntExtra(EXTRA_ID, -1)
        val title = intent.getStringExtra(EXTRA_TITLE) ?: "Hora de tu medicamento"
        val text = intent.getStringExtra(EXTRA_TEXT).orEmpty()
        val details = intent.getStringExtra(EXTRA_DETAILS)

        setContent {
            MedicationTheme {
                AlarmScreen(title, text, details) {
                    if (notificationId >= 0) {
                        NotificationManagerCompat.from(this).cancel(notificationId) // detiene el sonido
                    }
                    finish()
                }
            }
        }
    }

    companion object {
        private const val EXTRA_ID = "alarm_id"
        private const val EXTRA_TITLE = "alarm_title"
        private const val EXTRA_TEXT = "alarm_text"
        private const val EXTRA_DETAILS = "alarm_details"

        fun intent(context: Context, id: Int, title: String, text: String, details: String?) =
            Intent(context, AlarmActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                .putExtra(EXTRA_ID, id)
                .putExtra(EXTRA_TITLE, title)
                .putExtra(EXTRA_TEXT, text)
                .putExtra(EXTRA_DETAILS, details)
    }
}

@Composable
private fun AlarmScreen(title: String, text: String, details: String?, onDismiss: () -> Unit) {
    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.primaryContainer) {
        Column(
            modifier = Modifier.fillMaxSize().padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(title, fontSize = 28.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            Spacer(Modifier.height(24.dp))
            Text(text, fontSize = 24.sp, textAlign = TextAlign.Center)
            if (!details.isNullOrBlank()) {
                Spacer(Modifier.height(12.dp))
                Text(details, fontSize = 18.sp, textAlign = TextAlign.Center)
            }
            Spacer(Modifier.height(48.dp))
            Button(onClick = onDismiss, modifier = Modifier.fillMaxWidth().height(64.dp)) {
                Text("Ya la tomé", fontSize = 20.sp)
            }
            Spacer(Modifier.height(12.dp))
            Button(onClick = onDismiss, modifier = Modifier.fillMaxWidth().height(52.dp)) {
                Text("Cerrar", fontSize = 16.sp)
            }
        }
    }
}
