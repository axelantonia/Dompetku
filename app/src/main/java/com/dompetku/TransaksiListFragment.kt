package com.dompetku

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.dompetku.data.DataStorage
import com.dompetku.databinding.FragmentTransaksiListBinding

class TransaksiListFragment : Fragment() {

    private var _binding: FragmentTransaksiListBinding? = null
    private val binding get() = _binding!!

    private var jenis = "Income"
    private lateinit var storage: DataStorage
    private val _arTransaksi = ArrayList<Transaksi>()
    private val _arKategori = ArrayList<Kategori>()
    private lateinit var adapter: AdapterTransaksi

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
    ): View {
        _binding = FragmentTransaksiListBinding.inflate(inflater, container, false)
        jenis = arguments?.getString("jenis") ?: "Income"
        storage = DataStorage(requireContext())

        adapter = AdapterTransaksi(_arTransaksi, _arKategori)
        binding.rvTransaksi.layoutManager = LinearLayoutManager(requireContext())
        binding.rvTransaksi.adapter = adapter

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

        binding.btnTambah.setOnClickListener {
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
                    getString(R.string.buat_kategori_dulu),
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            val intent = Intent(requireContext(), TransaksiFormActivity::class.java)
            intent.putExtra("mode", "tambah")
            intent.putExtra("jenis", jenis)
            formLauncher.launch(intent)
        }

        return binding.root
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
        _arTransaksi.sortByDescending { it.tanggal }
        adapter.notifyDataSetChanged()

        perbaruiTampilanKosong()
    }

    private fun perbaruiTampilanKosong() {
        if (_arTransaksi.isEmpty()) {
            binding.kosong.visibility = View.VISIBLE
            binding.rvTransaksi.visibility = View.GONE
        } else {
            binding.kosong.visibility = View.GONE
            binding.rvTransaksi.visibility = View.VISIBLE
        }
    }

    private fun konfirmasiHapus(posisi: Int) {
        if (posisi < 0 || posisi >= _arTransaksi.size) return

        AlertDialog.Builder(requireContext())
            .setTitle(getString(R.string.judul_hapus_transaksi))
            .setMessage(getString(R.string.pesan_hapus_transaksi))
            .setPositiveButton(getString(R.string.hapus)) { _, _ ->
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
                perbaruiTampilanKosong()
            }
            .setNegativeButton(getString(R.string.batal), null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
