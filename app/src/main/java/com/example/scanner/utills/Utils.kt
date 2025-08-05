package com.example.scanner.utills

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri

class Utils {

    companion object {
        fun rotateBitmap(source: Bitmap, angle: Int): Bitmap {
            val matrix = android.graphics.Matrix()
            matrix.postRotate(angle.toFloat())
            return Bitmap.createBitmap(source, 0, 0, source.width, source.height, matrix, true)
        }

        var sizeWidth = 0.0f
        var sizeHeight = 0.0f
        var isDetecting = false
        var isDone = false
    }
    fun loadBitmapFromUri(context: Context, uri: Uri): Bitmap {
        val inputStream = context.contentResolver.openInputStream(uri)
        return BitmapFactory.decodeStream(inputStream)!!
    }

}