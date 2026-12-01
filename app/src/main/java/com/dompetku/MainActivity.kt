package com.dompetku

import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment

class MainActivity : AppCompatActivity() {

    private var tabAktif = "Dashboard"
    private lateinit var btnDashboard: Button
    private lateinit var btnIncome: Button
    private lateinit var btnExpense: Button
    private lateinit var btnKategori: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        val mainLayout = findViewById<android.view.View>(R.id.main)
        ViewCompat.setOnApplyWindowInsetsListener(mainLayout) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        btnDashboard = findViewById(R.id.btnDashboard)
        btnIncome = findViewById(R.id.btnIncome)
        btnExpense = findViewById(R.id.btnExpense)
        btnKategori = findViewById(R.id.btnKategori)

        if (savedInstanceState == null) {
            bukaTab("Dashboard")
        } else {
            tabAktif = savedInstanceState.getString("tabAktif", "Dashboard")
            perbaruiWarnaTab()
        }

        btnDashboard.setOnClickListener {
            bukaTab("Dashboard")
        }

        btnIncome.setOnClickListener {
            bukaTab("Income")
        }

        btnExpense.setOnClickListener {
            bukaTab("Expense")
        }

        btnKategori.setOnClickListener {
            bukaTab("Kategori")
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString("tabAktif", tabAktif)
    }

    fun bukaTab(tab: String) {
        tabAktif = tab
        val fragment: Fragment = if (tab == "Income") {
            TransaksiListFragment.newInstance("Income")
        } else if (tab == "Expense") {
            TransaksiListFragment.newInstance("Expense")
        } else if (tab == "Kategori") {
            KategoriFragment()
        } else {
            DashboardFragment()
        }

        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .commit()

        perbaruiWarnaTab()
    }

    private fun perbaruiWarnaTab() {
        aturTombolTab(btnDashboard, tabAktif == "Dashboard")
        aturTombolTab(btnIncome, tabAktif == "Income")
        aturTombolTab(btnExpense, tabAktif == "Expense")
        aturTombolTab(btnKategori, tabAktif == "Kategori")
    }

    private fun aturTombolTab(tombol: Button, aktif: Boolean) {
        if (aktif) {
            tombol.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#0D1B2A"))
            tombol.setTextColor(Color.parseColor("#FFFFFF"))
        } else {
            tombol.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#EEF2F7"))
            tombol.setTextColor(Color.parseColor("#0D1B2A"))
        }
    }
}
