# गोपनीयता नीति — CompPrism

**डेवलपर:** Northfield Software LTD (Maani Singh)  
**संपर्क:** support@northfieldsoftware.co.uk  
**पता:** 89 Queens Head Road, Birmingham, UK  
**पैकेज आईडी:** `com.northfield.compprism`

## 1. ऑफ़लाइन-प्रथम आर्किटेक्चर और स्थानीय डेटा
CompPrism आपके सभी जॉब ऑफ़र, RSU शेड्यूल, कर अनुमान और प्राथमिकताएँ Android Room और DataStore का उपयोग करके **सीधे आपके डिवाइस पर** सहेजता है। आप बिना किसी खाते या इंटरनेट कनेक्शन के तुलना, संवेदनशीलता मॉडलिंग और PNG/CSV/Markdown निर्यात का उपयोग कर सकते हैं।

## 2. वैकल्पिक Google साइन-इन और क्लाउड बैकअप (Pro)
यदि आप **सेटिंग्स** में Google Credential Manager से साइन-इन चुनते हैं, तो CompPrism Firebase Authentication (`comp-prism-0e1u6`) के माध्यम से प्रमाणित होता है और आपके बैकअप को आपके निजी Cloud Firestore पथ (`/users/{uid}/...`) में सहेजता है। हम आपका डेटा तीसरे पक्ष को नहीं बेचते या साझा नहीं करते।

## 3. Gemini 2.5 Flash ऑफ़र एक्सट्रैक्शन (Pro)
जब Pro उपयोगकर्ता टेक्स्ट, PDF या छवि पर AI निष्कर्षण चलाते हैं, तो केवल संरचित मुआवजा शर्तें निकालने के लिए सामग्री Firebase AI Logic (`gemini-2.5-flash`) को भेजी जाती है।

## 4. Google Play बिलिंग और डेटा हटाना
सभी भुगतान Google Play Billing द्वारा संसाधित होते हैं। आप ऐप के भीतर किसी भी ऑफ़र को हटा सकते हैं या क्लाउड बैकअप हटाने के लिए `support@northfieldsoftware.co.uk` पर ईमेल कर सकते हैं।
