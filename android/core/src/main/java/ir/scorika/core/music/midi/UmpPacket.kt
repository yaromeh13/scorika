package ir.scorika.core.music.midi

/** UMP words are 32-bit values; this representation supports 32/64/96/128-bit packets. */
data class UmpPacket(val words: List<Int>) {
    init { require(words.size in 1..4) }
    val messageType: Int get() = (words.first() ushr 28) and 0x0F
}

object Midi2NoteEncoder {
    private const val MT_MIDI2_CHANNEL_VOICE = 0x4
    private const val STATUS_NOTE_OFF = 0x8
    private const val STATUS_NOTE_ON = 0x9

    fun noteOn(
        group: Int, channel: Int, key: Int, velocity16: Int,
        attributeType: Int = 0, attributeData: Int = 0
    ) = encode(group, channel, STATUS_NOTE_ON, key, velocity16, attributeType, attributeData)

    fun noteOff(
        group: Int, channel: Int, key: Int, velocity16: Int = 0,
        attributeType: Int = 0, attributeData: Int = 0
    ) = encode(group, channel, STATUS_NOTE_OFF, key, velocity16, attributeType, attributeData)

    private fun encode(
        group: Int, channel: Int, status: Int, key: Int, velocity16: Int,
        attributeType: Int, attributeData: Int
    ): UmpPacket {
        require(group in 0..15)
        require(channel in 0..15)
        require(key in 0..127)
        require(velocity16 in 0..65535)
        require(attributeType in 0..255)
        require(attributeData in 0..65535)
        val first = (MT_MIDI2_CHANNEL_VOICE shl 28) or (group shl 24) or
            (status shl 20) or (channel shl 16) or (key shl 8) or attributeType
        val second = (velocity16 shl 16) or attributeData
        return UmpPacket(listOf(first, second))
    }
}
