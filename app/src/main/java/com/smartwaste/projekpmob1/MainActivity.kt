package com.smartwaste.projekpmob1

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.cardview.widget.CardView
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.smartwaste.projekpmob1.R

class MainActivity : AppCompatActivity() {

    private lateinit var tvLatestReport: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val toolbar: Toolbar = findViewById(R.id.toolbar)
        setSupportActionBar(toolbar)

        tvLatestReport = findViewById(R.id.tv_latest_report)

        val cardReportWaste: CardView = findViewById(R.id.card_report_waste)
        cardReportWaste.setOnClickListener {
            val intent = Intent(this, ReportWasteActivity::class.java)
            startActivity(intent)
        }

        val cardPanduanPilah: CardView = findViewById(R.id.card_panduan_pilah)
        cardPanduanPilah.setOnClickListener {
            val intent = Intent(this, PanduanPilahActivity::class.java)
            startActivity(intent)
        }

        val cardJadwalAngkut: CardView = findViewById(R.id.card_jadwal_angkut)
        cardJadwalAngkut.setOnClickListener {
            val intent = Intent(this, JadwalAngkutActivity::class.java)
            startActivity(intent)
        }

        val cardDashboard: CardView = findViewById(R.id.card_dashboard)
        cardDashboard.setOnClickListener {
            val intent = Intent(this, DashboardActivity::class.java)
            startActivity(intent)
        }

        listenForLatestReport()
    }

    private fun listenForLatestReport() {
        val reportsRef = FirebaseDatabase.getInstance("https://pmobfb331-default-rtdb.asia-southeast1.firebasedatabase.app").getReference("reports")
        reportsRef.orderByChild("timestamp").limitToLast(1).addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (snapshot.exists()) {
                    for (reportSnapshot in snapshot.children) {
                        val latestReport = reportSnapshot.getValue(Report::class.java)
                        if (latestReport != null) {
                            tvLatestReport.text = "Lokasi: ${latestReport.lokasi}\nJenis: ${latestReport.jenisSampah}"
                        }
                    }
                } else {
                    tvLatestReport.text = "Belum ada laporan"
                }
            }

            override fun onCancelled(error: DatabaseError) {
                // Handle error
            }
        })
    }
}