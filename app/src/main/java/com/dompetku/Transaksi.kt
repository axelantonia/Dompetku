package com.dompetku

data class Transaksi(
    val id: Int,
    val jenis: String,
    val jumlah: Double,
    val kategoriId: Int,
    val catatan: String,
    val tanggal: Long
)
