# CalendarApp (투두두)

일정(할 일)을 카테고리별로 관리하고 다른 사용자를 팔로우하는 Android 앱과 FastAPI 서버입니다.
팀 프로젝트(2025년 7월, GURU2-F25)의 백엔드와 프론트엔드 저장소를 커밋 이력과 함께 하나로 합쳤습니다.

## 구성

- `backend/` FastAPI 서버
- `frontend/` Android 앱 (Kotlin)

## 기술 스택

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
- 오늘 마감인 미완료 할 일 푸시 알림 (서버 스케줄러, 알림 호출 API)

### Android 앱

| 기능 | 상태 |
|---|---|
| 회원가입, 로그인, 아이디 중복 확인 | 서버 연동 |
| 사용자 검색, 팔로우/언팔로우 | 서버 연동 |
| 주간 달력, 카테고리/할 일 관리, 달성률 | 앱 메모리에만 저장 (앱을 종료하면 사라짐) |
| 다른 사용자의 일정 보기 | 화면만 구현, 예시 데이터 표시 |
| 마이페이지, 팔로워/팔로잉, 알림 화면, 프로필 설정 | 화면만 구현 |
| 푸시 알림 | 로그인 시 기기 토큰 전송, 수신 서비스 등록 (수신한 메시지를 알림으로 띄우는 함수는 호출되지 않음) |

## 실행 방법

> 통합 후 빌드와 실행은 아직 검증하지 않았습니다.

### 백엔드
`backend/.env`에 다음 값을 설정합니다.

- `SECRET_KEY`: JWT 서명 키
- `FIREBASE_CREDENTIAL_PATH`: Firebase 서비스 계정 JSON 경로
- `PROFILE_IMAGES_DIR_PATH`: 프로필 이미지 저장 폴더 (예: `app/images/profile`)

```bash
cd backend
pip install -r requirements.txt
uvicorn app.main:app --port 8000
```

### Android 앱
1. 본인의 Firebase 프로젝트에서 패키지명 `com.example.f25_frontend`로 받은 `google-services.json`을 `frontend/app/`에 둡니다. 이 파일이 없으면 빌드되지 않습니다.
2. 서버 주소의 기본값은 `http://10.0.2.2:8000`(에뮬레이터에서 본 내 PC)입니다. 바꾸려면 `frontend/local.properties`에 `API_BASE_URL=...`을 추가합니다.

> 과거 커밋이나 `archive/*` 브랜치를 체크아웃해 실행하면 앱이 당시의 팀 서버 주소를 호출할 수 있습니다.

## 알려진 한계

- 앱의 일부 API 경로(`/api/todos`, `/api/category`)가 서버(`/api/todo`, `/api/categories`)와 다릅니다.
- 푸시 API(`/api/push/test`, `/api/push/reminder`)에는 인증이 없습니다.

## 팀과 기여

| 이름 | 커밋 작성자 | 커밋 수 | 담당 역할 | 주요 기여 |
|---|---|---|---|---|
| 이찬우 | I-Chanwoo, Lee Chanu | 60 (백엔드 57, 프론트 3) | 백엔드 리드 | 로그인/회원가입, 카테고리·할 일 API, 검색, 푸시 알림, Docker, GitHub Actions |
| 서문솔 | solonic | 12 (백엔드) | 백엔드 사용자·인증 API, Firebase 인프라 구성 | 아이디 중복 확인, 토큰 검증, 팔로우, 회원 탈퇴, 사용자 API REST 정리 |
| 조수연 | Josuyeon | 23 (프론트) | 프론트엔드 앱 구조·화면 | 앱 구조와 내비게이션, 로그인/회원가입 화면, API 통신, 탐색·팔로우 화면, FCM 수신, 로고 |
| 김소연 | ssoyeonii | 11 (프론트) | 프론트엔드 할 일 화면 | 할 일 메인 화면, 카테고리 설정, 할 일 추가 |

커밋 수는 팀 저장소의 모든 브랜치 기준이며 병합 커밋을 포함합니다. 저장소 통합 이후의 커밋은 제외했습니다.
`archive/*` 브랜치에는 `main`에 합쳐지지 않은 팀 작업이 보존되어 있습니다.

## 내 기여 (서문솔, GitHub: SeomunSol)

### 백엔드 사용자·인증 API (커밋으로 확인되는 작업)

커밋 작성자는 `solonic`입니다. 이후 팀원이 경로와 코드를 수정했으므로 현재 코드와 다른 부분이 있습니다.

| 작업 | 내용 | 파일 (`backend/app/`) |
|---|---|---|
| 아이디 중복 확인 | 중복 확인 API 작성, 이후 `GET /api/users/{id}/exists`로 변경 | `api/user.py` |
| 토큰 인증 | Bearer JWT를 검증하는 `get_current_user` 작성 및 API 문서에 Bearer 인증 설정 추가. 이 함수는 현재 코드에서도 사용 중 | `core/auth.py`, `main.py` |
| 친구 요청 | 요청 보내기, 수락, 거절, 받은 요청 목록, 친구 목록 (이후 팔로우로 대체) | `api/user.py`, `services/user_service.py`, `schemas/user.py` |
| 팔로우 | 팔로우, 언팔로우, 팔로워 목록 API와 팔로워·팔로잉 조회 함수 | `api/user.py`, `services/user_service.py` |
| 회원 탈퇴 | 비밀번호 확인 후 사용자와 관계 데이터 삭제 | `api/user.py`, `services/user_service.py`, `schemas/user.py` |
| REST 정리 | 사용자 API의 경로와 HTTP 메서드를 리소스 중심으로 변경, 오류 상태 코드 지정 | `api/user.py` |

### Firebase 인프라 구성 (커밋에는 드러나지 않는 작업)

- Firebase 프로젝트 생성, Cloud Firestore 데이터베이스 생성 및 보안 규칙 설정
- 서버용 서비스 계정 키 발급 및 관리
- Android 앱용 `google-services.json` 발급
- 서버와 앱의 Firebase 초기 연동 코드 작성 지원 (해당 코드의 커밋 작성자는 다른 팀원)
