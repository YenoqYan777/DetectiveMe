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

class RoleCheckerFragment : Fragment(R.layout.fragment_role_checker) {

    private val round: RoleCheckerViewModel by viewModels()
    private val args: RoleCheckerFragmentArgs by navArgs()

    private var _binding: FragmentRoleCheckerBinding? = null
    private val binding get() = _binding!!

    private val tick = Runnable { render() }

    private val loadAdRunnable = Runnable {
        _binding?.adView?.loadAd(AdRequest.Builder().build())
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentRoleCheckerBinding.bind(view)

        val words = when (args.wordList) {
            "animals" -> R.array.animals
            "food" -> R.array.food
            "profs" -> R.array.profs
            else -> R.array.places
        }

        round.initialize(
            words = resources.getStringArray(words),
            players = args.players[0],
            spyCount = args.players[1]
        )

        // Defer banner ad load slightly so fragment transition animations stay smooth
        view.postDelayed(loadAdRunnable, 200L)

        binding.txtRole.visibility = View.INVISIBLE
        binding.btnSeeHide.setOnClickListener {
            round.advance(minutes = args.players[2])
            render()
        }
    }

    override fun onResume() {
        super.onResume()
        render()
    }

    private fun render() {
        val ui = _binding ?: return
        ui.root.removeCallbacks(tick)

        val phase = round.phase
        val seconds = round.remainingSeconds

        if (phase == RoundPhase.FINISHED || (phase == RoundPhase.TIMING && seconds == 0L)) {
            val nav = findNavController()
            if (isResumed && nav.currentDestination?.id == R.id.roleCheckerFragment) {
                nav.popBackStack()
            }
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
                ui.root.postDelayed(tick, 1000L)
            }
            RoundPhase.FINISHED -> Unit
        }
    }

    override fun onPause() {
        _binding?.root?.removeCallbacks(tick)
        _binding?.root?.removeCallbacks(loadAdRunnable)
        super.onPause()
    }

    override fun onDestroyView() {
        _binding?.root?.removeCallbacks(tick)
        _binding?.root?.removeCallbacks(loadAdRunnable)
        _binding?.adView?.destroy()
        _binding = null
        super.onDestroyView()
    }
}