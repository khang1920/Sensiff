package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.network.GeminiClient
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class DynamicIslandViewModel : ViewModel() {

    // Main states
    private val _activeType = MutableStateFlow(IslandType.IDLE)
    val activeType: StateFlow<IslandType> = _activeType.asStateFlow()

    private val _isExpanded = MutableStateFlow(false)
    val isExpanded: StateFlow<Boolean> = _isExpanded.asStateFlow()

    // Substates
    private val _musicState = MutableStateFlow(MusicState())
    val musicState: StateFlow<MusicState> = _musicState.asStateFlow()

    private val _timerState = MutableStateFlow(TimerState())
    val timerState: StateFlow<TimerState> = _timerState.asStateFlow()

    private val _callState = MutableStateFlow(CallState())
    val callState: StateFlow<CallState> = _callState.asStateFlow()

    private val _notificationState = MutableStateFlow(NotificationState())
    val notificationState: StateFlow<NotificationState> = _notificationState.asStateFlow()

    private val _chargingState = MutableStateFlow(ChargingState())
    val chargingState: StateFlow<ChargingState> = _chargingState.asStateFlow()

    private val _assistantState = MutableStateFlow(AssistantState())
    val assistantState: StateFlow<AssistantState> = _assistantState.asStateFlow()

    // Configuration states
    private val _isEnabled = MutableStateFlow(true)
    val isEnabled: StateFlow<Boolean> = _isEnabled.asStateFlow()

    private val _yOffsetDp = MutableStateFlow(12f)
    val yOffsetDp: StateFlow<Float> = _yOffsetDp.asStateFlow()

    private val _scaleFactor = MutableStateFlow(1.0f)
    val scaleFactor: StateFlow<Float> = _scaleFactor.asStateFlow()

    // Jobs for ticking
    private var musicJob: Job? = null
    private var timerJob: Job? = null
    private var callJob: Job? = null
    private var autoCollapseJob: Job? = null

    init {
        // Prepopulate with resource IDs when UI renders
    }

    fun setCoverAndAvatarResources(musicResId: Int, avatarResId: Int) {
        _musicState.update { it.copy(coverResId = musicResId) }
        _callState.update { it.copy(avatarResId = avatarResId) }
    }

    // Toggle island expansion
    fun toggleExpansion() {
        if (_activeType.value != IslandType.IDLE) {
            _isExpanded.value = !_isExpanded.value
        }
    }

    fun setExpanded(expanded: Boolean) {
        _isExpanded.value = expanded
    }

    // Master switch
    fun setEnabled(enabled: Boolean) {
        _isEnabled.value = enabled
        if (!enabled) {
            resetToIdle()
        }
    }

    // Position & sizing adjustments
    fun setYOffset(offset: Float) {
        _yOffsetDp.value = offset
    }

    fun setScaleFactor(scale: Float) {
        _scaleFactor.value = scale
    }

    // Reset helper
    fun resetToIdle() {
        _activeType.value = IslandType.IDLE
        _isExpanded.value = false
    }

    // 1. MUSIC CONTROLS
    fun triggerMusicSimulation() {
        cancelAutoCollapse()
        _activeType.value = IslandType.MUSIC
        _isExpanded.value = false
        togglePlayMusic()
    }

    fun togglePlayMusic() {
        val isNowPlaying = !_musicState.value.isPlaying
        _musicState.update { it.copy(isPlaying = isNowPlaying) }

        if (isNowPlaying) {
            startMusicProgress()
        } else {
            musicJob?.cancel()
        }
    }

    fun prevSong() {
        _musicState.update {
            it.copy(
                title = "Retro Cyber Wave",
                artist = "Synthesizer Kid",
                positionSeconds = 0,
                durationSeconds = 145
            )
        }
    }

    fun nextSong() {
        _musicState.update {
            it.copy(
                title = "Neon Nights Ride",
                artist = "Sunset Glider",
                positionSeconds = 0,
                durationSeconds = 210
            )
        }
    }

    private fun startMusicProgress() {
        musicJob?.cancel()
        musicJob = viewModelScope.launch {
            while (true) {
                delay(1000)
                _musicState.update {
                    var nextPos = it.positionSeconds + 1
                    if (nextPos >= it.durationSeconds) {
                        nextPos = 0
                    }
                    it.copy(positionSeconds = nextPos)
                }
            }
        }
    }

    // 2. TIMER CONTROLS
    fun triggerTimerSimulation(durationSeconds: Int = 60) {
        cancelAutoCollapse()
        _timerState.value = TimerState(
            isRunning = true,
            remainingSeconds = durationSeconds,
            initialSeconds = durationSeconds
        )
        _activeType.value = IslandType.TIMER
        _isExpanded.value = false
        startTimerCountdown()
    }

    fun toggleTimer() {
        val isCurrentlyRunning = _timerState.value.isRunning
        _timerState.update { it.copy(isRunning = !isCurrentlyRunning) }

        if (!isCurrentlyRunning) {
            startTimerCountdown()
        } else {
            timerJob?.cancel()
        }
    }

    fun stopTimer() {
        timerJob?.cancel()
        _timerState.value = TimerState(isRunning = false, remainingSeconds = 0)
        resetToIdle()
    }

    private fun startTimerCountdown() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (_timerState.value.remainingSeconds > 0 && _timerState.value.isRunning) {
                delay(1000)
                _timerState.update {
                    it.copy(remainingSeconds = it.remainingSeconds - 1)
                }
            }
            if (_timerState.value.remainingSeconds <= 0) {
                // Timer finished! Expand island to notify user
                _timerState.update { it.copy(isRunning = false) }
                _isExpanded.value = true
                // Speak/flash alert or keep expanded
                delay(5000)
                resetToIdle()
            }
        }
    }

    // 3. CALL CONTROLS
    fun triggerCallSimulation(name: String = "Sophia Vance", title: String = "Chief AI Architect") {
        cancelAutoCollapse()
        callJob?.cancel()
        _callState.value = CallState(
            callerName = name,
            callerTitle = title,
            status = CallStatus.INCOMING,
            durationSeconds = 0,
            avatarResId = _callState.value.avatarResId
        )
        _activeType.value = IslandType.CALL
        _isExpanded.value = true // Calls typically expand immediately to alert
    }

    fun answerCall() {
        _callState.update { it.copy(status = CallStatus.ONGOING) }
        _isExpanded.value = false // Shrinks to compact pill once answered, with call duration
        startCallTimer()
    }

    fun declineCall() {
        _callState.update { it.copy(status = CallStatus.ENDED) }
        callJob?.cancel()
        resetToIdle()
    }

    private fun startCallTimer() {
        callJob?.cancel()
        callJob = viewModelScope.launch {
            while (_callState.value.status == CallStatus.ONGOING) {
                delay(1000)
                _callState.update {
                    it.copy(durationSeconds = it.durationSeconds + 1)
                }
            }
        }
    }

    // 4. NOTIFICATION CONTROLS
    fun triggerNotificationSimulation(app: String, sender: String, text: String) {
        cancelAutoCollapse()
        _notificationState.value = NotificationState(
            appName = app,
            sender = sender,
            message = text
        )
        _activeType.value = IslandType.NOTIFICATION
        _isExpanded.value = true // Notifications expand first to show text

        // Auto collapse to compact pill after 4 seconds, and auto dismiss after 8 seconds
        startAutoCollapse(collapseDelay = 4500, idleDelay = 8000)
    }

    private fun startAutoCollapse(collapseDelay: Long, idleDelay: Long) {
        autoCollapseJob?.cancel()
        autoCollapseJob = viewModelScope.launch {
            delay(collapseDelay)
            _isExpanded.value = false
            delay(idleDelay - collapseDelay)
            if (_activeType.value == IslandType.NOTIFICATION) {
                resetToIdle()
            }
        }
    }

    private fun cancelAutoCollapse() {
        autoCollapseJob?.cancel()
    }

    // 5. BATTERY CHARGING CONTROLS
    fun triggerChargingSimulation(percent: Int = 88) {
        cancelAutoCollapse()
        _chargingState.value = ChargingState(
            percentage = percent,
            isConnected = true,
            showBanner = true
        )
        _activeType.value = IslandType.CHARGING
        _isExpanded.value = true // Expands into battery charging banner

        viewModelScope.launch {
            delay(3500)
            _isExpanded.value = false
            delay(1500)
            _chargingState.update { it.copy(isConnected = false, showBanner = false) }
            resetToIdle()
        }
    }

    // 6. GEMINI AI ASSISTANT CONTROLS
    fun askSmartIsland(query: String) {
        if (query.isBlank()) return
        cancelAutoCollapse()

        _assistantState.value = AssistantState(
            query = query,
            replyText = "",
            isThinking = true,
            error = null
        )
        _activeType.value = IslandType.ASSISTANT
        _isExpanded.value = true // Expand immediately to show thinking status

        viewModelScope.launch {
            val response = GeminiClient.generateResponse(query)
            _assistantState.update {
                it.copy(
                    isThinking = false,
                    replyText = response
                )
            }
            // Auto collapse reply after 8 seconds
            delay(8000)
            _isExpanded.value = false
            delay(2000)
            if (_activeType.value == IslandType.ASSISTANT) {
                resetToIdle()
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        musicJob?.cancel()
        timerJob?.cancel()
        callJob?.cancel()
        autoCollapseJob?.cancel()
    }
}
