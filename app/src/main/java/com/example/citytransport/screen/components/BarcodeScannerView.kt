package com.example.citytransport.screen.components

import android.hardware.Camera
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.zxing.BarcodeFormat
import com.journeyapps.barcodescanner.BarcodeCallback
import com.journeyapps.barcodescanner.BarcodeResult
import com.journeyapps.barcodescanner.DecoratedBarcodeView
import com.journeyapps.barcodescanner.DefaultDecoderFactory
import com.journeyapps.barcodescanner.camera.CameraSettings

@Composable
fun BarcodeScannerView(
    useFrontCamera: Boolean,
    paused: Boolean,
    onScanned: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    var view by remember { mutableStateOf<DecoratedBarcodeView?>(null) }

    key(useFrontCamera) {
        AndroidView(
            factory = { ctx ->
                DecoratedBarcodeView(ctx).apply {
                    barcodeView.cameraSettings = CameraSettings().apply {
                        requestedCameraId = if (useFrontCamera)
                            Camera.CameraInfo.CAMERA_FACING_FRONT
                        else
                            Camera.CameraInfo.CAMERA_FACING_BACK
                    }
                    barcodeView.decoderFactory = DefaultDecoderFactory(listOf(BarcodeFormat.QR_CODE))
                    setStatusText("")
                    viewFinder.setLaserVisibility(false)

                    decodeContinuous { result -> onScanned(result.text) }
                }
            },
            update = { v: DecoratedBarcodeView ->
                view = v
                if (paused) v.pause() else v.resume()
            },
            onRelease = { v: DecoratedBarcodeView -> v.pause() }
        )
    }

    DisposableEffect(lifecycleOwner, view) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> if (!paused) view?.resume()
                Lifecycle.Event.ON_PAUSE -> view?.pause()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            view?.pause()
        }
    }
}