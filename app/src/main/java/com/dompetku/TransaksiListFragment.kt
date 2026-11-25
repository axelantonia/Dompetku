package com.dompetku

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.dompetku.databinding.FragmentTransaksiListBinding

class TransaksiListFragment : Fragment() {

    private var _binding: FragmentTransaksiListBinding? = null
    private val binding get() = _binding!!
    private var jenis = "Income"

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
        binding.PlaceholderTransaksi.text = jenis
        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
