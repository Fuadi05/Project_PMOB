package com.smartwaste.projekpmob1



import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener


class DashboardActivity : AppCompatActivity(), ReportAdapter.OnReportInteractionListener {


    private lateinit var rvReports: RecyclerView
    private lateinit var reportList: ArrayList<Report>
    private lateinit var reportAdapter: ReportAdapter
    private lateinit var dbRef: DatabaseReference


    private lateinit var tvSelesaiCount: TextView
    private lateinit var tvMenungguCount: TextView


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dashboard)




        tvSelesaiCount = findViewById(R.id.tv_selesai_count)
        tvMenungguCount = findViewById(R.id.tv_menunggu_count)
        rvReports = findViewById(R.id.rv_reports)




        rvReports.layoutManager = LinearLayoutManager(this)
        rvReports.setHasFixedSize(true)
        reportList = arrayListOf()
        reportAdapter = ReportAdapter(reportList, this)
        rvReports.adapter = reportAdapter



        dbRef = FirebaseDatabase.getInstance().getReference("reports")



        getReportsData()
    }


    private fun getReportsData() {
        dbRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                reportList.clear()
                var selesaiCount = 0
                var menungguCount = 0


                if (snapshot.exists()) {
                    for (reportSnap in snapshot.children) {
                        val reportData = reportSnap.getValue(Report::class.java)
                        if (reportData != null) {
                            reportData.id = reportSnap.key.toString() // Store the key


                            when (reportData.status) {
                                "Selesai" -> selesaiCount++
                                "Menunggu" -> {
                                    menungguCount++
                                    reportList.add(reportData) // Only add "Menunggu" to the list
                                }
                            }
                        }
                    }
                }



                reportList.sortByDescending { it.timestamp }



                tvSelesaiCount.text = selesaiCount.toString()
                tvMenungguCount.text = menungguCount.toString()
                reportAdapter.notifyDataSetChanged()
            }


            override fun onCancelled(error: DatabaseError) {
            }
        })
    }


    override fun onReportCompleted(reportId: String) {
        dbRef.child(reportId).child("status").setValue("Selesai")
    }
}

