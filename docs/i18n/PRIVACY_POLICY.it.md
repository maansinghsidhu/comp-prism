# Informativa sulla Privacy — CompPrism

**Sviluppatore:** Northfield Software LTD (Maani Singh)  
**Contatto:** support@northfieldsoftware.co.uk  
**Indirizzo:** 89 Queens Head Road, Birmingham, UK  
**ID Pacchetto:** `com.northfield.compprism`

## 1. Architettura Offline-First & Dati Locali
CompPrism memorizza le tue offerte di lavoro, i programmi RSU, le ipotesi fiscali e le preferenze **localmente sul tuo dispositivo** utilizzando Android Room e DataStore. Puoi utilizzare tutte le funzioni di confronto principale, modellazione della sensibilità, esportazione PNG/CSV/Markdown e analisi offline delle offerte senza creare un account o connetterti a internet.

## 2. Accesso Google Opzionale & Backup Cloud (Pro)
Se scegli di accedere con Google Credential Manager nelle **Impostazioni**, CompPrism si autentica su un tenant isolato (`comp-prism-0e1u6`) in Firebase Authentication e archivia i backup delle tue offerte sincronizzate nei tuoi record di Cloud Firestore (`/users/{uid}/...`). Non vendiamo, affittiamo o condividiamo i tuoi dati retributivi con terze parti o inserzionisti.

## 3. Estrazione Offerte Gemini 2.5 Flash (Pro)
Quando invochi esplicitamente l'estrazione IA su testo incollato, PDF o immagini di offerte come utente Pro, il contenuto del documento viene trasmesso in modo sicuro a Firebase AI Logic (`gemini-2.5-flash`) esclusivamente per estrarre i termini retributivi strutturati. Non utilizziamo le tue lettere di offerta per finalità pubblicitarie.

## 4. Google Play Billing
Gli abbonamenti e gli acquisti a vita sono gestiti esclusivamente tramite Google Play Billing. CompPrism non raccoglie né memorizza mai i dati della tua carta di pagamento.

## 5. Cancellazione dei Dati
Puoi eliminare qualsiasi offerta all'interno dell'app in qualsiasi momento oppure uscire dall'account e cancellare i dati dell'app per rimuovere tutti i dati locali. Per richiedere la cancellazione dei record di backup cloud opzionali, invia un'email a `support@northfieldsoftware.co.uk`.
