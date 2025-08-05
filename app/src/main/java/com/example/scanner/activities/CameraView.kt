package com.example.scanner.activitvities

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Rect
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.util.Size
import android.view.View
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.camera.core.Preview
import androidx.compose.ui.tooling.preview.Preview as ComposePreview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModelProvider
import com.example.scanner.Drawing.DrawFunction
import com.example.scanner.R
import com.example.scanner.models.FrameWithDetection

import com.example.scanner.models.ObjectDetectionViewModel
import com.example.scanner.models.ObjectDetectorHelper
import com.example.scanner.screens.CapturedImagesActivity

import com.example.scanner.utills.Config
import com.example.scanner.utills.Utils
import com.example.scanner.utills.Utils.Companion.sizeHeight
import com.example.scanner.utills.Utils.Companion.sizeWidth
import java.io.ByteArrayOutputStream
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

class CameraView : ComponentActivity(){
    // Add at top inside your class
    private lateinit var rootViewForScreenshot: View
    private var lastSavedTime = 0L // to prevent excessive saving

    private lateinit var viewModel: ObjectDetectionViewModel
    private val detectedFramesList = mutableListOf<FrameWithDetection>()

    lateinit  var resultViewSize: Size

    private lateinit var cameraExecutor: ExecutorService

    private lateinit var objectDetectorHelper: ObjectDetectorHelper
    private lateinit var bitmapBuffer: Bitmap
    private var preview: androidx.camera.core.Preview? = null
    private var imageAnalyzer: ImageAnalysis? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        viewModel = ViewModelProvider(this).get(ObjectDetectionViewModel::class.java)
        objectDetectorHelper = ObjectDetectorHelper(
            context = this@CameraView,
            viewModel = viewModel,
            objectDetectorListener = this
        )
        cameraExecutor = Executors.newSingleThreadExecutor()

        setContent {

            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background
            ) {
                bindCameraUseCases()
                CameraViewContent()
            }
        }
    }
    @Composable
    fun CameraViewContent() {
        CameraView(viewModel)
    }

    @ComposePreview(showBackground = true)
    @Composable
    fun CameraPreviewPreview() {
    }


    @SuppressLint("NotConstructor")
    @Composable
    fun CameraView(viewModel: ObjectDetectionViewModel) {
        // Observe LiveData as State
        val q1 by viewModel.q1.observeAsState(Offset.Zero)
        val q2 by viewModel.q2.observeAsState(Offset.Zero)
        val q3 by viewModel.q3.observeAsState(Offset.Zero)
        val q4 by viewModel.q4.observeAsState(Offset.Zero)

        DrawFunction(q1, q2, q3, q4)

        Log.d("PointsDetectionCamera", "P 1 $q1")
        Log.d("PointsDetectionCamera", "P 2 $q2")
        Log.d("PointsDetectionCamera", "P 3 $q3")
        Log.d("PointsDetectionCamera", "P 4 $q4")

    }

    @SuppressLint("UnsafeOptInUsageError")
    @Composable
    private fun bindCameraUseCases() {
        val executor = ContextCompat.getMainExecutor(this)
        val cameraProviderFuture = ProcessCameraProvider.getInstance(this)
        val lifecycleOwner = this
        lateinit var previewView: PreviewView

        var selectedImageUris by remember { mutableStateOf<List<Uri>>(emptyList()) }
        val context = LocalContext.current

//        val multiplePhotoPickerLauncher = rememberLauncherForActivityResult(
//            contract = ActivityResultContracts.PickMultipleVisualMedia(),
//            onResult = { uris -> selectedImageUris = uris }
//        )

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val boxConstraint = this
            sizeWidth = with(LocalDensity.current) { boxConstraint.maxWidth.toPx() }
            sizeHeight = with(LocalDensity.current) { boxConstraint.maxHeight.toPx() }
            resultViewSize = Size(sizeWidth.toInt(), sizeHeight.toInt())

            // ✅ Remember parent Box reference for screenshot
            val parentBox = remember { mutableStateOf<View?>(null) }

            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { ctx ->
                    previewView = PreviewView(ctx)
                    parentBox.value = previewView // assign to rootView

                    cameraProviderFuture.addListener({
                        val cameraProvider = cameraProviderFuture.get()

                        imageAnalyzer = ImageAnalysis.Builder()
                            .setTargetRotation(android.view.Surface.ROTATION_0)
                            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                            .setOutputImageFormat(ImageAnalysis.OUTPUT_IMAGE_FORMAT_RGBA_8888)
                            .build().also {
                                it.setAnalyzer(cameraExecutor) { image ->
                                    if (!::bitmapBuffer.isInitialized) {
                                        bitmapBuffer = Bitmap.createBitmap(
                                            image.width,
                                            image.height,
                                            Bitmap.Config.ARGB_8888
                                        )
                                    }
                                    detectObjects(image)
                                }
                            }

                        val imageCapture = ImageCapture.Builder()
                            .setTargetRotation(previewView.display.rotation)
                            .build()

                        val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA

                        preview = Preview.Builder().build().also {
                            it.setSurfaceProvider(previewView.surfaceProvider)
                        }

                        cameraProvider.unbindAll()
                        cameraProvider.bindToLifecycle(
                            lifecycleOwner,
                            cameraSelector,
                            imageCapture,
                            preview,
                            imageAnalyzer
                        )
                    }, executor)

                    previewView
                }
            )

            // ✅ Overlay Compose DrawFunction for boxes
            CameraView(viewModel)

            // Bottom row buttons
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
//                IconButton(
//                    onClick = {
//                        Config.gallerycamdecider = 1
//                        multiplePhotoPickerLauncher.launch(
//                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
//                        )
//                    },
//                    modifier = Modifier.weight(1f)
//                ) {}

                Spacer(modifier = Modifier.weight(1f))

                IconButton(
                    onClick = {
                        // ✅ Capture screenshot with overlay and save in list
                        val combinedBitmap = takeScreenshotWithOverlay(previewView, viewModel)

                        navigateToNextScreenWithAllFrames()
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.cambutton),
                        contentDescription = "Capture Icon",
                        modifier = Modifier.size(40.dp),
                        tint = Color.Unspecified
                    )
                }

                Spacer(modifier = Modifier.weight(1f))
            }
        }
    }
    private fun takeScreenshotWithOverlay(previewView: PreviewView, viewModel: ObjectDetectionViewModel): Bitmap? {
        try {
            // 1. Capture camera preview bitmap
            val previewBitmap = Bitmap.createBitmap(previewView.width, previewView.height, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(previewBitmap)
            previewView.draw(canvas)

            // 2. Create a bitmap for bounding boxes
            val overlayBitmap = Bitmap.createBitmap(previewView.width, previewView.height, Bitmap.Config.ARGB_8888)
            val overlayCanvas = Canvas(overlayBitmap)

            // 3. Draw bounding boxes from ViewModel (you must implement your draw logic here)
            val q1 = viewModel.q1.value ?: Offset.Zero
            val q2 = viewModel.q2.value ?: Offset.Zero
            val q3 = viewModel.q3.value ?: Offset.Zero
            val q4 = viewModel.q4.value ?: Offset.Zero

            val paint = android.graphics.Paint().apply {
                color = android.graphics.Color.RED
                style = android.graphics.Paint.Style.STROKE
                strokeWidth = 5f
            }

            overlayCanvas.drawLine(q1.x, q1.y, q2.x, q2.y, paint)
            overlayCanvas.drawLine(q2.x, q2.y, q3.x, q3.y, paint)
            overlayCanvas.drawLine(q3.x, q3.y, q4.x, q4.y, paint)
            overlayCanvas.drawLine(q4.x, q4.y, q1.x, q1.y, paint)

            // 4. Combine both bitmaps
            val combinedBitmap = Bitmap.createBitmap(previewView.width, previewView.height, Bitmap.Config.ARGB_8888)
            val combinedCanvas = Canvas(combinedBitmap)
            combinedCanvas.drawBitmap(previewBitmap, 0f, 0f, null)
            combinedCanvas.drawBitmap(overlayBitmap, 0f, 0f, null)

            return combinedBitmap
        } catch (e: Exception) {
            Log.e("Screenshot", "Failed to capture screenshot: ${e.message}")
            return null
        }
    }
    
    private fun navigateToNextScreenWithAllFrames() {
        val intent = Intent(this@CameraView, CapturedImagesActivity::class.java).apply {
            putExtra("captured_images", ArrayList(detectedFramesList))
        }
        startActivity(intent)
    }

    private fun bitmapToByteArray(bitmap: Bitmap): ByteArray {
        val stream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 50, stream)
        return stream.toByteArray()
    }

    private fun detectObjects(image: ImageProxy) {
        image.use {
            bitmapBuffer.copyPixelsFromBuffer(image.planes[0].buffer)
        }

        val imageRotation = image.imageInfo.rotationDegrees

        // ✅ Run detection to update ViewModel for live box
        objectDetectorHelper.detect(bitmapBuffer, imageRotation)


        // ✅ Get rotated bitmap for saving
        val rotatedBitmap = Utils.rotateBitmap(bitmapBuffer, imageRotation)

        // ✅ Get detection label result (optional, if needed for saving)
        val detectionResults = objectDetectorHelper.detectAndReturnLabels(rotatedBitmap, imageRotation)

        detectionResults?.let { detection ->
            detectedFramesList.add(
                FrameWithDetection(
                    imageBytes = bitmapToByteArray(rotatedBitmap),
                    label = detection.label,
                    score = detection.score
                )
            )
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        cameraExecutor.shutdown()
    }
}