# Política de Privacidad — CompPrism

**Desarrollador:** Northfield Software LTD (Maani Singh)  
**Contacto:** support@northfieldsoftware.co.uk  
**Dirección:** 89 Queens Head Road, Birmingham, UK  
**Identificador de Paquete:** `com.northfield.compprism`

## 1. Arquitectura Offline-First y Datos Locales
CompPrism almacena tus ofertas de empleo, calendarios RSU, suposiciones fiscales y preferencias **localmente en tu dispositivo** mediante Android Room y DataStore. Puedes utilizar todas las funciones de comparación, modelado de sensibilidad, exportación PNG/CSV/Markdown y análisis offline sin necesidad de crear una cuenta o conectarte a internet.

## 2. Inicio de Sesión Opcional con Google y Respaldo en la Nube (Pro)
Si decides iniciar sesión con Google Credential Manager en **Ajustes**, CompPrism se autentica contra un inquilino aislado (`comp-prism-0e1u6`) en Firebase Authentication y almacena tus respaldos de ofertas sincronizados en tus registros de Cloud Firestore protegidos por usuario (`/users/{uid}/...`). No vendemos, alquilamos ni compartimos tus datos de compensación con terceros ni anunciantes.

## 3. Extracción de Ofertas con Gemini 2.5 Flash (Pro)
Cuando invocas explícitamente la extracción por IA en texto pegado, archivos PDF o imágenes de ofertas como usuario Pro, el contenido de dicho documento se transmite de forma segura a Firebase AI Logic (`gemini-2.5-flash`) exclusivamente para extraer términos estructurados de compensación. No utilizamos tus cartas de oferta para segmentación publicitaria.

## 4. Facturación de Google Play
Las suscripciones y compras vitalicias se procesan exclusivamente a través de Google Play Billing. CompPrism nunca recopila ni almacena los datos de tu tarjeta de pago.

## 5. Eliminación de Datos
Puedes eliminar cualquier oferta dentro de la aplicación en cualquier momento, o bien cerrar sesión y borrar el almacenamiento de la app para eliminar todos los datos locales. Para solicitar la eliminación de registros de respaldo en la nube opcionales, envía un correo a `support@northfieldsoftware.co.uk`.
