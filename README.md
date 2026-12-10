
<div align="center">

# foodreview.

### 맛집의 발견, 신뢰의 시작.

방문 인증 기반 맛집·카페 리뷰 서비스

`개인 프로젝트` · `Backend Development`

개발 기간: 2026.09 ~ 2026.11  
배포: 2026.12

### 🌐 Live Demo

**[https://54.180.243.27](https://54.180.243.27)**

**자동화 테스트 54건 통과 · AWS 배포 완료 · HTTPS 적용**

테스트 데이터 및 예시 이미지를 사용한 포트폴리오 서비스입니다.

</div>

---

## 📖 프로젝트 소개

방문 인증을 승인받은 회원만 리뷰를 작성할 수 있는 맛집·카페 리뷰 서비스입니다.

단순 CRUD를 넘어 방문 인증, 관리자 승인, 리뷰 작성 자격 등 기능 간의 비즈니스 규칙을 구현하고 데이터 정합성과 접근 권한을 검증했습니다.

## 🛠 Tech Stack

| 구분 | 기술 |
| --- | --- |
| Backend | Java 21, Spring Boot, Spring MVC, MyBatis |
| Database | MySQL 8 |
| Frontend | Thymeleaf, HTML, CSS, JavaScript |
| Infrastructure | AWS EC2, Ubuntu 24.04 LTS, Nginx |
| Deployment | systemd, Let's Encrypt, Certbot |
| Build & Test | Gradle, JUnit 5, Mockito |
| Version Control | Git, GitHub |

## 🔄 Service Flow

```mermaid
flowchart LR
    A[방문 인증 신청] --> B{관리자 승인}
    B -->|승인| C[리뷰 작성]
    B -->|거절| D[작성 불가]
    C --> E[리뷰 조회 및 수정·삭제]
```

## 💻 주요 기술 구현

### 01. 리뷰 작성 자격 및 소유권 검증

- 회원 번호, 방문 인증 번호, 승인 상태를 기반으로 리뷰 작성 자격 검증
- 본인의 승인된 방문 인증으로만 리뷰 작성 허용
- 리뷰 수정·삭제 요청 시 작성자 권한 검증

### 02. 데이터 정합성

- 사전 중복 조회 및 DB UNIQUE 제약조건을 통한 방문 인증당 리뷰 1개 보장
- `WHERE status = 0` 조건부 UPDATE를 통한 중복 승인·거절 방지
- 중복 등록 및 이미 처리된 방문 인증에 대한 REST API HTTP 409 응답

### 03. 인증 및 인가

- BCrypt 비밀번호 해싱 및 세션 기반 로그인
- 인터셉터를 통한 로그인, 회원 활성 상태 및 관리자 권한 검증
- 로그인 시 세션 ID 및 CSRF 토큰 재발급
- HTML Form 및 REST API의 CSRF 토큰 검증
- POST 로그아웃 및 세션 무효화
- Secure, HttpOnly, SameSite=Lax 세션 쿠키 설정
- 쿠키 기반 세션 추적 및 유휴 만료 시간 30분 설정

### 04. 이미지 파일 관리

- 5MB 크기 제한, 확장자 및 파일 헤더 검증
- UUID 기반 파일명 생성 및 저장 경로 외부화
- 리뷰 이미지 교체·삭제 시 기존 파일 정리
- DB 등록 실패 시 저장된 이미지 삭제 시도
- 관리자 전용 영수증 접근 및 Cache-Control: no-store 적용

### 05. 검색 및 페이징

- MyBatis를 활용한 키워드 검색 및 별점 복합 필터
- 페이지당 10개 리뷰 조회

## 🚀 배포 및 트러블슈팅

### 배포 아키텍처

```mermaid
flowchart LR
    A[Client] -->|HTTPS 443| B
    subgraph AWS EC2
        B[Nginx] -->|HTTP 8080| C[Spring Boot]
        C -->|3306| D[(MySQL)]
        C --> E[File Storage]
    end
```

- AWS EC2 기반 Linux 서버 배포
- systemd를 통한 자동 실행 및 장애 시 재시작
- Nginx 리버스 프록시 및 HTTPS 적용
- 보안 그룹을 통한 내부 서비스 포트 접근 제한
- DB 접속 정보 및 이미지 저장 경로 환경변수 관리
- Certbot 인증서 자동 갱신 설정 및 모의 테스트 완료

### HTTPS 리다이렉트 오류 해결

| 구분 | 내용 |
| --- | --- |
| 문제 | HTTPS 환경에서 HTTP 리다이렉트로 인한 Mixed Content 오류 |
| 원인 | Spring Boot가 프록시를 통해 전달된 HTTPS 접속 정보를 인식하지 못함 |
| 해결 | `server.forward-headers-strategy=NATIVE` 설정 적용 |
| 결과 | HTTPS 리다이렉트 정상 동작 및 리뷰 접근 권한 재검증 완료 |

## 🧪 테스트 및 검증

| 검증 항목 | 결과 |
| --- | --- |
| JUnit 5 · Mockito 자동화 테스트 | **54/54 통과** |
| AWS 배포 환경 핵심 기능 테스트 | **7/7 통과** |
| AWS 보안 및 배포 동작 검증 | **12/12 통과** |

**주요 검증 사례**

- 타인 리뷰 수정·삭제 요청 차단
- 미승인 방문 인증의 리뷰 등록 차단
- 중복 리뷰 등록 차단 및 DB 저장 건수 확인
- 관리자 페이지 및 영수증 이미지 접근 제한
- CSRF 토큰 누락·불일치 요청 차단
- 외부 Spring Boot 및 MySQL 직접 접근 제한

## 📸 서비스 화면

> 테스트 데이터 및 예시 이미지를 사용한 로컬 실행 화면입니다.

### 메인 화면

<div align="center">
<img src="docs/screenshots/01-main.png" width="750" alt="메인 화면">
</div>

### 방문 인증 및 관리자 승인

<table>
  <tr>
    <th width="50%">방문 인증 신청</th>
    <th width="50%">관리자 방문 인증 관리</th>
  </tr>
  <tr>
    <td><img src="docs/screenshots/02-visit-request.png" width="100%" alt="방문 인증 신청"></td>
    <td><img src="docs/screenshots/03-admin-approval.png" width="100%" alt="관리자 방문 인증 관리"></td>
  </tr>
</table>

### 방문 인증 상태 확인

<div align="center">
<img src="docs/screenshots/04-my-visits.png" width="750" alt="내 방문 인증 내역">
</div>

### 리뷰 작성 및 등록

<table>
  <tr>
    <th width="50%">리뷰 작성</th>
    <th width="50%">리뷰 등록 결과</th>
  </tr>
  <tr>
    <td><img src="docs/screenshots/05-review-write.png" width="100%" alt="리뷰 작성"></td>
    <td><img src="docs/screenshots/06-review-list.png" width="100%" alt="리뷰 등록 결과"></td>
  </tr>
</table>

## 🏗️ 시스템 구성도

<div align="center">
<img src="docs/architecture.png" width="850" alt="FoodReview Architecture">
</div>

## 📐 ERD

<div align="center">
<img src="docs/erd.png" width="850" alt="FoodReview ERD">
</div>

| 테이블 | 설명 |
| --- | --- |
| `member` | 회원 정보 |
| `place` | 맛집·카페 정보 |
| `visit` | 방문 인증 정보 |
| `review` | 리뷰 정보 |

- member : visit = 1 : N
- place : visit = 1 : N
- visit : review = 1 : 0..1

[초기 테이블 생성 SQL](database/schema.sql)

## 📡 REST API

| Method | Endpoint | 기능 | 권한 |
| --- | --- | --- | --- |
| GET | `/api/reviews` | 리뷰 검색 및 페이징 | 전체 |
| POST | `/api/reviews` | 리뷰 등록 | 회원 |
| PATCH | `/api/admin/visits/{vno}/approve` | 방문 인증 승인 | 관리자 |
| PATCH | `/api/admin/visits/{vno}/reject` | 방문 인증 거절 | 관리자 |

인증·인가 및 CSRF 검증을 적용하고, 요청 결과에 따른 HTTP 상태 코드를 반환합니다.

## 📌 한계 및 개선 계획

- 실제 동시 요청 환경에서의 데이터 정합성 검증
- 파일 시스템 오류 상황 및 예외 처리 테스트 확대
- 운영 모니터링 및 배포 자동화 개선

## ⚙️ 실행 방법

<details>
<summary><b>프로젝트 실행 방법 펼치기</b></summary>

### 1. 실행 환경

Java 21, MySQL 8, Git

### 2. 프로젝트 다운로드

```bash
git clone https://github.com/ahyun00/foodreview.git
cd foodreview
```

### 3. 데이터베이스 생성

MySQL에 연결한 후 `database/schema.sql`을 실행합니다.

신규 데이터베이스 초기화용 스크립트이며, 기존 테이블이 존재하는 환경에서는 중복 실행하지 않습니다.

### 4. 환경변수 설정

```bash
export DB_URL='jdbc:mysql://localhost:3306/foodreview'
export DB_USERNAME='YOUR_DB_USERNAME'
export DB_PASSWORD='YOUR_DB_PASSWORD'
```

DB 접속 정보는 각자의 환경에 맞게 변경합니다.

실제 DB 접속 정보는 GitHub에 포함하지 않습니다.

### 5. 빌드 및 실행

```bash
./gradlew clean build
java -jar build/libs/foodreview-0.0.1-SNAPSHOT.jar
```

개발 환경에서는 다음 명령어로도 실행할 수 있습니다.

```bash
./gradlew bootRun
```

환경변수를 설정한 터미널에서 실행한 뒤 브라우저에서 http://localhost:8080 으로 접속합니다.

### 6. 관리자 계정 설정

회원가입 후 해당 계정의 권한을 ADMIN으로 변경합니다.

```sql
UPDATE foodreview.member
SET role = 'ADMIN'
WHERE email = 'admin@example.com';
```

이메일은 직접 가입한 테스트 계정의 이메일로 변경하고 다시 로그인합니다.

### 7. 가게 테스트 데이터 등록

```sql
INSERT INTO foodreview.place
    (name, category, address, phone, description)
VALUES
    ('테스트카페', '카페', '테스트 주소',
     '000-0000-0000', '기능 검증용 가게');
```

### 8. 이미지 저장 경로

- 영수증 이미지: `uploads/receipts/`
- 리뷰 이미지: `uploads/reviews/`

`UPLOAD_DIR` 환경변수를 통해 저장 경로를 변경할 수 있습니다.

```bash
export UPLOAD_DIR='/path/to/uploads'
```

환경변수를 설정하지 않으면 기본 경로인 `uploads/`를 사용합니다.

업로드된 사용자 이미지는 GitHub에 포함하지 않습니다.

### 9. 테스트 실행

```bash
./gradlew test
```

</details>

---

<div align="center">

**FoodReview**

</div>
