# CalendarApp (투두두)

할 일을 카테고리별로 관리하고, 다른 사용자를 팔로우해 일정을 함께 보는 Android 앱과 FastAPI 서버입니다.

- **기간**: 2025.07, 약 1주 (07.23 ~ 07.31) 팀 프로젝트 (GURU2-F25)
- **이후 작업**: 백엔드와 프론트엔드 저장소를 커밋 이력과 함께 하나로 합치고, 동작하지 않던 핵심 기능을 고쳤습니다.

| 로그인 | 할 일 | 사용자 검색 | 팔로우한 사용자의 일정 |
|:---:|:---:|:---:|:---:|
| <img src="docs/images/login.png" width="200" alt="로그인 화면"> | <img src="docs/images/todo.png" width="200" alt="할 일 화면"> | <img src="docs/images/search.png" width="200" alt="사용자 검색 화면"> | <img src="docs/images/profile.png" width="200" alt="다른 사용자의 일정 화면"> |

## 내 기여 (SeomunSol)

### 백엔드 사용자·인증 API 

커밋 작성자는 `solonic`입니다. 

| 작업 | 내용 | 파일 (`backend/app/`) |
|---|---|---|
| 아이디 중복 확인 | 중복 확인 API 작성, 이후 `GET /api/users/{id}/exists`로 변경 | `api/user.py` |
| 토큰 인증 | Bearer JWT를 검증하는 `get_current_user` 작성 및 API 문서에 Bearer 인증 설정 추가. 이 함수는 현재 코드에서도 사용 중 | `core/auth.py`, `main.py` |
| 친구 요청 | 요청 보내기, 수락, 거절, 받은 요청 목록, 친구 목록 (이후 팔로우로 대체) | `api/user.py`, `services/user_service.py`, `schemas/user.py` |
| 팔로우 | 팔로우, 언팔로우, 팔로워 목록 API와 팔로워·팔로잉 조회 함수 | `api/user.py`, `services/user_service.py` |
| 회원 탈퇴 | 비밀번호 확인 후 사용자와 관계 데이터 삭제 | `api/user.py`, `services/user_service.py`, `schemas/user.py` |
| REST 정리 | 사용자 API의 경로와 HTTP 메서드를 리소스 중심으로 변경, 오류 상태 코드 지정 | `api/user.py` |

### Firebase 인프라 구성 

- Firebase 프로젝트 생성, Cloud Firestore 데이터베이스 생성 및 보안 규칙 설정
- 서버용 서비스 계정 키 발급 및 관리
- Android 앱용 `google-services.json` 발급
- 서버와 앱의 Firebase 초기 연동 코드 작성 지원 (해당 코드의 커밋 작성자는 다른 팀원)

## 프로젝트 이후 개선

팀 프로젝트 당시에는 앱이 제대로 동작하지 않았습니다. 이후 원인을 찾아 고친 내용입니다.

### 앱과 서버 연동

| 문제 | 원인 | 해결 |
|---|---|---|
| 로그인에 한 번 실패한 뒤 앱 종료 | 실패해도 화면 스택을 비워 이동할 화면이 사라짐 | 실패 시 로그인 화면 유지 |
| 가입 직후 인증되지 않은 상태로 진입, 이름 저장 안 됨 | 토큰 없이 메인 화면으로 이동, 이름 입력 전에 가입 요청 | 이름까지 받아 가입한 뒤 로그인 화면으로 이동 |
| 카테고리·할 일 API 호출 실패 | 앱의 경로, 요청·응답 형식, 인증 방식이 서버와 다름 | 서버 규격에 맞춰 경로, DTO, 요청 본문 수정 |
| 앱을 끄면 할 일이 사라짐 | 앱 메모리에만 저장 | 생성·수정·삭제·완료를 서버에 저장하고 다시 조회 |
| 켤 때마다 다시 로그인 | 저장한 토큰을 시작할 때 확인하지 않음 | 토큰이 있으면 메인 화면에서 시작, 401이면 로그인 화면으로 이동 |
| 로그아웃 불가 | 메뉴만 있고 동작 없음 | 저장 정보와 FCM 토큰을 지우고 로그인 화면으로 이동 |
| 팔로우가 중복 요청되고 팔로워 수가 틀림 | 팔로워 수만큼 반복 요청, 본인을 두 번 셈 | 목록을 한 번만 검사하고 같은 목록으로 화면 표시 |
| 다른 사용자의 일정이 가짜 데이터 | 시연용 데이터 함수가 남아 있음 | 서버의 해당 사용자 일정 조회 |
| 앱 사용 중에는 푸시가 보이지 않음 | 알림을 띄우는 함수를 호출하지 않음 | 수신 시 알림 표시 |
| 하위 화면에서 하단 탭이 동작하지 않음 | 탭 이동 시 하위 화면 상태가 다시 복원됨 | 탭의 첫 화면이 스택에 있으면 그 화면까지 복귀 |

### 서버 안정성과 보안

| 문제 | 원인 | 해결 |
|---|---|---|
| 할 일을 수정하면 완료·반복 값이 초기화 | 보내지 않은 필드를 기본값으로 덮어씀 | 요청에 담긴 필드만 갱신 |
| 누구나 푸시 발송 API 호출 가능 | 인증 없음 | `X-Push-Key` 헤더 검사 |
| 한 사용자의 발송 실패가 전체 알림을 중단 | 예외 처리 없음 | 사용자별 예외 처리 |
| 탈퇴 후 할 일·카테고리가 남음 | 사용자 문서를 지워도 하위 컬렉션은 유지됨 | 하위 컬렉션을 먼저 삭제 |
| 목록 순서가 무작위 | 문서 ID가 무작위 UUID로 시작 | ID에 담긴 생성 시각으로 정렬 |
| 앱 로그에 비밀번호·토큰 노출 | 요청 본문 전체를 기록 | 디버그 빌드에서 요청 줄만 기록 |
| Docker 이미지에 `.env`가 포함될 수 있음 | 폴더 전체를 복사 | `.dockerignore` 추가 |

## 시스템 구조

```mermaid
flowchart LR
    app["Android 앱<br/>(Kotlin, Retrofit)"]

    subgraph server["FastAPI 서버 (Docker / Render 배포 구성)"]
        api["REST API<br/>(JWT 인증)"]
        sched["APScheduler<br/>(2시간 간격)"]
    end

    db[("Cloud Firestore")]
    fcm["Firebase Cloud Messaging"]

    app -- "HTTP / JSON" --> api
    api --> db
    sched -- "오늘 미완료 할 일 조회" --> db
    sched -- "알림 발송 요청" --> fcm
    api -- "알림 API(X-Push-Key)" --> fcm
    fcm -- "푸시" --> app
```

## 구성과 기술 스택

- `backend/` FastAPI 서버
- `frontend/` Android 앱 (Kotlin)

| 영역 | 사용 기술 |
|---|---|
| 백엔드 | Python 3.9, FastAPI, Cloud Firestore, JWT(python-jose), bcrypt(passlib), Firebase Cloud Messaging, APScheduler, Docker |
| 프론트엔드 | Kotlin, XML View(ViewBinding), Navigation, Retrofit2, OkHttp, Gson, WorkManager, Firebase Cloud Messaging (minSdk 26, targetSdk 35) |

## 주요 기능

### 백엔드 API
- 회원가입, 로그인(JWT), 아이디 중복 확인, 회원 탈퇴
- 카테고리 생성, 조회, 수정, 삭제
- 할 일 생성, 조회, 수정, 삭제, 완료 체크, 매일/매주 반복
- 아이디 접두어 검색, 팔로우/언팔로우, 팔로워/팔로잉 목록
- 오늘 할 일 중 미완료 항목 푸시 알림 (서버 스케줄러, 알림 호출 API)

<details>
<summary>API 문서 화면 (Swagger)</summary>

<img src="docs/images/swagger.png" width="700" alt="Swagger API 문서">

</details>

### Android 앱

| 기능 | 상태 |
|---|---|
| 회원가입(아이디 중복 확인, 이름 설정), 로그인, 자동 로그인, 로그아웃 | 서버 연동 |
| 주간 달력, 카테고리/할 일 추가·수정·삭제·완료, 매일/매주 반복, 달성률 | 서버 연동 |
| 사용자 검색, 팔로우/언팔로우, 다른 사용자의 일정 보기 | 서버 연동 |
| 푸시 알림 | 앱 사용 중과 백그라운드에서 수신 |

미구현 화면: 마이페이지의 내 정보 표시·회원 정보 수정·회원 탈퇴, 팔로워/팔로잉 목록, 알림 목록, 프로필 사진 설정

## 실행 방법

검증한 환경: macOS 15.5, Python 3.9.6, JDK 17, Android 16(API 36) 에뮬레이터. Docker 빌드, Render 배포, 실제 휴대폰은 검증하지 않았습니다.

### 1. Firebase 프로젝트 준비

[Firebase 콘솔](https://console.firebase.google.com/)에서 본인 프로젝트를 만듭니다.

1. **Firestore Database**를 만듭니다. 데이터는 서버만 접근하므로 보안 규칙은 잠금(production) 모드로 둡니다.
2. Android 앱을 패키지명 `com.example.f25_frontend`로 등록하고, `google-services.json`을 `frontend/app/`에 둡니다.
3. 프로젝트 설정 → 서비스 계정에서 비공개 키(JSON)를 받아 **저장소 밖**에 둡니다.

두 파일은 커밋하지 않습니다.

### 2. 백엔드

`backend/.env`를 만듭니다.

| 항목 | 설명 |
|---|---|
| `SECRET_KEY` | JWT 서명 키 (무작위 문자열) |
| `PUSH_API_KEY` | 알림 호출 API의 `X-Push-Key` 값 (없으면 알림 API는 항상 401) |
| `FIREBASE_CREDENTIAL_PATH` | 서비스 계정 키 JSON의 절대 경로 |
| `PROFILE_IMAGES_DIR_PATH` | 프로필 이미지 저장 폴더 (예: `app/images`) |

무작위 값은 다음 명령으로 만듭니다.

```bash
python3 -c "import secrets; print(secrets.token_hex(32))"
```

```bash
cd backend
python3 -m venv .venv
source .venv/bin/activate
pip install -r requirements.txt
uvicorn app.main:app --port 8000
```

API 문서는 `http://127.0.0.1:8000/docs`에서 볼 수 있습니다.

Docker 이미지에는 `.env`와 JSON 파일이 들어가지 않습니다. 배포 환경에서는 위 항목을 환경 변수로, 서비스 계정 키는 별도 파일(Render의 Secret File 등)로 전달합니다. 컨테이너는 10000번 포트를 사용합니다.

### 3. Android 앱

`frontend/`를 Android Studio로 열거나 다음 명령으로 빌드합니다. `google-services.json`이 없으면 빌드되지 않습니다.

```bash
cd frontend
./gradlew assembleDebug
```

서버 주소의 기본값은 `http://10.0.2.2:8000`(에뮬레이터에서 본 내 PC)입니다. 바꾸려면 `frontend/local.properties`에 `API_BASE_URL=...`을 추가합니다.

> 과거 커밋이나 `archive/*` 브랜치를 체크아웃해 실행하면 앱이 당시의 팀 서버 주소를 호출할 수 있습니다.

## 알려진 한계

| 한계 | 개선 방향 |
|---|---|
| 검색어를 빠르게 입력하면 이전 검색 결과가 늦게 도착해 덮어쓸 수 있음 | 이전 요청 취소, 입력 지연(debounce) 적용 |
| 팔로우하지 않은 사용자의 일정도 API로 조회 가능 | 서버에서 팔로우 관계와 공개 범위 확인 |
| 반복 할 일은 모든 날짜가 완료 상태를 공유하고, 삭제하면 반복 전체가 삭제됨 | 날짜별 완료·예외 기록 분리 |
| 로그아웃해도 발급한 JWT(60일)와 서버의 기기 토큰이 남음 | 만료 시간 단축, 갱신 토큰, 기기 토큰 삭제 API |
| 갱신된 FCM 토큰을 서버로 보내지 않음 (다시 로그인해야 반영) | `onNewToken`에서 토큰 전송 |
| 회원가입 실패 원인이 모두 아이디 중복으로 응답됨 | 원인별 상태 코드와 메시지 분리 |
| 날짜 형식을 서버에서 검증하지 않음 | Pydantic `date` 타입 사용 |
| 앱이 평문 HTTP를 허용하고 서버 CORS가 모든 출처에 열려 있음 | 배포 시 HTTPS만 허용, 출처 제한 |
| 알림 호출 GitHub Actions 워크플로가 `backend/.github`에 있어 실행되지 않음 | 루트 `.github/workflows`로 옮기고 Secrets 등록 |
| 자동화 테스트 없음 | 핵심 API의 pytest 작성 |

## 팀과 기여

| 커밋 작성자 | 담당 역할 | 주요 기여 |
|---|---|---|
| I-Chanwoo, Lee Chanu | 백엔드 리드 | 로그인/회원가입, 카테고리·할 일 API, 검색, 푸시 알림, Docker, GitHub Actions |
| solonic | 백엔드 사용자·인증 API, Firebase 인프라 구성 | 아이디 중복 확인, 토큰 검증, 팔로우, 회원 탈퇴, 사용자 API REST 정리 |
| Josuyeon | 프론트엔드 앱 구조·화면 | 앱 구조와 내비게이션, 로그인/회원가입 화면, API 통신, 탐색·팔로우 화면, FCM 수신, 로고 |
| ssoyeonii | 프론트엔드 할 일 화면 | 할 일 메인 화면, 카테고리 설정, 할 일 추가 |

`archive/*` 브랜치에는 `main`에 합쳐지지 않은 팀 작업이 보존되어 있습니다.
