package com.dompetku

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.dompetku.data.DataStorage
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DashboardFragment : Fragment() {

    private lateinit var storage: DataStorage
    private lateinit var tvSaldo: TextView
    private lateinit var tvRingkasanIncome: TextView
    private lateinit var tvRingkasanExpense: TextView
    private lateinit var tvJumlahIncome: TextView
    private lateinit var tvJumlahExpense: TextView
    private lateinit var tvPersenRasio: TextView
    private lateinit var tvKeteranganRasio: TextView
    private lateinit var barTerisi: View
    private lateinit var barSisa: View
    private lateinit var tvKosongTerbaru: TextView
    private lateinit var containerTerbaru: LinearLayout

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_dashboard, container, false)

        storage = DataStorage(requireContext())
        tvSaldo = view.findViewById(R.id.tvSaldo)
        tvRingkasanIncome = view.findViewById(R.id.tvRingkasanIncome)
        tvRingkasanExpense = view.findViewById(R.id.tvRingkasanExpense)
        tvJumlahIncome = view.findViewById(R.id.tvJumlahIncome)
        tvJumlahExpense = view.findViewById(R.id.tvJumlahExpense)
        tvPersenRasio = view.findViewById(R.id.tvPersenRasio)
        tvKeteranganRasio = view.findViewById(R.id.tvKeteranganRasio)
        barTerisi = view.findViewById(R.id.barTerisi)
        barSisa = view.findViewById(R.id.barSisa)
        tvKosongTerbaru = view.findViewById(R.id.tvKosongTerbaru)
        containerTerbaru = view.findViewById(R.id.containerTerbaru)

        val btnHeaderAction = view.findViewById<LinearLayout>(R.id.btnHeaderAction)
        val cardIncome = view.findViewById<LinearLayout>(R.id.cardIncome)
        val cardExpense = view.findViewById<LinearLayout>(R.id.cardExpense)
        val tvLihatSemua = view.findViewById<TextView>(R.id.tvLihatSemua)
        val btnTambahIncome = view.findViewById<Button>(R.id.btnTambahIncome)
        val btnTambahExpense = view.findViewById<Button>(R.id.btnTambahExpense)

        btnHeaderAction.setOnClickListener {
            (activity as? MainActivity)?.bukaTab("Kategori")
        }

        cardIncome.setOnClickListener {
            (activity as? MainActivity)?.bukaTab("Income")
        }

        cardExpense.setOnClickListener {
            (activity as? MainActivity)?.bukaTab("Expense")
        }

        tvLihatSemua.setOnClickListener {
            (activity as? MainActivity)?.bukaTab("Transaksi")
        }

        btnTambahIncome.setOnClickListener {
            bukaFormTambah("Income")
        }

        btnTambahExpense.setOnClickListener {
            bukaFormTambah("Expense")
        }

        return view
    }

    override fun onResume() {
        super.onResume()
        muatRingkasan()
    }

    private fun muatRingkasan() {
        val semuaTransaksi = storage.ambilTransaksi()
        val semuaKategori = storage.ambilKategori()
        var totalIncome = 0.0
        var totalExpense = 0.0
        var jumlahIncome = 0
        var jumlahExpense = 0

        for (transaksi in semuaTransaksi) {
            if (transaksi.jenis == "Income") {
                totalIncome += transaksi.jumlah
                jumlahIncome++
            } else {
                totalExpense += transaksi.jumlah
                jumlahExpense++
            }
        }

        val saldo = totalIncome - totalExpense
        storage.simpanTotal(totalIncome, totalExpense)

        tvSaldo.text = formatRupiah(saldo)
        tvRingkasanIncome.text = formatRupiah(totalIncome)
        tvRingkasanExpense.text = formatRupiah(totalExpense)
        tvJumlahIncome.text = "$jumlahIncome riwayat"
        tvJumlahExpense.text = "$jumlahExpense riwayat"

        perbaruiRasioPengeluaran(totalIncome, totalExpense)
        perbaruiTransaksiTerbaru(semuaTransaksi, semuaKategori)
    }

    private fun perbaruiRasioPengeluaran(totalIncome: Double, totalExpense: Double) {
        val persenBar: Float

        if (totalIncome <= 0.0 && totalExpense <= 0.0) {
            persenBar = 0f
            barTerisi.setBackgroundResource(R.drawable.bg_progress_fill_blue)
            tvPersenRasio.text = "0%"
            tvPersenRasio.setTextColor(Color.parseColor("#0D1B2A"))
            tvKeteranganRasio.text = "Belum ada transaksi"
        } else if (totalIncome <= 0.0) {
            persenBar = 100f
            barTerisi.setBackgroundResource(R.drawable.bg_progress_fill_red)
            tvPersenRasio.text = "100%"
            tvPersenRasio.setTextColor(Color.parseColor("#C62828"))
            tvKeteranganRasio.text = "Pengeluaran tanpa pemasukan"
        } else {
            val persenAsli = ((totalExpense / totalIncome) * 100.0).toInt()
            persenBar = if (persenAsli > 100) {
                100f
            } else if (persenAsli < 0) {
                0f
            } else {
                persenAsli.toFloat()
            }

            tvPersenRasio.text = "$persenAsli%"

            if (persenAsli <= 50) {
                barTerisi.setBackgroundResource(R.drawable.bg_progress_fill_green)
                tvPersenRasio.setTextColor(Color.parseColor("#2E7D32"))
                tvKeteranganRasio.text = "Keuangan sehat - pengeluaran $persenAsli% dari pemasukan"
            } else if (persenAsli <= 80) {
                barTerisi.setBackgroundResource(R.drawable.bg_progress_fill_blue)
                tvPersenRasio.setTextColor(Color.parseColor("#0D1B2A"))
                tvKeteranganRasio.text = "Terkendali - pengeluaran $persenAsli% dari pemasukan"
            } else {
                barTerisi.setBackgroundResource(R.drawable.bg_progress_fill_red)
                tvPersenRasio.setTextColor(Color.parseColor("#C62828"))
                tvKeteranganRasio.text = if (persenAsli > 100) {
                    "Waspada - pengeluaran melebihi pemasukan ($persenAsli%)"
                } else {
                    "Mendekati batas - pengeluaran $persenAsli% dari pemasukan"
                }
            }
        }

        val paramsTerisi = LinearLayout.LayoutParams(
            0,
            LinearLayout.LayoutParams.MATCH_PARENT,
            persenBar
        )
        val paramsSisa = LinearLayout.LayoutParams(
            0,
            LinearLayout.LayoutParams.MATCH_PARENT,
            100f - persenBar
        )
        barTerisi.layoutParams = paramsTerisi
        barSisa.layoutParams = paramsSisa
    }

    private fun perbaruiTransaksiTerbaru(
        semuaTransaksi: ArrayList<Transaksi>,
        semuaKategori: ArrayList<Kategori>
    ) {
        containerTerbaru.removeAllViews()

        if (semuaTransaksi.isEmpty()) {
            tvKosongTerbaru.visibility = View.VISIBLE
            containerTerbaru.visibility = View.GONE
            return
        }

        tvKosongTerbaru.visibility = View.GONE
        containerTerbaru.visibility = View.VISIBLE

        val terurut = semuaTransaksi.sortedWith(
            compareByDescending<Transaksi> { it.tanggal }.thenByDescending { it.id }
        )
        val jumlahTampil = if (terurut.size > 3) 3 else terurut.size
        val inflater = LayoutInflater.from(requireContext())
        val formatTanggal = SimpleDateFormat("dd MMM yyyy", Locale.forLanguageTag("id-ID"))

        for (index in 0 until jumlahTampil) {
            val transaksi = terurut[index]
            val itemView = inflater.inflate(R.layout.item_dashboard_terbaru, containerTerbaru, false)

            val bgIkon = itemView.findViewById<LinearLayout>(R.id.bgIkonItem)
            val ivIkon = itemView.findViewById<ImageView>(R.id.ivIkonItem)
            val tvJudul = itemView.findViewById<TextView>(R.id.tvJudulItem)
            val tvSub = itemView.findViewById<TextView>(R.id.tvSubItem)
            val tvNominal = itemView.findViewById<TextView>(R.id.tvNominalItem)

            var namaKategori = "Tanpa Kategori"
            for (kategori in semuaKategori) {
                if (kategori.id == transaksi.kategoriId) {
                    namaKategori = kategori.nama
                    break
                }
            }

            val tanggalTeks = formatTanggal.format(Date(transaksi.tanggal))
            tvJudul.text = namaKategori
            tvSub.text = if (transaksi.catatan.isNotEmpty()) {
                "$tanggalTeks - ${transaksi.catatan}"
            } else {
                "$tanggalTeks - ${transaksi.jenis}"
            }

            if (transaksi.jenis == "Income") {
                bgIkon.setBackgroundResource(R.drawable.bg_icon_income)
                ivIkon.setImageResource(R.drawable.ic_income)
                tvNominal.text = "+${formatRupiah(transaksi.jumlah)}"
                tvNominal.setTextColor(Color.parseColor("#2E7D32"))
            } else {
                bgIkon.setBackgroundResource(R.drawable.bg_icon_expense)
                ivIkon.setImageResource(R.drawable.ic_expense)
                tvNominal.text = "-${formatRupiah(transaksi.jumlah)}"
                tvNominal.setTextColor(Color.parseColor("#C62828"))
            }

            itemView.setOnClickListener {
                val intent = Intent(requireContext(), TransaksiFormActivity::class.java)
                intent.putExtra("mode", "ubah")
                intent.putExtra("jenis", transaksi.jenis)
                intent.putExtra("id", transaksi.id)
                startActivity(intent)
            }

            containerTerbaru.addView(itemView)
        }
    }

    private fun bukaFormTambah(jenis: String) {
        val semuaKategori = storage.ambilKategori()
        var adaKategori = false
        for (kategori in semuaKategori) {
            if (kategori.jenis == jenis) {
                adaKategori = true
                break
            }
        }

        if (!adaKategori) {
            Toast.makeText(
                requireContext(),
                "Buat kategori $jenis terlebih dahulu",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val intent = Intent(requireContext(), TransaksiFormActivity::class.java)
        intent.putExtra("mode", "tambah")
        intent.putExtra("jenis", jenis)
        startActivity(intent)
    }

    private fun formatRupiah(nilai: Double): String {
        val angka = nilai.toLong()
        return if (angka < 0) {
            "-Rp " + String.format(Locale.forLanguageTag("id-ID"), "%,d", -angka)
        } else {
            "Rp " + String.format(Locale.forLanguageTag("id-ID"), "%,d", angka)
        }
    }
}
