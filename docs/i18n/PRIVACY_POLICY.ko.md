# 개인정보 처리방침 — CompPrism

**개발사:** Northfield Software LTD (Maani Singh)  
**연락처:** support@northfieldsoftware.co.uk  
**주소:** 89 Queens Head Road, Birmingham, UK  
**패키지 ID:** `com.northfield.compprism`

## 1. 오프라인 우선 아키텍처 및 로컬 데이터
CompPrism은 입사 오퍼, RSU 일정, 세금 가정 및 설정을 Android Room과 DataStore를 사용하여 **기기에 로컬로 저장**합니다. 계정 생성이나 인터넷 연결 없이도 모든 핵심 비교, 민감도 모델링, PNG/CSV/Markdown 내보내기, 오프라인 오퍼 파싱 기능을 사용할 수 있습니다.

## 2. 선택적 Google 로그인 및 클라우드 백업 (Pro)
**설정**에서 Google Credential Manager로 로그인을 선택하면, CompPrism은 Firebase Authentication의 격리된 테넌트(`comp-prism-0e1u6`)에 대해 인증하고 소유자 범위의 Cloud Firestore 레코드(`/users/{uid}/...`)에 동기화된 오퍼 백업을 저장합니다. 당사는 귀하의 보상 데이터를 제3자나 광고주에게 판매, 대여 또는 공유하지 않습니다.

## 3. Gemini 2.5 Flash 오퍼 추출 (Pro)
Pro 사용자로서 붙여넣은 텍스트, PDF 또는 오퍼 이미지에 대해 AI 추출을 명시적으로 호출하면, 구조화된 보상 조건을 추출할 목적으로 해당 문서 내용이 Firebase AI Logic(`gemini-2.5-flash`)으로 안전하게 전송됩니다. 당사는 귀하의 오퍼 레터를 광고 타겟팅에 사용하지 않습니다.

## 4. Google Play 결제
구독 및 평생 구매는 Google Play 결제를 통해서만 처리됩니다. CompPrism은 결제 카드 정보를 수집하거나 저장하지 않습니다.

## 5. 데이터 삭제
앱 내에서 언제든지 오퍼를 삭제하거나 로그아웃하고 앱 스토리지를 지워 모든 로컬 데이터를 지울 수 있습니다. 선택적 클라우드 백업 레코드 삭제를 요청하려면 `support@northfieldsoftware.co.uk`으로 이메일을 보내주세요.
