package com.smartwaste.projekpmob1

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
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
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.MapView
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import com.google.firebase.database.FirebaseDatabase
import java.io.ByteArrayOutputStream

class ReportWasteActivity : AppCompatActivity(), OnMapReadyCallback {

    private lateinit var ivPreview: ImageView
    private lateinit var spinnerJenisSampah: Spinner
    private lateinit var etDeskripsi: EditText
    private var currentUserId: String? = null
    private lateinit var mapView: MapView
    private lateinit var googleMap: GoogleMap
    private var selectedLocation: LatLng? = null
    private lateinit var fusedLocationClient: FusedLocationProviderClient

    private val cameraLauncher: ActivityResultLauncher<Intent> =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                val imageBitmap = result.data?.extras?.get("data") as Bitmap
                ivPreview.setImageBitmap(imageBitmap)
            }
        }

    private val requestCameraPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted: Boolean ->
            if (isGranted) {
                launchCamera()
            } else {
                Toast.makeText(this, "Izin kamera ditolak", Toast.LENGTH_SHORT).show()
            }
        }

    private val requestLocationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            getCurrentLocation()
        } else {

            Toast.makeText(this, "Izin lokasi ditolak, menggunakan lokasi default Jakarta", Toast.LENGTH_LONG).show()
            val jakartaLatLng = LatLng(-6.200000, 106.816666)
            googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(jakartaLatLng, 12f))
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_report_waste)

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        val sharedPref = getSharedPreferences("SmartWastePrefs", Context.MODE_PRIVATE)
        currentUserId = sharedPref.getString("userId", null)

        val config = mapOf(
            "cloud_name" to "dz6ze5afv",
            "api_key" to "982434121677945",
            "api_secret" to "7MvuVbFYGTGyc--bYLYBZy_b5Ic"
        )
        MediaManager.init(this, config)

        ivPreview = findViewById(R.id.iv_preview)
        spinnerJenisSampah = findViewById(R.id.spinner_jenis_sampah)
        etDeskripsi = findViewById(R.id.et_deskripsi)
        val btnTakePhoto: Button = findViewById(R.id.btn_take_photo)
        val btnKirimLaporan: Button = findViewById(R.id.btn_kirim_laporan)

        mapView = findViewById(R.id.map_view)
        mapView.onCreate(savedInstanceState)
        mapView.getMapAsync(this)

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

    override fun onMapReady(map: GoogleMap) {
        googleMap = map
        checkLocationPermissionAndGetLocation()
        googleMap.setOnMapClickListener { latLng ->
            selectedLocation = latLng
            googleMap.clear()
            googleMap.addMarker(MarkerOptions().position(latLng))
        }
    }

    private fun checkLocationPermissionAndGetLocation() {
        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            getCurrentLocation()
        } else {
            requestLocationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }

    @SuppressLint("MissingPermission")
    private fun getCurrentLocation() {
        googleMap.isMyLocationEnabled = true


        fusedLocationClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
            .addOnSuccessListener { location ->
                if (location != null) {
                    val userLocation = LatLng(location.latitude, location.longitude)
                    googleMap.animateCamera(CameraUpdateFactory.newLatLngZoom(userLocation, 15f))
                } else {
                    Toast.makeText(this, "Gagal mendapatkan lokasi saat ini.", Toast.LENGTH_SHORT).show()
                }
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
                requestCameraPermissionLauncher.launch(Manifest.permission.CAMERA)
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

        if (selectedLocation == null) {
            selectedLocation = googleMap.cameraPosition.target
        }

        val bitmap = drawable.bitmap
        val baos = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, baos)
        val data = baos.toByteArray()

        MediaManager.get().upload(data).callback(object : UploadCallback {
            override fun onStart(requestId: String) {}
            override fun onProgress(requestId: String, bytes: Long, totalBytes: Long) {}
            override fun onSuccess(requestId: String, resultData: Map<*, *>) {
                val imageUrl = resultData["secure_url"].toString()
                saveReport(imageUrl)
            }
            override fun onError(requestId: String, error: ErrorInfo) {
                Toast.makeText(applicationContext, "Gagal mengunggah gambar: ${error.description}", Toast.LENGTH_LONG).show()
            }
            override fun onReschedule(requestId: String, error: ErrorInfo) {}
        }).dispatch()
    }

    private fun saveReport(imageUrl: String) {
        val database = FirebaseDatabase.getInstance().getReference("reports")
        val reportId = database.push().key

        if (reportId == null || selectedLocation == null) {
            Toast.makeText(this, "Gagal membuat ID laporan atau lokasi tidak valid.", Toast.LENGTH_SHORT).show()
            return
        }

        val lokasi = "${selectedLocation!!.latitude}, ${selectedLocation!!.longitude}"
        val jenisSampah = spinnerJenisSampah.selectedItem.toString()
        val deskripsi = etDeskripsi.text.toString()
        val timestamp = System.currentTimeMillis()

        val report = Report(
            id = reportId,
            lokasi = lokasi,
            jenisSampah = jenisSampah,
            deskripsi = deskripsi,
            imageUrl = imageUrl,
            timestamp = timestamp,
            status = "Menunggu"
        )

        database.child(reportId).setValue(report)
            .addOnSuccessListener {
                addPointsToUser()
                Toast.makeText(this, "Laporan berhasil dikirim! +10 poin", Toast.LENGTH_SHORT).show()
                finish()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Gagal mengirim laporan: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun addPointsToUser() {
        currentUserId?.let { userId ->
            val userRef = FirebaseDatabase.getInstance().getReference("users").child(userId)

            userRef.get().addOnSuccessListener { snapshot ->
                val currentPoin = snapshot.child("poin").getValue(Int::class.java) ?: 0
                val currentTotalLaporan = snapshot.child("totalLaporan").getValue(Int::class.java) ?: 0

                val updates = hashMapOf<String, Any>(
                    "poin" to (currentPoin + 10),
                    "totalLaporan" to (currentTotalLaporan + 1)
                )

                userRef.updateChildren(updates)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        mapView.onResume()
    }

    override fun onPause() {
        super.onPause()
        mapView.onPause()
    }

    override fun onStart() {
        super.onStart()
        mapView.onStart()
    }

    override fun onStop() {
        super.onStop()
        mapView.onStop()
    }

    override fun onLowMemory() {
        super.onLowMemory()
        mapView.onLowMemory()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        mapView.onSaveInstanceState(outState)
    }
}
