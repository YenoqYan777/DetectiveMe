package com.detectiveme.ui.selectLang

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.view.View
import com.detectiveme.R
import androidx.fragment.app.Fragment
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController
import com.detectiveme.databinding.FragmentSelectLangBinding
import com.detectiveme.helper.LocaleHelper

class SelectLangFragment : Fragment(R.layout.fragment_select_lang) {

    private val sharedPrefFile = "kotlinsharedpreference"
    private val LANG_KEY = "lang"
    private lateinit var sharedPreferences: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initSharedPref()
        onLangSelectedListener(FragmentSelectLangBinding.bind(view))
    }

    private fun initSharedPref() {
        sharedPreferences = requireActivity().getSharedPreferences(
            sharedPrefFile,
            Context.MODE_PRIVATE
        )
    }


    private fun onLangSelectedListener(binding: FragmentSelectLangBinding) {
        binding.btnLangArm.setOnClickListener { selectLanguage("hy") }
        binding.btnLangRu.setOnClickListener { selectLanguage("ru") }
        binding.btnLangUs.setOnClickListener { selectLanguage("en") }
        binding.btnLangEs.setOnClickListener { selectLanguage("es") }
    }

    private fun selectLanguage(language: String) {
        val nav = findNavController()
        if (nav.currentDestination?.id != R.id.selectLangFragment) return

        LocaleHelper.setLocale(requireContext(), language)

        val navOptions = NavOptions.Builder()
            .setEnterAnim(R.animator.nav_forward_in)
            .setExitAnim(R.animator.nav_recede)
            .setPopEnterAnim(R.animator.nav_return_in)
            .setPopExitAnim(R.animator.nav_back_out)
            .build()

        view?.post {
            if (isAdded && findNavController().currentDestination?.id == R.id.selectLangFragment) {
                findNavController().navigate(
                    SelectLangFragmentDirections.actionSelectLangFragmentToSelectTypeFragment(),
                    navOptions
                )
            }
        }
    }
}
