package com.example.scanner.activitvities

import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import java.io.File

class CropImageActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val imageUriString = intent.getStringExtra("image_uri")
        setContent {
            imageUriString?.let { uriStr ->
                ShowCroppedImageScreen(uriStr)
            }
        }
    }
}

@Composable
fun ShowCroppedImageScreen(imageUriString: String) {
    val context = LocalContext.current
    val uri = Uri.parse(imageUriString)

    // Load bitmap from file
    val bitmap = remember {
        val file = File(uri.path!!)

        BitmapFactory.decodeFile(file.absolutePath)
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Image(
            bitmap = bitmap.asImageBitmap(),
            contentDescription = "Cropped Image",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Fit
        )

        Button(
            onClick = { (context as ComponentActivity).finish() },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp)
        ) {
            Text("Back")
        }
    }
}
