package com.corteguideai

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat

class MainActivity : ComponentActivity() {
    private lateinit var previewView: PreviewView
    private lateinit var overlay: GuideOverlay
    private var mode = GuideOverlay.Mode.MOHAWK

    private val permission = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) startCamera() else showPermissionMessage()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildUi()
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            startCamera()
        } else permission.launch(Manifest.permission.CAMERA)
    }

    private fun buildUi() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(0xFF101319.toInt())
        }
        val header = TextView(this).apply {
            text = "CorteGuide AI  •  Guia visual"
            textSize = 20f
            setTextColor(0xFFFFFFFF.toInt())
            gravity = Gravity.CENTER
            setPadding(12, 18, 12, 18)
        }
        val cameraBox = android.widget.FrameLayout(this)
        previewView = PreviewView(this).apply { scaleType = PreviewView.ScaleType.FILL_CENTER }
        overlay = GuideOverlay(this)
        cameraBox.addView(previewView)
        cameraBox.addView(overlay)
        root.addView(header)
        root.addView(cameraBox, LinearLayout.LayoutParams(-1, 0, 1f))

        val buttons = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(8, 10, 8, 10)
        }
        val mohawk = Button(this).apply { text = "Moicano"; setOnClickListener { mode = GuideOverlay.Mode.MOHAWK; overlay.mode = mode } }
        val fade = Button(this).apply { text = "Degradê médio"; setOnClickListener { mode = GuideOverlay.Mode.FADE; overlay.mode = mode } }
        buttons.addView(mohawk, LinearLayout.LayoutParams(0, -2, 1f))
        buttons.addView(fade, LinearLayout.LayoutParams(0, -2, 1f))
        root.addView(buttons)
        val note = TextView(this).apply {
            text = "Guia ilustrativo: não detecta cabelo nem define onde passar a lâmina. Use apenas como referência; não corte seguindo as áreas vermelhas."
            textSize = 12f
            setTextColor(0xFFFFD9A0.toInt())
            setPadding(14, 4, 14, 14)
        }
        root.addView(note)
        setContentView(root)
    }

    private fun startCamera() {
        val providerFuture = ProcessCameraProvider.getInstance(this)
        providerFuture.addListener({
            val provider = providerFuture.get()
            val preview = Preview.Builder().build().also { it.surfaceProvider = previewView.surfaceProvider }
            provider.unbindAll()
            provider.bindToLifecycle(this, CameraSelector.DEFAULT_FRONT_CAMERA, preview)
        }, ContextCompat.getMainExecutor(this))
    }

    private fun showPermissionMessage() {
        android.widget.Toast.makeText(this, "Permita o acesso à câmera para usar o guia.", android.widget.Toast.LENGTH_LONG).show()
    }
}
