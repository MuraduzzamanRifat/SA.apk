# Sijdah Academy — Android (student companion app)

Native **Kotlin + Jetpack Compose** app for Sijdah Academy students.
Talks to the **same Supabase backend** as the website (sijdahacademy.com),
so students sign in with the same email/password and see their own data
(RLS-scoped on the Postgres side).

> **Status: v1 scaffold.** Auth + 5 screens (Dashboard, Modules,
> Attendance, Announcements, Profile) wired to live Supabase data.
> Not yet built/run — needs the Supabase keys and a Gradle wrapper
> (see Setup). Later releases: assignments, grades, messages,
> certificates, push notifications.

---

## ⚠️ TODO before this looks right: drop in the official logo

The brand mark currently rendered is a **geometry placeholder** — the
four coloured squares are arranged correctly, but the center square's
**سجدة calligraphy** is missing (a screenshot can't be vectorised
cleanly). To finish the branding:

1. Get the official logo as **SVG** (best) or a **transparent PNG ≥512px**.
2. **Vector path** (preferred): Android Studio → `res/` → New → Vector
   Asset → Local file → pick the SVG → name it `logo_mark` →
   overwrites/sits beside `res/drawable/ic_logo_mark.xml`. Then point
   `R.drawable.ic_logo_mark` references in
   [`ui/components/LogoMark.kt`](app/src/main/java/com/sajdahacademy/app/ui/components/LogoMark.kt)
   at the new drawable.
3. **PNG path**: drop `logo_mark.png` into `res/drawable-nodpi/` and
   change `painterResource(R.drawable.ic_logo_mark)` → `R.drawable.logo_mark`.
4. **Launcher icon**: replace
   [`res/drawable/ic_launcher_foreground.xml`](app/src/main/res/drawable/ic_launcher_foreground.xml)
   with the mark sized into the 108dp adaptive canvas (keep ~18dp safe
   margin). Background colour is `@color/ic_launcher_background` (white;
   switch to `@color/brand_blue` if you want a blue tile + white mark).
5. **Splash**: replace
   [`res/drawable/splash_logo.xml`](app/src/main/res/drawable/splash_logo.xml)
   with a white/mono version of the mark (it sits on the brand-blue
   splash background).
6. **Wordmark**: "SIJDAH / ACADEMY" is currently rendered as bold system
   text tinted brand-blue. For a pixel-exact wordmark, add an image
   asset and swap it into `LogoLockup`.

Brand colours are already locked in to match the logo —
[`ui/theme/Color.kt`](app/src/main/java/com/sajdahacademy/app/ui/theme/Color.kt):
cornflower **blue `#4E72C0`** (primary), with **green `#36A85A`** and
**red `#E7493B`** as the logo-triad accents (status chips, phase tags).

---

## Setup

### 1. Prerequisites
- Android Studio Ladybug (2024.2) or newer — bundles JDK 17 + Android SDK
- A Supabase project (the existing sijdahacademy.com one)

### 2. Secrets
```bash
cp local.properties.example local.properties
```
Edit `local.properties` and set:
```properties
supabase.url=https://YOUR-PROJECT-REF.supabase.co
supabase.anonKey=YOUR-ANON-PUBLIC-KEY
```
(Supabase dashboard → Project Settings → API.) Android Studio will add
`sdk.dir` to the same file automatically on first open.

### 3. Gradle wrapper
This repo ships the wrapper *config* (`gradle/wrapper/gradle-wrapper.properties`)
but not the `gradle-wrapper.jar` binary. Generate it once:
```bash
gradle wrapper --gradle-version 8.11.1
```
…or just **open the project in Android Studio** — it does this for you.

### 4. Build & run
```bash
./gradlew :app:installDebug      # build + install debug APK on a connected device
# or use Android Studio's Run ▶ button
```

The debug build uses `applicationId` `com.sajdahacademy.app.debug` so it
can sit alongside a release build.

---

## Architecture

```
MainActivity ── installs system splash, holds it until the Supabase
   │             session is resolved, then hands off to:
   └─ SajdahApp (root @Composable)
        │  observes AuthRepository.state (from Supabase Auth plugin)
        ├─ Loading   → nothing (splash still visible)
        ├─ SignedOut → LoginScreen
        └─ SignedIn  → SignedInShell  ── Scaffold + NavigationBar
                          ├─ DashboardScreen     (greeting, attendance, next classes, recent announcements)
                          ├─ ModulesScreen       (6-month curriculum, grouped by phase)
                          ├─ AttendanceScreen    (% summary + per-class log)
                          ├─ AnnouncementsScreen (batch + global feed)
                          └─ ProfileScreen       (identity, batch, sign out)
```

- **`data/`** — `SupabaseModule` (single client, Auth+Postgrest+Realtime+Storage),
  `Models.kt` (`@Serializable` wire types for the columns the app reads),
  `AuthRepository` (sign-in / reset / session stream — verifies the
  account is `role = 'student'`), `StudentRepository` (all the
  RLS-scoped read queries).
- **`ui/common/`** — `UiState<T>` + `LoadableViewModel<T>` so every
  screen handles loading/error/data identically; `Format.kt` for ISO
  date/time rendering.
- **`ui/components/`** — `LogoMark` / `LogoLockup` / `LogoBar`,
  `LoadingState` / `ErrorState` / `EmptyState`.
- **`ui/theme/`** — brand-locked Material 3 schemes (no Material You
  dynamic colour — the logo defines the identity).
- No DI framework: the app is small enough that constructor-default
  repositories + `viewModel()` is cleaner than pulling in Hilt.

### Why it's safe to point a public anon key at the same DB
All access is enforced by **Row Level Security** on Postgres (the web
app's migrations set up "students see only their own rows" policies).
The anon key just identifies the project; it grants nothing on its own.
`AuthRepository.signIn` additionally bounces any non-student account
with a clear message — instructors/admins use the web panel.

---

## What's NOT in v1 (deliberately deferred)

| Feature | Where it lives on the web | Plan |
|---|---|---|
| Assignments + submissions | `/student-dashboard/assignments` | v1.1 — surfaced read-only on Dashboard for now |
| Grades / report card | `/student-dashboard/grades` | v1.1 |
| Messages (mentor chat) | `/student-dashboard/messages` | v1.2 — needs realtime wiring |
| Certificates (PDF) | `/student-dashboard/certificates` | v1.1 |
| Library resources (download) | `/student-dashboard/library` | v1.1 — Supabase Storage |
| Push notifications | — | v1.2 — FCM + a Supabase edge function on new announcements |
| Offline cache | — | later — Room mirror of the read models |

---

## Project layout

```
app/src/main/
├── AndroidManifest.xml
├── java/com/sajdahacademy/app/
│   ├── SajdahApp.kt              Application — eagerly builds the Supabase client
│   ├── MainActivity.kt           splash + setContent
│   ├── data/
│   │   ├── SupabaseModule.kt
│   │   ├── Models.kt
│   │   ├── AuthRepository.kt
│   │   └── StudentRepository.kt
│   └── ui/
│       ├── SajdahApp.kt          root composable (auth gating + bottom-nav shell)
│       ├── theme/                Color.kt · Type.kt · Theme.kt
│       ├── navigation/Destinations.kt
│       ├── common/               UiState.kt · Format.kt
│       ├── components/           LogoMark.kt · StateViews.kt
│       ├── auth/                 AuthViewModel.kt · LoginScreen.kt
│       ├── dashboard/            DashboardScreen.kt (+ ViewModel)
│       ├── modules/              ModulesScreen.kt (+ ViewModel)
│       ├── attendance/           AttendanceScreen.kt (+ ViewModel)
│       ├── announcements/        AnnouncementsScreen.kt (+ ViewModel)
│       └── profile/              ProfileScreen.kt (+ ViewModel)
└── res/
    ├── drawable/                 ic_logo_mark.xml · ic_launcher_foreground.xml · splash_logo.xml
    ├── mipmap-anydpi-v26/        ic_launcher.xml · ic_launcher_round.xml
    ├── values/                   strings.xml · colors.xml · themes.xml · ic_launcher_background.xml
    └── xml/                      backup_rules.xml · data_extraction_rules.xml
```

---

## License / ownership
Internal to Sijdah Academy. Not for redistribution.
