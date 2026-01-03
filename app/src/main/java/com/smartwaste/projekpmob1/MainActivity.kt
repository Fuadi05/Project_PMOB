package com.smartwaste.projekpmob1


import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.cardview.widget.CardView
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener


class MainActivity : AppCompatActivity() {


    private lateinit var tvLatestReport: TextView
    private lateinit var tvUsername: TextView
    private lateinit var tvPoin: TextView
    private var currentUserId: String? = null


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)



        val sharedPref = getSharedPreferences("SmartWastePrefs", Context.MODE_PRIVATE)
        currentUserId = sharedPref.getString("userId", null)


        if (currentUserId == null) {
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
            return
        }


        setContentView(R.layout.activity_main)


        val toolbar: Toolbar = findViewById(R.id.toolbar)
        setSupportActionBar(toolbar)


        tvLatestReport = findViewById(R.id.tv_latest_report)
        tvUsername = findViewById(R.id.tv_username)
        tvPoin = findViewById(R.id.tv_poin)



        loadUserData()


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


    override fun onResume() {
        super.onResume()
        loadUserData()
    }


    private fun loadUserData() {
        currentUserId?.let { userId ->
            val userRef = FirebaseDatabase.getInstance().getReference("users").child(userId)
            userRef.addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val user = snapshot.getValue(User::class.java)
                    if (user != null) {
                        tvUsername.text = "Halo, ${user.username}! 👋"
                        tvPoin.text = user.poin.toString()
                    }
                }


                override fun onCancelled(error: DatabaseError) {
                    // Handle error
                }
            })
        }
    }


    private fun listenForLatestReport() {
        val reportsRef = FirebaseDatabase.getInstance()
            .getReference("reports")
        reportsRef.orderByChild("timestamp").limitToLast(1)
            .addValueEventListener(object : ValueEventListener {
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
                }
            })
    }


    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }


    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_logout -> {
                showLogoutDialog()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }


    private fun showLogoutDialog() {
        AlertDialog.Builder(this)
            .setTitle("Logout")
            .setMessage("Apakah Anda yakin ingin keluar?")
            .setPositiveButton("Ya") { _, _ ->
                logout()
            }
            .setNegativeButton("Tidak", null)
            .show()
    }


    private fun logout() {
        val sharedPref = getSharedPreferences("SmartWastePrefs", Context.MODE_PRIVATE)
        with(sharedPref.edit()) {
            clear()
            apply()
        }


        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}

