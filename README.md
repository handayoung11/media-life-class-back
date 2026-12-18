# 🏆 Me-Li-Cl: Media Life Class (미라클)
> **"도파민 중독의 미디어 라이프를 클린하게, 오늘부터 시작되는 기적 같은 기록 갓생"**

🔗 **서비스 바로가기:** [Me-Li-Cl](https://media-life-class-front.vercel.app/)
<br />

## 🌿 1. 기획 의도
현대인들은 유튜브 쇼츠, 인스타그램 릴스 등 무분별한 미디어 콘텐츠와 도파민 중독으로 인해 일상의 균형을 잃어가고 있습니다.
**[Media Life Class(미라클)]**은 무의미하게 소비되는 미디어 시간은 줄이고(`Clean`), 그 자리에 공부와 운동을 채워 일상의 기적(`Miracle`) 같은 균형을 잡도록 돕는 웹 서비스입니다.

* **기록을 통한 인지:** 오늘 하루 스마트폰/컴퓨터 등의 미디어 사용 시간과 공부·운동을 무엇을 얼마나 했는지 직관적으로 기록합니다.
* **대시보드 시각화:** 나의 하루 시간 균형을 차트로 한눈에 파악하고 피드백을 얻습니다.
* **갓생 시너지 공유:** 소셜 로그인으로 빠르게 가입하고, 다른 유저들과 오늘의 '미라밸(미디어-라이프 밸런스)'을 피드로 공유하며 함께 성장합니다.

<br />

## 🛠️ 2. 프로젝트 사양 & 기술 스택

### 💻 개발 환경
* **Frontend:** React.js, Tailwind CSS, Axios, Chart.js (UI 생성: Bolt.new 활용)
* **Backend:** Java, Spring Boot 3.x, Spring Security, Spring Data JPA
* **Database:** MySQL
* **Deployment:** Vercel (Frontend) / Cloudtype (Backend)

### 📐 아키텍처 구조
```mermaid
graph TD
    User([유저폰/브라우저]) --> FE[Frontend App]
    User -.->|Image Load| Storage
    FE -->|API Request / JWT| BE[Spring Boot / Cloudtype]
    BE <--> DB[(MySQL)]
    BE <--> Auth[Social Auth Server<br/>Kakao/Google]
    BE <--> Storage[(Supabase Storage)]
```

<br />

## ✨ 3. 핵심 기능 목록 (Core Features)

### 🔑 1. 인증 및 유저 관리 (Authentication)
* **소셜 로그인 (OAuth 2.0):** 카카오/구글 API 연동을 통한 간편 회원가입 및 로그인
* **자체 인증 시스템:** 소셜 인증 완료 후 Spring Boot에서 자체 **JWT (Access Token / Refresh Token)** 발급
* **보안 강화:** Access Token은 Authorization: Bearer 헤더로 전송해 CSRF 공격을 방지하고, 수명이 긴 Refresh Token은 httpOnly Secure Cookie에 격리하여 XSS로부터 보호하는 인증 구조를 설계했습니다

### 📊 2. 오늘 하루 '미디어-라이프' 기록 (Main CRUD)
* **Create:** 오늘 사용한 [미디어 시간/앱], 실행한 [공부 시간/과목], [운동 시간/종류] 기록 등록
* **Read:** 대시보드(Chart.js)를 통해 나의 일일/주간 미디어 대비 생산성 시간 비율 시각화 조회
* **Update / Delete:** 잘못 입력한 시간 및 활동 기록 수정 및 삭제

### 👥 3. 실시간 갓생 피드 공유 (Social Feed)
* **공유하기:** 버튼 클릭 한 번으로 내 오늘 대시보드와 한 줄 평을 피드에 업로드
* **커뮤니티 조회:** 다른 유저들의 미라밸 실시간 피드 조회 및 응원 기능 (좋아요 인터랙션)

### 🚀 4. 백엔드 개발자로서의 기술적 고민 & 해결

* **OAuth 2.0 인증 흐름 분리**
    * Spring Security OAuth2 Client를 활용해 백엔드가 인가 코드 수신부터 카카오/구글 인증 서버와의 토큰 및 유저 정보 교환까지 전 과정을 전담하도록 구현했습니다.
    * `Client Secret` 등 민감한 인증 키가 프론트엔드에 노출되지 않도록 격리했으며, 인증 완료 후 자체 JWT를 발급해 프론트엔드 콜백 URL로 안전하게 리다이렉트하는 구조를 구축했습니다.

* **민감 정보 암호화 및 보안 관리 (Jasypt & 환경변수 분리)**
    * GitHub 공개 저장소에 DB 비밀번호, OAuth2 `Client Secret` 등 민감한 설정값이 평문으로 노출되는 것을 막기 위해 `Jasypt` 암호화를 적용했습니다.
    * 암호화 복호화 키(`Encryptor Password`)와 스토리지 키는 Cloudtype에서 Secret으로 주입하여 보안 수준을 높였습니다.

* **배포 환경 파일 휘발성 문제 해결 (스토리지 연동)**
    * 컨테이너 재배포 시 로컬 디스크에 저장된 파일이 초기화되는 클라우드 환경의 한계를 극복하기 위해, 파일 저장 로직을 외부 오브젝트 스토리지(Supabase Storage Bucket) 연동 구조로 전환했습니다.
    * 업로드된 미디어 파일을 전용 스토리지에 영구 보관하고 퍼블릭 URL로 제공함으로써 데이터 영속성과 백엔드 서버의 리소스 효율을 확보했습니다.

* **무료 배포 환경 운영 자동화 (GitHub Actions + Cloudtype CLI)**
    * Cloudtype 프리티어 정책상 24시간마다 서비스가 자동 중지되는 제약을 해결하기 위해, `GitHub Actions` 스케줄러(`cron`)와 `Cloudtype CLI`를 연동하여 **자동 실행 환경**을 구축했습니다.
    * 매일 지정된 시각에 DB(MariaDB)가 먼저 기동된 후 백엔드 서버가 순차적으로 실행되도록 워크플로우를 설계해 수동 재가동 번거로움을 없애고 안정적인 서비스 가용성을 유지했습니다.

* **Global 예외 처리 인프라 구축**
  * `@RestControllerAdvice`와 `@ExceptionHandler`를 도입하여 컨트롤러 전반에 흩어져 있던 중복 `try-catch` 예외 처리 코드를 제거했습니다.
  * 비즈니스 로직에서 발생하는 예외를 한곳에서 포착해 일관된 HTTP 상태 코드와 안내 메시지로 반환하도록 구축하여 코드 가독성과 유지보수성을 높였습니다.

* **Cross-Origin Resource Sharing (CORS) 해결**
    * 프론트엔드(Vercel)와 백엔드(cloudtype)가 분리된 환경에서 발생하는 CORS 에러를 Spring Security 설정을 통해 명시적 도메인 허용으로 안전하게 해결했습니다.

<br />
