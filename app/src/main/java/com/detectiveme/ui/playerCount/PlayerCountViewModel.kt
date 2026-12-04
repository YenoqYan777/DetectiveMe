package com.detectiveme.ui.playerCount

import androidx.lifecycle.ViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData

class PlayerCountViewModel : ViewModel() {
    companion object{
        var activityOpenCount = 0
    }
    fun activityOpened(){
        activityOpenCount++
    }
    private val _totalPlayers = MutableLiveData<Int>(3)
    val totalPlayer: LiveData<Int>
        get() = _totalPlayers

    private val _totalSpies = MutableLiveData<Int>(1)
    val totalSpies: LiveData<Int>
        get() = _totalSpies

    private val _totalMins = MutableLiveData<Int>(1)
    val totalMins: LiveData<Int>
        get() = _totalMins

    fun roundSettings(): IntArray? {
        val players = _totalPlayers.value!!
        val spies = _totalSpies.value!!
        return if (players > spies) intArrayOf(players, spies, _totalMins.value!!) else null
    }

    fun updateTotalPlayers(isIncreased: Boolean) {
        val current = _totalPlayers.value!!
        _totalPlayers.value = if (isIncreased) current + 1 else (current - 1).coerceAtLeast(3)
    }

    fun updateTotalSpies(isIncreased: Boolean) {
        val current = _totalSpies.value!!
        _totalSpies.value = if (isIncreased) current + 1 else (current - 1).coerceAtLeast(1)
    }

    fun updateTotalMins(isIncreased: Boolean) {
        val current = _totalMins.value!!
        _totalMins.value = if (isIncreased) current + 1 else (current - 1).coerceAtLeast(1)
    }
}
