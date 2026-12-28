# Politique de Confidentialité — CompPrism

**Développeur :** Northfield Software LTD (Maani Singh)  
**Contact :** support@northfieldsoftware.co.uk  
**Adresse :** 89 Queens Head Road, Birmingham, UK  
**Identifiant de Paquet :** `com.northfield.compprism`

## 1. Architecture Offline-First et Données Locales
CompPrism stocke vos offres d'emploi, calendriers RSU, hypothèses fiscales et préférences **localement sur votre appareil** à l'aide d'Android Room et DataStore. Vous pouvez utiliser toutes les fonctionnalités de comparaison, de modélisation de sensibilité, d'exportation PNG/CSV/Markdown et d'analyse hors ligne sans créer de compte ni vous connecter à Internet.

## 2. Connexion Google Optionnelle et Sauvegarde Cloud (Pro)
Si vous choisissez de vous connecter avec Google Credential Manager dans les **Paramètres**, CompPrism s'authentifie auprès d'un locataire isolé (`comp-prism-0e1u6`) dans Firebase Authentication et stocke vos sauvegardes d'offres synchronisées dans vos enregistrements CloudFirestore protégés par utilisateur (`/users/{uid}/...`). Nous ne vendons, ne louons ni ne partageons vos données de rémunération avec des tiers ou des publicitaires.

## 3. Extraction d'Offres par Gemini 2.5 Flash (Pro)
Lorsque vous invoquez explicitement l'extraction par IA sur du texte collé, des fichiers PDF ou des images d'offres en tant qu'utilisateur Pro, le contenu de ce document est transmis de manière sécurisée à Firebase AI Logic (`gemini-2.5-flash`) exclusivement pour extraire les termes de rémunération structurés. Nous n'utilisons pas vos lettres d'offre pour le ciblage publicitaire.

## 4. Facturation Google Play
Les abonnements et les achats à vie sont traités exclusivement par Google Play Billing. CompPrism ne collecte ni ne stocke jamais les informations de votre carte bancaire.

## 5. Suppression des Données
Vous pouvez supprimer n'importe quelle offre dans l'application à tout moment, ou vous déconnecter et effacer le stockage de l'application pour effacer toutes les données locales. Pour demander la suppression des enregistrements de sauvegarde cloud optionnels, envoyez un e-mail à `support@northfieldsoftware.co.uk`.
