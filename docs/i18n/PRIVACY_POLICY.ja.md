# プライバシーポリシー — CompPrism

**開発元:** Northfield Software LTD (Maani Singh)  
**連絡先:** support@northfieldsoftware.co.uk  
**所在地:** 89 Queens Head Road, Birmingham, UK  
**パッケージID:** `com.northfield.compprism`

## 1. オフラインファースト設計とローカルデータ
CompPrismは、求人オファー、RSUスケジュール、税率設定、アプリ設定をAndroid RoomおよびDataStoreを使用して**端末内にのみ**保存します。アカウント登録やインターネット接続なしで、すべての比較、感応度試算、PNG/CSV/Markdown出力を利用できます。

## 2. 任意のGoogleログインとクラウドバックアップ (Pro)
設定画面でGoogle Credential Managerによるログインを選択した場合、Firebase Authenticationの専用テナント（`comp-prism-0e1u6`）で認証し、Cloud Firestoreのユーザー専用パス（`/users/{uid}/...`）にバックアップを保存します。第三者への販売・共有は一切行いません。

## 3. Gemini 2.5 Flash オファー抽出 (Pro)
Proユーザーがテキスト・PDF・画像のAI抽出を実行した場合に限り、構造化データ抽出のためにFirebase AI Logic（`gemini-2.5-flash`）へ送信されます。広告ターゲティングには使用されません。

## 4. Google Play 課金と削除
課金処理はGoogle Play Billingのみで行われます。ローカルデータはアプリ内削除またはストレージ消去で削除でき、クラウドデータの削除は `support@northfieldsoftware.co.uk` までご連絡ください。
