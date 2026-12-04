package com.detectiveme.ui.viewRules

import android.content.Context
import android.os.Bundle
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdView
import android.view.View
import com.detectiveme.R
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.detectiveme.databinding.FragmentViewRulesBinding
import com.detectiveme.halper.LocaleHelper


class ViewRulesFragment : Fragment(R.layout.fragment_view_rules) {
    private val sharedPrefFile = "kotlinsharedpreference"
    private val LANG_KEY = "lang"


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        LocaleHelper().setLocale(
            requireContext(),
            requireActivity().getSharedPreferences(sharedPrefFile, Context.MODE_PRIVATE)
                .getString(LANG_KEY, "en")!!
        )

    }
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val binding = FragmentViewRulesBinding.bind(view)
        binding.btnBack.setOnClickListener { findNavController().popBackStack() }
        binding.rulesBanner.loadAd(AdRequest.Builder().build())
    }

    override fun onDestroyView() {
        requireView().findViewById<AdView>(R.id.rulesBanner).destroy()
        super.onDestroyView()
    }
}
