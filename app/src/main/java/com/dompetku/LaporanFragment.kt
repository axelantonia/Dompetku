package com.dompetku

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.dompetku.data.DataStorage
import java.util.Calendar
import java.util.Locale

class LaporanFragment : Fragment() {

    private lateinit var storage: DataStorage
    private val _arSemuaTransaksi = ArrayList<Transaksi>()
    private val _arTransaksiBulan = ArrayList<Transaksi>()
    private val _arKategori = ArrayList<Kategori>()
    private val _arTahun = ArrayList<String>()
    private val _daftarBulan = arrayListOf(
        "Januari", "Februari", "Maret", "April", "Mei", "Juni",
        "Juli", "Agustus", "September", "Oktober", "November", "Desember"
    )

    private lateinit var adapter: AdapterTransaksi
    private lateinit var adapterTahun: ArrayAdapter<String>

    private lateinit var tvPeriodeLaporan: TextView
    private lateinit var spBulan: Spinner
    private lateinit var spTahun: Spinner
    private lateinit var tvJumlahTransaksiBulan: TextView
    private lateinit var tvSaldoBulan: TextView
    private lateinit var tvTotalIncomeBulan: TextView
    private lateinit var tvTotalExpenseBulan: TextView
    private lateinit var tvPersenRasioBulan: TextView
    private lateinit var barTerisiBulan: View
    private lateinit var barSisaBulan: View
    private lateinit var tvKeteranganRasioBulan: TextView
    private lateinit var tvKosongLaporan: TextView
    private lateinit var rvLaporan: RecyclerView

    private var bulanTerpilih = Calendar.getInstance().get(Calendar.MONTH)
    private var tahunTerpilih = Calendar.getInstance().get(Calendar.YEAR)

    private val formLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            muatData()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_laporan, container, false)
        storage = DataStorage(requireContext())

        if (savedInstanceState != null) {
            bulanTerpilih = savedInstanceState.getInt("bulanTerpilih", bulanTerpilih)
            tahunTerpilih = savedInstanceState.getInt("tahunTerpilih", tahunTerpilih)
        }

        tvPeriodeLaporan = view.findViewById(R.id.tvPeriodeLaporan)
        spBulan = view.findViewById(R.id.spBulan)
        spTahun = view.findViewById(R.id.spTahun)
        tvJumlahTransaksiBulan = view.findViewById(R.id.tvJumlahTransaksiBulan)
        tvSaldoBulan = view.findViewById(R.id.tvSaldoBulan)
        tvTotalIncomeBulan = view.findViewById(R.id.tvTotalIncomeBulan)
        tvTotalExpenseBulan = view.findViewById(R.id.tvTotalExpenseBulan)
        tvPersenRasioBulan = view.findViewById(R.id.tvPersenRasioBulan)
        barTerisiBulan = view.findViewById(R.id.barTerisiBulan)
        barSisaBulan = view.findViewById(R.id.barSisaBulan)
        tvKeteranganRasioBulan = view.findViewById(R.id.tvKeteranganRasioBulan)
        tvKosongLaporan = view.findViewById(R.id.tvKosongLaporan)
        rvLaporan = view.findViewById(R.id.rvLaporan)

        val adapterBulan = buatAdapterSpinner(_daftarBulan)
        spBulan.adapter = adapterBulan
        spBulan.setSelection(bulanTerpilih)

        adapterTahun = buatAdapterSpinner(_arTahun)
        spTahun.adapter = adapterTahun

        adapter = AdapterTransaksi(_arTransaksiBulan, _arKategori)
        rvLaporan.layoutManager = LinearLayoutManager(requireContext())
        rvLaporan.adapter = adapter

        adapter.setOnItemClickCallback(object : AdapterTransaksi.OnItemClickCallback {
            override fun onItemClicked(data: Transaksi) {
                val intent = Intent(requireContext(), TransaksiFormActivity::class.java)
                intent.putExtra("mode", "ubah")
                intent.putExtra("jenis", data.jenis)
                intent.putExtra("id", data.id)
                formLauncher.launch(intent)
            }

            override fun delData(pos: Int) {
                konfirmasiHapus(pos)
            }
        })

        spBulan.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                bulanTerpilih = position
                hitungLaporanBulanan()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        spTahun.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                if (position >= 0 && position < _arTahun.size) {
                    tahunTerpilih = _arTahun[position].toIntOrNull() ?: tahunTerpilih
                    hitungLaporanBulanan()
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        return view
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt("bulanTerpilih", bulanTerpilih)
        outState.putInt("tahunTerpilih", tahunTerpilih)
    }

    override fun onResume() {
        super.onResume()
        muatData()
    }

    private fun muatData() {
        _arKategori.clear()
        _arKategori.addAll(storage.ambilKategori())

        _arSemuaTransaksi.clear()
        _arSemuaTransaksi.addAll(storage.ambilTransaksi())

        perbaruiDaftarTahun()
        hitungLaporanBulanan()
    }

    private fun perbaruiDaftarTahun() {
        val tahunSekarang = Calendar.getInstance().get(Calendar.YEAR)
        val kumpulanTahun = ArrayList<Int>()

        for (tahun in (tahunSekarang - 2)..(tahunSekarang + 1)) {
            kumpulanTahun.add(tahun)
        }

        val kalender = Calendar.getInstance()
        for (transaksi in _arSemuaTransaksi) {
            kalender.timeInMillis = transaksi.tanggal
            val tahunTransaksi = kalender.get(Calendar.YEAR)
            if (!kumpulanTahun.contains(tahunTransaksi)) {
                kumpulanTahun.add(tahunTransaksi)
            }
        }

        if (!kumpulanTahun.contains(tahunTerpilih)) {
            kumpulanTahun.add(tahunTerpilih)
        }

        kumpulanTahun.sortDescending()

        _arTahun.clear()
        for (tahun in kumpulanTahun) {
            _arTahun.add(tahun.toString())
        }
        adapterTahun.notifyDataSetChanged()

        val posisiTahun = _arTahun.indexOf(tahunTerpilih.toString())
        if (posisiTahun >= 0) {
            spTahun.setSelection(posisiTahun)
        }
    }

    private fun hitungLaporanBulanan() {
        var totalIncome = 0.0
        var totalExpense = 0.0
        val kalender = Calendar.getInstance()

        _arTransaksiBulan.clear()
        for (transaksi in _arSemuaTransaksi) {
            kalender.timeInMillis = transaksi.tanggal
            val bulan = kalender.get(Calendar.MONTH)
            val tahun = kalender.get(Calendar.YEAR)

            if (bulan == bulanTerpilih && tahun == tahunTerpilih) {
                _arTransaksiBulan.add(transaksi)
                if (transaksi.jenis == "Income") {
                    totalIncome += transaksi.jumlah
                } else {
                    totalExpense += transaksi.jumlah
                }
            }
        }

        _arTransaksiBulan.sortWith(
            compareByDescending<Transaksi> { it.tanggal }.thenByDescending { it.id }
        )

        val saldo = totalIncome - totalExpense
        val namaBulan = _daftarBulan[bulanTerpilih]

        tvPeriodeLaporan.text = "Periode $namaBulan $tahunTerpilih"
        tvJumlahTransaksiBulan.text = "${_arTransaksiBulan.size} transaksi"
        tvSaldoBulan.text = formatRupiah(saldo)
        if (saldo < 0) {
            tvSaldoBulan.setTextColor(Color.parseColor("#C62828"))
        } else {
            tvSaldoBulan.setTextColor(Color.parseColor("#0D1B2A"))
        }

        tvTotalIncomeBulan.text = formatRupiah(totalIncome)
        tvTotalExpenseBulan.text = formatRupiah(totalExpense)

        perbaruiRasioPengeluaran(totalIncome, totalExpense)
        adapter.notifyDataSetChanged()

        if (_arTransaksiBulan.isEmpty()) {
            tvKosongLaporan.text = "Belum ada transaksi pada $namaBulan $tahunTerpilih"
            tvKosongLaporan.visibility = View.VISIBLE
            rvLaporan.visibility = View.GONE
        } else {
            tvKosongLaporan.visibility = View.GONE
            rvLaporan.visibility = View.VISIBLE
        }
    }

    private fun perbaruiRasioPengeluaran(totalIncome: Double, totalExpense: Double) {
        val persenBar: Float

        if (totalIncome <= 0.0 && totalExpense <= 0.0) {
            persenBar = 0f
            barTerisiBulan.setBackgroundResource(R.drawable.bg_progress_fill_blue)
            tvPersenRasioBulan.text = "0%"
            tvPersenRasioBulan.setTextColor(Color.parseColor("#0D1B2A"))
            tvKeteranganRasioBulan.text = "Belum ada transaksi pada bulan ini"
        } else if (totalIncome <= 0.0) {
            persenBar = 100f
            barTerisiBulan.setBackgroundResource(R.drawable.bg_progress_fill_red)
            tvPersenRasioBulan.text = "100%"
            tvPersenRasioBulan.setTextColor(Color.parseColor("#C62828"))
            tvKeteranganRasioBulan.text = "Pengeluaran tanpa pemasukan pada bulan ini"
        } else {
            val persenAsli = ((totalExpense / totalIncome) * 100.0).toInt()
            persenBar = if (persenAsli > 100) {
                100f
            } else if (persenAsli < 0) {
                0f
            } else {
                persenAsli.toFloat()
            }

            tvPersenRasioBulan.text = "$persenAsli%"

            if (persenAsli <= 50) {
                barTerisiBulan.setBackgroundResource(R.drawable.bg_progress_fill_green)
                tvPersenRasioBulan.setTextColor(Color.parseColor("#2E7D32"))
                tvKeteranganRasioBulan.text = "Keuangan sehat - pengeluaran $persenAsli% dari pemasukan"
            } else if (persenAsli <= 80) {
                barTerisiBulan.setBackgroundResource(R.drawable.bg_progress_fill_blue)
                tvPersenRasioBulan.setTextColor(Color.parseColor("#0D1B2A"))
                tvKeteranganRasioBulan.text = "Terkendali - pengeluaran $persenAsli% dari pemasukan"
            } else {
                barTerisiBulan.setBackgroundResource(R.drawable.bg_progress_fill_red)
                tvPersenRasioBulan.setTextColor(Color.parseColor("#C62828"))
                tvKeteranganRasioBulan.text = if (persenAsli > 100) {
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
        barTerisiBulan.layoutParams = paramsTerisi
        barSisaBulan.layoutParams = paramsSisa
    }

    private fun konfirmasiHapus(posisi: Int) {
        if (posisi < 0 || posisi >= _arTransaksiBulan.size) return

        AlertDialog.Builder(requireContext())
            .setTitle("Hapus Transaksi")
            .setMessage("Yakin ingin menghapus transaksi ini?")
            .setPositiveButton("Hapus") { _, _ ->
                val dataHapus = _arTransaksiBulan[posisi]
                val semuaTransaksi = storage.ambilTransaksi()
                var indexSemua = -1
                for (index in 0 until semuaTransaksi.size) {
                    if (semuaTransaksi[index].id == dataHapus.id) {
                        indexSemua = index
                        break
                    }
                }
                if (indexSemua != -1) {
                    semuaTransaksi.removeAt(indexSemua)
                    storage.simpanTransaksi(semuaTransaksi)
                }
                muatData()
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun buatAdapterSpinner(items: List<String>): ArrayAdapter<String> {
        val adapterSpinner = object : ArrayAdapter<String>(
            requireContext(),
            android.R.layout.simple_spinner_item,
            items
        ) {
            override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                val itemView = super.getView(position, convertView, parent)
                val textView = itemView.findViewById<TextView>(android.R.id.text1)
                textView.setTextColor(Color.parseColor("#0D1B2A"))
                textView.textSize = 14f
                return itemView
            }

            override fun getDropDownView(position: Int, convertView: View?, parent: ViewGroup): View {
                val itemView = super.getDropDownView(position, convertView, parent)
                val textView = itemView.findViewById<TextView>(android.R.id.text1)
                textView.setTextColor(Color.parseColor("#0D1B2A"))
                textView.textSize = 14f
                itemView.setBackgroundColor(Color.parseColor("#FFFFFF"))
                return itemView
            }
        }
        adapterSpinner.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        return adapterSpinner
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
