# Scorika

**Scorika** is a music application for displaying musical scores, playing them back, and supporting music learning and practice. It brings score notation, audio playback, and independent control of musical parts together in a single environment, available as both a **Web App** and an **Android** application.

Scorika is more than a score viewer: it reads music in a standard format, renders the notation, and lets users listen to the music using different instrument sounds while controlling individual parts of an arrangement.

## Overview

- Displays musical notation using the **MusicXML** standard.
- Plays musical scores using **SoundFont** instruments.
- Renders notation with **VexFlow**.
- Supports multi-part musical arrangements, with playback settings for individual parts.
- Provides track-level controls in a lightweight, DAW-like music practice environment.
- Developed for **Web** and **Android**.

## Core Features

### Music Notation and MusicXML

Scorika uses MusicXML as its standard format for exchanging and interpreting musical notation. It reads the musical structure from MusicXML and renders the score for on-screen viewing.

- Displays the notation and individual parts of a musical piece.
- Preserves the structure of parts and tracks.
- Uses VexFlow to render musical notation.
- Keeps the displayed score connected to the audio playback structure.

### SoundFont-Based Playback

Scorika uses SoundFont instrument samples to turn musical events parsed from MusicXML into sound.

- Plays notes using different instrument sounds.
- Allows each musical part to use its own selected instrument.
- Supports arrangements in which different parts are played with different instruments.
- Combines score viewing and audio playback in the same workspace.

### Independent Track Controls

Alongside score display and playback, Scorika provides controls commonly found in lightweight music production and practice tools. Each musical part can be managed independently:

- **Instrument:** Change the playback instrument for an individual part.
- **Mute:** Silence a part without stopping the other parts.
- **Solo:** Listen to one part on its own while temporarily excluding the others.
- **Track Control:** Manage the playback of individual parts within the arrangement.

These controls are useful for practicing a particular instrument, isolating a melody, listening to accompaniment, and understanding how the individual parts contribute to the full arrangement.

### Navigation and Measure Selection

Users can navigate through a piece and select a specific measure to focus on, practice, or start playback from. Measure-based navigation makes it easier to work on particular sections of a composition.

## A Tool for Music Learning and Practice

By combining score notation with synchronized playback, Scorika creates an interactive environment for learning and practicing music. Users can follow the notation, hear how it sounds, change the instrument assigned to a part, and use Mute and Solo to study individual musical lines.

For example, when practicing a multi-part piece, a user can:

1. Open a piece and view its musical score.
2. Select the measure they want to practice.
3. Change the instrument assigned to a particular part.
4. Mute the other parts to focus on the part being practiced.
5. Solo a part to hear and study its musical line independently.
6. Bring the parts back together and listen to the complete arrangement.

## Technologies

| Technology | Purpose |
|---|---|
| **MusicXML** | Standard format for musical notation data |
| **VexFlow** | Rendering and displaying musical notation |
| **SoundFont** | Instrument samples for audio playback |
| **Web Audio API** | Audio generation and playback scheduling in the Web App |
| **PHP / JavaScript** | Web application infrastructure and client-side logic |

The current web application source in this repository includes the interface and playback implementation, the VexFlow library, and SoundFont instrument files. The Android application is developed as the other Scorika client.

## Platforms

### Web App

The Scorika Web App is designed to run in a browser. Its current implementation uses JavaScript and the Web Audio API for audio processing and playback.

### Android

Scorika is also being developed as an Android application, bringing the score viewing, playback, and music practice experience to Android devices.

The goal is to provide a consistent Scorika experience across the Web and Android platforms. Platform-specific feature availability depends on each client's implementation.

## Repository Structure

```text
scorika/
├── docs/
│   └── WEB_APP_POLICY.md
├── webapp/
│   ├── index.php
│   ├── base.css
│   ├── main.css
│   ├── image/
│   ├── js/
│   │   ├── Base64binary.js
│   │   └── vexflow.js
│   └── soundfont/
└── README.md
```

This tree highlights the relevant files currently visible in the repository. Some server-side components or other parts of the product may be maintained separately.

## Third-Party Libraries

- **[VexFlow](https://github.com/vexflow/vexflow)** — Used to render musical notation in the Web App. The repository currently includes the VexFlow **5.11.0** distribution in `webapp/js/vexflow.js`.
  - Copyright and license notices belong to the VexFlow contributors.
  - VexFlow is distributed under the [MIT License](https://github.com/vexflow/vexflow/blob/main/LICENSE).
  - Scorika links to the official VexFlow repository rather than a direct file or third-party download mirror.

When redistributing or updating the bundled library, retain the upstream license and copyright notices.

## Documentation

- [Web App Policy](docs/WEB_APP_POLICY.md) — Current behavioral notes, policies, and considerations for the Web App.
- [Android Mobile Policy](docs/ANDROID_GLOBAL_POLICY.md) — Canonical Android mobile behavior, native architecture, API integration, and development rules.
- [Android Music Core](docs/ANDROID_MUSIC_CORE.md) — Current Android MusicXML/MXL pipeline, incomplete-measure timing, repeat-aware playback planning, track routing, native notation layout/Canvas engraving, transport integration, editing foundations, and known support boundaries.

## Vision

Scorika aims to bring reading, hearing, and practicing music into one connected workspace. It enables users to view a score, play it, control the instruments and individual parts, and engage with music in a more interactive way.

---

**Scorika — See the score. Hear the music. Learn by playing.**
