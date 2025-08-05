package com.example.scanner.models

import java.io.Serializable

data class FrameWithDetection(
    val imageBytes: ByteArray,
    val label: String,
    val score: Float
) : Serializable

data class DetectionResult(
    val label: String,
    val score: Float
)