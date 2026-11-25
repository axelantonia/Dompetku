package com.dompetku

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import com.dompetku.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private var tabAktif = "Kategori"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        if (savedInstanceState == null) {
            bukaTab("Kategori")
        } else {
            tabAktif = savedInstanceState.getString("tabAktif", "Kategori")
        }

        binding.btnKategori.setOnClickListener {
            bukaTab("Kategori")
        }

        binding.btnIncome.setOnClickListener {
            bukaTab("Income")
        }

        binding.btnExpense.setOnClickListener {
            bukaTab("Expense")
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString("tabAktif", tabAktif)
    }

    private fun bukaTab(tab: String) {
        tabAktif = tab
        val fragment: Fragment = if (tab == "Income") {
            TransaksiListFragment.newInstance("Income")
        } else if (tab == "Expense") {
            TransaksiListFragment.newInstance("Expense")
        } else {
            KategoriFragment()
        }
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .commit()
    }
}
