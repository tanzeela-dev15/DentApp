package com.example.scanner.screens

import android.graphics.BitmapFactory
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.dp
import com.example.scanner.models.FrameWithDetection

class CapturedImagesActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Receive the list of FrameWithDetection objects
        val frames = intent.getSerializableExtra("captured_images") as? ArrayList<FrameWithDetection>

        setContent {
            CapturedImagesScreen(frames ?: emptyList())
        }
    }
}

@Composable
fun CapturedImagesScreen(frames: List<FrameWithDetection>) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        for (frame in frames) {
            val bitmap = remember(frame.imageBytes) {
                BitmapFactory.decodeByteArray(frame.imageBytes, 0, frame.imageBytes.size)
            }

            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = "Captured Image",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp)
                    .padding(bottom = 8.dp)
            )

            // Display label and score below each image
            Text(
                text = "Label: ${frame.label}",
                modifier = Modifier.padding(bottom = 4.dp)
            )
            Text(
                text = "Score: ${"%.2f".format(frame.score)}",
                modifier = Modifier.padding(bottom = 16.dp)
            )
        }
    }
}