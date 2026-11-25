package com.dompetku.data

import android.content.Context
import androidx.core.content.edit
import com.dompetku.Kategori
import com.dompetku.Transaksi
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class DataStorage(context: Context) {

    private val sp = context.getSharedPreferences("dataSP", Context.MODE_PRIVATE)
    private val gson = Gson()

    fun ambilKategori(): ArrayList<Kategori> {
        val isiSP = sp.getString("spKategori", null)
        if (isiSP == null) {
            val awal = ArrayList<Kategori>()
            awal.add(Kategori(buatId(), "Gaji", "Income"))
            awal.add(Kategori(buatId(), "Bonus", "Income"))
            awal.add(Kategori(buatId(), "Makan", "Expense"))
            awal.add(Kategori(buatId(), "Transport", "Expense"))
            awal.add(Kategori(buatId(), "Belanja", "Expense"))
            simpanKategori(awal)
            return awal
        }
        val type = object : TypeToken<ArrayList<Kategori>>() {}.type
        return gson.fromJson(isiSP, type)
    }

    fun simpanKategori(daftar: ArrayList<Kategori>) {
        sp.edit {
            putString("spKategori", gson.toJson(daftar))
        }
    }

    fun ambilTransaksi(): ArrayList<Transaksi> {
        val isiSP = sp.getString("spTransaksi", null)
        if (isiSP == null) {
            return ArrayList()
        }
        val type = object : TypeToken<ArrayList<Transaksi>>() {}.type
        return gson.fromJson(isiSP, type)
    }

    fun simpanTransaksi(daftar: ArrayList<Transaksi>) {
        sp.edit {
            putString("spTransaksi", gson.toJson(daftar))
        }
    }

    fun buatId(): Int {
        val idBaru = sp.getInt("lastId", 0) + 1
        sp.edit {
            putInt("lastId", idBaru)
        }
        return idBaru
    }

    fun simpanTotal(income: Double, expense: Double) {
        sp.edit {
            putString("totalIncome", income.toString())
            putString("totalExpense", expense.toString())
        }
    }

    fun ambilTotalIncome(): Double {
        return sp.getString("totalIncome", "0")?.toDouble() ?: 0.0
    }

    fun ambilTotalExpense(): Double {
        return sp.getString("totalExpense", "0")?.toDouble() ?: 0.0
    }
}