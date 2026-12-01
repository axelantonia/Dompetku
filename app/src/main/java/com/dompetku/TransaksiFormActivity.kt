package com.dompetku

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.dompetku.data.DataStorage
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class TransaksiFormActivity : AppCompatActivity() {

    private lateinit var storage: DataStorage
    private lateinit var judulForm: TextView
    private lateinit var subJudulForm: TextView
    private lateinit var spKategori: Spinner
    private lateinit var etNominal: EditText
    private lateinit var btnTanggal: Button
    private lateinit var etCatatan: EditText
    private lateinit var btnSimpan: Button
    private lateinit var btnHapus: Button
    private lateinit var btnKembali: LinearLayout

    private val _arKategoriJenis = ArrayList<Kategori>()
    private val _arNamaKategori = ArrayList<String>()

    private var mode = "tambah"
    private var jenis = "Income"
    private var transaksiId = -1
    private var tanggalTerpilih = System.currentTimeMillis()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_transaksi_form)

        val mainLayout = findViewById<View>(R.id.main)
        ViewCompat.setOnApplyWindowInsetsListener(mainLayout) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        storage = DataStorage(this)
        judulForm = findViewById(R.id.judulForm)
        subJudulForm = findViewById(R.id.subJudulForm)
        spKategori = findViewById(R.id.spKategori)
        etNominal = findViewById(R.id.etNominal)
        btnTanggal = findViewById(R.id.btnTanggal)
        etCatatan = findViewById(R.id.etCatatan)
        btnSimpan = findViewById(R.id.btnSimpan)
        btnHapus = findViewById(R.id.btnHapus)
        btnKembali = findViewById(R.id.btnKembali)

        mode = intent.getStringExtra("mode") ?: "tambah"
        jenis = intent.getStringExtra("jenis") ?: "Income"
        transaksiId = intent.getIntExtra("id", -1)

        if (savedInstanceState != null) {
            tanggalTerpilih = savedInstanceState.getLong("tanggalTerpilih", System.currentTimeMillis())
        }

        val semuaKategori = storage.ambilKategori()
        _arKategoriJenis.clear()
        _arNamaKategori.clear()
        for (kategori in semuaKategori) {
            if (kategori.jenis == jenis) {
                _arKategoriJenis.add(kategori)
                _arNamaKategori.add(kategori.nama)
            }
        }

        val adapterSpinner = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            _arNamaKategori
        )
        adapterSpinner.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spKategori.adapter = adapterSpinner

        if (mode == "ubah") {
            judulForm.text = "Ubah $jenis"
            subJudulForm.text = "Perbarui atau hapus data $jenis"
            btnHapus.visibility = View.VISIBLE

            val semuaTransaksi = storage.ambilTransaksi()
            var dataLama: Transaksi? = null
            for (transaksi in semuaTransaksi) {
                if (transaksi.id == transaksiId) {
                    dataLama = transaksi
                    break
                }
            }

            if (dataLama == null) {
                Toast.makeText(this, "Data tidak ditemukan", Toast.LENGTH_SHORT).show()
                finish()
                return
            }

            if (savedInstanceState == null) {
                val nominalTeks = if (dataLama.jumlah % 1.0 == 0.0) {
                    dataLama.jumlah.toLong().toString()
                } else {
                    dataLama.jumlah.toString()
                }
                etNominal.setText(nominalTeks)
                etCatatan.setText(dataLama.catatan)
                tanggalTerpilih = dataLama.tanggal

                for (index in 0 until _arKategoriJenis.size) {
                    if (_arKategoriJenis[index].id == dataLama.kategoriId) {
                        spKategori.setSelection(index)
                        break
                    }
                }
            }
        } else {
            judulForm.text = "Tambah $jenis"
            subJudulForm.text = "Catat data $jenis baru"
            btnHapus.visibility = View.GONE
        }

        perbaruiTeksTanggal()

        btnKembali.setOnClickListener {
            finish()
        }

        btnTanggal.setOnClickListener {
            bukaDatePicker()
        }

        btnSimpan.setOnClickListener {
            simpanData()
        }

        btnHapus.setOnClickListener {
            konfirmasiHapus()
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putLong("tanggalTerpilih", tanggalTerpilih)
    }

    private fun perbaruiTeksTanggal() {
        val formatTanggal = SimpleDateFormat(
            "dd MMM yyyy",
            Locale.forLanguageTag("id-ID")
        ).format(Date(tanggalTerpilih))
        btnTanggal.text = formatTanggal
    }

    private fun bukaDatePicker() {
        val kalender = Calendar.getInstance()
        kalender.timeInMillis = tanggalTerpilih

        DatePickerDialog(
            this,
            { _, tahun, bulan, hari ->
                val kalenderBaru = Calendar.getInstance()
                kalenderBaru.set(tahun, bulan, hari, 0, 0, 0)
                kalenderBaru.set(Calendar.MILLISECOND, 0)
                tanggalTerpilih = kalenderBaru.timeInMillis
                perbaruiTeksTanggal()
            },
            kalender.get(Calendar.YEAR),
            kalender.get(Calendar.MONTH),
            kalender.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun simpanData() {
        val posisiKategori = spKategori.selectedItemPosition
        if (_arKategoriJenis.isEmpty() || posisiKategori < 0 || posisiKategori >= _arKategoriJenis.size) {
            Toast.makeText(
                this,
                "Kategori belum terpilih",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val teksNominal = etNominal.text.toString().trim()
        if (teksNominal.isEmpty()) {
            Toast.makeText(
                this,
                "Nominal tidak boleh kosong",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val jumlah = teksNominal.toDoubleOrNull()
        if (jumlah == null || jumlah <= 0.0) {
            Toast.makeText(
                this,
                "Nominal harus lebih dari 0",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val catatan = etCatatan.text.toString().trim()
        val kategoriId = _arKategoriJenis[posisiKategori].id
        val daftarTransaksi = storage.ambilTransaksi()

        if (mode == "ubah") {
            var indexUbah = -1
            for (index in 0 until daftarTransaksi.size) {
                if (daftarTransaksi[index].id == transaksiId) {
                    indexUbah = index
                    break
                }
            }
            if (indexUbah != -1) {
                daftarTransaksi[indexUbah] = Transaksi(
                    transaksiId,
                    jenis,
                    jumlah,
                    kategoriId,
                    catatan,
                    tanggalTerpilih
                )
            }
        } else {
            val baru = Transaksi(
                storage.buatId(),
                jenis,
                jumlah,
                kategoriId,
                catatan,
                tanggalTerpilih
            )
            daftarTransaksi.add(baru)
        }

        storage.simpanTransaksi(daftarTransaksi)
        setResult(RESULT_OK)
        finish()
    }

    private fun konfirmasiHapus() {
        AlertDialog.Builder(this)
            .setTitle("Hapus Transaksi")
            .setMessage("Yakin ingin menghapus transaksi ini?")
            .setPositiveButton("Hapus") { _, _ ->
                val daftarTransaksi = storage.ambilTransaksi()
                var indexHapus = -1
                for (index in 0 until daftarTransaksi.size) {
                    if (daftarTransaksi[index].id == transaksiId) {
                        indexHapus = index
                        break
                    }
                }
                if (indexHapus != -1) {
                    daftarTransaksi.removeAt(indexHapus)
                    storage.simpanTransaksi(daftarTransaksi)
                }
                setResult(RESULT_OK)
                finish()
            }
            .setNegativeButton("Batal", null)
            .show()
    }
}
