package com.example.ui

enum class IslandType {
    IDLE,
    MUSIC,
    TIMER,
    CALL,
    NOTIFICATION,
    CHARGING,
    ASSISTANT
}

enum class CallStatus {
    INCOMING,
    ONGOING,
    ENDED
}

data class MusicState(
    val title: String = "Starlight Horizon",
    val artist: String = "Cyber Voyager",
    val isPlaying: Boolean = false,
    val positionSeconds: Int = 42,
    val durationSeconds: Int = 180,
    val coverResId: Int? = null
)

data class TimerState(
    val isRunning: Boolean = false,
    val remainingSeconds: Int = 60,
    val initialSeconds: Int = 60
)

data class CallState(
    val callerName: String = "Sophia Vance",
    val callerTitle: String = "Chief AI Architect",
    val status: CallStatus = CallStatus.ENDED,
    val durationSeconds: Int = 0,
    val avatarResId: Int? = null
)

data class NotificationState(
    val appName: String = "Messages",
    val sender: String = "Marcus Aurelius",
    val message: String = "Be content with what you have; rejoice in the way things are.",
    val timeString: String = "Now"
)

data class ChargingState(
    val percentage: Int = 78,
    val isConnected: Boolean = false,
    val showBanner: Boolean = false
)

data class AssistantState(
    val query: String = "",
    val replyText: String = "",
    val isThinking: Boolean = false,
    val error: String? = null
)
