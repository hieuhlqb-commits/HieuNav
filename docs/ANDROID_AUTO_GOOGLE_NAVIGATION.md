# HieuNav — Google Navigation SDK + Android Auto

## Chốt phạm vi
- Navigation provider: Google Navigation SDK for Android, embedded in HieuNav (not the consumer Google Maps app).
- Car display: HieuNav-owned Android Auto NavigationTemplate and map surface.
- HUD: current GPS speed, known speed limit, no-stopping/no-parking, prohibited left/right/U-turns, speed-camera warnings.
- Traffic data: local HieuNav dataset and licensed VIETMAP fields only. Keep source, timestamp and confidence for every rule. Unknown means unknown; never invent a speed limit or prohibition.
- Waze remains an external hand-off only; it is not an embedded map or assumed traffic feed.

## Existing repository state
The repository already contains HieuNavCarAppService.java (Android Auto service with placeholder map drawing), MainActivity.java (phone WebView UI, GPS bridge, TTS and external navigation launchers), Android for Cars App Library 1.7.0 dependencies and navigation service manifest declarations. The current car map drawing is a placeholder, not a road map.

## Target architecture
Google Navigation SDK Navigator is the single trip/session owner.
- Phone NavigationView and Android Auto NavigationViewForAuto are two views of the same trip.
- Turn-by-turn feed drives the Android Auto NavigationTemplate.
- TrafficRuleRepository resolves local/licensed road rules by road segment, direction, validity window and vehicle position.
- TrafficOverlayView renders the HieuNav HUD above the Google map: GPS speed, speed limit, stopping/parking/turn bans and camera warning.
- Provider adapters keep Google navigation separate from VIETMAP traffic-rule data.
- Waze deep link is an optional external hand-off, never a hidden data source.

## Source added in this milestone
- TrafficOverlayState.java: immutable snapshot; unknown speed limit is -1.
- TrafficOverlayView.java: compact, non-interactive Android View intended to be layered above NavigationViewForAuto in the Android Auto Presentation.

The next integration step is to create a Presentation on the Android Auto surface, put NavigationViewForAuto in a FrameLayout, add TrafficOverlayView above it, and update the HUD from the shared trip/traffic state.

## Google SDK setup requirements
The official Google setup guide currently specifies:
- Maven artifact: com.google.android.libraries.navigation:navigation:<version>, from Google Maven.
- Navigation SDK 7.x requires target SDK 36 or higher and min SDK 24 or higher.
- A Google Cloud project with billing enabled and Navigation SDK for Android enabled.
- A restricted API key; never commit it to Git.
- Navigation SDK 7.7–7.9 is documented with Gradle 8.13 and Android Gradle Plugin 8.13.2. Navigation SDK 8.0+ requires a newer toolchain (Gradle 9.1 / AGP 9.0.1).

This repository currently uses AGP 8.13.2, compileSdk 36, minSdk 26, targetSdk 35. Before enabling Navigation SDK 7.x, targetSdk must be raised to 36 and the exact SDK version pinned to a version compatible with the wrapper and AGP. Do not guess a dependency version or add an unrestricted key.

Google's Android Auto integration for Navigation SDK is currently Preview (pre-GA). It uses NavigationViewForAuto, the Turn-by-Turn feed and Android for Cars templates. Google requires Android Auto app approval before public distribution.

## Credentials required outside Git
Create a Google Cloud project, enable Navigation SDK for Android, enable billing, and create an Android-restricted key with the Navigation SDK API restriction. Supply it through a GitHub Actions secret or local untracked properties file. Suggested secret name: GOOGLE_NAVIGATION_API_KEY. Never paste the key into source code or commit it.

## Traffic rule data contract
Each imported rule should contain a stable ID; geometry (point/line/segment) and road direction; rule type; value and units; validity dates and day/time restrictions when supplied; provider/source; attribution; last-updated timestamp; confidence/verification status; licence and cache policy.

Do not use a point-radius lookup alone for directional turn restrictions. Match road segment, direction of travel and junction geometry. For speed limits, use the active road segment and direction; suppress stale or ambiguous values.

## Implementation sequence
1. Integrate Google Navigation SDK and configure the API key securely.
2. Replace placeholder map with NavigationViewForAuto using the official virtual-display / Presentation lifecycle.
3. Add a FrameLayout HUD overlay and connect it to shared TrafficOverlayState.
4. Add a local rule repository/importer for the previously downloaded >2 MB dataset after its exact file and schema are identified.
5. Add voice alerts with deduplication, distance thresholds and cooldowns.
6. Validate on Android Auto Desktop Head Unit and a real head unit; test GPS/network loss, stale data, rerouting, night mode and screen-size changes.
7. Complete Google Play / Android Auto app review before release.

## Safety and data quality
The overlay is an assistance feature, not a replacement for physical road signs or traffic directions. Show source and freshness. Do not show a rule as certain if data is stale, incomplete, directionally ambiguous or outside its validity window. Avoid continuous alerts; use concise voice warnings with cooldowns.
