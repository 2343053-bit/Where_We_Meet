# 어디서 만날래? (Where We Meet)

## 제출본 실행 방법 (먼저 읽어 주세요)

STS Export 로 제출한 프로젝트를 다른 PC 에서 그대로 실행하는 순서입니다. DB 데이터(등록된 주요 거점, 테스트 회원·친구 관계)는 `db/where_we_meet.sql` 에 들어 있습니다.

**필요한 것**: JDK 17 · MySQL 8.0 (+ MySQL Workbench) · STS · 인터넷 연결 (카카오 지도 · 길찾기 API)

### 1. 프로젝트 가져오기

STS → **File → Import → General → Existing Projects into Workspace** → `Select archive file` 에 제출한 압축 파일 선택 → Finish
(압축을 먼저 풀었다면 **File → Import → Gradle → Existing Gradle Project** 로 그 폴더를 선택해도 됩니다.)

**STS 인코딩 설정 (한글이 깨져 보이면 꼭)**

모든 파일은 **UTF-8** 입니다. STS 기본값(한국어 Windows: 일반 파일 MS949, `.properties` ISO-8859-1)으로 열면 한글이 `ì¤ê°` 처럼 깨져 보입니다.

1. **Window → Preferences → General → Workspace** → `Text file encoding` 을 **Other: UTF-8** → Apply
2. **Window → Preferences → General → Content Types** → `Text → Java Properties File` 선택 → 아래 `Default encoding` 에 **UTF-8** 입력 → **Update** → Apply and Close
3. 열려 있던 파일을 닫았다가 다시 엽니다.

> 깨져 보이는 상태에서 **저장(Ctrl+S)하지 마세요.** 그때는 파일이 실제로 깨집니다.

### 2. DB 가져오기

MySQL Workbench → **Server → Data Import** → **Import from Self-Contained File** → 프로젝트의 `db/where_we_meet.sql` 선택 → **Start Import**

명령줄로 할 때 (프로젝트 폴더에서, cmd · PowerShell 둘 다 됨):

```
mysql -u root -p --default-character-set=utf8mb4 -e "source db/where_we_meet.sql"
```

- `mysql` 을 찾을 수 없다고 나오면 `mysql` 자리에 전체 경로를 씁니다. cmd 는 `"C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe"`, PowerShell 은 앞에 `&` 를 붙여 `& "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe"`
- `root` 가 아닌 계정을 쓰면 `-u` 뒤를 바꿉니다.

`where_we_meet` 데이터베이스와 테이블·데이터(관리자 계정 포함)가 함께 만들어집니다. (이미 있으면 덮어씁니다)

### 3. 설정 파일 수정

`src/main/resources/application-secret.properties` 에서 **아래 두 줄만** 이 PC 의 MySQL 계정으로 바꿉니다. 카카오 API 키는 그대로 둡니다.

```properties
spring.datasource.username=MySQL_아이디
spring.datasource.password=MySQL_비밀번호
```

`resource_path` 는 프로필 사진을 저장할 폴더입니다. 폴더가 없으면 서버가 켜질 때 자동으로 만듭니다. (이 PC 에 없는 드라이브를 가리키면 그 경로만 바꿉니다)

### 4. 실행

STS **Boot Dashboard** 에서 `Where_We_Meet` 실행 → http://localhost:8080/where-we-meet 접속

> 포트는 **8080 그대로** 써야 합니다. 카카오 지도 키에 `http://localhost:8080` 이 등록되어 있어서, 포트를 바꾸면 지도가 뜨지 않습니다.

### 5. 테스트 계정

| 구분 | 아이디 | 비밀번호 | 비고 |
| --- | --- | --- | --- |
| 관리자 | `admin` | `admin123!@#` | 상단 메뉴의 "관리자" → 회원 관리 · 주요 거점 관리 |
| 학생 1 | `student1` | `student123!@#` | 홍길동 (부산 사하구) |
| 학생 2 | `student2` | `student123!@#` | 이순신 (부산 남구) |
| 학생 3 | `student3` | `student123!@#` | 김홍도 (부산 금정구) |
| 학생 4 | `student4` | `student123!@#` | 척춘경 (서울 마포구) |

- 학생 4명은 **서로 모두 친구**입니다. 학생으로 로그인하면 메인 화면의 참가자 칸에서 친구를 골라 이름·주소를 바로 채울 수 있습니다.
- 학생 3명(부산)만 고르면 가까운 거리 만남, 학생 4(서울)까지 넣으면 먼 거리(30km 초과) 만남으로 주요 거점으로 옮겨지는 것을 볼 수 있습니다.
- 비밀번호는 DB 에 암호화(BCrypt)되어 있어서 DB 를 열어 봐도 알 수 없습니다. 위 표의 값으로 로그인합니다. 새로 회원가입해서 써도 됩니다.

### 실행이 안 될 때

| 증상 | 원인 · 해결 |
| --- | --- |
| 서버가 켜지다 `Access denied for user` 로 멈춤 | 3번의 MySQL 아이디·비밀번호 확인 |
| 서버가 켜지다 `Communications link failure` 로 멈춤 | MySQL 서버가 꺼져 있음 → 켜기 (포트 3306) |
| 화면은 뜨는데 지도가 안 보임 | 주소가 `localhost:8080` 인지 확인 (포트 변경 · IP 로 접속하면 안 됨) |
| 가져온 데이터의 한글이 깨짐 | 2번을 `--default-character-set=utf8mb4` 로 다시 가져오기 |
| STS 에서 파일의 한글이 `ì¤ê°` 처럼 깨져 보임 | 1번 아래의 **STS 인코딩 설정** 후 파일을 다시 열기 (파일은 정상, 깨진 채로 저장하지 않기) |
| 프로필 사진이 기본 이미지로 보임 | 정상. 사진 파일은 DB 가 아니라 각 PC 의 업로드 폴더에 있어서 제출본에는 없습니다 |

<details>
<summary>제출 전 준비 (팀원용) · DB 내보내기</summary>

프로젝트 폴더 **안**에 dump 파일을 만들어야 STS Export 에 함께 들어갑니다. PowerShell 에서:

```powershell
mkdir db -Force
& "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysqldump.exe" -u root -p `
  --databases where_we_meet --default-character-set=utf8mb4 --no-tablespaces `
  --result-file="db\where_we_meet.sql"
```

- `>` 로 저장하지 않습니다. (Windows PowerShell 5.1 은 UTF-16 으로 저장해서 가져오기가 실패합니다)
- Workbench 로 할 때: **Server → Data Export** → `where_we_meet` 선택 → **Export to Self-Contained File** → `Include Create Schema` 체크
- 내보내기 전에 member 테이블에 실제 개인정보(이메일 · 전화번호 · 주소)가 없는지 확인합니다.
- `application-secret.properties` 는 `.gitignore` 대상이지만, STS Export 에는 들어갑니다. 제출본에 들어 있는지 확인합니다.
- 테스트 계정(5번 표)을 바꿨다면 표도 함께 고칩니다.

</details>

---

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

## 개발 환경 실행 방법 (팀원용)

GitHub 에서 받아 개발할 때의 순서입니다. 제출본을 실행할 때는 [맨 위의 제출본 실행 방법](#제출본-실행-방법-먼저-읽어-주세요)을 봅니다.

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
