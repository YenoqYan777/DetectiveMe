package com.detectiveme.ui.selectType

import android.content.Context
import android.os.Bundle
import android.view.View
import com.detectiveme.R
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.detectiveme.databinding.FragmentSelectTypeBinding
import com.detectiveme.halper.LocaleHelper


class SelectTypeFragment : Fragment(R.layout.fragment_select_type) {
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
        val binding = FragmentSelectTypeBinding.bind(view)
        binding.btnBackList.setOnClickListener {
            findNavController().popBackStack()
        }

        binding.btnTypeAnimals.setOnClickListener { openCollection("animals") }
        binding.btnTypePlaces.setOnClickListener { openCollection("places") }
        binding.btnTypeProf.setOnClickListener { openCollection("profs") }
        binding.btnRules.setOnClickListener {
            val nav = findNavController()
            if (nav.currentDestination?.id == R.id.selectTypeFragment) {
                nav.navigate(SelectTypeFragmentDirections.actionSelectTypeFragmentToViewRulesFragment())
            }
        }
    }

    private fun openCollection(category: String) {
        val nav = findNavController()
        if (nav.currentDestination?.id == R.id.selectTypeFragment) {
            nav.navigate(SelectTypeFragmentDirections.actionSelectTypeFragmentToPlayerCountFragment(category))
        }
    }
}
