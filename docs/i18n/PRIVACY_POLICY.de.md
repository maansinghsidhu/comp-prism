# Datenschutzrichtlinie — CompPrism

**Entwickler:** Northfield Software LTD (Maani Singh)  
**Kontakt:** support@northfieldsoftware.co.uk  
**Adresse:** 89 Queens Head Road, Birmingham, UK  
**Paket-ID:** `com.northfield.compprism`

## 1. Offline-First-Architektur & Lokale Daten
CompPrism speichert Ihre Jobangebote, RSU-Pläne, Steuerannahmen und Einstellungen **lokal auf Ihrem Gerät** mithilfe von Android Room und DataStore. Sie können alle Kernfunktionen wie Vergleich, Sensitivitätsmodellierung, PNG/CSV/Markdown-Export und Offline-Angebotsanalyse ohne Konto oder Internetverbindung nutzen.

## 2. Optionaler Google-Login & Cloud-Backup (Pro)
Wenn Sie sich in den **Einstellungen** optional mit Google Credential Manager anmelden, authentifiziert sich CompPrism gegenüber einem isolierten Mandanten (`comp-prism-0e1u6`) in der Firebase-Authentifizierung und speichert Ihre synchronisierten Angebots-Backups in Ihren besitzerspezifischen Cloud Firestore-Datensätzen (`/users/{uid}/...`). Wir verkaufen, vermieten oder teilen Ihre Vergütungsdaten niemals mit Dritten oder Werbetreibenden.

## 3. Gemini 2.5 Flash Angebotsextraktion (Pro)
Wenn Sie als Pro-Nutzer die KI-Extraktion für eingefügten Text, PDFs oder Angebotsbilder explizit aufrufen, werden diese Dokumentinhalte sicher an Firebase AI Logic (`gemini-2.5-flash`) übertragen, ausschließlich um strukturierte Vergütungsbedingungen zu extrahieren. Wir verwenden Ihre Angebotsschreiben nicht für Werbezwecke.

## 4. Google Play Billing
Abonnements und lebenslange Käufe werden ausschließlich über Google Play Billing abgewickelt. CompPrism erfasst oder speichert niemals Ihre Zahlungskartendaten.

## 5. Datenlöschung
Sie können jedes Angebot jederzeit in der App löschen oder sich abmelden und den App-Speicher löschen, um alle lokalen Daten zu entfernen. Um die Löschung optionaler Cloud-Backup-Datensätze anzufordern, senden Sie eine E-Mail an `support@northfieldsoftware.co.uk`.
