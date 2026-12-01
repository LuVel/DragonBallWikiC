package com.example.dragonballwikic

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.dragonballwikic.navigation.AppNavigation
import com.example.dragonballwikic.navigation.Routes
import com.google.firebase.auth.FirebaseAuth

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import com.google.firebase.firestore.FirebaseFirestore
import android.util.Log

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Verificar si hay sesión activa
        val startDestination = if (FirebaseAuth.getInstance().currentUser != null) {
            Routes.SEARCH
        } else {
            Routes.LOGIN
        }

        setContent {
            AppNavigation(startDestination = startDestination)
            FlagDialog() // se dibuja encima de la navegación
        }
    }
}

@Composable
fun FlagDialog() {
    var showDialog by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        val registration = FirebaseFirestore.getInstance()
            .collection("config")
            .document("flags")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("Flag", "Error leyendo la bandera", error)
                    return@addSnapshotListener
                }
                showDialog = snapshot?.getBoolean("showDialog") ?: false
            }
        onDispose { registration.remove() } // limpia el listener
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { }, // no se cierra tocando fuera ni con atrás
            title = { Text("Aviso") },
            text = { Text("Mensaje de prueba") },
            confirmButton = { }
        )
    }
}