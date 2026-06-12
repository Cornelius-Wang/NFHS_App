# NFHS Network App

Android demo app reskinned to match the **NFHS Network** sports streaming experience, with Iterable SDK integration for embedded messaging, push campaigns, and PlayOn Sports user identification.

## Features

| Feature | Details |
|---------|---------|
| **Events feed** | Dark sports UI with MY EVENTS / ALL EVENTS / PLAYOFFS tabs, live & upcoming event cards |
| **Embedded tilecard** | Placement `2378` in the UPCOMING section, styled like event cards |
| **Embedded banner** | Placement `2761` between LIVE NOW and stream preview |
| **Stream preview card** | Triggers push campaign `18310771` via `/api/push/target` on **WATCH PREVIEW** |
| **PlayOn Sports profiles** | Six demo users from `Demo Builds/PlayOn_Sports/playonsports_user_profiles.json` |
| **Schools tab** | Fremont High School hero + subscription CTA matching NFHS school pages |

## Quick start

1. Open `NFHS_App` in Android Studio
2. `app/google-services.json` uses the shared Iterable demo Firebase project (`com.sf49ers.demo`) — same as `converted_androidDemo-main`
3. Build and run on a device or emulator
4. Go to **More** → pick a PlayOn Sports demo profile
5. Return to **Events** — embedded messages load for placements `2378` and `2761`
6. Tap **WATCH PREVIEW** → triggers push campaign `18310771`

## BuildConfig

| Field | Value |
|-------|-------|
| `TILECARD_EMBEDDED_PLACEMENT_ID` | `2378` |
| `BANNER_EMBEDDED_PLACEMENT_ID` | `2761` |
| `STREAM_PREVIEW_PUSH_CAMPAIGN_ID` | `18310771` |

## Demo profiles

Profiles map to `playonsports_user_profiles.json`:

- `cory.wang+playonsports1@iterable.com` — Marcus Reed (GoFan)
- `cory.wang+playonsports2@iterable.com` — Linda Nguyen (NFHS Network)
- `cory.wang+playonsports3@iterable.com` — Tyler Brooks (MaxPreps)
- `cory.wang+playonsports4@iterable.com` — James Whitfield (GoFan + NFHS)
- `cory.wang+playonsports5@iterable.com` — Elena Santos (NFHS + MaxPreps)
- `cory.wang+playonsports6@iterable.com` — Patricia Hale (PlayOn All Access)

## Structure

Based on `Demo Builds/converted_androidDemo-main` with Iterable embedded messaging, FCM push, and Compose UI patterns from `UnionPlus_App` and `Joy_App`.
