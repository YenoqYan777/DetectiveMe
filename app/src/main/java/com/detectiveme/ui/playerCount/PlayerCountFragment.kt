package com.detectiveme.ui.playerCount

import android.content.Context
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.lifecycle.Observer
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.navArgs
import com.detectiveme.DetectiveMeApplication
import com.detectiveme.R
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.detectiveme.databinding.FragmentPlayerCountBinding
import com.detectiveme.halper.LocaleHelper
import com.detectiveme.ui.playerCount.PlayerCountViewModel.Companion.activityOpenCount


class PlayerCountFragment : Fragment(R.layout.fragment_player_count) {
    private val sharedPrefFile = "kotlinsharedpreference"
    private val LANG_KEY = "lang"

    private val viewModel: PlayerCountViewModel by viewModels()
    private val args: PlayerCountFragmentArgs by navArgs()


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
        val binding = FragmentPlayerCountBinding.bind(view)
        onButtonsClickedListener(binding)
        initViewModel(binding)

        viewModel.activityOpened()
        val app = requireActivity().application as DetectiveMeApplication
        when (activityOpenCount % 4) {
            3 -> app.preloadInterstitial()
            0 -> app.showReadyInterstitial(requireActivity())
        }
    }

    private fun initViewModel(binding: FragmentPlayerCountBinding) {
        binding.viewModel = viewModel
        viewModel.totalPlayer.observe(viewLifecycleOwner, Observer {
            binding.numTotalPlayers.text = it.toString()
        })
        viewModel.totalSpies.observe(viewLifecycleOwner, Observer {
            binding.numFakePlayers.text = it.toString()
        })

        viewModel.totalMins.observe(viewLifecycleOwner, Observer {
            binding.numMinutes.text = it.toString()
        })
    }


    private fun onButtonsClickedListener(binding: FragmentPlayerCountBinding) {
        binding.btnBack.setOnClickListener {
            findNavController().popBackStack()
        }

        binding.btnStart.setOnClickListener {
            val nav = findNavController()
            if (nav.currentDestination?.id != R.id.playerCountFragment) return@setOnClickListener
            val players = viewModel.roundSettings()
            if (players == null) {
                Toast.makeText(
                    requireContext(),
                    requireActivity().resources.getString(R.string.moreNumberErrorMessage),
                    Toast.LENGTH_SHORT
                ).show()

            } else {
                nav.navigate(
                    PlayerCountFragmentDirections.actionPlayerCountFragmentToRoleCheckerFragment(
                        args.wordList, players
                    )
                )

            }
        }

        binding.btnMinusTotal.setOnClickListener {
            viewModel.updateTotalPlayers(false)
        }

        binding.btnMinusFake.setOnClickListener {
            viewModel.updateTotalSpies(false)
        }

        binding.btnMinusMinute.setOnClickListener {
            viewModel.updateTotalMins(false)
        }
    }
}