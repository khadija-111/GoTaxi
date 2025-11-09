package com.example.GoTaxi

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.graphics.Color
import android.location.Location
import android.os.Build
import android.os.Bundle
import android.os.Looper
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.NotificationCompat
import com.google.android.gms.location.*
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.*
import com.google.zxing.BarcodeFormat
import com.google.zxing.MultiFormatWriter
import com.journeyapps.barcodescanner.BarcodeEncoder
import pub.devrel.easypermissions.EasyPermissions

class MainActivity : AppCompatActivity(), OnMapReadyCallback {

    private lateinit var mMap: GoogleMap
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private var lastLocation: Location? = null

    // Variables compteur
    private var distance = 0.0
    private var timeElapsed = 0L
    private var tarifTotal = 0.0
    private val tarifBase = 1.5
    private val tarifParKm = 1.5
    private val tarifParMin = 0.5

    private lateinit var tvDistance: TextView
    private lateinit var tvTime: TextView
    private lateinit var tvTarif: TextView
    private lateinit var tvTarif2: TextView
    private lateinit var btnStart: Button
    private lateinit var btnPause: Button
    private lateinit var tvVitesse: TextView
    private lateinit var imageViewQRCode: ImageView

    private var courseStarted = false
    private lateinit var locationCallback: LocationCallback

    // Variables pour suivi GPS avec flèche
    private var taxiMarker: Marker? = null
    private var polyline: Polyline? = null
    private var prevLatLng: LatLng? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.compteur_taxi)

        tvDistance = findViewById(R.id.tvDistance)
        tvTime = findViewById(R.id.tvTime)
        tvTarif = findViewById(R.id.tvTarif)
        tvTarif2 = findViewById(R.id.tvTarif2)
        btnStart = findViewById(R.id.btnStart)
        btnPause = findViewById(R.id.btnPause)
        tvVitesse = findViewById(R.id.tvVitesse)
        imageViewQRCode = findViewById(R.id.imageViewQRCode)

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        val mapFragment = supportFragmentManager.findFragmentById(R.id.map) as SupportMapFragment
        mapFragment.getMapAsync(this)

        checkPermissions()

        btnStart.setOnClickListener {
            if (!courseStarted) {
                courseStarted = true
                startCourse()
                btnStart.text = getString(R.string.course_in_progress)
            }
        }

        btnPause.setOnClickListener {
            if (courseStarted) {
                courseStarted = false
                fusedLocationClient.removeLocationUpdates(locationCallback)
                btnStart.text = getString(R.string.start_course)
            }
        }

        val chauffeurInfo = "Nom: Ahmed\nPrénom: Doe\nÂge: 35\nPermis: B12345"
        generateQRCode(chauffeurInfo)
    }

    private fun checkPermissions() {
        val perms = mutableListOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            perms.add(Manifest.permission.POST_NOTIFICATIONS)
        }

        if (!EasyPermissions.hasPermissions(this, *perms.toTypedArray())) {
            EasyPermissions.requestPermissions(
                this,
                "L'application a besoin des permissions pour fonctionner",
                123,
                *perms.toTypedArray()
            )
        }
    }

    override fun onMapReady(googleMap: GoogleMap) {
        mMap = googleMap
        try {
            val success = googleMap.setMapStyle(
                MapStyleOptions.loadRawResourceStyle(this, R.raw.dark_taxi_map)
            )
            if (!success) println("Erreur: style sombre non appliqué")
        } catch (e: Exception) {
            e.printStackTrace()
        }

        if (EasyPermissions.hasPermissions(this, Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)) {
            try {
                mMap.isMyLocationEnabled = true
            } catch (e: SecurityException) {
                e.printStackTrace()
            }

            val rabat = LatLng(34.020882, -6.841650)
            mMap.addMarker(MarkerOptions().position(rabat).title("Rabat"))
            mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(rabat, 12f))
        }
    }

    private fun startCourse() {
        val locationRequest = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 1000)
            .setMinUpdateIntervalMillis(1000)
            .build()

        locationCallback = object : LocationCallback() {
            override fun onLocationResult(locationResult: LocationResult) {
                val location = locationResult.lastLocation ?: return
                if (lastLocation != null) {
                    distance += lastLocation!!.distanceTo(location) / 1000.0
                }
                val vitesse = location.speed * 3.6f
                tvVitesse.text = "%.1f km/h".format(vitesse)

                val currentLatLng = LatLng(location.latitude, location.longitude)

                // Mettre à jour la ligne de route (flèche remplacée par une cap arrondie)
                prevLatLng?.let { prev ->
                    drawRoute(prev, currentLatLng)
                }
                prevLatLng = currentLatLng

                lastLocation = location
                timeElapsed += 1
                tarifTotal = tarifBase + (distance * tarifParKm) + ((timeElapsed / 60).toInt() * tarifParMin)


                tvDistance.text = "%.2f".format(distance)
                tvTime.text = "%02d".format(timeElapsed / 60)
                tvTarif.text = "%.2f".format(tarifTotal)
                tvTarif2.text = "%.2f".format(distance * tarifParKm)

                mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(currentLatLng, 15f))

                if (distance >= 1.0) stopCourse()
            }
        }

        try {
            if (EasyPermissions.hasPermissions(this, Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)) {
                fusedLocationClient.requestLocationUpdates(locationRequest, locationCallback, Looper.getMainLooper())
                mMap.isMyLocationEnabled = true
            }
        } catch (e: SecurityException) {
            e.printStackTrace()
        }
    }

    private fun drawRoute(from: LatLng, to: LatLng) {
        polyline?.remove()
        polyline = mMap.addPolyline(
            PolylineOptions()
                .add(from, to)
                .color(Color.CYAN)
                .width(10f)
                .startCap(RoundCap())
                .endCap(SquareCap())
        )

        if (taxiMarker == null) {
            taxiMarker = mMap.addMarker(
                MarkerOptions().position(from).title("Taxi")
                    .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_YELLOW))
            )
        } else {
            taxiMarker?.position = from
            taxiMarker?.rotation = getBearing(from, to)
        }
    }

    private fun getBearing(begin: LatLng, end: LatLng): Float {
        val lat = Math.toRadians(end.latitude - begin.latitude)
        val lng = Math.toRadians(end.longitude - begin.longitude)
        return Math.toDegrees(Math.atan2(lng, lat)).toFloat()
    }

    private fun stopCourse() {
        courseStarted = false
        fusedLocationClient.removeLocationUpdates(locationCallback)
        requestNotificationPermissionIfNeeded()
        btnStart.text = getString(R.string.start_course)
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !EasyPermissions.hasPermissions(this, Manifest.permission.POST_NOTIFICATIONS)
        ) {
            EasyPermissions.requestPermissions(
                this,
                "L'application a besoin d'autorisation pour envoyer des notifications",
                124,
                Manifest.permission.POST_NOTIFICATIONS
            )
        } else {
            showCourseNotification()
        }
    }

    private fun showCourseNotification() {
        val notificationManager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        val channelId = "taxi_channel"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(channelId, "Taxi Course", NotificationManager.IMPORTANCE_HIGH)
            notificationManager.createNotificationChannel(channel)
        }

        val notification = NotificationCompat.Builder(this, channelId)
            .setContentTitle(getString(R.string.end_course_title))
            .setContentText(getString(R.string.end_course_text, distance, timeElapsed / 60, tarifTotal))
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .build()

        notificationManager.notify(1, notification)
    }

    private fun generateQRCode(chauffeurInfo: String) {
        try {
            val bitMatrix = MultiFormatWriter().encode(chauffeurInfo, BarcodeFormat.QR_CODE, 400, 400)
            val bitmap = BarcodeEncoder().createBitmap(bitMatrix)
            imageViewQRCode.setImageBitmap(bitmap)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
