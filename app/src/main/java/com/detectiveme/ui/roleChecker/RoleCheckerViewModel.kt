package com.detectiveme.ui.roleChecker

import android.os.SystemClock
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel

enum class RoundPhase { HIDDEN, REVEALED, READY, TIMING, FINISHED }

class RoleCheckerViewModel(private val state: SavedStateHandle) : ViewModel() {
    val phase: RoundPhase get() = state["phase"] ?: RoundPhase.HIDDEN
    private val player: Int get() = state["player"] ?: 0
    private val spies: BooleanArray get() = checkNotNull(state["spies"])
    val visibleWord: String? get() = if (spies[player]) null else state["word"]
    val remainingSeconds: Long get() {
        val deadline: Long = state["deadline"] ?: return 0
        return ((deadline - SystemClock.elapsedRealtime() + 999) / 1000).coerceAtLeast(0)
    }

    fun initialize(words: Array<String>, players: Int, spyCount: Int) {
        if (state.contains("word")) return
        state["word"] = words.random()
        state["spies"] = List(players) { it < spyCount }.shuffled().toBooleanArray()
    }

    fun advance(minutes: Int) {
        state["phase"] = when (phase) {
            RoundPhase.HIDDEN -> RoundPhase.REVEALED
            RoundPhase.REVEALED -> {
                if (player == spies.lastIndex) RoundPhase.READY else {
                    state["player"] = player + 1
                    RoundPhase.HIDDEN
                }
            }
            RoundPhase.READY -> {
                state["deadline"] = SystemClock.elapsedRealtime() + minutes * 60_000L
                RoundPhase.TIMING
            }
            RoundPhase.TIMING, RoundPhase.FINISHED -> RoundPhase.FINISHED
        }
    }
}
