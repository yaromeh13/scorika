package ir.scorika.core.music.parser

import ir.scorika.core.music.model.*
import org.w3c.dom.Element
import org.w3c.dom.Node
import org.xml.sax.InputSource
import java.io.StringReader
import javax.xml.XMLConstants
import javax.xml.parsers.DocumentBuilderFactory

/**
 * Initial secure score-partwise MusicXML reader.
 * The original XML is retained in ScoreSource even when a construct is not interpreted yet.
 */
class MusicXmlParser {
    fun parse(xml: String): Score {
        require(xml.isNotBlank()) { "MusicXML document is empty" }
        val builder = secureFactory().newDocumentBuilder().apply {
            setEntityResolver { _, _ -> InputSource(StringReader("")) }
        }
        val document = builder.parse(InputSource(StringReader(xml)))
        val root = document.documentElement
        require(root.tagName == "score-partwise") {
            "This importer version supports MusicXML score-partwise documents."
        }

        val diagnostics = mutableListOf<ScoreDiagnostic>()
        val definitions = parsePartDefinitions(root)
        val parts = mutableListOf<Part>()
        val tempos = mutableListOf<TempoChange>()
        val repeats = mutableListOf<RepeatInstruction>()
        val dynamics = mutableListOf<DynamicMark>()
        val dynamicWedges = mutableListOf<DynamicWedgeMark>()

        directChildren(root, "part").forEachIndexed { partIndex, partNode ->
            val partId = partNode.attr("id").ifBlank { "part-" + (partIndex + 1) }
            val definition = definitions[partId]
            val partName = definition?.name?.takeIf { it.isNotBlank() } ?: partId
            var divisions = 1L
            var staffCount = 1
            var currentTime: TimeSignature? = null
            var currentKeySignatures = emptyList<KeySignature>()
            val clefs = mutableMapOf<Int, MutableList<ClefChange>>()
            val voices = linkedSetOf<Voice>()
            val measures = mutableListOf<Measure>()
            var absoluteStart = Rational.ZERO

            directChildren(partNode, "measure").forEachIndexed { measureIndex, measureNode ->
                val measureNumber = measureNode.attr("number").ifBlank { (measureIndex + 1).toString() }
                val measureId = partId + ":measure:" + measureIndex
                var cursor = Rational.ZERO
                var furthest = Rational.ZERO
                var elementIndex = 0
                val elements = mutableListOf<ScoreElement>()
                val barlines = mutableListOf<BarlineMark>()
                var measureStartKeySignatures = currentKeySignatures
                val keySignatureChanges = mutableListOf<KeySignatureChange>()
                val lastOnsetByVoice = mutableMapOf<String, Rational>()
                val chordGroupByVoice = mutableMapOf<String, String>()

                directElementChildren(measureNode).forEach { child ->
                    when (child.tagName) {
                        "attributes" -> {
                            child.childText("divisions")?.toLongOrNull()?.let {
                                require(it > 0L) { "MusicXML divisions must be positive" }
                                divisions = it
                            }
                            child.childText("staves")?.toIntOrNull()?.let {
                                staffCount = it.coerceAtLeast(1)
                            }
                            directChild(child, "time")?.let { time ->
                                val beats = time.childText("beats")?.toIntOrNull()
                                val beatType = time.childText("beat-type")?.toIntOrNull()
                                if (beats != null && beatType != null && beats > 0 && beatType > 0) {
                                    currentTime = TimeSignature(beats, beatType)
                                } else {
                                    diagnostics += ScoreDiagnostic("invalid-time-signature", "Invalid time signature in " + measureId)
                                }
                            }
                            var keyChanged = false
                            val changedKeys = mutableListOf<KeySignature>()
                            directChildren(child, "key").forEach { keyNode ->
                                val parsedKey = parseKeySignature(keyNode)
                                if (parsedKey == null) {
                                    diagnostics += ScoreDiagnostic(
                                        "invalid-key-signature",
                                        "Ignored an incomplete or invalid key signature in $measureId."
                                    )
                                } else {
                                    val previousKeys = currentKeySignatures
                                    val effectiveKey = withImplicitKeyCancellation(parsedKey, previousKeys)
                                    currentKeySignatures = if (effectiveKey.staffNumber == null) {
                                        listOf(effectiveKey)
                                    } else {
                                        previousKeys
                                            .filterNot { it.staffNumber == effectiveKey.staffNumber } + effectiveKey
                                    }
                                    changedKeys += effectiveKey
                                    if (parsedKey.staffNumber == null && parsedKey.fifths == 0 &&
                                        parsedKey.alterations.isEmpty() && parsedKey.cancelFifths == null
                                    ) {
                                        // A global C signature can replace different traditional
                                        // per-staff signatures; retain each staff's own cancellation.
                                        changedKeys += previousKeys.filter {
                                            it.staffNumber != null && it.alterations.isEmpty() && it.fifths != 0
                                        }.map { previous ->
                                            parsedKey.copy(
                                                staffNumber = previous.staffNumber,
                                                cancelFifths = previous.fifths
                                            )
                                        }
                                    }
                                    keyChanged = true
                                }
                            }
                            if (keyChanged) {
                                val changePosition = MusicalPosition(absoluteStart + cursor)
                                val previousChange = keySignatureChanges.lastOrNull()
                                if (previousChange?.position == changePosition) {
                                    val combinedChanges = previousChange.changedSignatures.toMutableList()
                                    changedKeys.forEach { changed ->
                                        if (changed.staffNumber == null) {
                                            combinedChanges.clear()
                                        } else {
                                            combinedChanges.removeAll { it.staffNumber == changed.staffNumber }
                                        }
                                        combinedChanges += changed
                                    }
                                    keySignatureChanges[keySignatureChanges.lastIndex] = KeySignatureChange(
                                        changePosition, currentKeySignatures, combinedChanges
                                    )
                                } else {
                                    keySignatureChanges += KeySignatureChange(
                                        changePosition, currentKeySignatures, changedKeys
                                    )
                                }
                                if (cursor == Rational.ZERO) {
                                    measureStartKeySignatures = currentKeySignatures
                                }
                            }
                            directChildren(child, "clef").forEach { clef ->
                                val number = clef.attr("number").toIntOrNull() ?: 1
                                clefs.getOrPut(number) { mutableListOf() } += ClefChange(
                                    MusicalPosition(absoluteStart + cursor),
                                    clef.childText("sign") ?: "unknown",
                                    clef.childText("line")?.toIntOrNull(),
                                    clef.childText("clef-octave-change")?.toIntOrNull() ?: 0
                                )
                            }
                        }
                        "note" -> {
                            val voiceId = child.childText("voice") ?: "1"
                            val staffNumber = (child.childText("staff")?.toIntOrNull() ?: 1).coerceAtLeast(1)
                            voices += Voice(voiceId, staffNumber)
                            val ticks = child.childText("duration")?.toLongOrNull() ?: 0L
                            val duration = MusicalDuration(Rational.of(ticks, divisions))
                            val chordTone = directChild(child, "chord") != null
                            val grace = directChild(child, "grace") != null
                            val onset = if (chordTone) lastOnsetByVoice[voiceId] ?: cursor else cursor
                            val elementId = partId + ":" + measureIndex + ":" + elementIndex++
                            val chordGroupId = if (chordTone) chordGroupByVoice[voiceId] else null
                            if (!chordTone) {
                                lastOnsetByVoice[voiceId] = cursor
                                chordGroupByVoice[voiceId] = elementId
                            }

                            val restNode = directChild(child, "rest")
                            if (restNode != null) {
                                elements += Rest(
                                    elementId, partId, measureId, staffNumber, voiceId,
                                    MusicalPosition(absoluteStart + onset), duration,
                                    restNode.attr("measure") == "yes",
                                    directChildren(child, "dot").size,
                                    parseRestDisplayPitch(child)
                                )
                            } else {
                                val pitchNode = directChild(child, "pitch")
                                val accidental = directChild(child, "accidental")?.textContent?.trim()
                                val pitch = pitchNode?.let { parsePitch(it, accidental) }
                                if (pitch == null) {
                                    diagnostics += ScoreDiagnostic(
                                        "unpitched-or-incomplete-note",
                                        "Note " + elementId + " has no standard pitch; original XML remains available."
                                    )
                                }
                                val notationNodes = directChildren(child, "notations")
                                val articulations = notationNodes.flatMap { notations ->
                                    directChild(notations, "articulations")
                                        ?.let { directElementChildren(it).map(Element::getTagName) }
                                        .orEmpty()
                                }
                                val articulationMarks = notationNodes.flatMap { notations ->
                                    directChild(notations, "articulations")?.let { group ->
                                        directElementChildren(group).map { mark ->
                                            NotationMark(
                                                name = mark.tagName,
                                                placement = mark.attr("placement").takeIf(String::isNotBlank)
                                                    ?: group.attr("placement").takeIf(String::isNotBlank),
                                                defaultX = mark.attr("default-x").toFloatOrNull()
                                                    ?: group.attr("default-x").toFloatOrNull(),
                                                defaultY = mark.attr("default-y").toFloatOrNull()
                                                    ?: group.attr("default-y").toFloatOrNull(),
                                                relativeX = mark.attr("relative-x").toFloatOrNull()
                                                    ?: group.attr("relative-x").toFloatOrNull(),
                                                relativeY = mark.attr("relative-y").toFloatOrNull()
                                                    ?: group.attr("relative-y").toFloatOrNull(),
                                                smuflGlyphName = mark.attr("smufl").takeIf(String::isNotBlank),
                                                printObject = !mark.attr("print-object").equals("no", true)
                                            )
                                        }
                                    }.orEmpty()
                                }
                                val ornaments = notationNodes.flatMap { notations ->
                                    directChild(notations, "ornaments")
                                        ?.let { directElementChildren(it).map(Element::getTagName) }
                                        .orEmpty()
                                }
                                val ornamentMarks = notationNodes.flatMap { notations ->
                                    directChild(notations, "ornaments")?.let { group ->
                                        directElementChildren(group).map { mark ->
                                            NotationMark(
                                                name = mark.tagName,
                                                placement = mark.attr("placement").takeIf(String::isNotBlank)
                                                    ?: group.attr("placement").takeIf(String::isNotBlank),
                                                defaultX = mark.attr("default-x").toFloatOrNull()
                                                    ?: group.attr("default-x").toFloatOrNull(),
                                                defaultY = mark.attr("default-y").toFloatOrNull()
                                                    ?: group.attr("default-y").toFloatOrNull(),
                                                relativeX = mark.attr("relative-x").toFloatOrNull()
                                                    ?: group.attr("relative-x").toFloatOrNull(),
                                                relativeY = mark.attr("relative-y").toFloatOrNull()
                                                    ?: group.attr("relative-y").toFloatOrNull(),
                                                smuflGlyphName = mark.attr("smufl").takeIf(String::isNotBlank),
                                                printObject = !mark.attr("print-object").equals("no", true)
                                            )
                                        }
                                    }.orEmpty()
                                }
                                val technical = notationNodes.flatMap { notations ->
                                    directChild(notations, "technical")
                                        ?.let { technicalNode ->
                                            directElementChildren(technicalNode).map { mark ->
                                                TechnicalMark(
                                                    name = mark.tagName,
                                                    placement = mark.attr("placement")
                                                        .takeIf(String::isNotBlank)
                                                        ?: technicalNode.attr("placement").takeIf(String::isNotBlank),
                                                    defaultX = mark.attr("default-x").toFloatOrNull()
                                                        ?: technicalNode.attr("default-x").toFloatOrNull(),
                                                    defaultY = mark.attr("default-y").toFloatOrNull()
                                                        ?: technicalNode.attr("default-y").toFloatOrNull(),
                                                    relativeX = mark.attr("relative-x").toFloatOrNull()
                                                        ?: technicalNode.attr("relative-x").toFloatOrNull(),
                                                    relativeY = mark.attr("relative-y").toFloatOrNull()
                                                        ?: technicalNode.attr("relative-y").toFloatOrNull(),
                                                    smuflGlyphName = mark.attr("smufl").takeIf(String::isNotBlank),
                                                    printObject = !mark.attr("print-object").equals("no", true),
                                                    text = mark.textContent.trim().takeIf(String::isNotBlank)
                                                )
                                            }
                                        }.orEmpty()
                                }
                                val ties = linkedSetOf<String>()
                                directChildren(child, "tie").forEach {
                                    it.attr("type").takeIf(String::isNotBlank)?.let(ties::add)
                                }
                                notationNodes.forEach { notations ->
                                    directChildren(notations, "tied").forEach {
                                        it.attr("type").takeIf(String::isNotBlank)?.let(ties::add)
                                    }
                                }
                                elements += Note(
                                    id = elementId,
                                    partId = partId,
                                    measureId = measureId,
                                    staffNumber = staffNumber,
                                    voiceId = voiceId,
                                    position = MusicalPosition(absoluteStart + onset),
                                    duration = if (grace) MusicalDuration.ZERO else duration,
                                    pitch = pitch,
                                    chordGroupId = chordGroupId,
                                    sourceInstrumentId = directChild(child, "instrument")?.attr("id"),
                                    notation = NoteNotation(
                                        child.childText("type"),
                                        directChildren(child, "dot").size,
                                        accidental,
                                        ties,
                                        grace,
                                        stemDirection = directChild(child, "stem")?.textContent?.trim(),
                                        beams = directChildren(child, "beam").map { beam ->
                                            BeamMark(
                                                beam.attr("number").toIntOrNull() ?: 1,
                                                beam.textContent.trim()
                                            )
                                        },
                                        notehead = directChild(child, "notehead")?.textContent?.trim(),
                                        articulations = articulations,
                                        ornaments = ornaments,
                                        accidentalSmufl = directChild(child, "accidental")
                                            ?.attr("smufl")?.takeIf(String::isNotBlank),
                                        technical = technical,
                                        articulationMarks = articulationMarks,
                                        ornamentMarks = ornamentMarks
                                    )
                                )
                                if (grace) {
                                    diagnostics += ScoreDiagnostic(
                                        "grace-note-policy-required",
                                        "Grace note " + elementId + " is preserved but has no playback timing policy."
                                    )
                                }
                            }
                            if (!chordTone && !grace) {
                                cursor += duration.quarterNotes
                                if (cursor > furthest) furthest = cursor
                            }
                        }
                        "backup", "forward" -> {
                            val ticks = child.childText("duration")?.toLongOrNull() ?: 0L
                            val amount = Rational.of(ticks, divisions)
                            cursor = if (child.tagName == "backup") cursor - amount else cursor + amount
                            if (cursor < Rational.ZERO) {
                                diagnostics += ScoreDiagnostic("negative-measure-cursor", "Backup moved before the start of " + measureId)
                                cursor = Rational.ZERO
                            }
                            if (cursor > furthest) furthest = cursor
                        }
                        "direction" -> {
                            val sound = findDescendant(child, "sound")
                            val soundBpm = sound?.attr("tempo")?.takeIf(String::isNotBlank)?.let {
                                runCatching { Rational.fromDecimal(it) }.getOrNull()
                            }
                            val metronomeBpm = parseMetronomeBpm(findDescendant(child, "metronome"))
                            val bpm = soundBpm ?: metronomeBpm
                            if (bpm != null && bpm > Rational.ZERO) {
                                tempos += TempoChange(MusicalPosition(absoluteStart + cursor), bpm)
                            }
                            val directionStaff = child.childText("staff")?.toIntOrNull()?.coerceAtLeast(1) ?: 1
                            val directionVoice = child.childText("voice")
                            val directionOffset = child.childText("offset")?.toLongOrNull()
                                ?.let { Rational.of(it, divisions) } ?: Rational.ZERO
                            val directionPosition = MusicalPosition(absoluteStart + cursor + directionOffset)
                            directChildren(child, "direction-type").forEach { directionType ->
                                directChildren(directionType, "dynamics").forEach { markGroup ->
                                    directElementChildren(markGroup).forEach { mark ->
                                        val visibleText = if (mark.tagName == "other-dynamics") mark.textContent.trim().ifBlank { "other" } else mark.tagName
                                        val rawFontSize = parseMusicXmlFontSize(mark.attr("font-size").ifBlank { markGroup.attr("font-size") })
                                        dynamics += DynamicMark(
                                            partId = partId, position = directionPosition, staffNumber = directionStaff,
                                            value = mark.tagName, displayText = visibleText,
                                            placement = mark.attr("placement").ifBlank { markGroup.attr("placement").ifBlank { child.attr("placement") } }.takeIf(String::isNotBlank),
                                            defaultX = mark.attr("default-x").toFloatOrNull() ?: markGroup.attr("default-x").toFloatOrNull() ?: child.attr("default-x").toFloatOrNull(),
                                            defaultY = mark.attr("default-y").toFloatOrNull() ?: markGroup.attr("default-y").toFloatOrNull() ?: child.attr("default-y").toFloatOrNull(),
                                            relativeX = mark.attr("relative-x").toFloatOrNull() ?: markGroup.attr("relative-x").toFloatOrNull() ?: child.attr("relative-x").toFloatOrNull(),
                                            relativeY = mark.attr("relative-y").toFloatOrNull() ?: markGroup.attr("relative-y").toFloatOrNull() ?: child.attr("relative-y").toFloatOrNull(),
                                            fontSize = rawFontSize,
                                            fontFamily = mark.attr("font-family").ifBlank { markGroup.attr("font-family") }.takeIf(String::isNotBlank),
                                            fontStyle = mark.attr("font-style").ifBlank { markGroup.attr("font-style") }.takeIf(String::isNotBlank),
                                            fontWeight = mark.attr("font-weight").ifBlank { markGroup.attr("font-weight") }.takeIf(String::isNotBlank),
                                            color = mark.attr("color").ifBlank { markGroup.attr("color") }.takeIf(String::isNotBlank),
                                            printObject = mark.attr("print-object") != "no" && markGroup.attr("print-object") != "no",
                                            voice = directionVoice
                                        )
                                    }
                                }
                                directChild(directionType, "wedge")?.let { wedge ->
                                    dynamicWedges += DynamicWedgeMark(
                                        partId = partId, position = directionPosition, staffNumber = directionStaff,
                                        type = wedge.attr("type"), number = wedge.attr("number").toIntOrNull() ?: 1,
                                        spread = wedge.attr("spread").toFloatOrNull(), niente = wedge.attr("niente") == "yes",
                                        lineType = wedge.attr("line-type").takeIf(String::isNotBlank),
                                        placement = wedge.attr("placement").ifBlank { child.attr("placement") }.takeIf(String::isNotBlank),
                                        defaultX = wedge.attr("default-x").toFloatOrNull() ?: child.attr("default-x").toFloatOrNull(), defaultY = wedge.attr("default-y").toFloatOrNull() ?: child.attr("default-y").toFloatOrNull(),
                                        relativeX = wedge.attr("relative-x").toFloatOrNull() ?: child.attr("relative-x").toFloatOrNull(), relativeY = wedge.attr("relative-y").toFloatOrNull() ?: child.attr("relative-y").toFloatOrNull(),
                                        printObject = wedge.attr("print-object") != "no"
                                    )
                                }
                            }
                        }
                        "barline" -> {
                            val repeat = directChild(child, "repeat")
                            val ending = directChild(child, "ending")
                            barlines += BarlineMark(
                                location = child.attr("location").ifBlank { "right" },
                                style = directChild(child, "bar-style")?.textContent?.trim(),
                                repeatDirection = repeat?.attr("direction"),
                                repeatTimes = repeat?.attr("times")?.toIntOrNull(),
                                endingNumber = ending?.attr("number"),
                                endingType = ending?.attr("type")
                            )
                            if (repeat != null) {
                                repeats += RepeatInstruction(
                                    measureId,
                                    repeat.attr("direction"),
                                    repeat.attr("times").toIntOrNull()
                                )
                            }
                        }
                    }
                }

                // Keep the written duration as the real timeline length. The time
                // signature is only the nominal length: an implicit/pickup bar can be
                // shorter anywhere in the score and must not be padded for playback.
                val nominalDuration = currentTime?.measureLength()
                val isImplicit = measureNode.attr("implicit") == "yes" ||
                    (nominalDuration != null && furthest < nominalDuration.quarterNotes)
                val length = furthest
                measures += Measure(
                    measureId, measureNumber, measureIndex, MusicalPosition(absoluteStart),
                    MusicalDuration(length), currentTime, measureStartKeySignatures.firstOrNull(),
                    elements, barlines, measureStartKeySignatures, keySignatureChanges,
                    nominalDuration, isImplicit
                )
                absoluteStart += length
            }

            val staves = (1..staffCount).map { Staff(it, clefs[it].orEmpty().toList()) }
            parts += Part(
                partId, partName, definition?.abbreviation, definition?.instruments.orEmpty(),
                staves, voices.toList(), measures
            )
        }

        val title = directChild(root, "work")?.childText("work-title")
            ?: directChild(root, "movement-title")?.textContent?.trim()?.takeIf(String::isNotBlank)
        return Score(
            id = "musicxml-" + parts.joinToString("-") { it.id },
            title = title,
            parts = parts,
            tempoChanges = tempos.sortedBy { it.position },
            repeats = repeats,
            source = ScoreSource("MusicXML score-partwise", xml),
            diagnostics = diagnostics,
            dynamics = dynamics.sortedBy { it.position },
            dynamicWedges = dynamicWedges.sortedBy { it.position }
        )
    }

    private data class PartDefinition(
        val name: String?,
        val abbreviation: String?,
        val instruments: List<SourceInstrument>,
    )

    private fun parsePartDefinitions(root: Element): Map<String, PartDefinition> {
        val list = directChild(root, "part-list") ?: return emptyMap()
        return directChildren(list, "score-part").associate { scorePart ->
            val id = scorePart.attr("id")
            val scoreInstruments = directChildren(scorePart, "score-instrument").associateBy { it.attr("id") }
            val midiInstruments = directChildren(scorePart, "midi-instrument").associateBy { it.attr("id") }
            val instrumentIds = (scoreInstruments.keys + midiInstruments.keys).toSet()
            val instruments = instrumentIds.map { instrumentId ->
                val scoreInstrument = scoreInstruments[instrumentId]
                val midiInstrument = midiInstruments[instrumentId]
                SourceInstrument(
                    instrumentId,
                    scoreInstrument?.childText("instrument-name"),
                    scoreInstrument?.childText("instrument-sound"),
                    midiInstrument?.childText("midi-channel")?.toIntOrNull(),
                    midiInstrument?.childText("midi-program")?.toIntOrNull(),
                    midiInstrument?.childText("volume")?.let { runCatching { Rational.fromDecimal(it) }.getOrNull() },
                    midiInstrument?.childText("pan")?.let { runCatching { Rational.fromDecimal(it) }.getOrNull() }
                )
            }
            id to PartDefinition(
                scorePart.childText("part-name"),
                scorePart.childText("part-abbreviation"),
                instruments
            )
        }
    }

    private fun parseMetronomeBpm(node: Element?): Rational? {
        if (node == null) return null
        val perMinute = node.childText("per-minute")?.let {
            runCatching { Rational.fromDecimal(it) }.getOrNull()
        } ?: return null
        val beatUnit = when (node.childText("beat-unit")?.lowercase()) {
            "maxima" -> Rational.of(32)
            "long" -> Rational.of(16)
            "breve" -> Rational.of(8)
            "whole" -> Rational.of(4)
            "half" -> Rational.of(2)
            "quarter" -> Rational.ONE
            "eighth" -> Rational.of(1, 2)
            "16th" -> Rational.of(1, 4)
            "32nd" -> Rational.of(1, 8)
            "64th" -> Rational.of(1, 16)
            "128th" -> Rational.of(1, 32)
            else -> return null
        }
        var dotMultiplier = Rational.ONE
        var addition = Rational.of(1, 2)
        repeat(directChildren(node, "beat-unit-dot").size.coerceIn(0, 4)) {
            dotMultiplier += addition
            addition /= Rational.of(2)
        }
        return perMinute * beatUnit * dotMultiplier
    }

    /**
     * MusicXML specifies that a change to C major/A minor cancels the previous
     * traditional signature even when the optional <cancel> element is omitted.
     */
    private fun withImplicitKeyCancellation(
        key: KeySignature,
        active: List<KeySignature>,
    ): KeySignature {
        if (key.fifths != 0 || key.alterations.isNotEmpty() || key.cancelFifths != null) return key
        val previous = if (key.staffNumber == null) {
            active.firstOrNull { it.staffNumber == null }
        } else {
            active.firstOrNull { it.staffNumber == key.staffNumber }
                ?: active.firstOrNull { it.staffNumber == null }
        } ?: return key
        if (previous.alterations.isNotEmpty() || previous.fifths == 0) return key
        return key.copy(cancelFifths = previous.fifths)
    }

    private fun parseKeySignature(node: Element): KeySignature? {
        val children = directElementChildren(node)
        val fifthsNode = directChild(node, "fifths")
        val fifths = fifthsNode?.textContent?.trim()?.toIntOrNull()
        if (fifthsNode != null && (fifths == null || fifths !in -8..8)) return null
        val cancelNode = directChild(node, "cancel")
        val cancelFifths = cancelNode?.textContent?.trim()?.toIntOrNull()
        if (cancelNode != null && (cancelFifths == null || cancelFifths !in -8..8)) return null
        val staffNumberText = node.attr("number")
        val staffNumber = if (staffNumberText.isBlank()) null
            else staffNumberText.toIntOrNull()?.takeIf { it > 0 } ?: return null
        val custom = mutableListOf<KeySignatureAlteration>()
        var index = 0
        while (index < children.size) {
            if (children[index].tagName != "key-step") {
                index++
                continue
            }
            val stepNode = children.getOrNull(index + 1)?.takeIf { it.tagName == "key-alter" }
                ?: return null
            val step = runCatching {
                NoteStep.valueOf(children[index].textContent.trim().uppercase())
            }.getOrNull() ?: return null
            val alter = runCatching {
                Rational.fromDecimal(stepNode.textContent.trim())
            }.getOrNull() ?: return null
            index += 2
            val accidentalNode = children.getOrNull(index)?.takeIf { it.tagName == "key-accidental" }
            if (accidentalNode != null) index++
            custom += KeySignatureAlteration(
                step = step,
                alter = alter,
                accidental = accidentalNode?.textContent?.trim()?.takeIf(String::isNotBlank),
                smuflGlyphName = accidentalNode?.attr("smufl")?.takeIf(String::isNotBlank)
            )
        }
        // MusicXML requires either the traditional fifths form or the ordered
        // non-traditional key-step/key-alter form, never both.
        val mode = node.childText("mode")
        if ((fifths == null && custom.isEmpty()) || (fifths != null && custom.isNotEmpty()) ||
            (custom.isNotEmpty() && (cancelFifths != null || mode != null))) return null
        val currentEntryCount = if (custom.isNotEmpty()) custom.size else kotlin.math.abs(fifths ?: 0)
        val cancelledEntryCount = kotlin.math.abs(cancelFifths ?: 0)
        val keyOctaves = children.filter { it.tagName == "key-octave" }.mapNotNull { octaveNode ->
            val number = octaveNode.attr("number").toIntOrNull()?.takeIf { it > 0 } ?: return@mapNotNull null
            val cancel = octaveNode.attr("cancel").equals("yes", ignoreCase = true)
            val validCount = if (cancel) cancelledEntryCount else currentEntryCount
            if (number > validCount || (cancel && cancelFifths == null)) return@mapNotNull null
            val octave = octaveNode.textContent.trim().toIntOrNull() ?: return@mapNotNull null
            KeySignatureOctave(number = number, octave = octave, cancel = cancel)
        }
        return KeySignature(
            fifths = fifths ?: 0,
            mode = mode,
            staffNumber = staffNumber,
            alterations = custom,
            cancelFifths = cancelFifths,
            cancelLocation = cancelNode?.attr("location")?.takeIf(String::isNotBlank),
            keyOctaves = keyOctaves,
            printObject = !node.attr("print-object").equals("no", ignoreCase = true)
        )
    }

    private fun parsePitch(node: Element, accidental: String?): Pitch? {
        val step = node.childText("step")?.uppercase()?.let {
            runCatching { NoteStep.valueOf(it) }.getOrNull()
        } ?: return null
        val octave = node.childText("octave")?.toIntOrNull() ?: return null
        val alter = node.childText("alter")?.let {
            runCatching { Rational.fromDecimal(it) }.getOrNull()
        } ?: Rational.ZERO
        return Pitch(step, octave, alter, accidental)
    }

    /** MusicXML rest placement is defined only when both display-step and display-octave exist. */
    private fun parseRestDisplayPitch(noteNode: Element): Pitch? {
        val restNode = directChild(noteNode, "rest") ?: return null
        val step = restNode.childText("display-step")?.uppercase()?.let {
            runCatching { NoteStep.valueOf(it) }.getOrNull()
        } ?: return null
        val octave = restNode.childText("display-octave")?.toIntOrNull() ?: return null
        return Pitch(step, octave)
    }

    private fun parseMusicXmlFontSize(raw: String): Float? {
        val value = raw.trim().lowercase()
        val keywordSize = when (value) {
            "xx-small" -> 9f
            "x-small" -> 10f
            "small" -> 13f
            "medium" -> 16f
            "large" -> 19f
            "x-large" -> 24f
            "xx-large" -> 32f
            else -> null
        }
        if (keywordSize != null) return keywordSize
        val match = Regex("^([+-]?(?:[0-9]+(?:\\.[0-9]*)?|\\.[0-9]+))(pt|px)?$").matchEntire(value)
            ?: return null
        val amount = match.groupValues[1].toFloatOrNull() ?: return null
        return when (match.groupValues[2]) {
            "px" -> amount
            else -> amount * 4f / 3f
        }.takeIf { it > 0f }
    }

    private fun secureFactory() = DocumentBuilderFactory.newInstance().apply {
        isNamespaceAware = false
        isExpandEntityReferences = false
        runCatching { isXIncludeAware = false }
        runCatching { setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true) }
        runCatching { setFeature("http://xml.org/sax/features/external-general-entities", false) }
        runCatching { setFeature("http://xml.org/sax/features/external-parameter-entities", false) }
        runCatching { setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false) }
        runCatching { setAttribute("http://javax.xml.XMLConstants/property/accessExternalDTD", "") }
        runCatching { setAttribute("http://javax.xml.XMLConstants/property/accessExternalSchema", "") }
    }

    private fun directChild(node: Node, name: String): Element? =
        directElementChildren(node).firstOrNull { it.tagName == name }
    private fun directChildren(node: Node, name: String): List<Element> =
        directElementChildren(node).filter { it.tagName == name }
    private fun directElementChildren(node: Node): List<Element> {
        val result = mutableListOf<Element>()
        val children = node.childNodes
        for (index in 0 until children.length) {
            val child = children.item(index)
            if (child.nodeType == Node.ELEMENT_NODE) result += child as Element
        }
        return result
    }
    private fun Element.childText(name: String): String? =
        directChild(this, name)?.textContent?.trim()?.takeIf(String::isNotEmpty)
    private fun Element.attr(name: String): String =
        if (hasAttribute(name)) getAttribute(name) else ""
    private fun findDescendant(node: Node, name: String): Element? {
        val children = node.childNodes
        for (index in 0 until children.length) {
            val child = children.item(index)
            if (child.nodeType == Node.ELEMENT_NODE) {
                val element = child as Element
                if (element.tagName == name) return element
                findDescendant(element, name)?.let { return it }
            }
        }
        return null
    }
}
