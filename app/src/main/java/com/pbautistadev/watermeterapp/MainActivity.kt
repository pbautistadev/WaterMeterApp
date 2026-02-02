package com.pbautistadev.watermeterapp

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.pbautistadev.watermeterapp.core.navigation.AppNavGraph
import com.pbautistadev.watermeterapp.ui.theme.WaterMeterAppTheme

class MainActivity : ComponentActivity() {

    private val sessionManager by lazy {
        (application as WaterMeterApplication).sessionManager
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WaterMeterAppTheme {
                AppNavGraph()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        checkSession()
    }

    private fun checkSession() {
        val prefs = getSharedPreferences("water_meter_session", MODE_PRIVATE)
        val hasToken = prefs.contains("auth_token")

        if (hasToken) {
            if (!sessionManager.isSessionValid()) {

                sessionManager.clear()

                Toast.makeText(this, "Session expired", Toast.LENGTH_LONG).show()

                val intent = Intent(this, MainActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                finish()
            }
        }
    }
}
