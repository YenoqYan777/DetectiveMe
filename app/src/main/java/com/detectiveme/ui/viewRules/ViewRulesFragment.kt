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


class ViewRulesFragment : Fragment(R.layout.fragment_view_rules) {
    private val sharedPrefFile = "kotlinsharedpreference"
    private val LANG_KEY = "lang"

    // 1. Backing nullable property holds the binding only while the view is alive
    private var _binding: FragmentViewRulesBinding? = null

    // 2. Non-null helper for clean access between onViewCreated and onDestroyView
    private val binding get() = _binding!!

    // Keep a reference to the delayed runnable so we can cancel it if the user leaves early
    private val loadAdRunnable = Runnable {
        _binding?.rulesBanner?.loadAd(AdRequest.Builder().build())
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        // 3. Assign _binding when the view is created
        _binding = FragmentViewRulesBinding.bind(view)

        binding.tvSetupInstructions.text = getString(
            R.string.rules_step1_body,
            getString(R.string.start),
            getString(R.string.show),
            getString(R.string.hide),
            getString(R.string.spy),
            getString(R.string.start_timer)
        )

        binding.btnBack.setOnClickListener {
            findNavController().popBackStack()
        }

        // 4. Defer ad loading slightly so the enter animation finishes smoothly first
        view.postDelayed(loadAdRunnable, 200L)
    }

    override fun onDestroyView() {
        // 5. Cancel pending ad load, destroy the AdView, and clear _binding
        view?.removeCallbacks(loadAdRunnable)
        _binding?.rulesBanner?.destroy()
        _binding = null
        super.onDestroyView()
    }
}