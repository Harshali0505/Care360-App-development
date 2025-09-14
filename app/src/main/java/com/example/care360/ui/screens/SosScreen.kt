package com.example.care360.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import com.google.android.gms.location.LocationServices

@Composable
fun SosScreen() {
    val context = LocalContext.current
    val fused = LocationServices.getFusedLocationProviderClient(context)
    val lastLoc = remember { mutableStateOf<Location?>(null) }
    val phone = remember { mutableStateOf("112") }

    val locPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) fused.lastLocation.addOnSuccessListener { lastLoc.value = it }
    }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("SOS", style = MaterialTheme.typography.titleLarge)
        Button(onClick = {
            val perm = ActivityCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
            if (perm == PackageManager.PERMISSION_GRANTED) fused.lastLocation.addOnSuccessListener { lastLoc.value = it }
            else locPermission.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }) { Text("Get Location") }

        Button(onClick = {
            val loc = lastLoc.value
            val body = if (loc != null) "Emergency! My location: ${loc.latitude},${loc.longitude}" else "Emergency! Please contact me."
            val uri = Uri.parse("smsto:${phone.value}")
            val intent = Intent(Intent.ACTION_SENDTO, uri).putExtra("sms_body", body)
            context.startActivity(intent)
        }) { Text("Send SOS SMS") }
    }
}


