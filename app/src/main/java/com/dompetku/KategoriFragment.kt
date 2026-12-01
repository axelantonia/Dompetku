package com.dompetku

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ListView
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import com.dompetku.data.DataStorage

class KategoriFragment : Fragment() {

    private lateinit var storage: DataStorage
    private val _arKategori = ArrayList<Kategori>()
    private lateinit var adapter: ArrayAdapter<Kategori>

    private lateinit var tvRingkasanKategori: TextView
    private lateinit var btnTambahKategori: Button
    private lateinit var tvKosongKategori: TextView
    private lateinit var lvKategori: ListView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_kategori, container, false)
        storage = DataStorage(requireContext())

        tvRingkasanKategori = view.findViewById(R.id.tvRingkasanKategori)
        btnTambahKategori = view.findViewById(R.id.btnTambahKategori)
        tvKosongKategori = view.findViewById(R.id.kosongKategori)
        lvKategori = view.findViewById(R.id.lvKategori)

        adapter = object : ArrayAdapter<Kategori>(
            requireContext(),
            R.layout.item_kategori,
            _arKategori
        ) {
            override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                val itemView = convertView ?: LayoutInflater.from(context)
                    .inflate(R.layout.item_kategori, parent, false)

                val kategori = _arKategori[position]
                val bgIkon = itemView.findViewById<LinearLayout>(R.id.bgIkonKategori)
                val ivIkon = itemView.findViewById<ImageView>(R.id.ivIkonKategori)
                val tvNama = itemView.findViewById<TextView>(R.id.tvNamaKategori)
                val tvSub = itemView.findViewById<TextView>(R.id.tvSubKategori)
                val tvBadge = itemView.findViewById<TextView>(R.id.tvBadgeJenis)
                val btnHapus = itemView.findViewById<LinearLayout>(R.id.btnHapusKategori)

                tvNama.text = kategori.nama
                tvSub.text = "Ketuk untuk ubah kategori"
                tvBadge.text = kategori.jenis

                if (kategori.jenis == "Income") {
                    bgIkon.setBackgroundResource(R.drawable.bg_icon_income)
                    ivIkon.setImageResource(R.drawable.ic_income)
                    tvBadge.setBackgroundResource(R.drawable.bg_badge_income)
                    tvBadge.setTextColor(Color.parseColor("#16A34A"))
                } else {
                    bgIkon.setBackgroundResource(R.drawable.bg_icon_expense)
                    ivIkon.setImageResource(R.drawable.ic_expense)
                    tvBadge.setBackgroundResource(R.drawable.bg_badge_expense)
                    tvBadge.setTextColor(Color.parseColor("#DC2626"))
                }

                itemView.setOnClickListener {
                    tampilDialogKategori(kategori, position)
                }

                btnHapus.setOnClickListener {
                    konfirmasiHapus(kategori, position)
                }

                return itemView
            }
        }

        lvKategori.adapter = adapter

        btnTambahKategori.setOnClickListener {
            tampilDialogKategori(null, -1)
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
        adapter.notifyDataSetChanged()

        var jumlahIncome = 0
        var jumlahExpense = 0
        for (kategori in _arKategori) {
            if (kategori.jenis == "Income") {
                jumlahIncome++
            } else {
                jumlahExpense++
            }
        }
        tvRingkasanKategori.text = "${_arKategori.size} kategori ($jumlahIncome Income, $jumlahExpense Expense)"

        if (_arKategori.isEmpty()) {
            tvKosongKategori.visibility = View.VISIBLE
            lvKategori.visibility = View.GONE
        } else {
            tvKosongKategori.visibility = View.GONE
            lvKategori.visibility = View.VISIBLE
        }
    }

    private fun tampilDialogKategori(kategoriLama: Kategori?, posisi: Int) {
        val layoutDialog = LinearLayout(requireContext())
        layoutDialog.orientation = LinearLayout.VERTICAL
        val paddingPx = (18 * resources.displayMetrics.density).toInt()
        val jarakPx = (12 * resources.displayMetrics.density).toInt()
        layoutDialog.setPadding(paddingPx, paddingPx, paddingPx, paddingPx)

        val etNama = EditText(requireContext())
        etNama.hint = "Nama kategori"
        etNama.setBackgroundResource(R.drawable.bg_input_rounded)
        etNama.setPadding(jarakPx, jarakPx, jarakPx, jarakPx)
        etNama.setTextColor(Color.parseColor("#0D1B2A"))
        etNama.setHintTextColor(Color.parseColor("#64748B"))

        val rgJenis = RadioGroup(requireContext())
        rgJenis.orientation = RadioGroup.HORIZONTAL
        rgJenis.setPadding(0, jarakPx, 0, 0)

        val rbIncome = RadioButton(requireContext())
        rbIncome.id = View.generateViewId()
        rbIncome.text = "Income"
        rbIncome.setTextColor(Color.parseColor("#0D1B2A"))
        rbIncome.setPadding(0, 0, paddingPx, 0)

        val rbExpense = RadioButton(requireContext())
        rbExpense.id = View.generateViewId()
        rbExpense.text = "Expense"
        rbExpense.setTextColor(Color.parseColor("#0D1B2A"))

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
            "Tambah Kategori"
        } else {
            "Ubah Kategori"
        }

        AlertDialog.Builder(requireContext())
            .setTitle(judul)
            .setView(layoutDialog)
            .setPositiveButton("Simpan") { _, _ ->
                val namaBaru = etNama.text.toString().trim()
                val jenisBaru = if (rbExpense.isChecked) "Expense" else "Income"

                if (namaBaru.isEmpty()) {
                    Toast.makeText(
                        requireContext(),
                        "Nama kategori tidak boleh kosong",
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
                            "Kategori masih dipakai transaksi",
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
                        "Kategori dengan nama tersebut sudah ada",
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
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun konfirmasiHapus(kategori: Kategori, posisi: Int) {
        AlertDialog.Builder(requireContext())
            .setTitle("Hapus Kategori")
            .setMessage("Yakin ingin menghapus kategori ${kategori.nama}?")
            .setPositiveButton("Hapus") { _, _ ->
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
                        "Kategori masih dipakai transaksi",
                        Toast.LENGTH_SHORT
                    ).show()
                    return@setPositiveButton
                }

                _arKategori.removeAt(posisi)
                storage.simpanKategori(_arKategori)
                muatData()
            }
            .setNegativeButton("Batal", null)
            .show()
    }
}
