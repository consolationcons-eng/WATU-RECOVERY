package com.android.wiperlab

import android.os.Bundle
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.content.pm.PackageManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

data class ApplicationDetectee(
    val nom: String,
    val paquet: String
)

class MainActivity : ComponentActivity() {

    private fun analyserApplications(): List<ApplicationDetectee> {

        val resultats = mutableListOf<ApplicationDetectee>()

        val applications = packageManager.getInstalledApplications(
            PackageManager.GET_META_DATA
        )

        for (application in applications) {

            val nom = packageManager
                .getApplicationLabel(application)
                .toString()

            if (
                nom.contains("WATU", true) ||
                application.packageName.contains("WATU", true)
            ) {
                resultats.add(
                    ApplicationDetectee(
                        nom = nom,
                        paquet = application.packageName
                    )
                )
            }
        }

        return resultats
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {

            var resultats by remember {
                mutableStateOf(emptyList<ApplicationDetectee>())
            }

            var message by remember {
                mutableStateOf("En attente d'une analyse.")
            }

            MaterialTheme {

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(18.dp)
                ) {

                    Text(
                        "ANDROID WIPER LAB",
                        style = MaterialTheme.typography.headlineSmall
                    )

                    Text("VERSION 1.0")

                    Spacer(Modifier.height(20.dp))

                    Button(
                        onClick = {
                            resultats = analyserApplications()

                            message = if (resultats.isEmpty()) {
                                "Aucune application WATU détectée."
                            } else {
                                "${resultats.size} application(s) détectée(s)."
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("RECHERCHER LES APPLICATIONS WATU")
                    }

                    Spacer(Modifier.height(15.dp))

                    Text(message)

                    LazyColumn {

                        items(resultats) { app ->

                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp)
                            ) {

                                Column(
                                    modifier = Modifier.padding(12.dp)
                                ) {

                                    Text("Application : ${app.nom}")

                                    Text("Paquet : ${app.paquet}")

                                    Text("État : DÉTECTÉE")

                                    Button(
                                        onClick = {

                                            val intent = Intent(
                                                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                                Uri.parse("package:${app.paquet}")
                                            )

                                            startActivity(intent)
                                        }
                                    ) {
                                        Text("EXAMINER L'APPLICATION")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
