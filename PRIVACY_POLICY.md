# Privacy Policy — CompPrism

**Developer:** Northfield Software LTD (Maani Singh)  
**Contact:** support@northfieldsoftware.co.uk  
**Address:** 89 Queens Head Road, Birmingham, UK  
**Package ID:** `com.northfield.compprism`

## 1. Offline-First Architecture & Local Data
CompPrism stores your job offers, RSU schedules, tax assumptions, and preferences **locally on your device** using Android Room and DataStore. You can use all core comparison, sensitivity modeling, PNG/CSV/Markdown export, and offline offer parsing features without creating an account or connecting to the internet.

## 2. Optional Google Sign-In & Cloud Backup (Pro)
If you choose to sign in with Google Credential Manager in **Settings**, CompPrism authenticates against an isolated tenant (`comp-prism-0e1u6`) in Firebase Authentication and stores your synced offer backups in your owner-scoped Cloud Firestore records (`/users/{uid}/...`). We do not sell, rent, or share your compensation data with third parties or advertisers.

## 3. Gemini 2.5 Flash Offer Extraction (Pro)
When you explicitly invoke AI extraction on pasted text, PDFs, or offer images as a Pro user, that document content is transmitted securely to Firebase AI Logic (`gemini-2.5-flash`) solely to extract structured compensation terms. We do not use your offer letters for ad targeting.

## 4. Google Play Billing
Subscriptions and lifetime purchases are processed exclusively by Google Play Billing. CompPrism never collects or stores your payment card details.

## 5. Data Deletion
You can delete any offer inside the app at any time or sign out and clear app storage to erase all local data. To request deletion of optional cloud backup records, email `support@northfieldsoftware.co.uk`.
