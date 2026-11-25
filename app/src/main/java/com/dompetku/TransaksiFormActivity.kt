package com.dompetku

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.dompetku.data.DataStorage
import com.dompetku.databinding.ActivityTransaksiFormBinding
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class TransaksiFormActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTransaksiFormBinding
    private lateinit var storage: DataStorage
    private val _arKategoriJenis = ArrayList<Kategori>()
    private val _arNamaKategori = ArrayList<String>()

    private var mode = "tambah"
    private var jenis = "Income"
    private var transaksiId = -1
    private var tanggalTerpilih = System.currentTimeMillis()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityTransaksiFormBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        storage = DataStorage(this)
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
        binding.spKategori.adapter = adapterSpinner

        if (mode == "ubah") {
            binding.judulForm.text = getString(R.string.judul_ubah_transaksi, jenis)
            binding.btnHapus.visibility = View.VISIBLE

            val semuaTransaksi = storage.ambilTransaksi()
            var dataLama: Transaksi? = null
            for (transaksi in semuaTransaksi) {
                if (transaksi.id == transaksiId) {
                    dataLama = transaksi
                    break
                }
            }

            if (dataLama == null) {
                Toast.makeText(this, getString(R.string.err_data_tidak_ditemukan), Toast.LENGTH_SHORT).show()
                finish()
                return
            }

            if (savedInstanceState == null) {
                val nominalTeks = if (dataLama.jumlah % 1.0 == 0.0) {
                    dataLama.jumlah.toLong().toString()
                } else {
                    dataLama.jumlah.toString()
                }
                binding.etNominal.setText(nominalTeks)
                binding.etCatatan.setText(dataLama.catatan)
                tanggalTerpilih = dataLama.tanggal

                for (index in 0 until _arKategoriJenis.size) {
                    if (_arKategoriJenis[index].id == dataLama.kategoriId) {
                        binding.spKategori.setSelection(index)
                        break
                    }
                }
            }
        } else {
            binding.judulForm.text = getString(R.string.judul_tambah_transaksi, jenis)
            binding.btnHapus.visibility = View.GONE
        }

        perbaruiTeksTanggal()

        binding.btnTanggal.setOnClickListener {
            bukaDatePicker()
        }

        binding.btnSimpan.setOnClickListener {
            simpanData()
        }

        binding.btnHapus.setOnClickListener {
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
        binding.btnTanggal.text = formatTanggal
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
        val posisiKategori = binding.spKategori.selectedItemPosition
        if (_arKategoriJenis.isEmpty() || posisiKategori < 0 || posisiKategori >= _arKategoriJenis.size) {
            Toast.makeText(
                this,
                getString(R.string.err_kategori_belum_dipilih),
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val teksNominal = binding.etNominal.text.toString().trim()
        if (teksNominal.isEmpty()) {
            Toast.makeText(
                this,
                getString(R.string.err_nominal_kosong),
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val jumlah = teksNominal.toDoubleOrNull()
        if (jumlah == null || jumlah <= 0.0) {
            Toast.makeText(
                this,
                getString(R.string.err_nominal_nol),
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val catatan = binding.etCatatan.text.toString().trim()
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
            .setTitle(getString(R.string.judul_hapus_transaksi))
            .setMessage(getString(R.string.pesan_hapus_transaksi))
            .setPositiveButton(getString(R.string.hapus)) { _, _ ->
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
            .setNegativeButton(getString(R.string.batal), null)
            .show()
    }
}
