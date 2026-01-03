package com.smartwaste.projekpmob1


import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.smartwaste.projekpmob1.R
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale


class ReportAdapter(
    private val reportList: ArrayList<Report>,
    private val listener: OnReportInteractionListener
) : RecyclerView.Adapter<ReportAdapter.ReportViewHolder>() {


    interface OnReportInteractionListener {
        fun onReportCompleted(reportId: String)
    }


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReportViewHolder {
        val itemView = LayoutInflater.from(parent.context).inflate(R.layout.report_item, parent, false)
        return ReportViewHolder(itemView)
    }


    override fun onBindViewHolder(holder: ReportViewHolder, position: Int) {
        val currentItem = reportList[position]


        holder.tvLocation.text = "Lokasi: ${currentItem.lokasi}"
        holder.tvWasteType.text = "Jenis Sampah: ${currentItem.jenisSampah}"
        holder.tvDescription.text = "Deskripsi: ${currentItem.deskripsi}"


        val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        val date = Date(currentItem.timestamp)
        holder.tvTimestamp.text = sdf.format(date)


        Glide.with(holder.itemView.context)
            .load(currentItem.imageUrl)
            .into(holder.ivImage)


        holder.btnComplete.setOnClickListener {
            listener.onReportCompleted(currentItem.id)
        }
    }


    override fun getItemCount() = reportList.size


    class ReportViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val ivImage: ImageView = itemView.findViewById(R.id.iv_report_image)
        val tvLocation: TextView = itemView.findViewById(R.id.tv_report_location)
        val tvWasteType: TextView = itemView.findViewById(R.id.tv_report_waste_type)
        val tvDescription: TextView = itemView.findViewById(R.id.tv_report_description)
        val tvTimestamp: TextView = itemView.findViewById(R.id.tv_report_timestamp)
        val btnComplete: ImageButton = itemView.findViewById(R.id.btn_complete_report)
    }
}

