# Scorika Web App Policy

> **Document status:** Working policy and implementation reference; continuously updated as the product and codebase are reviewed.  
> **Repository baseline:** The current `main` branch, especially `webapp/index.php`, `webapp/s_api.php`, `webapp/main.css`, and `webapp/base.css`.  
> **Evidence rule:** This document distinguishes verified implementation facts from product requirements and decisions that still need the owner's approval. A behavior found in the code is not automatically a permanent product requirement.

## 1. Purpose and Scope

Scorika is a music-notation and music-learning application. Its Web App works with MusicXML, displays musical notation, and provides playback through software instruments. The current implementation includes a score editor/view, a clickable on-screen piano, multi-part/track handling, playback controls, and navigation through the application's content routes.

This document defines policy for the **Web App**. It does not define the native Android implementation, except where a shared server/API contract affects both clients.

The Web App must remain an independent web application. Its rendering, navigation, and interaction model must not depend on the Android application or on embedding the entire Web App inside a native WebView.

## 2. Architecture and Technologies

### 2.1 Page shell and server-side boundary

- `webapp/index.php` is the main page entry point and HTML shell.
- The entry point defines the `S_BOOT` guard and includes `head_inc.php`, `db.php`, `auth.php`, and `int/s_api.php`.
- `webapp/s_api.php` contains server-side request handling and JSON/data-response logic and checks the `S_BOOT` guard before executing. The current `index.php` bootstrap references `int/s_api.php`, while the repository tree lists `webapp/s_api.php`; this path discrepancy must be checked against the deployed hosting layout and resolved before the include path is treated as verified.
- The PHP page shell and the JavaScript-rendered interface have separate responsibilities: PHP prepares the request/session/data boundary; client-side JavaScript builds and updates the visible application.
- The PHP bootstrap at the beginning of `index.php` is intentional. Moving PHP out of the document body does not mean removing the bootstrap or replacing the HTML shell with a JavaScript-only response.
- The current repository does not contain all hosting-side dependencies (including `head_inc.php`, `db.php`, and `auth.php`). Their complete behavior must not be inferred from this repository alone.

### 2.2 Client-side technologies

- **JavaScript:** Owns the interactive interface, client-side navigation, page rendering, MusicXML processing, and playback coordination.
- **VexFlow:** The local library at `webapp/js/vexflow.js` is used to render musical notation and staves.
- **MusicXML:** The application loads and parses MusicXML, extracting parts, staves, measures, notes, rests, timing, instrument metadata, and related notation data.
- **Web Audio API:** The audio engine uses `AudioContext` and audio nodes for instrument playback and track mixing.
- **SoundFont samples:** Instrument sample data is provided by JavaScript files under `webapp/soundfont/`; samples are decoded into audio buffers for playback.
- **Base64binary:** The local `webapp/js/Base64binary.js` helper is loaded by the page.
- **CSS:** `webapp/base.css` and `webapp/main.css` provide the base and application styling. Navigation visibility rules are centralized in the navigation policy block at the end of `main.css`.

### 2.3 Server/API contract

- The server-side data layer is implemented separately from the visible page markup in `s_api.php`.
- JSON responses are part of the application interface, not presentation markup. API responses must remain machine-readable and must not be mixed with HTML output.
- The page bootstrap and the API/data handling must preserve the existing request, authentication, and hosting conventions.
- Any change to request parameters, route interpretation, response shape, authentication, or database access must be reviewed as an API-contract change. Web and native clients must not silently diverge in their interpretation of shared data.
- Catalog and media artwork has one cross-platform source of truth: `docs/IMAGE_POLICY.md`. The Web App must follow the same metadata-source priorities as Android; browser-specific loading and rendering may differ, but source selection must not.
- The exact externally supported API surface, authentication rules, and Android access path must be documented from the complete hosting implementation before they are treated as finalized.

## 3. Application Startup and Navigation Lifecycle

### 3.1 Startup sequence

The current startup flow is centered on the asynchronous `startApp()` function, registered on the window `load` event.

At a high level, startup:

1. Checks that the application API object is available.
2. Detects device information and starts the initial data/instrument preparation through `sendToSAP()`.
3. Installs the resize listener used to refresh device orientation information.
4. Initializes the MusicXML and score-related runtime functions.
5. Completes the remaining interface and control initialization.
6. Awaits the startup preparation promise while allowing synchronous interface setup to proceed.

Startup and data-loading functions may use Promises and `async/await`. Existing callback-based callers must remain compatible until their call sites have been migrated deliberately. Do not convert a callback API to a Promise-only API while unconverted callers still depend on its callback signature.

### 3.2 Client-side page navigation

- `chp()` is the central asynchronous page-navigation function.
- It reads the current URL path, resolves the route, updates the active navigation state, and renders the appropriate page.
- The current routes include Home, Instrument, Book, Song, and Account, with detail routes for content that has an identifier.
- Detail pages may use a complete local cache entry; otherwise, the required data is requested asynchronously.
- Browser Back/Forward navigation is handled through the `popstate` event.
- Navigation requests use a sequence guard so that a slower response from an older route cannot replace the page opened by a newer navigation.
- Navigation away from a score page stops the previous transport, clears its loop state, resets scheduled events, and stops active notes before replacing the score DOM.

### 3.3 Navigation components

The Web App currently has two independently generated navigation surfaces:

- **Mobile bottom navigation (`CRNB`):** Home, Search, Instrument, Books, Songs, and Account.
- **App Bar (`CRAB`):** Home, Search, Instrument, Books, Songs, Account, Full View, and Menu.

Both are built from the same existing application icon definitions. Their active-route state is handled by shared route-matching logic. A route change must keep both navigation surfaces synchronized, even when only one is visible at the current viewport.

Search, Full View, and Menu are actions rather than ordinary content routes. Their existing behavior and targets must be preserved when navigation markup is changed.

## 4. Current User-Facing Capabilities

The following items are visible in the current interface or implemented in the current client code. This list describes the implementation; it does not claim that every MusicXML feature or every browser has been fully tested.

### 4.1 Music notation and score structure

- Load and parse MusicXML through an asynchronous request.
- Extract parts, staves, measures, voices, notes, rests, durations, and instrument metadata.
- Render notation with VexFlow.
- Handle multiple parts and multiple staves, with separate playback tracks created for staves.
- Preserve notation information such as dots, tuplets, beams, accidentals, articulations, and tie markers where supported by the current parser and renderer.
- Provide score-page controls and a clickable measure/bar interaction that can move playback to the selected bar.
- Keep the on-screen piano interaction available independently of the score rendering.

The presence of parser fields for a MusicXML feature does not, by itself, prove complete playback or visual support for every valid form of that feature. Unsupported or partially supported constructs must be identified through testing rather than silently described as fully supported.

### 4.2 Playback and transport controls

The current playback system includes:

- Play, Pause, Resume, Stop, and Seek.
- Tempo adjustment. The current tempo slider is configured for 10–320 BPM and starts with a UI value of 120; a loaded song may set the actual starting tempo.
- Loop playback using a measure/bar range.
- Sustain control.
- Progress display and bar/measure navigation.
- Track-level controls, including mute/solo state in the track UI.
- A scheduler that dispatches note events against the AudioContext-based musical timeline.

The scheduler currently checks for due events on a short interval. That interval is a dispatch mechanism only; musical timing must remain derived from the AudioContext clock and the transport's beat calculation, not from the number of interval callbacks or UI frame rate.

### 4.3 Instruments and sample data

The repository currently contains SoundFont sample files for:

- Acoustic Grand Piano
- Flute
- Kalimba
- Marimba
- Pan Flute
- Piccolo
- Synth Drum
- Vibraphone
- Viola
- Violin
- Woodblock
- Xylophone

The interface also exposes instrument choices such as Grand Piano, Violin, Viola, Recorder, Flute, Pan Flute, Vibraphone, Marimba, and Xylophone. The visible choices and the sample files are not an exact one-to-one list. MIDI program mapping, instrument fallback, and the final supported-instrument catalogue still require an explicit product decision.

### 4.4 Responsive layout and orientation

- The Web App must retain its existing responsive behavior when the viewport changes size or orientation.
- The application detects device information and updates its stored orientation information on resize.
- Navigation visibility is controlled centrally in `main.css`:
  - The App Bar is the navigation surface for sufficiently tall desktop/tablet layouts and for fine-pointer layouts.
  - The mobile bottom navigation is reserved for compact portrait layouts with a coarse pointer.
  - Compact landscape phone layouts hide both bars and retain the existing side-menu/Toast interaction pattern.
- The score page includes a rotation-warning element for the phone layout. Its visibility and the score layout must continue to follow the existing responsive behavior.
- Do not introduce a forced orientation lock or replace the current responsive transition with a fixed portrait-only or landscape-only application.
- CSS navigation visibility rules must not be scattered across page-specific inline styles. Keep the mutually exclusive visibility policy centralized so changes to one breakpoint do not accidentally expose both navigation bars.
- Changes to navigation breakpoints must be checked against desktop, tablet, compact portrait phone, and compact landscape phone layouts.

## 5. Behavioral and Engineering Policies

The requirements in this section are intended to guide future changes. A statement marked as a policy is normative; a note describing current code is not a guarantee that all edge cases have already passed runtime testing.

### 5.1 MusicXML as the source of musical structure

- MusicXML remains the authoritative source for the score's musical structure: parts, staves, measures, voices, notes, rests, durations, and notation metadata.
- Notation rendering and audio playback must be derived from a consistent parsed musical model so that what the user sees and hears remain aligned.
- Do not silently reinterpret unsupported MusicXML data as a different musical value.
- When a construct cannot be represented or played correctly, make the limitation detectable and preserve the source information where practical.
- Parser, renderer, and playback support must be evaluated separately. A feature being parsed does not automatically mean it is rendered and played correctly.

### 5.2 Parts, staves, tracks, and instruments

- Preserve the identity of each MusicXML part and staff to the extent that the source provides it.
- Keep playback tracks independently addressable where the score structure requires it.
- Track-level mute/solo state must be applied to the correct track and reset when a different score is loaded.
- MIDI program-to-instrument mapping must be explicit and maintainable.
- A missing or failed instrument sample must not leave the whole page or playback initialization permanently waiting.
- A failed instrument load must be distinguishable from a successful load; the interface must not mark the instrument as ready when it is not.
- The instrument specified by the source file and an instrument manually selected by the user are separate concepts. Their precedence and scope must be explicitly defined before changing the current behavior.

### 5.3 Timing, scheduling, and transport

- Musical time must be derived from the AudioContext clock and the transport's beat/time relationship.
- The scheduler's interval must not become the authoritative clock.
- Tempo changes must preserve the current musical position while changing the rate of progression.
- Pause/Resume, Stop, Seek, and Loop transitions must not leave notes sounding from the previous position or cause unintended duplicate/missing note events.
- Events that share a musical start time must be processed in a deterministic order. Note-off/note-on ordering at the same beat must be tested, especially for repeated pitches and tied notes.
- Loop boundaries must be defined in musical beats/bars, not by UI timing.
- The progress display, play/pause button, loop display, and transport state must remain synchronized.
- Validate tempo input and prevent zero, negative, non-numeric, or out-of-range values from corrupting the transport timeline.

### 5.4 Audio lifecycle and resource cleanup

- Leaving a score or loading a different score must stop the previous transport and prevent old scheduled events from reaching the new page.
- Active notes must be stopped when seeking, crossing a loop boundary, stopping playback, or disposing of the previous score's tracks.
- Track audio nodes must be disconnected when their tracks are replaced; track registries, scheduler events, loop state, and track UI state must be reset together.
- Manual piano input must be released on pointer-up, pointer-cancel, lost pointer capture, and window blur so a missed release event cannot leave a note stuck.
- Releasing manual piano notes must not inadvertently stop notes belonging to playback tracks.
- AudioContext activation/resume must respect browser autoplay restrictions and user-gesture requirements.
- SoundFont loading must report failures, settle all waiting callers, and avoid leaving a loading state unresolved. Concurrent requests for the same instrument should share the in-progress load.
- Reuse decoded buffers where appropriate, but do not retain obsolete track nodes or active sources after a score is replaced.

### 5.5 Asynchronous loading and navigation safety

- Network requests, MusicXML loading, instrument loading, and page rendering steps that depend on asynchronous data must expose completion and failure through Promises or a clearly documented callback contract.
- Prefer `async/await` for new asynchronous control flow.
- Keep callback compatibility only where existing call sites still require it; remove adapters only after all callers have been migrated and verified.
- A delayed response from an obsolete navigation or score load must not mutate the current page, render into detached DOM, or overwrite the state of a newer song.
- Catch and handle expected load failures at the appropriate boundary. Do not silently convert a failed request into a successful empty result.
- Startup should not unnecessarily block independent synchronous UI initialization while waiting for a non-critical audio asset.

### 5.6 Loading, errors, and user feedback

- MusicXML network errors, invalid XML, parsing errors, unsupported score data, missing sample data, and SoundFont decoding failures must remain distinguishable.
- The interface must not imply that playback is ready before the required score and audio resources are ready.
- A failed optional instrument should not prevent the user from navigating the rest of the application.
- Loading states must always settle into success, a recoverable failure, or an explicit cancellation state.
- Avoid leaving a Promise, loading indicator, or queued callback pending indefinitely.

### 5.7 Browser compatibility and dependencies

- Audio playback depends on Web Audio API support and browser autoplay policy. The interface must account for the need to resume AudioContext after a user gesture.
- Keep local dependencies versioned and traceable.
- Before public release, document and review the versions and licenses of VexFlow, SoundFont data, and all bundled audio samples.
- Test the actual target browsers and devices; syntax checks alone do not establish browser compatibility or correct audio behavior.
- Do not introduce a transpilation or compatibility layer that changes VexFlow's score model or breaks the existing web interaction model without a specific, tested requirement.

### 5.8 PHP, JSON, and data integrity

- Keep the HTML page shell in `index.php` and server-side data/API logic in `s_api.php`.
- Preserve the bootstrap guard and the required include order unless a deliberate server architecture change is approved.
- API responses must contain only the expected response data; warnings, notices, debug output, or HTML must not corrupt JSON.
- Validate request parameters and authorization on the server. Client-side validation is not a security boundary.
- Database operations must use parameterized queries and must validate identifiers and filters.
- Do not commit production passwords, SMTP credentials, tokens, or other secrets.
- Changes to response fields or route interpretation must be treated as contract changes and checked against every affected client.

### 5.9 Song MusicXML source contract

- The canonical public song JSON field is `xmls`: an ordered array of MusicXML file names stored for that song. The singular public field `xml` has been removed and must not be emitted or consumed by Web or Android clients.
- The API's public `xmls` field maps to the existing `xml` array inside the song's `song_data` JSON. This API naming change does not rename the database property, alter the database schema, or migrate stored MusicXML filenames.
- Preserve the order of `xmls`. Entries are alternative source files for the song, not separate parts that should be merged into one score.
- The current Web App playback pipeline loads and parses one MusicXML document per song. It must select the first non-empty string entry in `xmls` as the active source and load it from the existing `/audio/` location. It must not read the removed `song.xml` property, silently fall back to it, concatenate files, or load every entry as simultaneous staves/tracks.
- If `xmls` is missing, empty, or contains no usable filename, do not issue a MusicXML request. Report the missing score through the existing score-load error path while keeping the rest of the song page available.
- Any future UI for choosing among alternate MusicXML files must be an explicit feature and must preserve the server-provided order. It must not change the meaning of the existing array or the one-score-at-a-time playback pipeline implicitly.

### 5.10 Song and Book seller contract

- The database JSON property is `sel` in `song_data` and `book_data`. The public API field is always named `seller`; do not expose `sel` as a public field or place seller data inside `meta`.
- `seller` is an ordered array of seller entries. Each entry contains `name`, a localized-name object (for example `en` and `fa`), and `url`, the direct page URL for purchasing that specific item.
- Preserve the seller entries, localized name values, URLs, and array order from the stored `sel` data. Do not flatten localized names or construct/replace seller URLs.
- Every Song and Book response uses the same contract, including list/search summaries, full details, and nested related Song/Book records. When the database has no usable `sel` array, return `seller: []`.
- Authors do not use this field and must not receive a synthetic `seller` property.
- This is an API serialization change only: do not modify the database schema or stored `song_data`/`book_data` keys.

### 5.11 Song summary data parity

- Song list, Top, search, and nested related-Song records are summary-shaped records, but they must retain the Song's complete public data payload.
- Do not strip `xmls`, `lrc`, `ins`, `seller`, `names`, or any fields already exposed under `meta` from Song summaries. In particular, `lrc` and `ins` are sourced from `song_data` and remain available to Mini Cards and other summary consumers.
- Full Song responses use the same Song data payload and add the full-response marker and expanded relationships; they are not the only responses allowed to carry these data fields.
- Keep database-to-public mappings intact: the stored `xml` array is exposed as `xmls`, and stored `sel` is exposed as `seller`. Do not reintroduce the legacy public `xml` or `sel` keys.
- Book summaries likewise retain the fields already mapped by `S_book_summary()`, including `meta`, `seller`, and `names`. Full Book responses add their expanded Songs rather than relying on Mini Cards to omit Book metadata.

## 6. Items Not Yet Fully Established

The following points must not be presented as settled product behavior until the owner confirms them or the complete hosting/runtime implementation is reviewed:

- The complete login, authentication, role, and authorization model.
- The exact hosting behavior and responsibilities of `head_inc.php`, `db.php`, and `auth.php`, which are not present in the current repository snapshot.
- The complete public API surface, its authentication requirements, and the precise way native clients access it.
- The full source and lifecycle of MusicXML files: server library, local file, external URL, Telegram, or other source.
- The final role of Telegram Web App. The page loads Telegram's Web App script, but the complete product interaction flow is not established by that fact alone.
- Database schema, storage lifecycle, backup, and deletion behavior.
- How user preferences, selected instruments, tempo, loop range, and last playback position are persisted.
- The final browser/device support matrix and offline/PWA requirements.
- Content ownership, upload/sharing permissions, copyright handling, and moderation requirements.
- The supported subset of MusicXML, including complex tuplets, ties, chords, repeats, multiple voices, transposition, and unusual notation.
- The final behavior when MusicXML is incomplete, very large, malformed, or contains unsupported elements.
- The final precedence between instrument metadata in MusicXML and manual instrument selection.
- Whether score editing changes are saved, exported, or only held in the current page session.

## 7. Security and Privacy Review

The presence of `s_api.php` means server-side request and data handling now exists in the repository; this section is therefore a required review checklist, not a claim that the current backend has passed a security audit.

- Validate request parameters, file types, file sizes, and file contents on the server.
- Enforce authentication and authorization for every private content or account operation.
- Prevent direct or unauthorized access to private MusicXML files and related media.
- Use parameterized database queries. Do not interpolate untrusted request values into SQL.
- Escape or safely encode user-controlled text and metadata before inserting it into HTML; prevent stored and reflected XSS.
- Keep JSON responses free of PHP warnings, notices, debug text, and accidental HTML.
- Protect session and authentication flows against CSRF and session fixation where applicable.
- Keep passwords, SMTP credentials, API tokens, and database secrets outside the public repository and source responses.
- Define retention, export, and deletion rules for uploaded files and personal data.
- Review email delivery configuration and error handling without exposing credentials or internal server details.
- Apply appropriate rate limits and abuse controls to login, search, file upload, and other expensive endpoints.
- Review all server-side changes against the actual hosting configuration; repository inspection alone cannot certify production security.

## 8. Relevant Repository Structure

The following is the relevant current structure; it is not intended to be a complete repository listing.

```text
docs/
  WEB_APP_POLICY.md       # This Web App policy
webapp/
  index.php               # PHP bootstrap, HTML shell, and client application entry
  s_api.php               # Server-side request and JSON/data handling
  base.css
  main.css                # Includes centralized navigation visibility rules
  js/
    Base64binary.js
    vexflow.js
  soundfont/
    acoustic_grand_piano-ogg.js
    flute-ogg.js
    kalimba-ogg.js
    marimba-ogg.js
    pan_flute-ogg.js
    piccolo-ogg.js
    synth_drum-ogg.js
    vibraphone-ogg.js
    viola-ogg.js
    violin-ogg.js
    woodblock-ogg.js
    xylophone-ogg.js
  image/
    flag-gb.svg
    flag-ir.svg
    scorika_logo.svg
```

Hosting-side dependencies such as `head_inc.php`, `db.php`, and `auth.php` are referenced by the bootstrap but are not included in the current repository structure shown above.

## 9. Product Decisions to Finalize with the Owner

1. Define the primary audience and the main problem Scorika is intended to solve.
2. Define the relationship between Scorika and VoxFlow, including the responsibility boundary of each product.
3. Define how a user discovers, opens, imports, and manages a score.
4. Confirm whether Scorika is limited to notation display and playback or also serves as a practice, education, accompaniment, and interactive music-learning tool.
5. Finalize the supported MusicXML feature set and the expected behavior for multiple parts, staves, voices, chords, ties, repeats, and instrument changes.
6. Define the exact semantics of Tempo, Loop, Sustain, Seek, and bar selection.
7. Define instrument selection precedence between MusicXML metadata and manual user choice.
8. Finalize account, library, score ownership, progress storage, and synchronization behavior.
9. Define supported platforms, browsers, mobile layouts, and accessibility expectations.
10. Define Telegram's role and any other external service integrations.
11. Define offline behavior, performance targets, maximum score size, and SoundFont memory-management limits.
12. Define whether score edits are temporary, saved to the server, exported, or synchronized with another client.

## 10. Policy Maintenance

- This file is the working source of truth for Web App behavior and engineering constraints.
- New requirements must be added to the appropriate section after the owner has explained or approved them.
- Keep verified implementation facts separate from product requirements and unresolved decisions.
- Do not turn an observed implementation detail into a permanent product rule without confirmation.
- When implementation changes, update this policy in the same workstream if the change alters architecture, API contracts, navigation, responsive behavior, score processing, playback, or security.
- When a policy statement is no longer accurate, revise it rather than leaving contradictory historical instructions.
- After reviewing the complete hosting files, reconcile the server/API and security sections with the deployed implementation.
