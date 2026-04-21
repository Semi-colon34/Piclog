# Piclog Diary

**Piclog Diary**는 사용자별 일기를 작성·조회·수정·삭제할 수 있는 Spring Boot 기반 애플리케이션입니다.  
사용자는 계정을 생성하고 로그인 후 자신만의 일기를 관리할 수 있습니다.

---

## 주요 기능
- **회원 관리**
    - 회원가입, 로그인, 프로필 수정
- **일기 관리 (CRUD)**
    - 일기 작성, 조회, 수정, 삭제 기능 완성
- **입력값 검증**
    - Validation을 통해 올바른 데이터 처리 및 안정성 확보
- **향후 기능**
    - 다이어리 페이지에서 그림을 그려 첨부할 수 있는 기능 개발 예정
    - JWT 인증 및 권한 관리로 보안 강화 예정

---

## 기술 스택
- **Backend**: Java 21, Spring Boot 4.0.4
- **Build Tool**: Gradle (Groovy DSL)
- **Libraries**: Spring Web, Spring Data JPA, Lombok, Validation
- **Database**: MySQL

---

## 특징
- Spring Data JPA를 활용한 ORM 기반 CRUD 구현
- Validation을 활용한 안정적인 사용자 입력 처리
- 향후 그림 첨부 및 JWT 인증으로 기능 확장 계획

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

```java
@ResponseStatus(HttpStatus.NOT_FOUND)
public class DiaryNotFoundException extends RuntimeException {
    public DiaryNotFoundException(String message) {
        super(message);
    }
}
```

### 2. 유저별 조회 API 호출 시 400 에러 발생

**문제 상황**
- `/diaries/user?userId=test123` 요청 시 400 Bad Request 발생

**원인**
- `@GetMapping("/{id}")`와 `@GetMapping(params = "userId")`가 동시에 존재
- `/diaries/user` 요청이 `/{id}`로 먼저 매핑되면서  
  `"user"`가 `Long id`로 변환되는 과정에서 오류 발생

**해결 방법**
- 유저 조회 API를 명확한 경로로 분리 (`/user`)
- 또는 경로 매핑 순서를 조정하여 충돌 방지

```java
@GetMapping("/user")
public List<DiaryResponseDto> getDiariesByUser(@RequestParam String userId)

@GetMapping("/{id}")
public DiaryResponseDto getDiary(@PathVariable Long id)
```
### 3. 회원가입 API 호출 시 403 / 500 에러 발생

**문제 상황**
- `/auth/signup` 요청 시 403 Forbidden 발생
- Security 설정 수정 이후 500 Internal Server Error 발생

**원인**
- 초기에는 Spring Security 설정으로 인해 요청이 차단됨
- 이후 500 에러는 DB insert 과정에서 발생
- `mail` → `email`로 컬럼명을 변경하는 과정에서 기존 `mail` 컬럼이 DB에 남아있었음
- 해당 컬럼이 NOT NULL 제약을 가지고 있어 값이 없는 상태로 insert 시 오류 발생
- Hibernate 로그를 통해 DB 제약 조건 오류 확인

**해결 방법**
- `/auth/**` 경로에 대해 `permitAll()` 설정 적용
- DB의 `mail` 컬럼 제거 후 `email`로 통일
- Entity와 DB 스키마를 일치시켜 insert 오류 해결
