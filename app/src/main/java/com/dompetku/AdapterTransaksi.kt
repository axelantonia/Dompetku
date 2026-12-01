package com.dompetku

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AdapterTransaksi(
    private val listTransaksi: ArrayList<Transaksi>,
    private val listKategori: ArrayList<Kategori>
) : RecyclerView.Adapter<AdapterTransaksi.ListViewHolder>() {

    private lateinit var onItemClickCallback: OnItemClickCallback

    interface OnItemClickCallback {
        fun onItemClicked(data: Transaksi)
        fun delData(pos: Int)
    }

    fun setOnItemClickCallback(onItemClickCallback: OnItemClickCallback) {
        this.onItemClickCallback = onItemClickCallback
    }

    inner class ListViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val bgIkon: LinearLayout = itemView.findViewById(R.id.bgIkon)
        val ivIkon: ImageView = itemView.findViewById(R.id.ivIkon)
        val kategori: TextView = itemView.findViewById(R.id.kategori)
        val tanggal: TextView = itemView.findViewById(R.id.tanggal)
        val catatan: TextView = itemView.findViewById(R.id.catatan)
        val nominal: TextView = itemView.findViewById(R.id.nominal)
        val btnHapus: LinearLayout = itemView.findViewById(R.id.btnHapus)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ListViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_transaksi, parent, false)
        return ListViewHolder(view)
    }

    override fun onBindViewHolder(holder: ListViewHolder, position: Int) {
        val data = listTransaksi[position]

        var namaKategori = "-"
        for (kategori in listKategori) {
            if (kategori.id == data.kategoriId) {
                namaKategori = kategori.nama
                break
            }
        }

        val formatRupiah = String.format(
            Locale.forLanguageTag("id-ID"),
            "Rp %,d",
            data.jumlah.toLong()
        )
        val formatTanggal = SimpleDateFormat(
            "dd MMM yyyy",
            Locale.forLanguageTag("id-ID")
        ).format(Date(data.tanggal))

        holder.kategori.text = namaKategori
        holder.tanggal.text = formatTanggal

        if (data.catatan.isEmpty()) {
            holder.catatan.visibility = View.GONE
        } else {
            holder.catatan.visibility = View.VISIBLE
            holder.catatan.text = data.catatan
        }

        if (data.jenis == "Income") {
            holder.bgIkon.setBackgroundResource(R.drawable.bg_icon_income)
            holder.ivIkon.setImageResource(R.drawable.ic_income)
            holder.nominal.text = "+$formatRupiah"
            holder.nominal.setTextColor(Color.parseColor("#16A34A"))
        } else {
            holder.bgIkon.setBackgroundResource(R.drawable.bg_icon_expense)
            holder.ivIkon.setImageResource(R.drawable.ic_expense)
            holder.nominal.text = "-$formatRupiah"
            holder.nominal.setTextColor(Color.parseColor("#DC2626"))
        }

        holder.itemView.setOnClickListener {
            onItemClickCallback.onItemClicked(data)
        }

        holder.btnHapus.setOnClickListener {
            val posisiSekarang = holder.bindingAdapterPosition
            if (posisiSekarang != RecyclerView.NO_POSITION) {
                onItemClickCallback.delData(posisiSekarang)
            }
        }
    }

    override fun getItemCount(): Int {
        return listTransaksi.size
    }
}
