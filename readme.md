# Piclog Diary

**Piclog Diary**는 사용자별 일기를 작성, 조회, 수정, 삭제할 수 있는 Spring Boot 기반 애플리케이션입니다.  
사용자는 계정을 생성하고 로그인 후 자신만의 일기를 관리할 수 있습니다.

---

## 주요 기능

- **회원 관리**
    - 회원가입 및 로그인
    - 아이디 및 이메일 중복 검사
    - BCrypt를 활용한 비밀번호 암호화
- **인증 및 권한 관리**
    - JWT 기반 사용자 인증
    - 일기 소유권 검증을 통한 타 사용자 접근 제한
- **일기 관리 (CRUD)**
    - 일기 작성, 조회, 수정, 삭제
    - 사용자별 일기 목록 조회 및 날짜 내림차순 정렬
    - 동일 사용자의 동일 날짜 일기 중복 방지
- **입력값 검증 및 예외 처리**
    - Validation을 활용한 사용자 입력값 검증
    - HTTP 상태코드에 따른 예외 처리
    - 공통 예외 응답 형식 적용

---

## 기술 스택

- **Backend**: Java 21, Spring Boot 4.0.4
- **Build Tool**: Gradle (Groovy DSL)
- **Libraries**: Spring Web, Spring Data JPA, Lombok, Validation
- **Security**: Spring Security, JWT, BCrypt
- **Database**: MySQL
- **API Testing**: Postman
- **Version Control**: Git, GitHub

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
| 403 Forbidden | 인증되지 않은 일기 API 접근 |
| 404 Not Found | 존재하지 않거나 본인 소유가 아닌 일기 접근 |
| 409 Conflict | 아이디, 이메일 또는 일기 작성일 중복 |
| 500 Internal Server Error | 처리되지 않은 서버 내부 오류 |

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
- `mail` → `email`로 컬럼명을 변경하는 과정에서 기존 `mail` 컬럼이 DB에 남아 있었음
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
- 존재하지 않는 일기와 타 사용자 소유 일기에 동일한 404 응답 반환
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

---

## 테스트 환경 트러블슈팅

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

## API 테스트

Postman을 활용하여 수동 API 테스트, 경계값 테스트, 예외 상황 테스트 및 회귀 테스트를 수행하였습니다.

| 테스트 영역 | 주요 검증 항목 | 결과 |
|---|---|---|
| 회원 관리 | 회원가입, 로그인, 필수값 누락, 이메일 형식, 비밀번호 길이 | 통과 |
| 일기 관리 | 일기 작성, 조회, 수정, 삭제 | 통과 |
| 인증 및 권한 관리 | JWT 인증, 타 사용자 일기 접근 제한 | 통과 |
| 입력값 검증 | 작성일 누락, 날짜 형식, 제목 길이 경계값 | 통과 |
| 중복 검사 | 동일 날짜 생성 및 수정 제한, 사용자별 중복 검사 | 통과 |
| HTTP 상태코드 | 정상 및 예외 응답 상태코드 | 통과 |
| 데이터 무결성 | 잘못된 수정 요청 이후 기존 데이터 유지 | 통과 |

각 기능 수정 이후 관련 기능의 정상 동작 및 기존 예외 응답 유지 여부를 확인하였습니다.

---

## 향후 개발 및 개선 사항

- 프론트엔드 구현
- 달력 기반 일기 조회 및 관리 기능 구현
- 일기 페이지에서 직접 그림을 그려 첨부할 수 있는 기능 구현
- 동시 중복 요청에 대한 예외 처리 보완
- 자동화 테스트 코드 작성
- JWT 서명 키 등 민감한 설정의 외부 환경 변수 관리
