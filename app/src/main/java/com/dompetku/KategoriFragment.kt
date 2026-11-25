package com.dompetku

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import com.dompetku.data.DataStorage
import com.dompetku.databinding.FragmentKategoriBinding

class KategoriFragment : Fragment() {

    private var _binding: FragmentKategoriBinding? = null
    private val binding get() = _binding!!

    private lateinit var storage: DataStorage
    private val _arKategori = ArrayList<Kategori>()
    private val _arTeks = ArrayList<String>()
    private lateinit var adapter: ArrayAdapter<String>

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentKategoriBinding.inflate(inflater, container, false)
        storage = DataStorage(requireContext())

        adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_list_item_1,
            _arTeks
        )
        binding.lvKategori.adapter = adapter

        binding.btnTambahKategori.setOnClickListener {
            tampilDialogKategori(null, -1)
        }

        binding.lvKategori.setOnItemClickListener { _, _, position, _ ->
            tampilDialogKategori(_arKategori[position], position)
        }

        binding.lvKategori.setOnItemLongClickListener { _, _, position, _ ->
            konfirmasiHapus(_arKategori[position], position)
            true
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

        _arTeks.clear()
        for (kategori in _arKategori) {
            _arTeks.add("${kategori.nama} (${kategori.jenis})")
        }
        adapter.notifyDataSetChanged()

        if (_arKategori.isEmpty()) {
            binding.tvKosongKategori.visibility = View.VISIBLE
            binding.lvKategori.visibility = View.GONE
        } else {
            binding.tvKosongKategori.visibility = View.GONE
            binding.lvKategori.visibility = View.VISIBLE
        }
    }

    private fun tampilDialogKategori(kategoriLama: Kategori?, posisi: Int) {
        val layoutDialog = LinearLayout(requireContext())
        layoutDialog.orientation = LinearLayout.VERTICAL
        val paddingPx = (16 * resources.displayMetrics.density).toInt()
        layoutDialog.setPadding(paddingPx, paddingPx, paddingPx, paddingPx)

        val etNama = EditText(requireContext())
        etNama.hint = getString(R.string.hint_nama_kategori)

        val rgJenis = RadioGroup(requireContext())
        rgJenis.orientation = RadioGroup.HORIZONTAL

        val rbIncome = RadioButton(requireContext())
        rbIncome.id = View.generateViewId()
        rbIncome.text = getString(R.string.tab_income)

        val rbExpense = RadioButton(requireContext())
        rbExpense.id = View.generateViewId()
        rbExpense.text = getString(R.string.tab_expense)

        rgJenis.addView(rbIncome)
        rgJenis.addView(rbExpense)

        layoutDialog.addView(etNama)
        layoutDialog.addView(rgJenis)

        if (kategoriLama == null) {
            rbIncome.isChecked = true
        } else {
            etNama.setText(kategoriLama.nama)
            if (kategoriLama.jenis == "Expense") {
                rbExpense.isChecked = true
            } else {
                rbIncome.isChecked = true
            }
        }

        val judul = if (kategoriLama == null) {
            getString(R.string.judul_tambah_kategori)
        } else {
            getString(R.string.judul_ubah_kategori)
        }

        AlertDialog.Builder(requireContext())
            .setTitle(judul)
            .setView(layoutDialog)
            .setPositiveButton(getString(R.string.simpan)) { _, _ ->
                val namaBaru = etNama.text.toString().trim()
                val jenisBaru = if (rbExpense.isChecked) "Expense" else "Income"

                if (namaBaru.isEmpty()) {
                    Toast.makeText(
                        requireContext(),
                        getString(R.string.err_nama_kategori_kosong),
                        Toast.LENGTH_SHORT
                    ).show()
                    return@setPositiveButton
                }

                if (kategoriLama != null && jenisBaru != kategoriLama.jenis) {
                    val daftarTransaksi = storage.ambilTransaksi()
                    var dipakai = false
                    for (transaksi in daftarTransaksi) {
                        if (transaksi.kategoriId == kategoriLama.id) {
                            dipakai = true
                            break
                        }
                    }
                    if (dipakai) {
                        Toast.makeText(
                            requireContext(),
                            getString(R.string.err_kategori_dipakai),
                            Toast.LENGTH_SHORT
                        ).show()
                        return@setPositiveButton
                    }
                }

                var duplikat = false
                for (item in _arKategori) {
                    val samaId = kategoriLama != null && item.id == kategoriLama.id
                    if (!samaId && item.jenis == jenisBaru && item.nama.equals(namaBaru, ignoreCase = true)) {
                        duplikat = true
                        break
                    }
                }
                if (duplikat) {
                    Toast.makeText(
                        requireContext(),
                        getString(R.string.err_kategori_duplikat),
                        Toast.LENGTH_SHORT
                    ).show()
                    return@setPositiveButton
                }

                if (kategoriLama == null) {
                    val baru = Kategori(storage.buatId(), namaBaru, jenisBaru)
                    _arKategori.add(baru)
                } else {
                    val diubah = Kategori(kategoriLama.id, namaBaru, jenisBaru)
                    _arKategori[posisi] = diubah
                }

                storage.simpanKategori(_arKategori)
                muatData()
            }
            .setNegativeButton(getString(R.string.batal), null)
            .show()
    }

    private fun konfirmasiHapus(kategori: Kategori, posisi: Int) {
        AlertDialog.Builder(requireContext())
            .setTitle(getString(R.string.judul_hapus_kategori))
            .setMessage(getString(R.string.pesan_hapus_kategori, kategori.nama))
            .setPositiveButton(getString(R.string.hapus)) { _, _ ->
                val daftarTransaksi = storage.ambilTransaksi()
                var dipakai = false
                for (transaksi in daftarTransaksi) {
                    if (transaksi.kategoriId == kategori.id) {
                        dipakai = true
                        break
                    }
                }
                if (dipakai) {
                    Toast.makeText(
                        requireContext(),
                        getString(R.string.err_kategori_dipakai),
                        Toast.LENGTH_SHORT
                    ).show()
                    return@setPositiveButton
                }

                _arKategori.removeAt(posisi)
                storage.simpanKategori(_arKategori)
                muatData()
            }
            .setNegativeButton(getString(R.string.batal), null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
