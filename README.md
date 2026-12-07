# 어디서 만날래? (Where We Meet)

서로 다른 곳에서 출발하는 2~5명이 **이동 부담을 공평하게 나눌 수 있는 만남 장소**를 추천하는 지도 기반 웹 서비스입니다.

> 2026년 2학기 웹프로그래밍 기말 프로젝트 · 처음 기획은 [`프로젝트_제안서.pdf`](./프로젝트_제안서.pdf) 참고

## 핵심 흐름

```
참가자 주소 입력(2~5명) → 중간 지점 계산 → (먼 거리거나 놀 곳이 없으면) 역·주요 거점으로 옮기기
  → 주변 장소 검색 → 장소를 누르면 참가자별 자동차 경로·이동 시간 → (못 정하면) 게임으로 정하기
```

- 중간 지점은 참가자 전원을 감싸는 **가장 작은 원의 중심**입니다. (가장 멀리 오는 사람의 직선거리가 가장 짧은 곳, 2명이면 두 사람의 중점)
- 먼 거리 만남(가장 먼 참가자까지 30km 초과)이면 주변을 확인하지 않고 **관리자가 등록한 주요 거점(대표 역)** 중 가장 가까운 곳으로 바로 옮깁니다.
- 그 밖에는 그 지점이 바다이거나 주변에 음식점·카페가 거의 없을 때만, 가까운 **지하철역 → 기차역 → 주요 거점** 순서로 옮깁니다.
- 장소를 누르면 참가자마다 그 장소까지의 자동차 경로를 지도에 선으로 그리고, 이동 시간을 비교해 보여 줍니다.

## 주요 기능

| 구분 | 기능 |
| --- | --- |
| 지도 | 카카오 지도, 현재 위치 표시, 중간 지점·참가자 마커, 옮기기 전 중간 지점(회색) 마커 |
| 참가자 | 2~5명 입력, 주소 검색 팝업, 친구 선택으로 이름·주소 채우기 (로그인 시) |
| 중간 지점 | 최소 포함 원의 중심 계산(전수 탐색), 먼 거리(30km 초과)면 주요 거점으로, 놀 곳이 없는 곳이면 역·주요 거점으로 자동 이동 |
| 주변 장소 | 검색어(기본 "카페")로 반경 1km 검색, 장소 카드 패널(카카오맵에서 보기, 공유 = 카카오맵 주소 복사) |
| 경로 | 참가자별 자동차 경로 선 + 이동 시간 (배를 타야 하는 구간은 빼고 "경로 없음") |
| 게임으로 정하기 | 장소 카드의 🎯 로 후보를 모아 룰렛·제비뽑기·마블 룰렛으로 고르기 |
| 회원 | 회원가입(입력값 검증), 로그인·로그아웃, 마이페이지(프로필 사진·정보 수정), 회원 탈퇴 |
| 친구 | 친구 요청 보내기·수락·거절, 친구 목록·삭제 |
| 관리자 | 회원 목록·강제 탈퇴, 주요 거점 등록·삭제 (`/admin`) |
| 다국어 | 한국어 / English 전환 (결과 화면에서 바꿔도 결과 유지) |

## 기술 스택

- **Backend**: Java 17, Spring Boot 4.1.1 (Web MVC, Thymeleaf, Security, Data JPA, Validation)
- **DB**: MySQL
- **Build**: Gradle 9.7.1 (Gradle Wrapper 포함)
- **Frontend**: Thymeleaf 템플릿 + JS 모듈(`type="module"`, 빌드 도구 없음)
- **External API**: 카카오 지도 JavaScript API, 카카오 로컬(주소·장소 검색) API, 카카오모빌리티 길찾기 API, 다음 우편번호 서비스
- **Library (CDN)**: canvas-confetti(당첨 효과), matter.js(마블 룰렛 물리 엔진)
- **IDE**: STS 5.3.0 또는 VS Code (둘 다 사용 가능)

## 프로젝트 구조

컨트롤러 → 서비스(인터페이스 + `impl/` 구현체) → 리포지토리 3계층이고, 외부 API 호출은 `client`·`config` 에 둡니다.

```
src/main/java/com/springboot
├── WhereWeMeetApplication.java
├── controller   # 화면·API 주소 (Location, MeetingPoint, Route, Member, Friendship, Admin, GlobalControllerAdvice)
├── service      # 서비스 인터페이스, MeetingPointAdjuster(중간 지점 옮기기), CustomUserDetailsService(로그인)
│   └── impl     # 서비스 구현체
├── repository   # JPA 리포지토리 (Member, Friendship, Landmark)
├── domain       # Member, Friendship, Landmark(주요 거점), MeetingPoint, ParticipantLocation, MemberValidator
├── dto          # ParticipantForm (메인 화면 폼)
├── client       # KakaoLocalClient (카카오 주소·장소 검색)
└── config       # Security, 다국어(Locale), 카카오 RestClient, 업로드 파일 경로

src/main/resources
├── templates    # Thymeleaf 화면 (fragments/ = 공통 조각, admin/, friends/)
├── static       # css/, js/ (map, participants, game, api, util, member), images/
├── messages.properties / messages_en.properties   # 한국어 / 영어 사전
└── application.properties
```

자세한 구조와 규칙은 [문서](#문서)를 봅니다.

## 실행 방법

### 1. 클론

```bash
git clone https://github.com/2343053-bit/Where_We_Meet.git
```

### 2. MySQL 준비

로컬에 MySQL 을 설치하고 켭니다. 데이터베이스 `where_we_meet` 와 테이블은 서버가 처음 켜질 때 자동으로 만듭니다.

### 3. 비밀 설정 파일 만들기

`src/main/resources/application-secret.properties` 파일을 직접 만들고, 팀 단톡방에 공유된 값을 넣습니다. **이 파일은 GitHub 에 올리지 않습니다.**

```properties
kakao.rest-api-key=발급받은_REST_API_키
kakao.js-key=발급받은_JavaScript_키
spring.datasource.username=MySQL_아이디
spring.datasource.password=MySQL_비밀번호
# 프로필 사진을 저장할 폴더 (없으면 서버가 만든다)
resource_path=file:///C:/upload/
```

### 4. 실행

- **STS**: File → Import → Gradle → Existing Gradle Project → Boot Dashboard에서 실행
- **VS Code**: Extension Pack for Java, Spring Boot Extension Pack 설치 → 폴더 열기 → Spring Boot Dashboard에서 실행
- **터미널**: `./gradlew bootRun` (Windows는 `gradlew.bat bootRun`)

실행 후 http://localhost:8080/where-we-meet 접속 (모든 주소 앞에 `/where-we-meet` 이 붙습니다)

### 5. 관리자 계정

`application.properties` 의 `app.admin-ids` 에 적힌 아이디로 가입·로그인하면 관리자입니다. (기본값 `admin`, 쉼표로 여러 명)
관리자로 로그인하면 상단 메뉴에 "관리자" 링크가 생깁니다.

### 6. 테스트

```bash
./gradlew test
```

## 문서

| 문서 | 내용 |
| --- | --- |
| [기능별 동작 흐름도](./docs/기능별_동작_흐름도.md) | 버튼을 누르면 어떤 파일·함수를 거쳐 무엇이 바뀌는지 |
| [프론트엔드 구조맵](./docs/프론트엔드_구조맵.md) | main 화면의 영역별 담당 템플릿·JS 모듈 |
| [로그인·회원가입 동작 원리](./docs/로그인_회원가입_동작_원리.md) | Spring Security 로그인, 관리자 권한 |
| [기능 추가 가이드](./docs/기능_추가_가이드.md) | 새 기능을 만들 때 파일 배치·이름 규칙과 예시 |
| [다국어 가이드](./docs/다국어_가이드.md) | 화면 글자를 한국어·영어로 쓰는 법 |
| [① 중간 지점 찾기](./docs/presentation/01_중간지점_찾기.md) | 발표 노트: 최소 포함 원 계산, 전체 호출 흐름, 예상 질문 |
| [② 중간 지점 조정](./docs/presentation/02_중간지점_조정.md) | 발표 노트: 역·주요 거점으로 옮기는 기준, 주요 거점 30곳, 한계와 향후 과제 |
| [troubleshooting/](./troubleshooting/) | 개발 중 겪은 문제와 해결 |

## 협업 규칙

- `master`에 직접 push하지 않고, 브랜치에서 작업 후 PR로 합칩니다. 브랜치 이름: `feature/기능`, `fix/버그`, `refactor/정리`, `docs/문서`
- 커밋 메시지는 `타입: 설명` 형식 (`feat`, `fix`, `refactor`, `style`, `docs`, `chore`, `test`), 한 커밋에는 한 가지 일만 담습니다.
- `build.gradle`, `application.properties`, 보안 설정, 공통 레이아웃은 팀장만 수정합니다.
- API 키와 `application-secret.properties` 는 커밋하지 않습니다.
- 남은 할 일은 GitHub 이슈의 [기말 마무리 체크리스트](https://github.com/2343053-bit/Where_We_Meet/issues/80)에 있습니다.

## 개발 현황

- [x] Spring Boot 프로젝트 생성, 프로젝트 제안서 작성
- [x] 3계층 패키지 구조 및 의존성(JPA, Security, Validation, MySQL)
- [x] 지도 화면 및 참가자 위치 입력
- [x] 중간 지점 계산, 역·주요 거점으로 옮기기
- [x] 주변 장소 검색·장소 패널
- [x] 길찾기 API 연동 (참가자별 경로·이동 시간)
- [x] 회원가입·로그인·마이페이지·회원 탈퇴, 프로필 사진 업로드
- [x] 친구 기능
- [x] 다국어 (한국어 / English)
- [x] 게임으로 정하기 (룰렛·제비뽑기·마블 룰렛)
- [x] 관리자 페이지 (회원 강제 탈퇴, 주요 거점)
- [ ] 마무리: 예외 처리 보강, 코드 정리, 테스트, 시연 예제 ([#80](https://github.com/2343053-bit/Where_We_Meet/issues/80))

## 팀원

| 이름 | 역할 |
| --- | --- |
| 허동훈 | 팀장 |
| 김현진 | 팀원 |
| 이재원 | 팀원 |
