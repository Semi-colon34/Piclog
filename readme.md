
# Piclog

**Piclog(Picture + Log)**는 사용자가 자신의 일상을 기록하고 달력 및 목록 형태로 관리할 수 있는 Spring Boot 기반 일기 서비스입니다.

사용자는 계정을 생성하고 로그인한 후 자신만의 일기를 작성, 조회, 수정, 삭제할 수 있습니다.

현재는 텍스트 기반 일기 관리 기능을 제공하며, 향후 직접 그린 그림으로 달력의 날짜 칸을 채워 나가는 그림 일기 서비스로 확장하는 것을 목표로 합니다.

---

## 주요 기능

### 회원 관리

- 회원가입 및 로그인
- 아이디 및 이메일 중복 검사
- BCrypt를 활용한 비밀번호 암호화

### 인증 및 권한 관리

- JWT 기반 사용자 인증
- 일기 소유권 검증을 통한 타 사용자 접근 제한
- Session Storage를 활용한 클라이언트 인증 정보 관리
- 로그아웃 및 인증 실패 시 토큰 제거
- 인증 만료 시 로그인 페이지 이동

### 일기 관리 (CRUD)

- 일기 작성, 조회, 수정, 삭제
- 사용자별 일기 목록 조회 및 날짜 내림차순 정렬
- 동일 사용자의 동일 날짜 일기 중복 방지
- 공통 모달을 활용한 일기 작성 및 수정
- 삭제 전 사용자 확인

### 캘린더 및 목록 보기

- 월간 캘린더 기반 일기 조회
- 캘린더 및 목록 보기 전환
- 이전 달 및 다음 달 이동
- 월별 날짜 및 요일 자동 계산
- 월별 주차 수와 관계없이 정사각형 날짜 칸 유지
- 이전 달 및 다음 달 날짜 구분 표시
- 오늘 날짜 기본 선택 및 선택 날짜 강조
- 일기가 작성된 날짜의 제목 표시
- 날짜 클릭을 통한 일기 상세 조회
- 선택 날짜를 기반으로 일기 작성
- 일기 작성, 수정, 삭제 이후 캘린더와 목록 자동 갱신

### 입력값 검증 및 예외 처리

- Validation을 활용한 서버 측 입력값 검증
- HTML 입력 속성 및 JavaScript를 활용한 클라이언트 측 입력값 검증
- HTTP 상태코드에 따른 예외 처리
- 공통 예외 응답 형식 적용
- 사용자 대상 한국어 오류 메시지 제공

---

## 기술 스택

| 구분 | 기술 |
|---|---|
| Backend | Java 21, Spring Boot 4.0.4 |
| Frontend | HTML5, CSS3, Vanilla JavaScript |
| API Communication | Fetch API, JSON |
| Build Tool | Gradle (Groovy DSL) |
| Libraries | Spring Web, Spring Data JPA, Lombok, Validation |
| Security | Spring Security, JWT, BCrypt |
| Database | MySQL |
| API Testing | Postman |
| Frontend Testing | Browser DevTools, Manual Testing |
| Version Control | Git, GitHub |

---

## 프로젝트 구조

```text
src/main/
├── java/com/piclog/diary/
│   ├── config/
│   ├── controller/
│   ├── domain/
│   │   ├── dto/
│   │   └── entity/
│   ├── exception/
│   ├── repository/
│   ├── security/
│   │   └── jwt/
│   ├── service/
│   └── DiaryApplication.java
└── resources/
    ├── application.yaml
    └── static/
        ├── index.html
        ├── signup.html
        ├── diary.html
        ├── css/
        │   └── style.css
        └── js/
            ├── auth.js
            ├── diary.js
            └── calendar.js
```

### 프론트엔드 구성

| 파일 | 역할 |
|---|---|
| `index.html` | 로그인 페이지 |
| `signup.html` | 회원가입 페이지 |
| `diary.html` | 캘린더, 목록 및 일기 관리 모달 |
| `style.css` | 공통 스타일 및 화면 레이아웃 |
| `auth.js` | 회원가입 및 로그인 API 연동 |
| `diary.js` | 일기 CRUD, 인증 상태 관리 및 데이터 갱신 |
| `calendar.js` | 캘린더 렌더링, 날짜 선택 및 보기 전환 |

프론트엔드는 Spring Boot의 정적 리소스를 활용하여 제공하며, 별도의 프론트엔드 서버 없이 실행할 수 있도록 구성하였습니다.

---

## 서비스 동작 구조

```mermaid
flowchart LR
    A[Browser] -->|HTTP Request| B[Spring Boot]
    B --> C[Spring Security]
    C --> D[Controller]
    D --> E[Service]
    E --> F[Repository]
    F --> G[(MySQL)]
    G --> F
    F --> E
    E --> D
    D -->|JSON Response| A
```

### 인증 처리

1. 사용자가 이메일과 비밀번호를 입력하여 로그인 요청
2. 서버에서 사용자 정보 및 비밀번호 검증
3. 인증 성공 시 JWT 발급
4. 클라이언트의 Session Storage에 JWT 저장
5. 일기 API 요청 시 Authorization 헤더에 JWT 전달
6. 서버에서 JWT 및 일기 소유권 검증
7. 인증 실패 또는 로그아웃 시 클라이언트 토큰 제거 및 로그인 페이지 이동

### 캘린더 및 목록 데이터 관리

캘린더와 목록은 사용자별 일기 목록 API의 응답 데이터를 공유합니다.

```mermaid
flowchart TD
    A["GET /diaries/me"] --> B[일기 데이터 저장]
    B --> C[캘린더 렌더링]
    B --> D[목록 렌더링]
    C --> E[일기 상세 조회]
    D --> E
    E --> F[수정 및 삭제]
    G[일기 작성] --> H[데이터 재조회]
    F --> H
    H --> A
```

- 화면 전환 및 월 이동 시 기존 데이터를 재사용
- 일기 상세 조회 시 개별 조회 API 호출
- 작성, 수정, 삭제 성공 이후 일기 목록 재조회
- 새로고침 없이 캘린더와 목록의 데이터 동기화

---

## API 명세

| Method | Endpoint | 설명 | 성공 상태코드 |
|---|---|---|---|
| POST | `/auth/signup` | 회원가입 | 201 |
| POST | `/auth/login` | 로그인 및 JWT 발급 | 200 |
| POST | `/diaries` | 일기 작성 | 201 |
| GET | `/diaries/me` | 사용자별 일기 목록 조회 | 200 |
| GET | `/diaries/{id}` | 일기 단일 조회 | 200 |
| PUT | `/diaries/{id}` | 일기 수정 | 200 |
| DELETE | `/diaries/{id}` | 일기 삭제 | 204 |

일기 관리 API는 JWT 인증이 필요하며, 인증된 사용자는 본인 소유의 일기에만 접근할 수 있습니다.

### 주요 예외 응답

| 상태코드 | 발생 조건 |
|---|---|
| 400 Bad Request | 입력값 검증 실패 및 잘못된 요청 형식 |
| 401 Unauthorized | 로그인 인증 실패 |
| 403 Forbidden | 유효한 인증 정보가 없는 일기 API 접근 |
| 404 Not Found | 존재하지 않거나 본인 소유가 아닌 일기 조회 등 |
| 409 Conflict | 아이디, 이메일 또는 일기 작성일 중복 |
| 500 Internal Server Error | 처리되지 않은 서버 내부 오류 |

---

## 실행 방법

### 실행 환경

- Java 21
- MySQL
- Gradle Wrapper

### 1. 프로젝트 준비

GitHub 저장소를 Clone한 후 프로젝트 루트 디렉터리로 이동합니다.

### 2. 데이터베이스 설정

MySQL 데이터베이스를 준비하고 다음 파일의 데이터베이스 연결 정보를 실행 환경에 맞게 설정합니다.

```text
src/main/resources/application.yaml
```

### 3. 애플리케이션 실행

Windows 환경:

```powershell
.\gradlew.bat bootRun --console=plain
```

macOS 및 Linux 환경:

```bash
./gradlew bootRun
```

### 4. 서비스 접속

브라우저에서 다음 주소로 접속합니다.

```text
http://localhost:8080
```

회원가입 및 로그인 이후 일기 서비스를 이용할 수 있습니다.

정적 리소스 수정 사항이 실행 중인 애플리케이션에 반영되지 않을 경우 서버를 재시작합니다.

---

## 트러블슈팅

### 1. 삭제된 데이터 조회 시 500 에러 발생

**문제 상황**

- 삭제된 일기를 조회할 경우 `500 Internal Server Error` 발생

**원인**

- `findById()` 결과가 없을 때 `RuntimeException` 발생
- Spring에서 이를 서버 내부 오류(500)로 처리

**해결 방법**

- `@ResponseStatus(HttpStatus.NOT_FOUND)`를 적용한 커스텀 예외 클래스 생성
- 데이터가 존재하지 않을 경우 404 상태코드를 반환하도록 수정
- 이후 `GlobalExceptionHandler`를 통한 공통 예외 응답 처리 적용

```java
@ResponseStatus(HttpStatus.NOT_FOUND)
public class DiaryNotFoundException extends RuntimeException {
    public DiaryNotFoundException(String message) {
        super(message);
    }
}
```

### 2. 사용자별 조회 API 호출 시 400 에러 발생

**문제 상황**

- `/diaries/user?userId=test123` 요청 시 `400 Bad Request` 발생

**원인**

- `@GetMapping("/{id}")`와 `@GetMapping(params = "userId")`가 동시에 존재
- `/diaries/user` 요청이 `/{id}`로 매핑되면서 `"user"`가 `Long id`로 변환되는 과정에서 오류 발생

**해결 방법**

- 사용자별 조회 API를 명확한 경로로 분리 (`/user`)
- JWT 인증 도입 이후 사용자별 조회 경로를 `/me`로 변경
- 요청 파라미터 대신 JWT에서 사용자 ID를 추출하도록 수정

### 3. 회원가입 API 호출 시 403 / 500 에러 발생

**문제 상황**

- `/auth/signup` 요청 시 `403 Forbidden` 발생
- Security 설정 수정 이후 `500 Internal Server Error` 발생

**원인**

- 초기에는 Spring Security 설정으로 인해 요청이 차단됨
- 이후 500 에러는 DB insert 과정에서 발생
- `mail`에서 `email`로 컬럼명을 변경하는 과정에서 기존 `mail` 컬럼이 DB에 남아 있었음
- 해당 컬럼이 NOT NULL 제약을 가지고 있어 값이 없는 상태로 insert 시 오류 발생
- Hibernate 로그를 통해 DB 제약조건 오류 확인

**해결 방법**

- `/auth/**` 경로에 대해 `permitAll()` 설정 적용
- DB의 `mail` 컬럼 제거 후 `email`로 통일
- Entity와 DB 스키마를 일치시켜 insert 오류 해결

### 4. 타 사용자 일기 조회 및 수정 가능

**문제 상황**

- 로그인한 사용자가 다른 사용자의 일기 ID를 통해 해당 일기를 조회하거나 수정할 수 있음

**원인**

- JWT를 통한 사용자 인증은 구현되어 있으나 일기 소유권 검증이 누락됨
- 일기 ID만을 기준으로 데이터를 조회하여 사용자별 접근 제한이 이루어지지 않음

**해결 방법**

- 일기 ID와 사용자 ID를 함께 조회 조건으로 사용하는 Repository 메서드 추가

```java
Optional<Diary> findByIdAndUser_Id(Long id, String userId);
```

- 소유권 검증을 위한 공통 메서드 구현

```java
private Diary findOwnedDiary(Long id, String token) {
    String userId = jwtTokenProvider.getUserId(extractToken(token));

    return diaryRepository.findByIdAndUser_Id(id, userId)
            .orElseThrow(() ->
                    new DiaryNotFoundException("Diary not found"));
}
```

- 일기 단일 조회, 수정, 삭제 시 공통 메서드를 사용하도록 변경
- 소유권 검증 실패 시 404 응답 반환
- 본인 일기 정상 접근 및 타 사용자 일기 접근 차단 확인

### 5. 잘못된 일기 입력값에 500 에러 발생

**문제 상황**

- 작성일 누락 및 잘못된 날짜 형식 입력 시 `500 Internal Server Error` 발생
- 제목 길이 제한을 초과한 경우에도 500 에러 발생
- DTO 및 Controller에 검증 어노테이션을 적용한 이후에도 작성일 누락 요청에서 동일한 오류 발생

**원인**

- API 요청 처리 과정에서 입력값 검증이 이루어지지 않음
- 잘못된 입력값에 대한 별도 예외 처리가 누락됨
- 예외 로그에서 `DataIntegrityViolationException` 확인
- Validation 실행에 필요한 의존성이 누락되어 잘못된 데이터가 DB 계층까지 전달됨

**해결 방법**

- `build.gradle`에 Validation Starter 의존성 추가

```groovy
implementation 'org.springframework.boot:spring-boot-starter-validation'
```

- 요청 DTO에 `@NotNull`, `@Size` 적용

```java
@NotNull(message = "작성일은 필수입니다.")
private LocalDate date;

@Size(max = 200, message = "제목은 200자 이하여야 합니다.")
private String title;
```

- Controller의 일기 생성 및 수정 요청에 `@Valid` 적용
- `GlobalExceptionHandler`에서 `MethodArgumentNotValidException` 및 `HttpMessageNotReadableException` 처리
- 잘못된 입력값에 대해 400 상태코드를 반환하도록 수정
- 제목 길이 경계값(200자, 201자) 및 잘못된 수정 요청 이후 기존 데이터 유지 여부 확인

### 6. 로그인 실패 응답을 통한 계정 존재 여부 노출

**문제 상황**

- 존재하지 않는 이메일과 잘못된 비밀번호를 입력한 경우 서로 다른 오류 응답 반환
- 로그인 실패 응답을 통해 가입된 이메일인지 구분할 수 있음

**원인**

- 사용자 조회 실패와 비밀번호 불일치에 서로 다른 예외 코드 및 메시지 사용

**해결 방법**

- 두 로그인 실패 상황에 동일한 예외 코드 및 메시지 적용
- `401 Unauthorized` 응답으로 통일
- 사용자에게 이메일 또는 비밀번호가 올바르지 않다는 공통 메시지 제공
- 두 실패 상황의 응답 내용 일치 및 정상 로그인 동작 확인

---

## 테스트 및 개발 환경 트러블슈팅

### 1. JWT 인증 요청 시 403 에러 발생

**문제 상황**

- 로그인 후 발급받은 JWT를 사용하여 일기 API에 접근했으나 `403 Forbidden` 발생

**원인**

- JWT 검증 과정에서 `SignatureException` 발생
- Postman의 인증 유형을 `JWT Bearer`로 설정하여 서버에서 발급한 토큰 대신 Postman에서 생성한 토큰이 전달됨

**해결 방법**

- Postman 인증 유형을 `Bearer Token`으로 변경
- 로그인 API에서 발급받은 JWT를 Authorization 헤더에 전달
- 일기 API 정상 접근 확인

### 2. Postman 토큰 자동 갱신 과정에서 인증 실패

**문제 상황**

- 로그인에 성공했음에도 이후 일기 API 요청에서 403 에러 발생
- JWT를 직접 복사하여 전달할 경우 정상적으로 요청 처리

**원인**

- JWT 검증 로그에서 `ExpiredJwtException` 확인
- 자동화된 인증 요청에 만료된 토큰이 사용되고 있었음
- 기존 토큰 자동 갱신 실패의 세부 원인은 확인하지 못함

**해결 방법**

- 로그인 API의 Post-response 스크립트를 통해 서버에서 발급한 JWT를 Collection Variable에 저장

```javascript
if (pm.response.code === 200) {
    const response = pm.response.json();

    if (response.token) {
        pm.collectionVariables.set("accessToken", response.token);
    } else {
        pm.collectionVariables.unset("accessToken");
    }
} else {
    pm.collectionVariables.unset("accessToken");
}
```

- Collection의 인증 유형을 Bearer Token으로 설정
- 일기 API에서 Collection 인증 설정을 상속하도록 변경
- 로그인 이후 JWT 자동 갱신 및 일기 API 정상 접근 확인

### 3. 프론트엔드 정적 리소스 접근 실패

**문제 상황**

- 프론트엔드 실행 과정에서 CSS 파일에 대한 404 응답 발생
- Spring Boot를 통한 페이지 접근 과정에서 403 응답 발생

**원인**

- 별도 프론트엔드 실행 환경과 Spring Boot 정적 리소스 경로 간 불일치
- Spring Security 설정에서 프론트엔드 페이지 및 정적 리소스 접근이 허용되지 않음

**해결 방법**

- Spring Boot의 정적 리소스 제공 방식을 사용하도록 실행 환경 통일
- HTML, CSS, JavaScript 리소스에 대한 접근 허용 설정 추가
- 일기 관리 API에 대한 기존 인증 요구 조건 유지
- 로그인 페이지 및 정적 리소스 정상 로드 확인

### 4. 캘린더 구현 이후 변경 사항 미반영

**문제 상황**

- 캘린더 HTML, CSS, JavaScript를 추가했으나 기존 화면이 표시됨
- 브라우저 Console에서 관련 오류가 발생하지 않음
- Network 탭에서 `calendar.js` 요청이 확인되지 않음

**원인 분석**

- HTML의 요소 ID와 JavaScript 참조 대상 일치 여부 확인
- JavaScript 파일 경로 및 스크립트 실행 순서 확인
- 실행 중인 Spring Boot에서 이전 정적 리소스를 제공하고 있었을 가능성 확인

**해결 방법**

- 전체 파일 저장 후 Spring Boot 서버 재시작
- 브라우저 강력 새로고침
- 캘린더 정상 출력 확인

정확한 리소스 미반영 원인은 확정하지 못하였으며, 애플리케이션 코드 결함과 구분하여 개발 환경 문제로 기록하였습니다.

---

## API 안정성 개선

### 동일 날짜 일기 중복 예외 처리

- 기존 DB UNIQUE 제약조건 유지
- 서비스 계층에서 사용자 ID와 작성일을 기준으로 중복 검사 수행
- 중복 생성 및 수정 요청에 `409 Conflict` 반환
- 수정 대상 일기 자체는 중복 검사에서 제외

### 회원가입 및 로그인 입력값 검증

- `@NotBlank`, `@Email`, `@Pattern`, `@Size`를 활용한 입력값 검증
- 회원가입 시 아이디 공백 제한 및 비밀번호 최소 8자 적용
- 로그인 시 필수 입력값 및 이메일 형식 검증
- 기존 공통 예외 처리 구조 재사용

### HTTP 응답 상태코드 개선

- 일기 생성 성공 시 `201 Created` 반환
- 일기 삭제 성공 시 `204 No Content` 반환
- 기존 예외 응답 상태코드 유지

---

## 프론트엔드 사용성 개선

### 캘린더 레이아웃 설계

- 외부 캘린더 라이브러리 없이 Vanilla JavaScript 및 CSS Grid를 활용하여 구현
- 월별 주차 수에 따라 달력의 전체 높이가 변경되는 구조 적용
- 동일한 화면 너비에서 날짜 칸의 정사각형 비율 유지
- 향후 그림이 날짜 칸 전체를 채울 수 있도록 레이아웃 설계
- 이전 달 및 다음 달 날짜의 투명도를 낮춰 현재 달과 구분
- 선택 날짜의 테두리를 강조하여 내부 콘텐츠 영역 유지

### 일기 작성 동작 개선

- 일기가 없는 날짜 클릭 시 작성 모달을 즉시 실행하지 않고 날짜만 선택하도록 설계
- 상단 일기 작성 버튼으로 작성 동작을 일원화
- 캘린더 보기에서는 선택한 날짜를 작성일로 사용
- 목록 보기에서는 오늘 날짜를 기본 작성일로 사용

### 공통 기능 재사용

- 일기 작성 및 수정 모달 공유
- 캘린더와 목록에서 동일한 상세 조회 기능 사용
- 공통 인증 실패 처리 함수 적용
- 동일한 API 응답 데이터를 기반으로 캘린더 및 목록 렌더링
- 키보드를 활용한 일기 목록 및 캘린더 날짜 선택 지원

---

## 테스트

### 테스트 환경 및 방법

- Postman을 활용한 수동 API 테스트
- 브라우저를 활용한 프론트엔드 수동 테스트
- Browser DevTools를 활용한 네트워크 요청 및 오류 확인
- MySQL 데이터 조회를 통한 일부 CRUD 결과 검증
- 정상 시나리오 및 예외 시나리오 테스트
- 경계값 테스트
- 기능 수정 이후 관련 기능 회귀 테스트
- 사용자 이용 흐름 기반 통합 테스트

### API 테스트

| 테스트 영역 | 주요 검증 항목 | 결과 |
|---|---|---|
| 회원 관리 | 회원가입, 로그인, 필수값 누락, 이메일 형식, 비밀번호 길이 | 통과 |
| 일기 관리 | 일기 작성, 조회, 수정, 삭제 | 통과 |
| 인증 및 권한 관리 | JWT 인증, 타 사용자 일기 접근 제한 | 통과 |
| 입력값 검증 | 작성일 누락, 날짜 형식, 제목 길이 경계값 | 통과 |
| 중복 검사 | 동일 날짜 생성 및 수정 제한, 사용자별 중복 검사 | 통과 |
| HTTP 상태코드 | 정상 및 예외 응답 상태코드 | 통과 |
| 데이터 무결성 | 잘못된 수정 요청 이후 기존 데이터 유지 | 통과 |

### 프론트엔드 테스트

프론트엔드 구현 과정에서 TC-01부터 TC-50까지 기능별 수동 테스트를 진행하였습니다.

| 테스트 ID | 테스트 영역 | 주요 검증 항목 | 최종 결과 |
|---|---|---|---|
| TC-01~04 | 로그인 | 정상 로그인, 인증 실패, 기존 토큰 제거, 실패 응답 일관성 | 통과 |
| TC-05~11 | 회원가입 | 정상 가입, 중복 검사, 비밀번호 일치 여부 및 길이 경계값 | 통과 |
| TC-12~15 | 일기 목록 | 목록 출력, 본문 미리보기, 빈 목록, 미인증 접근 | 통과 |
| TC-16~18 | 상세 조회 | 상세 데이터 일치, 모달 동작, 키보드 접근 | 통과 |
| TC-19~23 | 일기 작성 | 기본값, 정상 작성, 중복 날짜, 선택 입력값 및 필수값 검증 | 통과 |
| TC-24~27 | 일기 수정 | 기존 데이터 표시, 정상 수정, 중복 날짜, 작성 모달 초기화 | 통과 |
| TC-28~30 | 일기 삭제 | 삭제 취소, 삭제 실행, DB 데이터 삭제 확인 | 통과 |
| TC-31~36 | 인증 상태 관리 | 로그아웃, 직접 접근 제한, 잘못된 토큰, 토큰 만료, 회귀 테스트 | 통과 |
| TC-37~41 | 캘린더 UI | 초기 출력, 보기 전환, 월 이동, 날짜 계산, 선택 날짜 유지 | 통과 |
| TC-42~44 | 캘린더 데이터 연동 | 제목 표시, 상세 조회, 선택 날짜 기반 작성 | 통과 |
| TC-45~48 | 화면 동기화 | 작성, 수정, 날짜 변경, 삭제 이후 데이터 반영 | 통과 |
| TC-49~50 | 통합 테스트 | 신규 사용자 전체 이용 흐름, 계정 전환 및 데이터 격리 | 통과 |

### 주요 추가 검증 사항

- 일기 작성일 변경 이후 기존 날짜와 변경된 날짜의 캘린더 데이터 반영 확인
- 캘린더와 목록 양쪽에서 수정 및 삭제 수행 후 양방향 동기화 확인
- JWT 유효기간을 일시적으로 단축하여 실제 토큰 만료 상황 재현
- 토큰 만료 이후 인증 정보 제거 및 로그인 페이지 이동 확인
- 기존 계정과 신규 계정을 활용한 서비스 이용 및 데이터 격리 확인

테스트 결과는 기능 구현 과정에서 수행한 수동 테스트 및 재테스트의 최종 결과입니다.

자동화 테스트, 전체 접근성 검증, 부하 테스트 및 동시성 테스트는 현재 개발 범위에 포함하지 않았습니다.

---

## 향후 개발 및 개선 사항

### 기능 확장

- 일기 페이지에서 직접 그림을 그려 첨부할 수 있는 기능 구현
- 캘린더 날짜 칸 전체에 그림 일기 표시
- 그림 데이터 저장 및 조회 기능 구현

### 사용성 개선

- 브라우저 기본 알림 및 확인창을 서비스 전용 UI로 개선
- 입력값 검증 메시지의 UI 일관성 개선
- 다양한 화면 크기 및 브라우저 환경 검증
- 접근성 개선

### 안정성 및 보안 개선

- 동시 중복 요청에 대한 예외 처리 보완
- 일기 수정 요청의 소유권 검증 및 중복 검사 순서 개선
- 자동화 테스트 코드 작성
- JWT 서명 키 등 민감한 설정의 외부 환경 변수 관리
- 인증 실패 응답 및 예외 처리 구조 개선
- 운영 환경을 고려한 토큰 관리 방식 검토
