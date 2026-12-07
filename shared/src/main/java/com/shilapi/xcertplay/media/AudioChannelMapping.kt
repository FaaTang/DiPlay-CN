package com.shilapi.xcertplay.media

import android.media.AudioManager

internal enum class AudioChannelMappingMode {
    MOBILE_COMPATIBLE,
    AUTOMOTIVE_BUS,
}

internal enum class AudioChannel {
    MEDIA,
    PHONE,
    ASSISTANT,
    NAVIGATION,
}

internal enum class AudioContentType {
    MUSIC,
    SPEECH,
}

internal data class AudioChannelSelection(
    val channel: AudioChannel,
    val contentType: AudioContentType,
    val streamType: Int = AudioManager.STREAM_MUSIC,
)

/**
 * Maps CarPlay stream metadata to Android audio routing values.
 *
 * Each selection carries the [AudioChannel] / [AudioContentType] pair used for usage-based
 * AudioAttributes, plus the stream type used when the stream-type AudioTrack path is active.
 * Guidance resolves to [AudioChannel.NAVIGATION]. Automotive routing keeps compatibility
 * audio on the media bus, so it receives the configured media buffer and output route.
 */
internal object AudioChannelMapper {
    const val STREAM_TYPE_MAIN_HIGH_AUDIO = 102
    const val DEFAULT_NAVIGATION_STREAM_TYPE = 14

    fun map(
        audioType: String,
        payloadType: Int,
        mode: AudioChannelMappingMode,
        navigationStreamType: Int = DEFAULT_NAVIGATION_STREAM_TYPE,
    ): AudioChannelSelection {
        val normalized = audioType.lowercase()
        return when (mode) {
            AudioChannelMappingMode.MOBILE_COMPATIBLE -> mapMobileCompatible(normalized, payloadType, navigationStreamType)
            AudioChannelMappingMode.AUTOMOTIVE_BUS -> mapAutomotiveBus(normalized, payloadType, navigationStreamType)
        }
    }

    fun usesNavigationStream(audioType: String, payloadType: Int, advanced: Boolean): Boolean =
        !advanced && map(audioType, payloadType, AudioChannelMappingMode.MOBILE_COMPATIBLE).channel == AudioChannel.NAVIGATION

    /**
     * Chooses the AudioTrack stream override for a mapped CarPlay channel.
     *
     * `0` keeps usage-based routing. A non-zero Settings value forces that legacy stream.
     * For navigation with automatic routing, AOSP maps navigation-guidance usage to
     * [AudioManager.STREAM_MUSIC], so guidance and music share one volume on typical Android 11
     * car ROMs. Prefer the mapped dedicated navigation stream (BYD uses 14/15) unless advanced
     * automotive usage routing is on; LegacyAudioFallback returns to usage when the ROM rejects
     * that stream.
     */
    fun resolveStreamOverride(
        selection: AudioChannelSelection,
        mediaChannel: Int,
        navigationChannel: Int,
        advancedMapping: Boolean,
    ): Int = navigationStreamCandidates(selection, mediaChannel, navigationChannel, advancedMapping)
        .firstOrNull() ?: 0

    /**
     * Legacy stream IDs to try for [selection], in order. Automatic navigation tries the preferred
     * car stream and then the other common BYD navigation id (14/15) before usage fallback.
     */
    fun navigationStreamCandidates(
        selection: AudioChannelSelection,
        mediaChannel: Int,
        navigationChannel: Int,
        advancedMapping: Boolean,
    ): List<Int> = when (selection.channel) {
        AudioChannel.MEDIA -> listOfNotNull(mediaChannel.takeIf { it != 0 })
        AudioChannel.NAVIGATION -> when {
            navigationChannel != 0 -> listOf(navigationChannel)
            advancedMapping -> emptyList()
            else -> {
                val preferred = selection.streamType.takeIf { it in 1..20 && it != AudioManager.STREAM_MUSIC }
                    ?: DEFAULT_NAVIGATION_STREAM_TYPE
                val alternate = when (preferred) {
                    14 -> 15
                    15 -> 14
                    else -> DEFAULT_NAVIGATION_STREAM_TYPE.takeIf { it != preferred }
                }
                listOfNotNull(preferred, alternate).distinct()
            }
        }
        else -> emptyList()
    }

    /**
     * When the car Bluetooth radio is off there is no SCO, so a CarPlay telephony stream has to
     * play on the media speaker instead of the phone usage.
     */
    fun playCallOnSpeaker(selection: AudioChannelSelection): AudioChannelSelection =
        if (selection.channel == AudioChannel.PHONE) {
            AudioChannelSelection(AudioChannel.MEDIA, AudioContentType.SPEECH, selection.streamType)
        } else {
            selection
        }

    private fun mapMobileCompatible(
        audioType: String,
        payloadType: Int,
        navigationStreamType: Int,
    ): AudioChannelSelection = when (audioType) {
        "telephony" -> AudioChannelSelection(AudioChannel.PHONE, AudioContentType.SPEECH)
        "speechrecognition" ->
            AudioChannelSelection(AudioChannel.ASSISTANT, AudioContentType.SPEECH)
        "media" -> AudioChannelSelection(AudioChannel.MEDIA, AudioContentType.MUSIC)
        "default", "alert", "compatibility" ->
            AudioChannelSelection(AudioChannel.NAVIGATION, AudioContentType.SPEECH, navigationStreamType)
        else -> mainHighAudioOrNavigation(payloadType, navigationStreamType)
    }

    private fun mapAutomotiveBus(
        audioType: String,
        payloadType: Int,
        navigationStreamType: Int,
    ): AudioChannelSelection = when (audioType) {
        "telephony" -> AudioChannelSelection(AudioChannel.PHONE, AudioContentType.SPEECH)
        "speechrecognition" ->
            AudioChannelSelection(AudioChannel.ASSISTANT, AudioContentType.SPEECH)
        "media", "compatibility" ->
            AudioChannelSelection(AudioChannel.MEDIA, AudioContentType.MUSIC)
        "default", "alert" -> AudioChannelSelection(AudioChannel.NAVIGATION, AudioContentType.SPEECH, navigationStreamType)
        else -> mainHighAudioOrNavigation(payloadType, navigationStreamType)
    }

    private fun mainHighAudioOrNavigation(payloadType: Int, navigationStreamType: Int): AudioChannelSelection =
        if (payloadType == STREAM_TYPE_MAIN_HIGH_AUDIO) {
            AudioChannelSelection(AudioChannel.MEDIA, AudioContentType.MUSIC)
        } else {
            AudioChannelSelection(AudioChannel.NAVIGATION, AudioContentType.SPEECH, navigationStreamType)
        }
}
