# 隐私政策 — CompPrism

**开发者:** Northfield Software LTD (Maani Singh)  
**联系邮箱:** support@northfieldsoftware.co.uk  
**注册地址:** 89 Queens Head Road, Birmingham, UK  
**软件包名:** `com.northfield.compprism`

## 1. 离线优先架构与本地数据
CompPrism 使用 Android Room 和 DataStore 将您的工作 Offer、RSU 计划、税收假设以及偏好设置**本地存储在您的设备上**。您无需创建账号或连接互联网，即可使用所有核心对比、敏感度建模、PNG/CSV/Markdown 导出以及离线 Offer 解析功能。

## 2. 可选的 Google 登录与云端备份 (Pro)
如果您选择在**设置**中使用 Google Credential Manager 登录，CompPrism 将针对 Firebase Authentication 中的独立租户（`comp-prism-0e1u6`）进行身份验证，并将同步的 Offer 备份存储在您专属的所有者级 Cloud Firestore 记录（`/users/{uid}/...`）中。我们绝不会向第三方或广告商出售、出租或分享您的薪酬数据。

## 3. Gemini 2.5 Flash Offer 提取 (Pro)
当您作为 Pro 用户对粘贴的文本、PDF 或 Offer 图片显式调用 AI 提取时，该文档内容将被安全传输至 Firebase AI Logic（`gemini-2.5-flash`），且仅用于提取结构化薪酬条款。我们绝不会将您的 Offer 信函用于广告定位。

## 4. Google Play 计费
订阅和永久买断均由 Google Play 计费系统独家处理。CompPrism 从不收集或存储您的支付卡详细信息。

## 5. 数据删除
您随时可以在应用内删除任何 Offer，或通过登出并清除应用存储来擦除所有本地数据。如需请求删除可选的云端备份记录，请发送邮件至 `support@northfieldsoftware.co.uk`。
