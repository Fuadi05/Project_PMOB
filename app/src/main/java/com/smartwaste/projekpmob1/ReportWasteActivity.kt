package com.smartwaste.projekpmob1

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.drawable.BitmapDrawable
import android.os.Bundle
import android.provider.MediaStore
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.cloudinary.android.MediaManager
import com.cloudinary.android.callback.ErrorInfo
import com.cloudinary.android.callback.UploadCallback
import com.google.firebase.database.FirebaseDatabase
import com.smartwaste.projekpmob1.R
import java.io.ByteArrayOutputStream

class ReportWasteActivity : AppCompatActivity() {

    private lateinit var ivPreview: ImageView
    private lateinit var etLokasi: EditText
    private lateinit var spinnerJenisSampah: Spinner
    private lateinit var etDeskripsi: EditText

    private val cameraLauncher: ActivityResultLauncher<Intent> = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val imageBitmap = result.data?.extras?.get("data") as Bitmap
            ivPreview.setImageBitmap(imageBitmap)
        }
    }

    private val requestPermissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted: Boolean ->
        if (isGranted) {
            launchCamera()
        } else {
            Toast.makeText(this, "Izin kamera ditolak", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_report_waste)

        // Initialize Cloudinary
        val config = mapOf(
            "cloud_name" to "dz6ze5afv",
            "api_key" to "982434121677945",
            "api_secret" to "7MvuVbFYGTGyc--bYLYBZy_b5Ic"
        )
        MediaManager.init(this, config)

        ivPreview = findViewById(R.id.iv_preview)
        etLokasi = findViewById(R.id.et_lokasi)
        spinnerJenisSampah = findViewById(R.id.spinner_jenis_sampah)
        etDeskripsi = findViewById(R.id.et_deskripsi)
        val btnTakePhoto: Button = findViewById(R.id.btn_take_photo)
        val btnKirimLaporan: Button = findViewById(R.id.btn_kirim_laporan)

        // Setup Spinner
        val jenisSampahAdapter = ArrayAdapter.createFromResource(
            this,
            R.array.jenis_sampah_array,
            android.R.layout.simple_spinner_item
        )
        jenisSampahAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerJenisSampah.adapter = jenisSampahAdapter


        btnTakePhoto.setOnClickListener {
            checkCameraPermissionAndLaunch()
        }

        btnKirimLaporan.setOnClickListener {
            uploadImageAndSaveReport()
        }
    }

    private fun checkCameraPermissionAndLaunch() {
        when {
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED -> {
                launchCamera()
            }
            else -> {
                requestPermissionLauncher.launch(Manifest.permission.CAMERA)
            }
        }
    }

    private fun launchCamera() {
        val cameraIntent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        cameraLauncher.launch(cameraIntent)
    }

    private fun uploadImageAndSaveReport() {
        val drawable = ivPreview.drawable
        if (drawable == null || drawable !is BitmapDrawable) {
            Toast.makeText(this, "Ambil gambar terlebih dahulu", Toast.LENGTH_SHORT).show()
            return
        }

        val bitmap = drawable.bitmap
        val baos = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, baos)
        val data = baos.toByteArray()

        MediaManager.get().upload(data).callback(object : UploadCallback {
            override fun onStart(requestId: String) {
                // Optionally, show a progress bar
            }

            override fun onProgress(requestId: String, bytes: Long, totalBytes: Long) {
                // Optionally, update progress bar
            }

            override fun onSuccess(requestId: String, resultData: Map<*, *>) {
                val imageUrl = resultData["secure_url"].toString()
                saveReport(imageUrl)
            }

            override fun onError(requestId: String, error: ErrorInfo) {
                Toast.makeText(applicationContext, "Gagal mengunggah gambar: ${error.description}", Toast.LENGTH_LONG).show()
            }

            override fun onReschedule(requestId: String, error: ErrorInfo) {
                // Not implemented
            }
        }).dispatch()
    }

    private fun saveReport(imageUrl: String) {
        val lokasi = etLokasi.text.toString()
        val jenisSampah = spinnerJenisSampah.selectedItem.toString()
        val deskripsi = etDeskripsi.text.toString()
        val timestamp = System.currentTimeMillis()

        val report = Report(
            lokasi = lokasi,
            jenisSampah = jenisSampah,
            deskripsi = deskripsi,
            imageUrl = imageUrl,
            timestamp = timestamp
        )

        FirebaseDatabase.getInstance("https://ayo-gabung-499db.firebaseio.com").getReference("reports").push().setValue(report)
            .addOnSuccessListener {
                Toast.makeText(this, "Laporan berhasil dikirim", Toast.LENGTH_SHORT).show()
                finish()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Gagal mengirim laporan: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }
}