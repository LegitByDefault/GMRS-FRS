# GMRS-FRS application foundation

## Product decisions
- Android phones first; Kotlin and Jetpack Compose.
- Local-first reference and simulator behavior, with offline fallback.
- Separate GMRS and FRS capability profiles.
- Approved original handheld concepts: FRS body as approved; GMRS body with two additional physical side keys below PTT.
- CPS is a landscape, desktop-style workspace inspired by common programming-software conventions, not a reproduction of proprietary UI.

## Core modules
- `regulatory`: versioned 47 CFR Part 95 Subpart E content, source metadata, change comparison, notifications.
- `reference`: channels, frequencies, tones, power, bandwidth, station and repeater rules.
- `radio`: shared state machine, service-specific capabilities, physical-button mapping, display and backlight behavior.
- `cps`: memory grid, TX/RX/duplex/offset, tones, DCS, bandwidth, power, scan and radio-profile validation.
- `simulation`: propagation, audio degradation, NPC movement and scenario state.
- `training`: objectives, scoring rubric, critical-failure rules and evidence-based feedback.
- `voice`: speech recognition, NPC speech synthesis, radio audio effects, offline scripted fallback.

## Radio display/backlight behavior
- Dim in idle and while scanning.
- Bright during receive, transmit, and active menu/input.
- A scan pauses on detected activity and the display brightens.
- Return to dim after activity ends and a configurable hold interval.
- Indicators are capability-aware: channel/name, battery, RSSI, RX/TX, scan, tone/code, power, keypad lock, VOX, busy channel, monitor, and GMRS repeater state.

## Reception simulation
The initial link model estimates free-space path loss and applies configurable antenna, obstruction, and fading losses. Scenario runtime will translate link margin into intelligibility, noise, and dropout behavior. It is an instructional approximation, not a real-world coverage estimator. Later work should add terrain/line-of-sight profiles, building and vehicle attenuation, shadowing, multipath/fading, squelch hysteresis, and audio filtering.

## Important validation
- The initial reception model is deliberately simple and must be calibrated against scenario expectations.
- Regulatory facts must be versioned and sourced from official FCC/eCFR publications.
- A capability profile is not legal authorization: hardware support and FCC permission are checked separately.
- Never treat every shared-frequency GMRS/FRS transmission as automatically unlawful interference.
