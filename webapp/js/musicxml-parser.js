(function (root) {
    "use strict";

    var HMAPI = root.HMAPI = root.HMAPI || {};

    function localName(node) {
        if (!node) return "";
        return String(node.localName || node.nodeName || node.tagName || "")
            .replace(/^.*:/, "")
            .toLowerCase();
    }

    function directChildren(node, name) {
        var result = [];
        if (!node || !node.childNodes) return result;
        for (var i = 0; i < node.childNodes.length; i++) {
            var child = node.childNodes[i];
            if (child.nodeType === 1 && (!name || localName(child) === name)) {
                result.push(child);
            }
        }
        return result;
    }

    function firstDirect(node, name) {
        var list = directChildren(node, name);
        return list.length ? list[0] : null;
    }

    function textDirect(node, name, fallback) {
        var child = firstDirect(node, name);
        if (!child) return fallback === undefined ? null : fallback;
        var value = child.textContent;
        return value == null ? (fallback === undefined ? null : fallback) : String(value).trim();
    }

    function descendants(node, name) {
        var result = [];
        if (!node) return result;
        var all = node.getElementsByTagName ? node.getElementsByTagName("*") : [];
        for (var i = 0; i < all.length; i++) {
            if (localName(all[i]) === name) result.push(all[i]);
        }
        return result;
    }

    function number(value, fallback) {
        var parsed = value === null || value === undefined || value === "" ? NaN : Number(value);
        return isFinite(parsed) ? parsed : fallback;
    }

    function cloneObject(value) {
        var result = {};
        for (var key in value) {
            if (Object.prototype.hasOwnProperty.call(value, key)) {
                var item = value[key];
                if (item && typeof item === "object" && !Array.isArray(item)) {
                    result[key] = cloneObject(item);
                } else if (Array.isArray(item)) {
                    result[key] = item.slice();
                } else {
                    result[key] = item;
                }
            }
        }
        return result;
    }

    function parseBeatCount(value) {
        if (!value) return 4;
        return String(value).split("+").reduce(function (sum, item) {
            return sum + number(item, 0);
        }, 0) || 4;
    }

    function timeDurationQuarter(time) {
        if (!time) return 4;
        if (time.senzaMisura) return 0;
        var beats = parseBeatCount(time.beats);
        var beatType = number(time.beatType, 4);
        return beatType > 0 ? beats * 4 / beatType : 4;
    }

    function noteTypeQuarter(type) {
        var values = {
            maxima: 32, long: 16, breve: 8, whole: 4, half: 2,
            quarter: 1, eighth: 0.5, "16th": 0.25, "32nd": 0.125,
            "64th": 0.0625, "128th": 0.03125, "256th": 0.015625
        };
        return values[type] || 0;
    }

    function dottedDuration(base, dots) {
        var multiplier = 1;
        var addition = 0.5;
        for (var i = 0; i < dots; i++) {
            multiplier += addition;
            addition /= 2;
        }
        return base * multiplier;
    }

    function alterText(alter) {
        if (alter === null || alter === undefined || alter === "") return "";
        var value = number(alter, 0);
        if (value === 0) return "";
        if (value === 1) return "#";
        if (value === -1) return "b";
        if (value === 2) return "##";
        if (value === -2) return "bb";
        if (value === 0.5) return "+";
        if (value === -0.5) return "-";
        return String(value);
    }

    function keyName(fifths) {
        var map = {
            "-7": "Cb", "-6": "Gb", "-5": "Db", "-4": "Ab",
            "-3": "Eb", "-2": "Bb", "-1": "F", "0": "C",
            "1": "G", "2": "D", "3": "A", "4": "E",
            "5": "B", "6": "F#", "7": "C#"
        };
        return map[String(fifths)] || "C";
    }

    function clefName(sign, line) {
        var map = {
            G2: "treble", F4: "bass", C3: "alto", G4: "tenor",
            G1: "french", F3: "baritone", percussion: "percussion",
            TAB: "tab"
        };
        return map[String(sign || "") + String(line || "")] ||
            (String(sign || "").toLowerCase() === "percussion" ? "percussion" : null);
    }

    function readInstrument(scorePart) {
        var result = {};
        if (!scorePart) return result;

        var partName = textDirect(scorePart, "part-name", null);
        var abbreviation = textDirect(scorePart, "part-abbreviation", null);
        if (partName) result.name = partName;
        if (abbreviation) result.abbreviation = abbreviation;

        var scoreInstruments = directChildren(scorePart, "score-instrument");
        var midiInstruments = directChildren(scorePart, "midi-instrument");
        result.instruments = [];

        for (var i = 0; i < scoreInstruments.length; i++) {
            var scoreInstrument = scoreInstruments[i];
            var instrumentId = scoreInstrument.getAttribute("id") || null;
            var matchingMidi = null;
            for (var m = 0; m < midiInstruments.length; m++) {
                if (midiInstruments[m].getAttribute("id") === instrumentId) {
                    matchingMidi = midiInstruments[m];
                    break;
                }
            }
            result.instruments.push({
                id: instrumentId,
                name: textDirect(scoreInstrument, "instrument-name", null),
                sound: textDirect(scoreInstrument, "instrument-sound", null),
                midiProgram: matchingMidi ? number(textDirect(matchingMidi, "midi-program", null), null) : null,
                midiChannel: matchingMidi ? number(textDirect(matchingMidi, "midi-channel", null), null) : null
            });
        }

        if (midiInstruments.length && !result.instruments.length) {
            for (var j = 0; j < midiInstruments.length; j++) {
                result.instruments.push({
                    id: midiInstruments[j].getAttribute("id") || null,
                    name: null,
                    sound: null,
                    midiProgram: number(textDirect(midiInstruments[j], "midi-program", null), null),
                    midiChannel: number(textDirect(midiInstruments[j], "midi-channel", null), null)
                });
            }
        }

        var first = result.instruments[0] || {};
        if (typeof first.midiProgram === "number") result.midiProgram = first.midiProgram;
        if (typeof first.midiChannel === "number") result.midiChannel = first.midiChannel;
        if (first.sound) result.sound = first.sound;
        if (first.name) result.instrumentName = first.name;
        return result;
    }

    function applyAttributes(attributesNode, state, measure, onset) {
        if (!attributesNode) return;

        var changed = {
            divisions: false,
            staves: false,
            time: false,
            key: false,
            clefStaffs: [],
            transpose: false
        };

        var divisions = textDirect(attributesNode, "divisions", null);
        if (divisions !== null) {
            var parsedDivisions = number(divisions, state.divisions);
            if (parsedDivisions > 0) {
                state.divisions = parsedDivisions;
                changed.divisions = true;
            }
        }

        var staves = textDirect(attributesNode, "staves", null);
        if (staves !== null) {
            state.staves = Math.max(1, number(staves, state.staves));
            changed.staves = true;
        }

        var timeNodes = directChildren(attributesNode, "time");
        if (timeNodes.length) changed.time = true;
        for (var t = 0; t < timeNodes.length; t++) {
            var timeNode = timeNodes[t];
            state.time = {
                beats: textDirect(timeNode, "beats", "4"),
                beatType: number(textDirect(timeNode, "beat-type", "4"), 4),
                symbol: timeNode.getAttribute("symbol") || null,
                senzaMisura: timeNode.getAttribute("senza-misura") || null
            };
        }

        var keyNodes = directChildren(attributesNode, "key");
        if (keyNodes.length) changed.key = true;
        for (var k = 0; k < keyNodes.length; k++) {
            var keyNode = keyNodes[k];
            state.key = {
                fifths: number(textDirect(keyNode, "fifths", "0"), 0),
                mode: textDirect(keyNode, "mode", "major"),
                name: keyName(textDirect(keyNode, "fifths", "0"))
            };
        }

        var clefNodes = directChildren(attributesNode, "clef");
        for (var c = 0; c < clefNodes.length; c++) {
            var clefNode = clefNodes[c];
            var staffNumber = Math.max(1, number(clefNode.getAttribute("number"), 1));
            var sign = textDirect(clefNode, "sign", null);
            var line = textDirect(clefNode, "line", null);
            state.clefs[staffNumber] = {
                sign: sign,
                line: line,
                octaveChange: number(textDirect(clefNode, "clef-octave-change", "0"), 0),
                name: clefName(sign, line)
            };
            if (changed.clefStaffs.indexOf(staffNumber) === -1) {
                changed.clefStaffs.push(staffNumber);
            }
        }

        var transpose = firstDirect(attributesNode, "transpose");
        if (transpose) {
            changed.transpose = true;
            state.transpose = {
                diatonic: number(textDirect(transpose, "diatonic", "0"), 0),
                chromatic: number(textDirect(transpose, "chromatic", "0"), 0),
                octaveChange: number(textDirect(transpose, "octave-change", "0"), 0)
            };
        }

        measure.attributeChanges.push({
            onsetQuarter: onset,
            changed: changed,
            divisions: state.divisions,
            staves: state.staves,
            time: cloneObject(state.time),
            key: cloneObject(state.key),
            clefs: cloneObject(state.clefs),
            transpose: cloneObject(state.transpose)
        });
    }

    function parsePitch(noteNode) {
        var pitch = firstDirect(noteNode, "pitch");
        if (!pitch) return null;
        var step = textDirect(pitch, "step", "");
        var octave = number(textDirect(pitch, "octave", null), null);
        var alter = number(textDirect(pitch, "alter", "0"), 0);
        return {
            step: step,
            octave: octave,
            alter: alter,
            accidentalText: alterText(alter),
            name: step + alterText(alter) + (octave === null ? "" : octave)
        };
    }

    function parseTuplet(noteNode, state, streamKey) {
        var timeModification = firstDirect(noteNode, "time-modification");
        var notations = firstDirect(noteNode, "notations");
        var tuplets = notations ? directChildren(notations, "tuplet") : [];
        var tm = null;

        if (timeModification) {
            tm = {
                actualNotes: number(textDirect(timeModification, "actual-notes", "0"), 0),
                normalNotes: number(textDirect(timeModification, "normal-notes", "0"), 0),
                normalType: textDirect(timeModification, "normal-type", null),
                normalDots: timeModification ? directChildren(timeModification, "normal-dot").length : 0
            };
        }

        var marker = null;
        for (var i = 0; i < tuplets.length; i++) {
            var type = tuplets[i].getAttribute("type") || "";
            if (type === "start") {
                state.tuplets[streamKey] = tm || state.tuplets[streamKey] || null;
                marker = {
                    type: "start",
                    actual: tm ? tm.actualNotes : null,
                    normal: tm ? tm.normalNotes : null,
                    bracket: tuplets[i].getAttribute("bracket") === "yes",
                    number: number(tuplets[i].getAttribute("number"), 1)
                };
            } else if (type === "stop") {
                marker = { type: "stop", number: number(tuplets[i].getAttribute("number"), 1) };
                delete state.tuplets[streamKey];
            }
        }

        if (!marker && state.tuplets[streamKey]) {
            marker = {
                type: "continue",
                actual: state.tuplets[streamKey].actualNotes,
                normal: state.tuplets[streamKey].normalNotes
            };
        }

        return { timeModification: tm, marker: marker };
    }

    function parseNote(noteNode, state, cursor, measure, streamStarts, order) {
        var voice = textDirect(noteNode, "voice", "1");
        var staff = Math.max(1, number(textDirect(noteNode, "staff", "1"), 1));
        var streamKey = String(staff) + "|" + String(voice);
        var durationTicks = number(textDirect(noteNode, "duration", null), null);
        var type = textDirect(noteNode, "type", "");
        var dots = directChildren(noteNode, "dot").length;
        var grace = !!firstDirect(noteNode, "grace");
        var chord = !!firstDirect(noteNode, "chord");
        var durationQuarter = durationTicks !== null
            ? durationTicks / state.divisions
            : dottedDuration(noteTypeQuarter(type), dots);

        if (grace) durationQuarter = 0;

        var onset = chord && streamStarts[streamKey] !== undefined
            ? streamStarts[streamKey]
            : cursor.value;

        var restNode = firstDirect(noteNode, "rest");
        var pitch = parsePitch(noteNode);
        var tuplet = parseTuplet(noteNode, state, streamKey);
        var beams = directChildren(noteNode, "beam").map(function (beam) {
            return {
                number: number(beam.getAttribute("number"), 1),
                type: String(beam.textContent || "").trim()
            };
        });

        var notations = firstDirect(noteNode, "notations");
        var articulations = [];
        if (notations) {
            var articulationContainers = directChildren(notations, "articulations");
            for (var ac = 0; ac < articulationContainers.length; ac++) {
                var articulationNodes = directChildren(articulationContainers[ac]);
                for (var ai = 0; ai < articulationNodes.length; ai++) {
                    articulations.push({
                        type: localName(articulationNodes[ai]),
                        placement: articulationNodes[ai].getAttribute("placement") || null
                    });
                }
            }
            var technicalContainers = directChildren(notations, "technical");
            for (var tc = 0; tc < technicalContainers.length; tc++) {
                var technicalNodes = directChildren(technicalContainers[tc]);
                for (var ti = 0; ti < technicalNodes.length; ti++) {
                    articulations.push({ type: localName(technicalNodes[ti]), category: "technical" });
                }
            }
        }

        var tieNodes = directChildren(noteNode, "tie");
        if (notations) {
            var tiedNodes = descendants(notations, "tied");
            tieNodes = tieNodes.concat(tiedNodes);
        }
        var ties = [];
        for (var t = 0; t < tieNodes.length; t++) {
            var tieType = tieNodes[t].getAttribute("type");
            if (tieType && ties.indexOf(tieType) === -1) ties.push(tieType);
        }

        var accidental = textDirect(noteNode, "accidental", null);
        var event = {
            kind: restNode ? "rest" : (pitch ? "note" : "unpitched"),
            order: order,
            staff: staff,
            voice: String(voice),
            onsetQuarter: onset,
            durationQuarter: durationQuarter,
            durationTicks: durationTicks,
            divisions: state.divisions,
            noteType: type || null,
            dots: dots,
            grace: grace,
            chord: chord,
            pitch: pitch,
            unpitched: null,
            accidental: accidental,
            stem: textDirect(noteNode, "stem", null),
            beams: beams,
            ties: ties,
            articulations: articulations,
            timeModification: tuplet.timeModification,
            tuplet: tuplet.marker,
            notehead: textDirect(noteNode, "notehead", null),
            instrumentId: (firstDirect(noteNode, "instrument") || {}).getAttribute
                ? firstDirect(noteNode, "instrument").getAttribute("id")
                : null,
            staffDetails: null
        };

        if (!pitch && !restNode) {
            var unpitched = firstDirect(noteNode, "unpitched");
            if (unpitched) {
                event.unpitched = {
                    displayStep: textDirect(unpitched, "display-step", null),
                    displayOctave: number(textDirect(unpitched, "display-octave", null), null)
                };
            }
        }

        measure.events.push(event);
        if (!grace && onset + durationQuarter > cursor.max) cursor.max = onset + durationQuarter;
        if (!measure.voices[staff]) measure.voices[staff] = {};
        if (!measure.voices[staff][voice]) measure.voices[staff][voice] = [];
        measure.voices[staff][voice].push(event);

        if (!chord && !grace) {
            streamStarts[streamKey] = onset;
            cursor.value += durationQuarter;
            if (cursor.value > cursor.max) cursor.max = cursor.value;
        } else if (!chord && grace) {
            streamStarts[streamKey] = onset;
        }

        return event;
    }

    function parseDirection(directionNode, state, measure, cursor, order) {
        var offsetTicks = number(textDirect(directionNode, "offset", "0"), 0);
        var offsetQuarter = offsetTicks / state.divisions;
        var onset = cursor.value + offsetQuarter;
        var soundNodes = directChildren(directionNode, "sound");
        var direction = {
            order: order,
            onsetQuarter: onset,
            offsetTicks: offsetTicks,
            divisions: state.divisions,
            staff: number(textDirect(directionNode, "staff", null), null),
            voice: textDirect(directionNode, "voice", null),
            tempos: [],
            dynamics: [],
            wedges: [],
            rehearsal: [],
            words: [],
            sound: []
        };

        for (var s = 0; s < soundNodes.length; s++) {
            var soundNode = soundNodes[s];
            var tempo = number(soundNode.getAttribute("tempo"), null);
            var soundDynamics = number(soundNode.getAttribute("dynamics"), null);
            if (tempo !== null && tempo > 0) {
                direction.tempos.push({ quarterBpm: tempo, source: "sound" });
            }
            var soundData = {
                dynamics: soundDynamics,
                pan: number(soundNode.getAttribute("pan"), null),
                elevation: number(soundNode.getAttribute("elevation"), null),
                dacapo: soundNode.getAttribute("dacapo") || null,
                segno: soundNode.getAttribute("segno") || null,
                coda: soundNode.getAttribute("coda") || null,
                fine: soundNode.getAttribute("fine") || null,
                tocoda: soundNode.getAttribute("tocoda") || null,
                dalsegno: soundNode.getAttribute("dalsegno") || null
            };
            direction.sound.push(soundData);
            if (soundDynamics !== null) {
                direction.dynamics.push({ value: soundDynamics, source: "sound" });
            }
        }

        var metronomes = descendants(directionNode, "metronome");
        for (var m = 0; m < metronomes.length; m++) {
            var metronome = metronomes[m];
            var beatUnit = textDirect(metronome, "beat-unit", "quarter");
            var beatQuarter = noteTypeQuarter(beatUnit);
            var beatDots = directChildren(metronome, "beat-unit-dot").length;
            beatQuarter = dottedDuration(beatQuarter, beatDots);
            var perMinute = number(textDirect(metronome, "per-minute", null), null);
            if (perMinute !== null && beatQuarter > 0) {
                direction.tempos.push({
                    quarterBpm: perMinute * beatQuarter,
                    displayedBpm: perMinute,
                    beatUnit: beatUnit,
                    beatDots: beatDots,
                    source: "metronome"
                });
            }
        }

        var dynamicsContainers = descendants(directionNode, "dynamics");
        for (var d = 0; d < dynamicsContainers.length; d++) {
            var dynamicMarks = directChildren(dynamicsContainers[d]);
            for (var dm = 0; dm < dynamicMarks.length; dm++) {
                direction.dynamics.push({
                    value: localName(dynamicMarks[dm]),
                    placement: dynamicsContainers[d].getAttribute("placement") || null
                });
            }
        }

        var wedgeNodes = descendants(directionNode, "wedge");
        for (var w = 0; w < wedgeNodes.length; w++) {
            direction.wedges.push({
                type: wedgeNodes[w].getAttribute("type") || null,
                number: number(wedgeNodes[w].getAttribute("number"), 1),
                spread: number(wedgeNodes[w].getAttribute("spread"), null)
            });
        }

        var rehearsalNodes = descendants(directionNode, "rehearsal");
        for (var r = 0; r < rehearsalNodes.length; r++) {
            direction.rehearsal.push(String(rehearsalNodes[r].textContent || "").trim());
        }

        var wordsNodes = descendants(directionNode, "words");
        for (var x = 0; x < wordsNodes.length; x++) {
            direction.words.push(String(wordsNodes[x].textContent || "").trim());
        }

        measure.directions.push(direction);
    }

    function parseBarline(barlineNode, measure) {
        var repeatNode = firstDirect(barlineNode, "repeat");
        var endingNode = firstDirect(barlineNode, "ending");
        var style = textDirect(barlineNode, "bar-style", "");
        var location = barlineNode.getAttribute("location") || "right";
        var item = {
            location: location,
            style: style,
            repeat: repeatNode ? {
                direction: repeatNode.getAttribute("direction") || null,
                times: number(repeatNode.getAttribute("times"), 2
                )
            } : null,
            ending: endingNode ? {
                number: endingNode.getAttribute("number") || null,
                type: endingNode.getAttribute("type") || null
            } : null
        };
        measure.barlines.push(item);

        if (repeatNode) {
            var direction = repeatNode.getAttribute("direction");
            if (direction === "forward") measure.repeat.forward = true;
            if (direction === "backward") {
                measure.repeat.backward = true;
                measure.repeat.times = number(repeatNode.getAttribute("times"), 2);
            }
        }
        if (endingNode) measure.endings.push({
            number: endingNode.getAttribute("number") || null,
            type: endingNode.getAttribute("type") || null
        });
    }

    function parsePart(partNode, partIndex, metadata) {
        var partId = partNode.getAttribute("id") || String(partIndex + 1);
        var scorePart = metadata[partId] || null;
        var state = {
            divisions: 1,
            staves: 1,
            time: { beats: "4", beatType: 4, symbol: null },
            key: { fifths: 0, mode: "major", name: "C" },
            clefs: {},
            transpose: { diatonic: 0, chromatic: 0, octaveChange: 0 },
            tuplets: {}
        };
        var measureNodes = directChildren(partNode, "measure");
        var measures = [];
        var absoluteQuarter = 0;
        var maxStaff = 1;

        for (var i = 0; i < measureNodes.length; i++) {
            var measureNode = measureNodes[i];
            var measure = {
                index: i,
                number: measureNode.getAttribute("number") || String(i + 1),
                implicit: measureNode.getAttribute("implicit") === "yes",
                nonControlling: measureNode.getAttribute("non-controlling") === "yes",
                startQuarter: absoluteQuarter,
                durationQuarter: 0,
                initialAttributes: {
                    divisions: state.divisions,
                    staves: state.staves,
                    time: cloneObject(state.time),
                    key: cloneObject(state.key),
                    clefs: cloneObject(state.clefs),
                    transpose: cloneObject(state.transpose)
                },
                attributes: null,
                attributeChanges: [],
                events: [],
                voices: {},
                directions: [],
                barlines: [],
                repeat: { forward: false, backward: false, times: 2 },
                endings: [],
                diagnostics: []
            };
            var cursor = { value: 0, max: 0 };
            var streamStarts = {};
            var nodes = directChildren(measureNode);
            var order = 0;

            for (var n = 0; n < nodes.length; n++) {
                var node = nodes[n];
                var tag = localName(node);
                if (tag === "attributes") {
                    applyAttributes(node, state, measure, cursor.value);
                    continue;
                }
                if (tag === "backup" || tag === "forward") {
                    var ticks = number(textDirect(node, "duration", "0"), 0);
                    var delta = ticks / state.divisions;
                    if (tag === "backup") {
                        cursor.value -= delta;
                        if (cursor.value < -0.000001) {
                            measure.diagnostics.push({
                                code: "BACKUP_BEFORE_MEASURE_START",
                                message: "MusicXML backup moved the cursor before the start of the measure.",
                                order: n,
                                amountQuarter: delta
                            });
                            cursor.value = 0;
                        }
                    } else {
                        cursor.value += delta;
                        if (cursor.value > cursor.max) cursor.max = cursor.value;
                    }
                    continue;
                }
                if (tag === "note") {
                    parseNote(node, state, cursor, measure, streamStarts, order++);
                    maxStaff = Math.max(maxStaff, number(textDirect(node, "staff", "1"), 1));
                    continue;
                }
                if (tag === "direction") {
                    parseDirection(node, state, measure, cursor, order++);
                    continue;
                }
                if (tag === "barline") {
                    parseBarline(node, measure);
                    continue;
                }
                if (tag === "print") {
                    measure.print = {
                        newSystem: node.getAttribute("new-system") === "yes",
                        newPage: node.getAttribute("new-page") === "yes"
                    };
                    continue;
                }
                if (tag === "sound") {
                    var directTempo = number(node.getAttribute("tempo"), null);
                    if (directTempo !== null && directTempo > 0) {
                        measure.directions.push({
                            order: order++,
                            onsetQuarter: cursor.value,
                            tempos: [{ quarterBpm: directTempo, source: "sound" }],
                            dynamics: [], wedges: [], rehearsal: [], words: []
                        });
                    }
                }
            }

            var nominalDuration = timeDurationQuarter(state.time);
            var actualDuration = Math.max(cursor.max, cursor.value, 0);
            // Keep the duration represented by the MusicXML content. A measure
            // can be incomplete even when the exporter omits implicit="yes".
            // Only an actually empty, non-implicit measure falls back to the
            // nominal time-signature duration (e.g. an empty full bar).
            measure.durationQuarter = actualDuration > 0.000001
                ? actualDuration
                : (measure.implicit ? 0 : nominalDuration);
            if (!isFinite(measure.durationQuarter) || measure.durationQuarter < 0) {
                measure.durationQuarter = Math.max(cursor.max, 0);
            }
            measure.attributes = {
                divisions: state.divisions,
                staves: state.staves,
                time: cloneObject(state.time),
                key: cloneObject(state.key),
                clefs: cloneObject(state.clefs),
                transpose: cloneObject(state.transpose)
            };
            measure.endQuarter = measure.startQuarter + measure.durationQuarter;

            for (var di = 0; di < measure.directions.length; di++) {
                measure.directions[di].absoluteQuarter =
                    measure.startQuarter + measure.directions[di].onsetQuarter;
            }
            for (var ev = 0; ev < measure.events.length; ev++) {
                measure.events[ev].absoluteQuarter =
                    measure.startQuarter + measure.events[ev].onsetQuarter;
            }

            measures.push(measure);
            absoluteQuarter = measure.endQuarter;
            maxStaff = Math.max(maxStaff, state.staves);
        }

        return {
            id: partId,
            name: scorePart ? scorePart.name || null : null,
            abbreviation: scorePart ? scorePart.abbreviation || null : null,
            instrument: scorePart ? cloneObject(scorePart.instrument || {}) : {},
            stavesCount: maxStaff,
            measures: measures,
            durationQuarter: absoluteQuarter
        };
    }

    function parse(xmlDocument) {
        if (!xmlDocument || !xmlDocument.documentElement) {
            throw new Error("MusicXML parser received an empty XML document.");
        }

        var rootNode = xmlDocument.documentElement;
        var rootName = localName(rootNode);
        if (rootName !== "score-partwise") {
            if (rootName === "score-timewise") {
                throw new Error("MusicXML score-timewise is not supported yet; expected score-partwise.");
            }
            throw new Error("Unsupported MusicXML root element: " + rootName);
        }

        var partList = firstDirect(rootNode, "part-list");
        var scoreParts = partList ? directChildren(partList, "score-part") : [];
        var metadata = {};
        for (var p = 0; p < scoreParts.length; p++) {
            var scorePartId = scoreParts[p].getAttribute("id");
            if (scorePartId) {
                var instrument = readInstrument(scoreParts[p]);
                metadata[scorePartId] = {
                    name: textDirect(scoreParts[p], "part-name", null),
                    abbreviation: textDirect(scoreParts[p], "part-abbreviation", null),
                    instrument: instrument
                };
            }
        }

        var partNodes = directChildren(rootNode, "part");
        if (!partNodes.length) throw new Error("MusicXML score contains no parts.");

        var parts = [];
        var tempoMap = [];
        var directionEvents = [];
        var diagnostics = [];
        var totalDurationQuarter = 0;

        for (var i = 0; i < partNodes.length; i++) {
            var part = parsePart(partNodes[i], i, metadata);
            parts.push(part);
            totalDurationQuarter = Math.max(totalDurationQuarter, part.durationQuarter);
            for (var m = 0; m < part.measures.length; m++) {
                var measure = part.measures[m];
                for (var d = 0; d < measure.directions.length; d++) {
                    var direction = measure.directions[d];
                    directionEvents.push({
                        partId: part.id,
                        measureIndex: measure.index,
                        absoluteQuarter: direction.absoluteQuarter,
                        staff: direction.staff,
                        voice: direction.voice,
                        sound: direction.sound,
                        dynamics: direction.dynamics,
                        wedges: direction.wedges,
                        rehearsal: direction.rehearsal,
                        words: direction.words
                    });
                    for (var t = 0; t < direction.tempos.length; t++) {
                        var tempo = direction.tempos[t];
                        tempoMap.push({
                            quarter: direction.absoluteQuarter,
                            bpm: tempo.quarterBpm,
                            source: tempo.source,
                            partId: part.id
                        });
                    }
                }
                for (var dg = 0; dg < measure.diagnostics.length; dg++) {
                    diagnostics.push({
                        partId: part.id,
                        measureIndex: measure.index,
                        detail: measure.diagnostics[dg]
                    });
                }
            }
        }

        tempoMap.sort(function (a, b) {
            return a.quarter - b.quarter;
        });

        var uniqueTempoMap = [];
        for (var ti = 0; ti < tempoMap.length; ti++) {
            var candidate = tempoMap[ti];
            var duplicate = false;
            for (var ui = 0; ui < uniqueTempoMap.length; ui++) {
                if (Math.abs(uniqueTempoMap[ui].quarter - candidate.quarter) < 0.000001 &&
                    Math.abs(uniqueTempoMap[ui].bpm - candidate.bpm) < 0.000001) {
                    duplicate = true;
                    break;
                }
            }
            if (!duplicate) uniqueTempoMap.push(candidate);
        }

        var firstTime = parts[0] && parts[0].measures[0]
            ? parts[0].measures[0].attributes.time
            : { beats: "4", beatType: 4 };

        return {
            format: "scorika-score",
            version: 1,
            sourceFormat: "musicxml-score-partwise",
            metadata: {
                title: textDirect(firstDirect(rootNode, "work"), "work-title", null) ||
                    (firstDirect(rootNode, "movement-title") ? String(firstDirect(rootNode, "movement-title").textContent || "").trim() : null),
                movementTitle: firstDirect(rootNode, "movement-title") ? String(firstDirect(rootNode, "movement-title").textContent || "").trim() : null,
                creators: descendants(rootNode, "creator").map(function (creator) {
                    return {
                        type: creator.getAttribute("type") || null,
                        name: String(creator.textContent || "").trim()
                    };
                }),
                rights: descendants(rootNode, "rights").map(function (rights) {
                    return String(rights.textContent || "").trim();
                }),
                encoding: firstDirect(rootNode, "identification")
                    ? descendants(firstDirect(rootNode, "identification"), "software").map(function (software) {
                        return String(software.textContent || "").trim();
                    })
                    : []
            },
            defaults: {
                tempoBpm: uniqueTempoMap.length && Math.abs(uniqueTempoMap[0].quarter) < 0.000001
                    ? uniqueTempoMap[0].bpm : 120,
                time: cloneObject(firstTime)
            },
            parts: parts,
            tempoMap: uniqueTempoMap,
            directions: directionEvents,
            totalDurationQuarter: totalDurationQuarter,
            diagnostics: diagnostics
        };
    }

    function repeatOrder(measures) {
        var order = [];
        var lastForward = 0;
        for (var i = 0; i < measures.length; i++) {
            order.push(i);
            if (measures[i].repeat.forward) lastForward = i;
            if (measures[i].repeat.backward) {
                var times = Math.max(1, number(measures[i].repeat.times, 2));
                for (var t = 1; t < times; t++) {
                    for (var j = lastForward; j <= i; j++) order.push(j);
                }
            }
        }
        return order;
    }

    function legacyBarlineType(barline) {
        if (!barline) return "1";
        if (barline.repeat) {
            if (barline.repeat.direction === "forward") return 4;
            if (barline.repeat.direction === "backward") return 5;
        }
        switch (barline.style) {
            case "light-light": return 2;
            case "light-heavy": return 3;
            case "none": return 7;
            default: return "1";
        }
    }

    function legacyMeasure(part, measure, staffNumber) {
        var voiceMap = {};
        var voices = [];
        var events = measure.voices[staffNumber] || {};
        var voiceIds = Object.keys(events).sort(function (a, b) {
            return number(a, 0) - number(b, 0);
        });

        for (var v = 0; v < voiceIds.length; v++) {
            var voiceId = voiceIds[v];
            var notes = events[voiceId];
            var legacyNotes = [];
            for (var n = 0; n < notes.length; n++) {
                var event = notes[n];
                var legacy = {
                    type: event.kind === "rest" ? "rest" : "note",
                    duration: event.durationQuarter,
                    len: event.noteType || "",
                    voice: number(event.voice, event.voice),
                    time: event.onsetQuarter,
                    dots: event.dots,
                    tuplet: event.tuplet
                };
                if (event.kind !== "rest") {
                    legacy.note = event.pitch ? event.pitch.name : "";
                    legacy.name = event.pitch ? event.pitch.step : "";
                    legacy.key = event.pitch && event.pitch.octave !== null
                        ? event.pitch.octave : "";
                    legacy.alter = event.pitch ? alterText(event.pitch.alter) : "";
                    legacy.accidental = event.accidental ? [event.accidental] : [];
                    legacy.stem = event.stem || "";
                    legacy.chord = event.chord;
                    legacy.beam = event.beams.length ? event.beams : null;
                    if (event.articulations.length) {
                        legacy.articulations = event.articulations.map(function (item) {
                            return { art: item.type, placement: item.placement };
                        });
                    }
                    if (event.ties.length) {
                        legacy.tie = {
                            s: event.ties.indexOf("start") !== -1,
                            e: event.ties.indexOf("stop") !== -1
                        };
                    }
                }
                legacyNotes.push(legacy);
            }
            voiceMap[voiceId] = voices.length;
            voices.push({ id: number(voiceId, voiceId), note: legacyNotes });
        }

        var attributes = measure.attributes || {};
        var changed = {
            time: false,
            key: false,
            clef: false
        };
        for (var ac = 0; ac < measure.attributeChanges.length; ac++) {
            var change = measure.attributeChanges[ac].changed || {};
            if (change.time) changed.time = true;
            if (change.key) changed.key = true;
            if (change.clefStaffs && change.clefStaffs.indexOf(Number(staffNumber)) !== -1) {
                changed.clef = true;
            }
        }
        var clef = attributes.clefs ? attributes.clefs[staffNumber] : null;
        var barlines = measure.barlines.map(function (barline) {
            return {
                location: barline.location,
                style: barline.style,
                bartype: legacyBarlineType(barline)
            };
        });

        var result = {
            index: measure.index,
            voice: voices,
            _voiceMap: voiceMap,
            duration: measure.durationQuarter,
            barline: barlines
        };

        if (changed.time && attributes.time) {
            result.time = {
                beats: attributes.time.beats,
                type: String(attributes.time.beatType),
                time: String(attributes.time.beats) + "/" + String(attributes.time.beatType)
            };
        }
        if (changed.key && attributes.key) {
            result.key = {
                key: attributes.key.name,
                fifths: String(attributes.key.fifths),
                mode: attributes.key.mode
            };
        }
        if (changed.clef && clef) {
            result.clef = {
                sign: clef.sign,
                line: clef.line,
                clef: clef.name
            };
        }
        return result;
    }

    function toLegacy(score) {
        var mxlJson = { part: [] };
        var song = {
            tempo: score.defaults.tempoBpm || 120,
            duration: 0,
            barMap: [],
            flatBarMap: [],
            parts: [],
            tracks: [],
            beatsPerBar: parseBeatCount(score.defaults.time.beats),
            beatType: number(score.defaults.time.beatType, 4),
            instruments: [],
            tempoMap: score.tempoMap.slice()
        };

        for (var p = 0; p < score.parts.length; p++) {
            var part = score.parts[p];
            var instrument = {
                name: part.instrument.instrumentName || part.instrument.name || null,
                sound: part.instrument.sound || null,
                midiProgram: part.instrument.midiProgram,
                midiChannel: part.instrument.midiChannel
            };
            var legacyPart = {
                id: p + 1,
                partId: part.id,
                name: part.name,
                abbreviation: part.abbreviation,
                instrument: instrument,
                events: [],
                staff: []
            };
            var staffCount = Math.max(1, part.stavesCount || 1);
            var trackStart = song.tracks.length;

            for (var s = 1; s <= staffCount; s++) {
                var legacyStaff = { id: s, measure: [] };
                for (var m = 0; m < part.measures.length; m++) {
                    legacyStaff.measure.push(legacyMeasure(part, part.measures[m], s));
                }
                legacyPart.staff.push(legacyStaff);
                song.tracks.push({
                    id: trackStart + s,
                    name: part.name ? (part.name + " · Staff " + s) : ("Track " + (trackStart + s)),
                    partId: part.id,
                    partName: part.name,
                    staffNumber: s,
                    midiChannel: instrument.midiChannel,
                    events: [],
                    instrument: instrument,
                    tempo: song.tempo,
                    duration: 0
                });
            }

            mxlJson.part.push(legacyPart);
            song.parts.push(legacyPart);
            song.instruments.push(instrument);

            var order = repeatOrder(part.measures);
            var partBeat = 0;
            for (var oi = 0; oi < order.length; oi++) {
                var measureIndex = order[oi];
                var measure = part.measures[measureIndex];
                if (p === 0) {
                    song.barMap.push({
                        bar: number(measure.number, measureIndex + 1),
                        measureIndex: measureIndex,
                        startBeat: partBeat
                    });
                }

                for (var ei = 0; ei < measure.events.length; ei++) {
                    var sourceEvent = measure.events[ei];
                    if (sourceEvent.grace) continue;
                    var staffIndex = Math.max(0, sourceEvent.staff - 1);
                    var trackIndex = trackStart + staffIndex;
                    var start = partBeat + sourceEvent.onsetQuarter;
                    var event;
                    if (sourceEvent.kind === "rest") {
                        event = {
                            type: "rest",
                            startTime: start,
                            duration: sourceEvent.durationQuarter,
                            staff: sourceEvent.staff,
                            voice: sourceEvent.voice
                        };
                        song.tracks[trackIndex].events.push(event);
                        legacyPart.events.push(event);
                    } else if (sourceEvent.pitch && sourceEvent.pitch.name) {
                        // Articulation changes the sounding gate, never the score timeline.
                        // Tied notes keep their full written duration so the connection is not cut.
                        var playbackGateRatio = 1;
                        if (!sourceEvent.ties || !sourceEvent.ties.length) {
                            for (var artIndex = 0; artIndex < sourceEvent.articulations.length; artIndex++) {
                                var articulationType = String(sourceEvent.articulations[artIndex].type || "").toLowerCase();
                                if (articulationType === "staccatissimo") {
                                    playbackGateRatio = Math.min(playbackGateRatio, 0.25);
                                } else if (articulationType === "staccato") {
                                    playbackGateRatio = Math.min(playbackGateRatio, 0.5);
                                }
                            }
                        }
                        var playbackGateDuration = sourceEvent.durationQuarter * playbackGateRatio;
                        // Stable identity links this exact score Note On to its Note Off.
                        var playbackEventId = "score:" + p + ":" + measureIndex + ":" + ei;
                        var noteOn = {
                            type: "on",
                            eventId: playbackEventId,
                            note: sourceEvent.pitch.name,
                            startTime: start,
                            duration: sourceEvent.durationQuarter,
                            gateDuration: playbackGateDuration,
                            staff: sourceEvent.staff,
                            voice: sourceEvent.voice,
                            chord: sourceEvent.chord,
                            ties: sourceEvent.ties.slice(),
                            articulations: sourceEvent.articulations.slice()
                        };
                        var noteOff = {
                            type: "off",
                            eventId: playbackEventId,
                            note: sourceEvent.pitch.name,
                            startTime: start + playbackGateDuration,
                            duration: playbackGateDuration,
                            staff: sourceEvent.staff,
                            voice: sourceEvent.voice
                        };
                        song.tracks[trackIndex].events.push(noteOn, noteOff);
                        legacyPart.events.push(noteOn, noteOff);
                    }
                }

                partBeat += measure.durationQuarter;
            }

            for (var tr = 0; tr < staffCount; tr++) {
                var track = song.tracks[trackStart + tr];
                track.events.sort(function (a, b) {
                    var timeDifference = a.startTime - b.startTime;
                    if (timeDifference) return timeDifference;
                    if (a.type === b.type) return 0;
                    return a.type === "off" ? -1 : 1;
                });
                track.duration = partBeat;
            }
            legacyPart.events.sort(function (a, b) {
                return a.startTime - b.startTime;
            });
            song.duration = Math.max(song.duration, partBeat);
        }

        if (score.parts.length) {
            var referencePart = score.parts[0];
            var flatOrder = repeatOrder(referencePart.measures);
            var flatBeat = 0;

            for (var oi = 0; oi < flatOrder.length; oi++) {
                var measureIndex = flatOrder[oi];
                var referenceMeasure = referencePart.measures[measureIndex];
                var barlineCode = 0;

                for (var bl = 0; bl < referenceMeasure.barlines.length; bl++) {
                    var barline = referenceMeasure.barlines[bl];
                    if (barline.repeat && barline.repeat.direction === "forward") {
                        barlineCode = 3;
                    } else if (barline.repeat && barline.repeat.direction === "backward") {
                        barlineCode = 4;
                    } else if (barline.style && barlineCode === 0) {
                        barlineCode = barline.style === "light-heavy" ||
                            barline.style === "heavy-light" ? 2 : 1;
                    }
                }

                song.flatBarMap.push({
                    bar: number(referenceMeasure.number, measureIndex + 1),
                    measureIndex: measureIndex,
                    occurrenceIndex: oi,
                    startBeat: flatBeat,
                    durationBeat: referenceMeasure.durationQuarter,
                    barline: barlineCode
                });
                flatBeat += referenceMeasure.durationQuarter;
            }
        }

        return { MXLJSON: mxlJson, song: song };
    }

    HMAPI.MusicXmlParser = {
        parse: parse,
        toLegacy: toLegacy
    };
})(typeof window !== "undefined" ? window : this);