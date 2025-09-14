package com.example.care360.ui.screens

import android.Manifest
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
fun NearbyScreen() {
    val context = LocalContext.current
    val fused = remember { LocationServices.getFusedLocationProviderClient(context) }
    val lastLoc = remember { mutableStateOf<Location?>(null) }

    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            fused.lastLocation.addOnSuccessListener { lastLoc.value = it }
        }
    }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Nearby Hospitals", style = MaterialTheme.typography.titleLarge)
        Button(onClick = {
            val perm = ActivityCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
            if (perm == PackageManager.PERMISSION_GRANTED) {
                fused.lastLocation.addOnSuccessListener { lastLoc.value = it }
            } else launcher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }) { Text("Get Location") }

        Button(onClick = {
            val loc = lastLoc.value
            val q = if (loc != null) "${loc.latitude},${loc.longitude}" else "hospital"
            val uri = Uri.parse("geo:0,0?q=$q(hospitals)")
            context.startActivity(android.content.Intent(android.content.Intent.ACTION_VIEW, uri))
        }) { Text("Open Nearby Hospitals") }
    }
}


