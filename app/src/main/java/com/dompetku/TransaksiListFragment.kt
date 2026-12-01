package com.dompetku

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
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
    private val _arTransaksi = ArrayList<Transaksi>()
    private val _arKategori = ArrayList<Kategori>()
    private lateinit var adapter: AdapterTransaksi

    private lateinit var tvJudulHalaman: TextView
    private lateinit var tvTotal: TextView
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
        btnTambah = view.findViewById(R.id.btnTambah)
        tvKosong = view.findViewById(R.id.kosong)
        rvTransaksi = view.findViewById(R.id.rvTransaksi)

        tvJudulHalaman.text = "Riwayat $jenis"
        btnTambah.text = "+ Tambah $jenis"

        adapter = AdapterTransaksi(_arTransaksi, _arKategori)
        rvTransaksi.layoutManager = LinearLayoutManager(requireContext())
        rvTransaksi.adapter = adapter

        adapter.setOnItemClickCallback(object : AdapterTransaksi.OnItemClickCallback {
            override fun onItemClicked(data: Transaksi) {
                val intent = Intent(requireContext(), TransaksiFormActivity::class.java)
                intent.putExtra("mode", "ubah")
                intent.putExtra("jenis", jenis)
                intent.putExtra("id", data.id)
                formLauncher.launch(intent)
            }

            override fun delData(pos: Int) {
                konfirmasiHapus(pos)
            }
        })

        btnTambah.setOnClickListener {
            _arKategori.clear()
            _arKategori.addAll(storage.ambilKategori())

            var adaKategori = false
            for (kategori in _arKategori) {
                if (kategori.jenis == jenis) {
                    adaKategori = true
                    break
                }
            }

            if (!adaKategori) {
                Toast.makeText(
                    requireContext(),
                    "Buat kategori $jenis dulu",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            val intent = Intent(requireContext(), TransaksiFormActivity::class.java)
            intent.putExtra("mode", "tambah")
            intent.putExtra("jenis", jenis)
            formLauncher.launch(intent)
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
        _arTransaksi.clear()
        for (transaksi in semuaTransaksi) {
            if (transaksi.jenis == jenis) {
                _arTransaksi.add(transaksi)
            }
        }
        _arTransaksi.sortWith(
            compareByDescending<Transaksi> { it.tanggal }.thenByDescending { it.id }
        )
        adapter.notifyDataSetChanged()

        perbaruiRingkasanHeader()
        perbaruiTampilanKosong()
    }

    private fun perbaruiRingkasanHeader() {
        var totalNominal = 0.0
        for (transaksi in _arTransaksi) {
            totalNominal += transaksi.jumlah
        }
        val formatRupiah = "Rp " + String.format(
            Locale.forLanguageTag("id-ID"),
            "%,d",
            totalNominal.toLong()
        )
        tvTotal.text = "Total $formatRupiah - ${_arTransaksi.size} transaksi"
    }

    private fun perbaruiTampilanKosong() {
        if (_arTransaksi.isEmpty()) {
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

                _arTransaksi.removeAt(posisi)
                adapter.notifyItemRemoved(posisi)
                adapter.notifyItemRangeChanged(posisi, _arTransaksi.size)
                perbaruiRingkasanHeader()
                perbaruiTampilanKosong()
            }
            .setNegativeButton("Batal", null)
            .show()
    }
}
