# AES-256 DB Data Protection Demo

전자정부프레임워크 기반 DB CRUD·셀 단위 AES-256 암복호화 프로젝트를 공개 포트폴리오용으로 정리한 저장소입니다.

## 공개 데모

`docs/`는 GitHub Pages에서 바로 실행되는 KRDS 기반 정적 데모입니다. 주제와 데이터는 공개용으로 새로 만든 **공공시설 안전점검 데이터 보호관리**이며, 실제 기관 데이터나 운영 DB를 사용하지 않습니다.

- 데이터셋 전환 및 페이지네이션
- 행 생성·수정·삭제
- 셀 다중 선택
- Web Crypto API 기반 AES-256-GCM 암호화·복호화
- 확인 모달, 상태 요약, 데모 초기화
- 반응형 KRDS 기반 UI

브라우저 데모의 암호키는 페이지를 연 세션에서만 임시 생성됩니다. 새로고침하면 키가 폐기되며 서버나 외부 저장소로 전송되지 않습니다.

## 서버 프로젝트

`src/`에는 기존 eGovFrame/Spring MVC 서버 구조가 포함되어 있습니다.

- Java, Spring MVC, MyBatis
- PostgreSQL/PostGIS
- AES/GCM/NoPadding
- 행 CRUD 및 선택 셀 암복호화 처리
- Controller → Service → Mapper 계층 구조

기존 JSP 진입점은 공개용 화면인 `/demo/index.html`로 연결됩니다. 서버 실행 시 `src/main/webapp/demo/`에서도 동일한 화면을 확인할 수 있습니다.

## 로컬 설정

실제 값은 저장소에 커밋하지 않고 환경변수로 주입합니다. `.env.example`은 변수 이름만 안내합니다.

| 환경변수 | 설명 |
| --- | --- |
| `AES_DB_URL` | PostgreSQL JDBC URL |
| `AES_DB_USERNAME` | DB 전용 계정 |
| `AES_DB_PASSWORD` | DB 비밀번호 |
| `AES_DB_SECRET_KEY` | UTF-8 기준 정확히 32바이트인 AES 키 |

## 디렉터리

```text
docs/                         GitHub Pages 정적 데모
src/main/webapp/demo/         서버 프로젝트용 동일 데모
src/main/java/                Controller/Service/암복호화 로직
src/main/resources/           Spring·MyBatis 설정
.github/workflows/pages.yml   GitHub Pages 배포
```

## 주의

이 저장소에는 운영 데이터, DB 덤프, 실제 비밀번호 및 실제 암호키를 포함하지 않습니다. 공개 데모는 기능 흐름을 보여주기 위한 독립 실행형 포트폴리오 화면입니다.
