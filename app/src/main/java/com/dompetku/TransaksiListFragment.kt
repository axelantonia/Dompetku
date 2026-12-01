package com.dompetku

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.dompetku.data.DataStorage
import java.util.Locale

class TransaksiListFragment : Fragment() {

    private var jenis = "Income"
    private lateinit var storage: DataStorage
    private val _arSemuaData = ArrayList<Transaksi>()
    private val _arTransaksi = ArrayList<Transaksi>()
    private val _arKategori = ArrayList<Kategori>()
    private val _arKategoriFilter = ArrayList<Kategori>()
    private val _arNamaKategoriFilter = ArrayList<String>()
    private lateinit var adapter: AdapterTransaksi
    private lateinit var adapterKategoriFilter: ArrayAdapter<String>

    private lateinit var tvJudulHalaman: TextView
    private lateinit var tvTotal: TextView
    private lateinit var etCari: EditText
    private lateinit var btnHapusCari: ImageView
    private lateinit var boxFilterJenis: LinearLayout
    private lateinit var spFilterJenis: Spinner
    private lateinit var spFilterKategori: Spinner
    private lateinit var spSort: Spinner
    private lateinit var btnTambah: Button
    private lateinit var tvKosong: TextView
    private lateinit var rvTransaksi: RecyclerView

    private val formLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            muatData()
        }
    }

    companion object {
        fun newInstance(jenis: String): TransaksiListFragment {
            val fragment = TransaksiListFragment()
            val bundle = Bundle()
            bundle.putString("jenis", jenis)
            fragment.arguments = bundle
            return fragment
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_transaksi_list, container, false)
        jenis = arguments?.getString("jenis") ?: "Income"
        storage = DataStorage(requireContext())

        tvJudulHalaman = view.findViewById(R.id.tvJudulHalaman)
        tvTotal = view.findViewById(R.id.total)
        etCari = view.findViewById(R.id.etCari)
        btnHapusCari = view.findViewById(R.id.btnHapusCari)
        boxFilterJenis = view.findViewById(R.id.boxFilterJenis)
        spFilterJenis = view.findViewById(R.id.spFilterJenis)
        spFilterKategori = view.findViewById(R.id.spFilterKategori)
        spSort = view.findViewById(R.id.spSort)
        btnTambah = view.findViewById(R.id.btnTambah)
        tvKosong = view.findViewById(R.id.kosong)
        rvTransaksi = view.findViewById(R.id.rvTransaksi)

        if (jenis == "Semua") {
            tvJudulHalaman.text = "Semua Transaksi"
            btnTambah.text = "+ Tambah"
            boxFilterJenis.visibility = View.VISIBLE
        } else {
            tvJudulHalaman.text = "Riwayat $jenis"
            btnTambah.text = "+ $jenis"
            boxFilterJenis.visibility = View.GONE
        }

        val adapterJenis = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            arrayListOf("Semua Jenis", "Income", "Expense")
        )
        adapterJenis.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spFilterJenis.adapter = adapterJenis

        adapterKategoriFilter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            _arNamaKategoriFilter
        )
        adapterKategoriFilter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spFilterKategori.adapter = adapterKategoriFilter

        val adapterSort = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            arrayListOf("Terbaru", "Terlama", "Nominal Terbesar", "Nominal Terkecil")
        )
        adapterSort.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spSort.adapter = adapterSort

        adapter = AdapterTransaksi(_arTransaksi, _arKategori)
        rvTransaksi.layoutManager = LinearLayoutManager(requireContext())
        rvTransaksi.adapter = adapter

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

        etCari.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                btnHapusCari.visibility = if (s.isNullOrEmpty()) View.GONE else View.VISIBLE
                terapkanFilterDanSort()
            }

            override fun afterTextChanged(s: Editable?) {}
        })

        btnHapusCari.setOnClickListener {
            etCari.setText("")
        }

        spFilterJenis.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                perbaruiDaftarKategoriFilter()
                terapkanFilterDanSort()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        spFilterKategori.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                terapkanFilterDanSort()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        spSort.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                terapkanFilterDanSort()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        btnTambah.setOnClickListener {
            if (jenis == "Semua") {
                tampilPilihJenisTambah()
            } else {
                bukaFormTambah(jenis)
            }
        }

        return view
    }

    override fun onResume() {
        super.onResume()
        muatData()
    }

    private fun muatData() {
        _arKategori.clear()
        _arKategori.addAll(storage.ambilKategori())

        val semuaTransaksi = storage.ambilTransaksi()
        _arSemuaData.clear()
        for (transaksi in semuaTransaksi) {
            if (jenis == "Semua" || transaksi.jenis == jenis) {
                _arSemuaData.add(transaksi)
            }
        }

        perbaruiDaftarKategoriFilter()
        terapkanFilterDanSort()
    }

    private fun perbaruiDaftarKategoriFilter() {
        val jenisTerpilih = if (jenis == "Semua") {
            when (spFilterJenis.selectedItemPosition) {
                1 -> "Income"
                2 -> "Expense"
                else -> "Semua"
            }
        } else {
            jenis
        }

        val idSebelumnya = if (spFilterKategori.selectedItemPosition > 0 &&
            spFilterKategori.selectedItemPosition - 1 < _arKategoriFilter.size
        ) {
            _arKategoriFilter[spFilterKategori.selectedItemPosition - 1].id
        } else {
            -1
        }

        _arKategoriFilter.clear()
        _arNamaKategoriFilter.clear()
        _arNamaKategoriFilter.add("Semua Kategori")

        var posisiBaru = 0
        for (kategori in _arKategori) {
            if (jenisTerpilih == "Semua" || kategori.jenis == jenisTerpilih) {
                _arKategoriFilter.add(kategori)
                val label = if (jenisTerpilih == "Semua") {
                    "${kategori.nama} (${kategori.jenis})"
                } else {
                    kategori.nama
                }
                _arNamaKategoriFilter.add(label)
                if (kategori.id == idSebelumnya) {
                    posisiBaru = _arKategoriFilter.size
                }
            }
        }

        adapterKategoriFilter.notifyDataSetChanged()
        spFilterKategori.setSelection(posisiBaru)
    }

    private fun terapkanFilterDanSort() {
        val kataKunci = etCari.text.toString().trim().lowercase(Locale.getDefault())
        val filterJenis = if (jenis == "Semua") {
            when (spFilterJenis.selectedItemPosition) {
                1 -> "Income"
                2 -> "Expense"
                else -> "Semua"
            }
        } else {
            jenis
        }

        val posKategori = spFilterKategori.selectedItemPosition
        val idKategoriTerpilih = if (posKategori > 0 && posKategori - 1 < _arKategoriFilter.size) {
            _arKategoriFilter[posKategori - 1].id
        } else {
            -1
        }

        _arTransaksi.clear()
        for (transaksi in _arSemuaData) {
            if (filterJenis != "Semua" && transaksi.jenis != filterJenis) {
                continue
            }
            if (idKategoriTerpilih != -1 && transaksi.kategoriId != idKategoriTerpilih) {
                continue
            }
            if (kataKunci.isNotEmpty()) {
                var namaKategori = ""
                for (kategori in _arKategori) {
                    if (kategori.id == transaksi.kategoriId) {
                        namaKategori = kategori.nama
                        break
                    }
                }
                val cocokCatatan = transaksi.catatan.lowercase(Locale.getDefault()).contains(kataKunci)
                val cocokKategori = namaKategori.lowercase(Locale.getDefault()).contains(kataKunci)
                val cocokJenis = transaksi.jenis.lowercase(Locale.getDefault()).contains(kataKunci)
                if (!cocokCatatan && !cocokKategori && !cocokJenis) {
                    continue
                }
            }
            _arTransaksi.add(transaksi)
        }

        when (spSort.selectedItemPosition) {
            1 -> _arTransaksi.sortWith(compareBy<Transaksi> { it.tanggal }.thenBy { it.id })
            2 -> _arTransaksi.sortWith(compareByDescending<Transaksi> { it.jumlah }.thenByDescending { it.tanggal })
            3 -> _arTransaksi.sortWith(compareBy<Transaksi> { it.jumlah }.thenByDescending { it.tanggal })
            else -> _arTransaksi.sortWith(compareByDescending<Transaksi> { it.tanggal }.thenByDescending { it.id })
        }

        adapter.notifyDataSetChanged()
        perbaruiRingkasanHeader()
        perbaruiTampilanKosong()
    }

    private fun tampilPilihJenisTambah() {
        val pilihan = arrayOf("Income", "Expense")
        AlertDialog.Builder(requireContext())
            .setTitle("Pilih Jenis Transaksi")
            .setItems(pilihan) { _, which ->
                bukaFormTambah(pilihan[which])
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun bukaFormTambah(jenisTambah: String) {
        _arKategori.clear()
        _arKategori.addAll(storage.ambilKategori())

        var adaKategori = false
        for (kategori in _arKategori) {
            if (kategori.jenis == jenisTambah) {
                adaKategori = true
                break
            }
        }

        if (!adaKategori) {
            Toast.makeText(
                requireContext(),
                "Buat kategori $jenisTambah dulu",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val intent = Intent(requireContext(), TransaksiFormActivity::class.java)
        intent.putExtra("mode", "tambah")
        intent.putExtra("jenis", jenisTambah)
        formLauncher.launch(intent)
    }

    private fun perbaruiRingkasanHeader() {
        if (jenis == "Semua") {
            var totalIncome = 0.0
            var totalExpense = 0.0
            for (transaksi in _arTransaksi) {
                if (transaksi.jenis == "Income") {
                    totalIncome += transaksi.jumlah
                } else {
                    totalExpense += transaksi.jumlah
                }
            }
            tvTotal.text = "Masuk ${formatRupiah(totalIncome)} | Keluar ${formatRupiah(totalExpense)} (${_arTransaksi.size})"
        } else {
            var totalNominal = 0.0
            for (transaksi in _arTransaksi) {
                totalNominal += transaksi.jumlah
            }
            tvTotal.text = "Total ${formatRupiah(totalNominal)} - ${_arTransaksi.size} transaksi"
        }
    }

    private fun perbaruiTampilanKosong() {
        if (_arTransaksi.isEmpty()) {
            tvKosong.text = if (_arSemuaData.isEmpty()) {
                "Belum ada data transaksi"
            } else {
                "Tidak ada transaksi yang cocok"
            }
            tvKosong.visibility = View.VISIBLE
            rvTransaksi.visibility = View.GONE
        } else {
            tvKosong.visibility = View.GONE
            rvTransaksi.visibility = View.VISIBLE
        }
    }

    private fun konfirmasiHapus(posisi: Int) {
        if (posisi < 0 || posisi >= _arTransaksi.size) return

        AlertDialog.Builder(requireContext())
            .setTitle("Hapus Transaksi")
            .setMessage("Yakin ingin menghapus transaksi ini?")
            .setPositiveButton("Hapus") { _, _ ->
                val dataHapus = _arTransaksi[posisi]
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

                var indexLocal = -1
                for (index in 0 until _arSemuaData.size) {
                    if (_arSemuaData[index].id == dataHapus.id) {
                        indexLocal = index
                        break
                    }
                }
                if (indexLocal != -1) {
                    _arSemuaData.removeAt(indexLocal)
                }

                _arTransaksi.removeAt(posisi)
                adapter.notifyItemRemoved(posisi)
                adapter.notifyItemRangeChanged(posisi, _arTransaksi.size)
                perbaruiRingkasanHeader()
                perbaruiTampilanKosong()
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun formatRupiah(nilai: Double): String {
        return "Rp " + String.format(
            Locale.forLanguageTag("id-ID"),
            "%,d",
            nilai.toLong()
        )
    }
}
