package com.dompetku

import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment

class MainActivity : AppCompatActivity() {

    private var tabAktif = "Dashboard"
    private lateinit var tabDashboard: LinearLayout
    private lateinit var tabTransaksi: LinearLayout
    private lateinit var tabIncome: LinearLayout
    private lateinit var tabExpense: LinearLayout
    private lateinit var tabKategori: LinearLayout

    private lateinit var ivTabDashboard: ImageView
    private lateinit var ivTabTransaksi: ImageView
    private lateinit var ivTabIncome: ImageView
    private lateinit var ivTabExpense: ImageView
    private lateinit var ivTabKategori: ImageView

    private lateinit var tvTabDashboard: TextView
    private lateinit var tvTabTransaksi: TextView
    private lateinit var tvTabIncome: TextView
    private lateinit var tvTabExpense: TextView
    private lateinit var tvTabKategori: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        val mainLayout = findViewById<View>(R.id.main)
        ViewCompat.setOnApplyWindowInsetsListener(mainLayout) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        tabDashboard = findViewById(R.id.tabDashboard)
        tabTransaksi = findViewById(R.id.tabTransaksi)
        tabIncome = findViewById(R.id.tabIncome)
        tabExpense = findViewById(R.id.tabExpense)
        tabKategori = findViewById(R.id.tabKategori)

        ivTabDashboard = findViewById(R.id.ivTabDashboard)
        ivTabTransaksi = findViewById(R.id.ivTabTransaksi)
        ivTabIncome = findViewById(R.id.ivTabIncome)
        ivTabExpense = findViewById(R.id.ivTabExpense)
        ivTabKategori = findViewById(R.id.ivTabKategori)

        tvTabDashboard = findViewById(R.id.tvTabDashboard)
        tvTabTransaksi = findViewById(R.id.tvTabTransaksi)
        tvTabIncome = findViewById(R.id.tvTabIncome)
        tvTabExpense = findViewById(R.id.tvTabExpense)
        tvTabKategori = findViewById(R.id.tvTabKategori)

        if (savedInstanceState == null) {
            bukaTab("Dashboard")
        } else {
            tabAktif = savedInstanceState.getString("tabAktif", "Dashboard")
            perbaruiWarnaTab()
        }

        tabDashboard.setOnClickListener {
            bukaTab("Dashboard")
        }

        tabTransaksi.setOnClickListener {
            bukaTab("Transaksi")
        }

        tabIncome.setOnClickListener {
            bukaTab("Income")
        }

        tabExpense.setOnClickListener {
            bukaTab("Expense")
        }

        tabKategori.setOnClickListener {
            bukaTab("Kategori")
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString("tabAktif", tabAktif)
    }

    fun bukaTab(tab: String) {
        tabAktif = tab
        val fragment: Fragment = if (tab == "Transaksi") {
            TransaksiListFragment.newInstance("Semua")
        } else if (tab == "Income") {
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
        aturTab(tabDashboard, ivTabDashboard, tvTabDashboard, tabAktif == "Dashboard")
        aturTab(tabTransaksi, ivTabTransaksi, tvTabTransaksi, tabAktif == "Transaksi")
        aturTab(tabIncome, ivTabIncome, tvTabIncome, tabAktif == "Income")
        aturTab(tabExpense, ivTabExpense, tvTabExpense, tabAktif == "Expense")
        aturTab(tabKategori, ivTabKategori, tvTabKategori, tabAktif == "Kategori")
    }

    private fun aturTab(tab: LinearLayout, ikon: ImageView, label: TextView, aktif: Boolean) {
        if (aktif) {
            tab.setBackgroundResource(R.drawable.bg_tab_active)
            ikon.setColorFilter(Color.parseColor("#FFFFFF"))
            label.setTextColor(Color.parseColor("#FFFFFF"))
        } else {
            tab.setBackgroundColor(Color.parseColor("#FFFFFF"))
            ikon.setColorFilter(Color.parseColor("#64748B"))
            label.setTextColor(Color.parseColor("#64748B"))
        }
    }
}
