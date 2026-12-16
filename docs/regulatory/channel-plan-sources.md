# GMRS / FRS channel plan sources

The in-app channel plan is derived from these provisions. The app must fetch current official text and compare its version before presenting this information as current law.

- GMRS channel allocation and permitted station types: 47 CFR § 95.1763.
  https://www.ecfr.gov/current/title-47/section-95.1763
- GMRS transmitter power limits: 47 CFR § 95.1767.
  https://www.ecfr.gov/current/title-47/section-95.1767
- FRS channel allocation: 47 CFR § 95.563.
  https://www.ecfr.gov/current/title-47/section-95.563
- FRS ERP limits: 47 CFR § 95.567.
  https://www.ecfr.gov/current/title-47/section-95.567
- FRS authorized bandwidth: 47 CFR § 95.573.
  https://www.ecfr.gov/current/title-47/section-95.573
- GMRS authorized bandwidth: 47 CFR § 95.1773.
  https://www.ecfr.gov/current/title-47/section-95.1773

## Interpretation rules implemented

- FRS has 22 simplex channels. FRS maximum ERP is 2 W on channels 1–7 and 15–22, and 0.5 W on channels 8–14.
- GMRS has 30 channel allocations: seven 462 MHz interstitial channels, seven 467 MHz interstitial channels, eight 462 MHz main channels, and eight 467 MHz main channels.
- GMRS 462 MHz interstitial channels are limited to 5 W ERP for the station types specified in § 95.1767(b).
- GMRS 467 MHz interstitial channels are limited to 0.5 W ERP and handheld portable units under §§ 95.1763(d) and 95.1767(c).
- GMRS main-channel power depends on station type. Mobile, repeater and base transmitter output is limited to 50 W; fixed-station transmitter output is limited to 15 W.
- GMRS handheld/mobile/control stations use 467 MHz main channels as repeater inputs, paired with 462 MHz main-channel outputs. They are not treated as ordinary simplex channels.
- FRS operation is simplex. The app must not expose GMRS repeater operation or GMRS-only station types in an FRS profile.
- Power figures must retain their legal measurement basis: ERP is not interchangeable with transmitter output power.

These are reference-data constraints, not a substitute for checking equipment certification and every applicable rule.
