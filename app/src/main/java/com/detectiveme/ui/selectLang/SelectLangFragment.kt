package com.detectiveme.ui.selectLang

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.view.View
import com.detectiveme.R
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.detectiveme.databinding.FragmentSelectLangBinding
import com.detectiveme.halper.LocaleHelper

class SelectLangFragment : Fragment(R.layout.fragment_select_lang) {

    private val sharedPrefFile = "kotlinsharedpreference"
    private val LANG_KEY = "lang"
    private lateinit var sharedPreferences: SharedPreferences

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
        sharedPreferences.edit().putString(LANG_KEY, language).apply()
        LocaleHelper().setLocale(requireContext(), language)
        nav.navigate(SelectLangFragmentDirections.actionSelectLangFragmentToSelectTypeFragment())
    }
}
