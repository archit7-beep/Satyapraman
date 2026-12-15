<div align="center">

<img src="web/public/satyapraman_logo_transparent.png" alt="SatyaPraman Emblem" width="88" />

# SatyaPraman

**Forensic Field Colorimetry & Tamper-Evident Chain-of-Custody Suite**

[![Platform](https://img.shields.io/badge/Android-API%2026%2B%20%7C%20Kotlin%202.1-3DDC84?style=flat-square&logo=android&logoColor=white)](android/app/build.gradle.kts)
[![Vision](https://img.shields.io/badge/OpenCV-4.10.0-5C3EE8?style=flat-square&logo=opencv&logoColor=white)](android/app/build.gradle.kts)
[![Web](https://img.shields.io/badge/Next.js-16.3%20%7C%20React%2019-000000?style=flat-square&logo=nextdotjs&logoColor=white)](web/package.json)
[![Compliance](https://img.shields.io/badge/BSA%202023-%C2%A7%2063(4)(c)-F59E0B?style=flat-square)](android/app/src/main/java/com/satyapraman/forensic/data/pdf/SeizureDossierPdfGenerator.kt)

[Live Portal](https://satyapraman.vercel.app/) · [Download APK (62.9 MB)](web/public/satyapraman-release.apk) · [Architecture](#system-architecture) · [Colorimetry Engine](#optical--colorimetry-engine) · [Security Model](#hardware-security--bsa--634c-compliance) · [Web Portal](#operations-portal-web)

</div>

---

Presumptive field drug testing relies on subjective visual comparison of colorimetric reagent ampoules under inconsistent street or ambient lighting, creating legal vulnerability around identification accuracy and chain of custody.

**SatyaPraman** (`com.satyapraman.forensic`) pairs an offline-capable **Android field scanner** with a **Next.js command portal** to automate CIE `L*a*b*` kinetic colorimetry, enforce device-level anti-tamper gates, seal raw evidence in hardware-backed cryptography, and issue court-admissible **Bharatiya Sakshya Adhiniyam (BSA), 2023 § 63(4)(c)** seizure dossiers.

---

## System Architecture

```mermaid
flowchart TB
    subgraph Field["android/ — Offline-First Field Capture & Verification"]
        direction TB
        G["1. AntiTamperGuard (Root / Magisk / Mock GPS / ADB / Emulator Gate)"] --> R["2. ChemicalReagent Protocol & PPE Gate"]
        R --> O["3. OpticalAnalyzer + ArucoColorCalibrator (Dual-Exposure + Glare Mask)"]
        O --> C["4. CielabClassifier + VideoKineticAnalyzer (CIEDE2000 & 10s Kinetics)"]
        C --> H["5. HardwareKeystoreManager (StrongBox / TEE ECDSA P-256)"]
        H --> DB[("6. SQLCipher AES-256 Room Vault")]
        H --> PDF["7. SeizureDossierPdfGenerator (A4 Dossier + ZXing QR)"]
    end

    DB -->|Background Sync| SB[("Supabase Postgres & Evidence Storage")]
    SB -->|Real-Time Telemetry| WEB["web/ — Next.js Operations & Case Registry Portal"]
```

---

## Optical & Colorimetry Engine

Located in [`android/app/src/main/java/com/satyapraman/forensic/domain/colorimetry/`](android/app/src/main/java/com/satyapraman/forensic/domain/colorimetry):

| Stage | Module | Technical Implementation |
| :--- | :--- | :--- |
| **Dual-Exposure Capture** | [`OpticalAnalyzer`](android/app/src/main/java/com/satyapraman/forensic/domain/colorimetry/OpticalAnalyzer.kt) | Captures an ambient frame (`torch OFF`) followed by a flash frame (`torch ON`, `40 ms` LED stabilization) across the central reagent ROI (`0.25–0.75` × `0.30–0.70`), computing `I_diff = max(0, I_flash - I_ambient)` to isolate true chromophore reflectance from ambient light. |
| **Specular Glare Rejection** | [`OpticalAnalyzer`](android/app/src/main/java/com/satyapraman/forensic/domain/colorimetry/OpticalAnalyzer.kt) | Masks liquid-meniscus and pouch specular reflections where HSV saturation `< 20` and brightness `> 230` (rejecting frames above `85%` glare), then computes spatial median `[L*, a*, b*]` coordinates. |
| **Fiducial White-Point Calibration** | [`ArucoColorCalibrator`](android/app/src/main/java/com/satyapraman/forensic/domain/colorimetry/ArucoColorCalibrator.kt) | Scans captured frames for physical ArUco reference targets and applies von Kries chromatic adaptation toward nominal `D65` white `(255, 255, 255)`, falling back cleanly to the built-in Digital Reference Card (`CIE-D65`) with full audit provenance. |
| **Perceptual Distance Matching** | [`CielabClassifier`](android/app/src/main/java/com/satyapraman/forensic/domain/colorimetry/CielabClassifier.kt) | Evaluates **CIEDE2000 (`ΔE*₀₀`)** using standard parametric weights (`K_L = K_C = K_H = 1.0`), lightness/chroma/hue compensation (`S_L`, `S_C`, `S_H`), and blue-region rotation correction (`R_T`). |
| **Kinetic Replay & Tracking** | [`VideoKineticAnalyzer`](android/app/src/main/java/com/satyapraman/forensic/domain/colorimetry/VideoKineticAnalyzer.kt) | Tracks 10-second color development trajectories (`5 Hz` live sampling; `2 fps` decimated offline video replay up to `50` frames) to distinguish compounds sharing identical terminal colors via reaction rate (`dE/dt`). |

### Supported Reagent & Substance Matrix

Reference time-series profiles (`t = 0s → 10s`, calibrated under `D65`) defined in [`ChemicalReagent.kt`](android/app/src/main/java/com/satyapraman/forensic/domain/model/ChemicalReagent.kt):

| Reagent | Chemistry & Hazard Class | Target Substances | Statutory Schedule | Kinetic Curve | Color Progression (`t = 0s → 10s`) |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **Marquis** | `HCHO + conc. H₂SO₄` (Corrosive) | Morphine / Heroin | NDPS Act 1985, Schedule II | Sigmoidal | Colorless → Purple → Black |
| **Marquis** | `HCHO + conc. H₂SO₄` (Corrosive) | Methamphetamine / Amphetamine | NDPS Act 1985, Schedule II | Linear | Colorless → Orange → Dark Brown |
| **Marquis** | `HCHO + conc. H₂SO₄` (Corrosive) | MDMA | NDPS Act 1985, Schedule I | Instantaneous (`< 2s`) | Colorless → Rapid Dark Purple → Black |
| **Scott (Modified)** | Cobalt thiocyanate + glycerin + `HCl` | Cocaine HCl | NDPS Act 1985, Schedule II | Instantaneous (`< 2s`) | Colorless → Blue Precipitate |
| **Duquenois-Levine** | Vanillin + acetaldehyde + `HCl / CHCl₃` | Cannabis / THC | NDPS Act 1985, Schedule I | Sigmoidal | Colorless → Deep Violet Organic Layer |
| **Mandelin** | `NH₄VO₃ + conc. H₂SO₄` (Toxic / Corrosive) | Ketamine | Drugs & Cosmetics Act, Schedule X | Linear | Colorless → Orange → Brown |
| **Mandelin** | `NH₄VO₃ + conc. H₂SO₄` (Toxic / Corrosive) | Methadone | NDPS Act 1985, Schedule II | Linear | Colorless → Blue-Grey |

---

## Hardware Security & BSA § 63(4)(c) Compliance

### 1. Pre-Capture Device Integrity (`AntiTamperGuard`)
Before camera initialization, [`AntiTamperGuard`](android/app/src/main/java/com/satyapraman/forensic/data/security/AntiTamperGuard.kt) halts evidence acquisition if any compromise signal is present:
- Mock location / GPS spoofing (`ALLOW_MOCK_LOCATION`)
- `su` binaries, Magisk root framework, or superuser management apps
- USB debugging (`ADB`) enabled on field hardware
- Emulator execution environments

### 2. Hardware-Backed Evidence Sealing (`HardwareKeystoreManager`)
[`HardwareKeystoreManager`](android/app/src/main/java/com/satyapraman/forensic/data/security/HardwareKeystoreManager.kt) provisions a non-exportable `ECDSA P-256` (`secp256r1`) keypair inside **StrongBox Keymaster** (with automatic fallback to **Android TEE**):
- Computes `SHA-256` over raw captured image bytes.
- Serializes canonical seizure metadata (`WGS84` GNSS coordinates & accuracy, NTP/UTC timestamp, officer badge ID, station code, hashed device IMEI, ambient lux).
- Signs the composite evidence payload using `SHA256withECDSA` and stores both the signature and hex-encoded public key alongside the record.

### 3. Encrypted Vault & Court Dossier Export
- **Local Persistence ([`AppDatabase`](android/app/src/main/java/com/satyapraman/forensic/data/local/AppDatabase.kt) v2 / [`SeizureEntity`](android/app/src/main/java/com/satyapraman/forensic/data/local/SeizureEntity.kt))**: Room `2.6.1` database (`narcverify_evidence.db`) encrypted via **SQLCipher AES-256**, keyed by an `AES256_GCM` `MasterKey` in `EncryptedSharedPreferences`. Records store full `analysisEngineAudit` provenance, kinetic `L*a*b*` / `ΔE` trajectories, and exported schema migrations under [`android/app/schemas/`](android/app/schemas).
- **PDF Dossier ([`SeizureDossierPdfGenerator`](android/app/src/main/java/com/satyapraman/forensic/data/pdf/SeizureDossierPdfGenerator.kt))**: Renders A4 (`595 × 842 pt`) **BSA § 63(4)(c)** certificates containing forensic metadata, `SHA-256` / `ECDSA` provenance, and an embedded **ZXing** QR verification payload.

---

## Operations Portal (`web/`)

Built with **Next.js 16 (App Router + Turbopack)**, **React 19**, **Tailwind CSS 4**, and **Supabase** real-time subscriptions:

| Route | Component | Capabilities |
| :--- | :--- | :--- |
| `/` | [`app/page.tsx`](web/app/page.tsx) | Officer access portal with direct field APK distribution (`satyapraman-release.apk`). |
| `/dashboard` | [`ScansDashboard.tsx`](web/components/ScansDashboard.tsx) | Live seizure telemetry, Chart.js trend & substance breakdowns, detection-rate breakdown, recent scan cards with hash inspection, and officer leaderboard CSV export. |
| `/case-logs` | [`CaseLogs.tsx`](web/components/CaseLogs.tsx) | Searchable, filterable centralized seizure registry with CSV export and direct dossier PDF access. |
| `/case-logs/[id]` | [`case-logs/[id]/page.tsx`](web/app/%28app%29/case-logs/%5Bid%5D/page.tsx) | Case-level inspection view with coordinates, cryptographic hashes, evidence media, and PDF link. |
| `/test-kits` | [`test-kits/page.tsx`](web/app/%28app%29/test-kits/page.tsx) | Reagent chemical reference matrix with interactive NARK II PDF viewer (`react-pdf`) and NIK polytesting reference chart. |

> The web portal dynamically reads [`android/app/build.gradle.kts`](android/app/build.gradle.kts) via [`Hero.tsx`](web/components/Hero.tsx) to keep distributed APK version metadata synchronized with the mobile build.

---

## Repository Layout

```text
.
├── android/                                         # Kotlin + Jetpack Compose Android application
│   ├── app/
│   │   ├── schemas/                                 # Exported Room database schemas (v1, v2)
│   │   └── src/main/java/com/satyapraman/forensic/
│   │       ├── data/
│   │       │   ├── local/                           # Room + SQLCipher AES-256 vault & DAOs
│   │       │   ├── network/                         # Connectivity state observer
│   │       │   ├── pdf/                             # A4 BSA § 63(4)(c) dossier & QR generator
│   │       │   ├── remote/                          # Spectral REST repository & Supabase sync
│   │       │   └── security/                        # StrongBox ECDSA keystore & anti-tamper guard
│   │       ├── domain/
│   │       │   ├── colorimetry/                     # OpticalAnalyzer, ArUco, CIEDE2000, kinetics
│   │       │   ├── coordinator/                     # Media capture coordinator
│   │       │   └── model/                           # Reagents, kinetic profiles, AssayResult, LabColorVector
│   │       └── presentation/                        # Auth → ReagentPicker → CameraScanner → Dossier → History
│   ├── gradle/                                      # Gradle wrapper & version config
│   ├── build.gradle.kts
│   └── settings.gradle.kts
│
└── web/                                             # Next.js 16 command portal & APK host
    ├── app/                                         # App Router pages & metadata icons
    ├── components/                                  # AppLayout, ScansDashboard, CaseLogs, PdfViewer, Modals
    ├── lib/                                         # Supabase client
    └── public/                                      # Static icons, NARK/NIK charts, satyapraman-release.apk
```

---

## Technical Stack

| Layer | Specification |
| :--- | :--- |
| **Android Core** | Kotlin `2.1.0` · Jetpack Compose BOM `2024.06.00` (Material 3) · Navigation Compose `2.7.7` · AGP `8.5.2` · `compileSdk 35` / `minSdk 26` · Java `21` |
| **Optical & Location** | CameraX `1.4.0` (`core`, `camera2`, `lifecycle`, `view`) · OpenCV Android SDK `4.10.0` · Play Services Location `21.3.0` |
| **Cryptography & Storage** | Room `2.6.1` · SQLCipher `4.5.4` · Android `security-crypto` (`1.1.0-alpha06`) · `biometric` (`1.2.0-alpha05`) · ZXing Core `3.5.3` |
| **Networking** | Retrofit `2.11.0` · Gson Converter · OkHttp `4.12.0` |
| **Web Platform** | Next.js `16.3.6` (Turbopack) · React `19.2.8` · TypeScript `5` · Tailwind CSS `4` · Chart.js `4.5.1` · jsPDF `4.2.1` · `react-pdf` `11.0.0` · Lucide React |
| **Cloud Backend** | Supabase (`@supabase/supabase-js` `2.117.2` — Postgres + Storage) |

---

## Release Asset

The compiled Android field companion is bundled in the repository and served directly from the web portal:

- **Artifact**: [`satyapraman-release.apk`](web/public/satyapraman-release.apk) (`62.9 MB`)
- **Direct Web Download**: [`satyapraman.vercel.app/satyapraman-release.apk`](https://satyapraman.vercel.app/satyapraman-release.apk)

| Attribute | Value |
| :--- | :--- |
| **Application ID** | `com.satyapraman.forensic.debug` (`com.satyapraman.forensic`) |
| **Version** | `1.0.0` (`versionCode 1`) |
| **Minimum OS** | Android `8.0+` (`API 26` / `targetSdk 35`) |
| **Supported ABIs** | `arm64-v8a`, `armeabi-v7a` |
| **SHA-256** | `79D7A11A3350B00B5ED9AE08141CAC8000C6DB45AA0014D9D8091CD40930B736` |
