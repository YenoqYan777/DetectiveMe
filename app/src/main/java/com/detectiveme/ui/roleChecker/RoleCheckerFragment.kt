package com.detectiveme.ui.roleChecker

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.detectiveme.R
import com.detectiveme.databinding.FragmentRoleCheckerBinding
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.MobileAds

class RoleCheckerFragment : Fragment(R.layout.fragment_role_checker) {
    private val round: RoleCheckerViewModel by viewModels()
    private val args: RoleCheckerFragmentArgs by navArgs()
    private var binding: FragmentRoleCheckerBinding? = null
    private val tick = Runnable { render() }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val ui = FragmentRoleCheckerBinding.bind(view)
        binding = ui
        val words = when (args.wordList) {
            "animals" -> R.array.animals
            "profs" -> R.array.profs
            else -> R.array.places
        }
        round.initialize(resources.getStringArray(words), args.players[0], args.players[1])
        MobileAds.initialize(requireContext()) {}
        ui.adView.loadAd(AdRequest.Builder().build())
        ui.btnSeeHide.setOnClickListener {
            round.advance(args.players[2])
            render()
        }
    }

    override fun onResume() {
        super.onResume()
        render()
    }

    private fun render() {
        val ui = binding ?: return
        ui.root.removeCallbacks(tick)
        val phase = round.phase
        val seconds = round.remainingSeconds
        if (phase == RoundPhase.FINISHED || (phase == RoundPhase.TIMING && seconds == 0L)) {
            val nav = findNavController()
            if (isResumed && nav.currentDestination?.id == R.id.roleCheckerFragment) nav.popBackStack()
            return
        }
        ui.txtRole.visibility = if (phase == RoundPhase.HIDDEN) View.INVISIBLE else View.VISIBLE
        when (phase) {
            RoundPhase.HIDDEN -> {
                ui.txtRole.text = ""
                ui.btnSeeHide.setText(R.string.show)
            }
            RoundPhase.REVEALED -> {
                ui.txtRole.text = round.visibleWord ?: getString(R.string.spy)
                ui.btnSeeHide.setText(R.string.hide)
            }
            RoundPhase.READY -> {
                ui.txtRole.text = args.players[2].toString()
                ui.btnSeeHide.setText(R.string.start_timer)
            }
            RoundPhase.TIMING -> {
                ui.txtRole.text = "%d:%02d".format(seconds / 60, seconds % 60)
                ui.btnSeeHide.setText(R.string.finish)
                ui.root.postDelayed(tick, 1000)
            }
            RoundPhase.FINISHED -> Unit
        }
    }

    override fun onPause() {
        binding?.root?.removeCallbacks(tick)
        super.onPause()
    }

    override fun onDestroyView() {
        binding?.adView?.destroy()
        binding = null
        super.onDestroyView()
    }
}
