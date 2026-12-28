# CompPrism (`comp-prism`) — Bespoke Commercial Google Play Specification

- **Global Portfolio Number:** App #87 of 150 (Wave 3 · Position #27/30)
- **Package ID:** `com.northfield.compprism`
- **Google Play Title (`<= 30` chars):** `CompPrism: Job Offer & RSU`
- **Cluster & Pillar:** `C4` — Personal Wealth Modeling, Tax/Freelance Ops, Home Lifecycle & Travel Planning (Pillar C — High-Habit Prosumer, Study, Mastery & Creator Workbenches)
- **Research Rubric Score:** **90/100**
- **Firebase Blaze Project:** `fleet-04-maani`
- **Identity Platform Auth Tenant ID (`FIREBASE_TENANT_ID`):** `comp-prism-0e1u6`
- **Named Cloud Firestore Database ID (`FIRESTORE_DATABASE_ID`):** `comp-prism`
- **Privacy Policy URL:** `https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#comp-prism`

---

## 1. Market Research & Competitor Gap Evidence
- **Value Proposition:** 4-year RSU vesting cliff, tax drag & COLA job-offer total-comp comparator
- **Competitor Gap Verified:** Salary/offer platforms like Glassdoor and Fishbowl force mandatory profile/review walls and serve noisy, outdated crowdsourced ranges rather than personalized net-pay offer math. CompPrism runs instant 4-year RSU vesting, bonus, tax, and COLA net-pay modeling offline with zero account wall.
- **Primary ASO Keyword:** `job offer total comp calculator`
- **Secondary ASO Keywords:** `rsu vesting tax calculator`, `salary offer comparison COLA`, `tech compensation net pay`

## 2. Strictly Bespoke UX & Visual Identity (ZERO Starter Templates Allowed)
- **UX Navigation Paradigm (Build Ground-Up):** **Side-by-Side Matrix Grid Workbench with Expandable Year-by-Year Vesting Drawer**
- **Design Archetype:** Executive Compensation Terminal — crisp indigo-and-mint stacked equity bars over clean slate surfaces
- **Verified Light/Dark Brand Palette (`>= 4.5:1` WCAG Contrast):**
  - Light Surface: `#F8FAFC` · Dark Surface: `#0B0F19`
  - Primary Accent: `#4338CA` · Secondary Accent: `#059669`
- **Typography Pairing:** DM Sans (UI) + Plus Jakarta Sans (Headers) + IBM Plex Mono (Vesting Matrices) (use `fontFeatureSettings = "tnum"` on all numeric metrics/calculators).
- **Signature Custom Compose `Canvas` / Interactive Control:** 4-Year Stacked RSU Vesting Cliff & Stock-Price Sensitivity Matrix with draggable COLA & Marginal Tax Waterfall
- **Native Android Superpower:** Android Share Target (receive PDF/text offer letters from Gmail/Files) + Comparison PNG Export
- **Permissions Policy:** None (zero sensitive runtime permissions; use zero-permission Android Photo Picker where image import is needed)

## 3. Core Pure-Kotlin Domain Engine
Multi-year total compensation engine modeling base growth, target/stretch bonus, RSU vesting schedules (1-year cliff, front/back-loaded curves), sign-on clawback timeline, 401k match, federal/state/FICA effective tax drag, and purchasing-power COLA normalization across cities.

## 4. Two-Tier Commercial Value & Monetization (Google Play Billing Library v8)

### Generous Free Tier (100% Offline-Capable, Zero Forced Login, Zero Ads)
- 100% offline 2-offer total-comp & 4-year RSU cliff comparator with zero login or ads
- Interactive Stock-Price Sensitivity & COLA Net-Take-Home Waterfall chart
- Custom effective tax rate, 401k match & sign-on bonus amortization controls
- Structured Markdown & CSV year-by-year offer breakdown share

### High-Converting Paid Pro Tier (`com.android.billingclient:billing-ktx:8.0.0`)
- **Play Billing Product IDs & Pricing:**
  - Monthly Subscription (`compprism_pro_monthly`): `$4.99/mo`
  - Annual Subscription (`compprism_pro_yearly`): `$29.99/yr` *(highlighted best-value plan)*
  - Lifetime One-Time Unlock (`compprism_pro_lifetime`): `$49.99`
- **Pro Features:**
- Gemini 2.5 Flash PDF/text offer letter & RSU grant parser
- Cloud backup & multi-device sync via Firebase Auth & Cloud Firestore
- Unlimited-offer Side-by-Side Negotiation Matrix with counter-offer simulator
- Executive PDF Total-Comp & 4-Year Cashflow Briefing export
- **Firebase AI Logic (`com.google.firebase:firebase-ai` -> `gemini-2.5-flash`):**
  Gemini 2.5 Flash Offer Letter & Equity Grant Extractor: parses pasted text or PDF/image offer letters into structured base, target bonus, sign-on, RSU grant value, cliff/vesting cadence, and relocation stipends.
  *(Must support deterministic offline/CI preview fallback when `google-services.json` is absent in untrusted PR CI or device is offline, and live `Firebase.ai.generativeModel("gemini-2.5-flash")` when `google-services.json` is present!)*
- **Multi-Device Cloud Sync (Identity Platform Tenant + Named Firestore DB):**
  - Tenant-scoped `FirebaseAuth`: `FirebaseAuth.getInstance().apply { tenantId = BuildConfig.FIREBASE_TENANT_ID }` + Google Credential Manager sign-in (strictly optional in Settings/Sync — never block cold start!).
  - Named `FirebaseFirestore`: `FirebaseFirestore.getInstance(FirebaseApp.getInstance(), BuildConfig.FIRESTORE_DATABASE_ID)` syncing owner-scoped collections (`job_offers`, `vesting_schedules`, `cola_profiles`) under `/users/{uid}/records/<collection>/items/{docId}`, `/users/{uid}/backups/{docId}`, `/users/{uid}/preferences/{docId}`, and `/users/{uid}/ai_history/{docId}`.

## 5. Required Skills for This App's Dedicated Builder Chat
- `android-design-craft`
- `ui-ux-craft`
- `firebase-ai-logic-basics`
- `firebase-auth-basics`
- `firestore-rules-author`
- `app-security-audit`
- `android-qa-testing`
- `release-readiness-gate`

## 6. Mandatory Maestro KVM E2E Flows
- `.maestro/01-create-two-offers.yaml`
- `.maestro/02-rsu-cliff-sensitivity.yaml`
- `.maestro/03-net-cola-comparison.yaml`
