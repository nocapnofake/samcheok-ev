# SamcheokEV — 삼척 전기차 충전 인프라 현황 진단과 불편 제보 시스템 (4인 팀 프로젝트)

강원특별자치도 삼척시 12개 읍·면·동의 전기차 충전소·충전기 현황을 환경부 Open API로 실시간 동기화·이력 관리하고, **Apache Commons Math**로 평균·표준편차 기반 부족 지역을 진단하며, 시민 불편 제보와 **Apache POI** 엑셀 리포트를 통합 제공하는 Spring Boot + JSP 웹 플랫폼입니다.

---

## 1. 팀원 PC에서 바로 실행하는 방법

> **사전 요구사항**: Java 17 이상 (`JDK 17+`) 설치 (별도 Oracle DB 설치 없이 내장 H2 Oracle 호환 모드로 즉시 실행됩니다)

### 방법 A. Eclipse / STS / IntelliJ (가장 쉬움 — 추천)
- **Eclipse / STS**:
  1. `File → Import → Maven → Existing Maven Projects` 클릭
  2. 압축 푼 `samcheok-ev` 폴더 선택 후 `Finish` (최초 1회 의존성 자동 다운로드에 1~2분 소요)
  3. `src/main/java/com/samcheok/ev/SamcheokEvApplication.java` 우클릭 → `Run As → Spring Boot App` (또는 `Java Application`)
- **IntelliJ IDEA**:
  1. `File → Open` → `samcheok-ev\pom.xml` 선택 (`Open as Project`)
  2. 우측 Maven 로드 완료 후 `SamcheokEvApplication.java` 실행 (`▶`)

### 방법 B. PowerShell 실행 (Maven 설치된 PC)
```powershell
cd samcheok-ev
powershell -ExecutionPolicy Bypass -File .\run-samcheok-ev.ps1
```
- JUnit 5 테스트 실행: `powershell -ExecutionPolicy Bypass -File .\run-samcheok-ev.ps1 -Mode test`

### 브라우저 접속 및 시연 계정
- 접속 주소: `http://localhost:8080`
- **관리자 (`ADMIN`)**: `admin / admin1234` (공공 API 실시간 동기화 `/sync`, 충전소 등록, 불편 제보 처리상태 변경)
- **일반 회원 (`MEMBER`)**: `member1 / user1234` (또는 `member2`, `member3` — 불편 제보 등록·본인 수정/삭제)

---

## 2. 주요 기능 & 4인 팀 역할 분담

| 팀원 | 담당 모듈 | 핵심 구현 파일 |
|---|---|---|
| **팀원 A** | DB 설계 · 인증(RBAC) · 환경부 EV API 동기화 & 상태 이력 | `schema.sql`, `EvSyncService`, `SyncController`, `AuthInterceptor`, `sync.jsp` |
| **팀원 B** | 충전소 CRUD · 4조건 복합 검색 · 상세(충전기 상태·이력·좌표 표) | `StationDao`, `ChargerDao`, `StationService`, `StationController`, `stations.jsp`, `station-detail.jsp` |
| **팀원 C** | 12개 읍면동 집계 · **Apache Commons Math** 부족 진단 · **Apache POI** 엑셀 · REST API | `RegionDao`, `EvDiagnosisService`, `EvExcelReportService`, `DiagnosisController`, `EvApiController`, `diagnosis.jsp` |
| **팀원 D** | 불편 제보 CRUD(본인 수정/삭제) · 관리자 상태 관리 · 공통 UI · JUnit 5 테스트 | `InconvenienceReportDao`, `InconvenienceReportService`, `ReportController`, `reports.jsp`, `SamcheokEv*Test.java` |

---

## 3. API 키 설정 (실시간 동기화 · 카카오맵) & Oracle DB 전환 안내
- **로컬 API 키 설정 (Git 제외)**:
  1. `src/main/resources/application-local.properties.example`을 복사해 `src/main/resources/application-local.properties`로 저장
  2. 공공데이터포털 EV Open API 키(`ev.api.service-key`)와 카카오디벨로퍼스 JavaScript 키(`kakao.map.js-key`) 입력
  3. 서버 실행 시 `spring.config.import`를 통해 자동 로드되며, 키가 없어도 공식 스펙 샘플 피드(`SAMPLE_FALLBACK`) 및 폴백 지도로 정상 동작합니다.
- **Oracle DB 전환 시**:
  1. Oracle에서 `sql/oracle_schema.sql` → `sql/oracle_seed.sql` 실행
  2. `src/main/resources/application-oracle.properties`의 계정/비밀번호 확인
  3. 실행 옵션에 `--spring.profiles.active=oracle` 추가 (또는 `.\run-samcheok-ev.ps1 -Profile oracle`)
