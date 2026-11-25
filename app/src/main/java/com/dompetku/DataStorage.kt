package com.dompetku.data

import android.content.Context
import android.content.SharedPreferences
import com.dompetku.Kategori
import com.dompetku.Transaksi
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

object DataStorage {

    const val jenisIncome = "Income"
    const val jenisExpense = "Expense"

    private const val namaPref = "dompetku_prefs"
    private const val kunciKategori = "daftar_kategori"
    private const val kunciTransaksi = "daftar_transaksi"
    private const val kunciLastId = "last_id"
    private const val kunciSudahIsi = "sudah_isi"
    private const val kunciTotalIncome = "total_income"
    private const val kunciTotalExpense = "total_expense"

    private val gson = Gson()

    enum class Masalah {
        Tidak,
        NamaKosong,
        NamaDobel,
        KategoriDipakai,
        KategoriSalah,
        JumlahSalah,
        JenisSalah,
        TidakDitemukan
    }

    data class Hasil(
        val sukses: Boolean,
        val masalah: Masalah = Masalah.Tidak
    )

    private fun prefs(context: Context): SharedPreferences {
        return context.applicationContext.getSharedPreferences(namaPref, Context.MODE_PRIVATE)
    }

    private fun idBaru(prefs: SharedPreferences): Int {
        val id = prefs.getInt(kunciLastId, 0) + 1
        prefs.edit().putInt(kunciLastId, id).apply()
        return id
    }

    private fun isiKategoriAwal(prefs: SharedPreferences) {
        if (prefs.getBoolean(kunciSudahIsi, false)) return

        if (bacaKategori(prefs).isEmpty()) {
            val awal = listOf(
                Kategori(idBaru(prefs), "Gaji", jenisIncome),
                Kategori(idBaru(prefs), "Bonus", jenisIncome),
                Kategori(idBaru(prefs), "Makan", jenisExpense),
                Kategori(idBaru(prefs), "Transport", jenisExpense),
                Kategori(idBaru(prefs), "Belanja", jenisExpense)
            )
            simpanKategori(prefs, awal)
        }
        prefs.edit().putBoolean(kunciSudahIsi, true).apply()
    }

    @Suppress("SENSELESS_COMPARISON")
    private fun bacaKategori(prefs: SharedPreferences): MutableList<Kategori> {
        val json = prefs.getString(kunciKategori, null)
        if (json.isNullOrBlank()) return mutableListOf()
        return try {
            val tipe = object : TypeToken<MutableList<Kategori?>>() {}.type
            val hasil: MutableList<Kategori?>? = gson.fromJson(json, tipe)
            hasil?.filterNotNull()
                ?.filter { it.nama != null && it.jenis != null }
                ?.toMutableList()
                ?: mutableListOf()
        } catch (e: Exception) {
            mutableListOf()
        }
    }

    private fun simpanKategori(prefs: SharedPreferences, list: List<Kategori>) {
        prefs.edit().putString(kunciKategori, gson.toJson(list)).apply()
    }

    @Suppress("SENSELESS_COMPARISON")
    private fun bacaTransaksi(prefs: SharedPreferences): MutableList<Transaksi> {
        val json = prefs.getString(kunciTransaksi, null)
        if (json.isNullOrBlank()) return mutableListOf()
        return try {
            val tipe = object : TypeToken<MutableList<Transaksi?>>() {}.type
            val hasil: MutableList<Transaksi?>? = gson.fromJson(json, tipe)
            hasil?.filterNotNull()
                ?.filter { it.jenis != null && it.catatan != null }
                ?.toMutableList()
                ?: mutableListOf()
        } catch (e: Exception) {
            mutableListOf()
        }
    }

    private fun simpanTransaksi(prefs: SharedPreferences, list: List<Transaksi>) {
        prefs.edit().putString(kunciTransaksi, gson.toJson(list)).apply()
    }

    private fun jenisValid(jenis: String): Boolean {
        return jenis == jenisIncome || jenis == jenisExpense
    }

    private fun kategoriDipakai(prefs: SharedPreferences, kategoriId: Int): Boolean {
        return bacaTransaksi(prefs).any { it.kategoriId == kategoriId }
    }

    @Synchronized
    fun semuaKategori(context: Context): List<Kategori> {
        val p = prefs(context)
        isiKategoriAwal(p)
        return bacaKategori(p)
    }

    @Synchronized
    fun kategoriByJenis(context: Context, jenis: String): List<Kategori> {
        return semuaKategori(context).filter { it.jenis == jenis }
    }

    @Synchronized
    fun kategoriById(context: Context, id: Int): Kategori? {
        return semuaKategori(context).find { it.id == id }
    }

    @Synchronized
    fun tambahKategori(context: Context, nama: String, jenis: String): Hasil {
        val namaBersih = nama.trim()
        if (namaBersih.isEmpty()) return Hasil(false, Masalah.NamaKosong)
        if (!jenisValid(jenis)) return Hasil(false, Masalah.JenisSalah)

        val p = prefs(context)
        isiKategoriAwal(p)
        val list = bacaKategori(p)

        val dobel = list.any {
            it.jenis == jenis && it.nama.equals(namaBersih, ignoreCase = true)
        }
        if (dobel) return Hasil(false, Masalah.NamaDobel)

        list.add(Kategori(idBaru(p), namaBersih, jenis))
        simpanKategori(p, list)
        return Hasil(true)
    }

    @Synchronized
    fun ubahKategori(context: Context, id: Int, namaBaru: String, jenisBaru: String): Hasil {
        val namaBersih = namaBaru.trim()
        if (namaBersih.isEmpty()) return Hasil(false, Masalah.NamaKosong)
        if (!jenisValid(jenisBaru)) return Hasil(false, Masalah.JenisSalah)

        val p = prefs(context)
        isiKategoriAwal(p)
        val list = bacaKategori(p)
        val index = list.indexOfFirst { it.id == id }
        if (index == -1) return Hasil(false, Masalah.TidakDitemukan)

        val lama = list[index]
        if (lama.jenis != jenisBaru && kategoriDipakai(p, id)) {
            return Hasil(false, Masalah.KategoriDipakai)
        }

        val dobel = list.any {
            it.id != id && it.jenis == jenisBaru && it.nama.equals(namaBersih, ignoreCase = true)
        }
        if (dobel) return Hasil(false, Masalah.NamaDobel)

        list[index] = Kategori(id, namaBersih, jenisBaru)
        simpanKategori(p, list)
        return Hasil(true)
    }

    @Synchronized
    fun hapusKategori(context: Context, id: Int): Hasil {
        val p = prefs(context)
        isiKategoriAwal(p)

        if (kategoriDipakai(p, id)) return Hasil(false, Masalah.KategoriDipakai)

        val list = bacaKategori(p)
        val terhapus = list.removeAll { it.id == id }
        if (!terhapus) return Hasil(false, Masalah.TidakDitemukan)

        simpanKategori(p, list)
        return Hasil(true)
    }

    @Synchronized
    fun semuaTransaksi(context: Context): List<Transaksi> {
        val p = prefs(context)
        isiKategoriAwal(p)
        return bacaTransaksi(p)
    }

    @Synchronized
    fun transaksiByJenis(context: Context, jenis: String): List<Transaksi> {
        return semuaTransaksi(context)
            .filter { it.jenis == jenis }
            .sortedWith(compareByDescending<Transaksi> { it.tanggal }.thenByDescending { it.id })
    }

    @Synchronized
    fun transaksiById(context: Context, id: Int): Transaksi? {
        return semuaTransaksi(context).find { it.id == id }
    }

    @Synchronized
    fun tambahTransaksi(
        context: Context,
        jenis: String,
        jumlah: Double,
        kategoriId: Int,
        catatan: String,
        tanggal: Long
    ): Hasil {
        val masalah = cekTransaksi(context, jenis, jumlah, kategoriId)
        if (masalah != Masalah.Tidak) return Hasil(false, masalah)

        val p = prefs(context)
        val list = bacaTransaksi(p)
        list.add(Transaksi(idBaru(p), jenis, jumlah, kategoriId, catatan.trim(), tanggal))
        simpanTransaksi(p, list)
        return Hasil(true)
    }

    @Synchronized
    fun ubahTransaksi(
        context: Context,
        id: Int,
        jenis: String,
        jumlah: Double,
        kategoriId: Int,
        catatan: String,
        tanggal: Long
    ): Hasil {
        val masalah = cekTransaksi(context, jenis, jumlah, kategoriId)
        if (masalah != Masalah.Tidak) return Hasil(false, masalah)

        val p = prefs(context)
        val list = bacaTransaksi(p)
        val index = list.indexOfFirst { it.id == id }
        if (index == -1) return Hasil(false, Masalah.TidakDitemukan)

        list[index] = Transaksi(id, jenis, jumlah, kategoriId, catatan.trim(), tanggal)
        simpanTransaksi(p, list)
        return Hasil(true)
    }

    @Synchronized
    fun hapusTransaksi(context: Context, id: Int): Hasil {
        val p = prefs(context)
        val list = bacaTransaksi(p)
        val terhapus = list.removeAll { it.id == id }
        if (!terhapus) return Hasil(false, Masalah.TidakDitemukan)

        simpanTransaksi(p, list)
        return Hasil(true)
    }

    private fun cekTransaksi(
        context: Context,
        jenis: String,
        jumlah: Double,
        kategoriId: Int
    ): Masalah {
        if (!jenisValid(jenis)) return Masalah.JenisSalah
        if (jumlah.isNaN() || jumlah.isInfinite() || jumlah <= 0.0) return Masalah.JumlahSalah
        val kategori = kategoriById(context, kategoriId)
        if (kategori == null || kategori.jenis != jenis) return Masalah.KategoriSalah
        return Masalah.Tidak
    }

    @Synchronized
    fun hitungRingkasan(context: Context): Pair<Double, Double> {
        val p = prefs(context)
        val list = bacaTransaksi(p)
        val income = list.filter { it.jenis == jenisIncome }.sumOf { it.jumlah }
        val expense = list.filter { it.jenis == jenisExpense }.sumOf { it.jumlah }
        p.edit()
            .putString(kunciTotalIncome, income.toString())
            .putString(kunciTotalExpense, expense.toString())
            .apply()
        return Pair(income, expense)
    }

    @Synchronized
    fun totalIncome(context: Context): Double {
        return prefs(context).getString(kunciTotalIncome, null)?.toDoubleOrNull() ?: 0.0
    }

    @Synchronized
    fun totalExpense(context: Context): Double {
        return prefs(context).getString(kunciTotalExpense, null)?.toDoubleOrNull() ?: 0.0
    }
}