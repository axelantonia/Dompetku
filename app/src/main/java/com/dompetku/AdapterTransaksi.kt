package com.dompetku

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.dompetku.databinding.ItemTransaksiBinding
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

    inner class ListViewHolder(val binding: ItemTransaksiBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ListViewHolder {
        val binding = ItemTransaksiBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ListViewHolder(binding)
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

        holder.binding.kategori.text = namaKategori
        holder.binding.nominal.text = formatRupiah
        holder.binding.tanggal.text = formatTanggal

        if (data.catatan.isEmpty()) {
            holder.binding.catatan.visibility = View.GONE
        } else {
            holder.binding.catatan.visibility = View.VISIBLE
            holder.binding.catatan.text = data.catatan
        }

        val warnaRes = if (data.jenis == "Income") {
            R.color.hijau_income
        } else {
            R.color.merah_expense
        }
        holder.binding.nominal.setTextColor(
            ContextCompat.getColor(holder.itemView.context, warnaRes)
        )

        holder.itemView.setOnClickListener {
            onItemClickCallback.onItemClicked(data)
        }

        holder.binding.btnHapus.setOnClickListener {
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
