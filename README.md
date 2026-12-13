# SamcheokEV — 삼척 전기차 충전 인프라 현황 진단과 불편 제보 시스템

강원특별자치도 삼척시 12개 읍·면·동의 전기차 충전소·충전기 현황을 환경부 Open API로 실시간 동기화·이력 관리하고, **Apache Commons Math**로 평균·표준편차 기반 부족 지역을 진단하며, 시민 불편 제보와 **Apache POI** 엑셀 리포트를 통합 제공하는 Spring Boot + JSP 웹 플랫폼입니다.

---

## 1. 프로젝트 기획 및 설계 이유

삼척시는 도심·해안 관광지·넓은 산간 내륙 지역이 혼재되어 있어 전기차 이용이 늘어나는 과정에서 다음과 같은 현장 문제가 발생합니다.

1. **지역 간 충전 인프라 격차 파악의 어려움**
   - 도심(교동·남양동)에 충전기가 집중된 반면 내륙·산간 면(노곡·하장·미로·가곡)은 충전 사각지대가 존재하지만, 이를 객관적 통계 지표로 한눈에 진단할 수 있는 도구가 부족합니다.
2. **실시간 충전기 상태 및 고장 이력 부재**
   - 단순 위치 목록만으로는 사용 가능·충전 중·통신이상·점검 여부를 파악하기 어렵고, 시점별 상태 이력이 누적되지 않아 반복 고장 충전기를 추적하기 어렵습니다.
3. **시민 불편 제보와 행정 관리·보고의 단절**
   - 현장에서 겪는 고장·요금 오류·주차 방해 등을 특정 충전소와 연결해 제보하고, 관리자가 처리 상태를 관리하며 행정 보고용 엑셀로 출력하는 통합 창구가 없었습니다.

### 핵심 설계 방향
- **공공 Open API 실데이터 기반 구조:** 가상 데이터가 아닌 한국환경공단 EV Open API(`zcode=51`, `zscode=51230`)와 직접 연동하고, 철거 충전기(`delYn=Y`) 필터링 및 주소·위경도 3단계 읍면동 매핑을 적용해 데이터 신뢰도를 확보했습니다.
- **표준 3계층(Controller–Service–DAO) + 7개 정규화 테이블:** 인프라 마스터(`REGIONS`–`CHARGING_STATIONS`–`CHARGERS`), 시점별 이력(`SYNC_BATCHES`–`CHARGER_STATUS_HISTORY`), 회원·제보(`USERS`–`INCONVENIENCE_REPORTS`)로 책임과 데이터 무결성을 명확히 분리했습니다.
- **오픈소스 라이브러리의 비즈니스 로직 결합:** 단순 의존성 추가가 아니라 `Apache Commons Math`(Z-Score·단순선형회귀)와 `Apache POI`(조건부 서식 4시트 `.xlsx`)를 Service 계층 핵심 기능에 직접 통합했습니다.
- **즉시 실행성과 실운영 호환성 동시 확보:** 별도 DB 설치 없이 H2 Oracle 호환 모드로 즉시 실행·테스트할 수 있으며, 프로필 전환만으로 실제 Oracle DB에 바로 연결되도록 설계했습니다.

---

## 2. 주요 기능

| 기능 영역 | 상세 설명 | 핵심 구현 파일 |
|---|---|---|
| **공공 API 실시간 동기화 & 상태 이력** | 관리자 원클릭으로 환경부 EV Open API를 호출해 삼척시 충전소·충전기를 일괄 UPSERT하고, 철거 충전기(`delYn=Y`) 제외·3단계 읍면동 매핑 후 시점별 상태 스냅샷을 누적 저장합니다. | `EvSyncService`, `SyncController`, `SyncBatchDao`, `ChargerHistoryDao`, `sync.jsp` |
| **충전소 4조건 복합 검색 & 카카오맵 상세** | 읍면동·운영기관·급속/완속·이용 제한 여부 및 키워드를 조합해 동적 SQL로 검색하며, 상세 페이지 진입 즉시 **카카오맵 JS API v2** 마커·스카이뷰와 소속 충전기 상태·이력을 표시합니다. | `StationDao`, `ChargerDao`, `StationService`, `StationController`, `stations.jsp`, `station-detail.jsp` |
| **지역별 통계 진단 (Apache Commons Math)** | 12개 읍면동의 평균(`μ`)·표준편차(`σ`)·`Z-Score`로 심각 부족·평균 미만·양호 지역을 자동 판정하고, 고장 충전기와 미처리 제보 간 상관·회귀 분석(`SimpleRegression`) 및 운영기관 점유율을 산출합니다. | `RegionDao`, `EvDiagnosisService`, `DiagnosisController`, `diagnosis.jsp` |
| **4시트 엑셀 리포트 (Apache POI) & REST API** | 요약 KPI·읍면동 진단표(부족 지역 조건부 색상 강조)·충전소 좌표·불편 제보 목록 4개 시트로 구성된 `.xlsx` 파일을 메모리 스트림으로 원클릭 출력하고, 4종의 JSON REST API를 제공합니다. | `EvExcelReportService`, `EvApiController` |
| **불편 제보 CRUD & RBAC 권한 보안** | 로그인 회원이 충전소와 연계해 4대 유형(고장·요금·주차 방해·시설) 제보를 등록하고 본인 글만 수정·삭제할 수 있으며(타인 접근 차단), 관리자가 처리 상태(`접수→조치중→처리완료`)와 답변을 관리합니다. | `InconvenienceReportDao`, `InconvenienceReportService`, `ReportController`, `AuthInterceptor`, `reports.jsp` |

---

## 3. PC에서 바로 실행하는 방법

> **사전 요구사항**: Java 17 이상 (`JDK 17+`) 설치 (별도 Oracle DB 설치 없이 내장 H2 Oracle 호환 모드로 즉시 실행됩니다)

### 방법 A. Eclipse / STS / IntelliJ (가장 쉬움 — 추천)
- **Eclipse / STS**:
  1. `File → Import → Maven → Existing Maven Projects` 클릭
  2. `samcheok-ev` 폴더 선택 후 `Finish` (최초 1회 의존성 자동 다운로드에 1~2분 소요)
  3. `src/main/java/com/samcheok/ev/SamcheokEvApplication.java` 우클릭 → `Run As → Spring Boot App` (또는 `Java Application`)
- **IntelliJ IDEA**:
  1. `File → Open` → `samcheok-ev\pom.xml` 선택 (`Open as Project`)
  2. 우측 Maven 로드 완료 후 `SamcheokEvApplication.java` 실행 (`▶`)

### 방법 B. PowerShell 실행
```powershell
cd samcheok-ev
powershell -ExecutionPolicy Bypass -File .\run-samcheok-ev.ps1
```
- JUnit 5 통합 테스트 실행: `powershell -ExecutionPolicy Bypass -File .\run-samcheok-ev.ps1 -Mode test`

### 브라우저 접속 및 시연 계정
- 접속 주소: `http://localhost:8080`
- **관리자 (`ADMIN`)**: `admin / admin1234` (공공 API 실시간 동기화 `/sync`, 충전소 등록, 불편 제보 처리상태 변경)
- **일반 회원 (`MEMBER`)**: `member1 / user1234` (또는 `member2`, `member3` — 불편 제보 등록·본인 수정/삭제)

---

## 4. API 키 설정 (실시간 동기화 · 카카오맵) & Oracle DB 전환 안내
- **로컬 API 키 설정 (Git 제외)**:
  1. `src/main/resources/application-local.properties.example`을 복사해 `src/main/resources/application-local.properties`로 저장
  2. 공공데이터포털 EV Open API 키(`ev.api.service-key`)와 카카오디벨로퍼스 JavaScript 키(`kakao.map.js-key`) 입력
  3. 서버 실행 시 `spring.config.import`를 통해 자동 로드되며, 키가 없어도 공식 스펙 샘플 피드(`SAMPLE_FALLBACK`) 및 폴백 지도로 정상 동작합니다.
- **Oracle DB 전환 시**:
  1. Oracle에서 `sql/oracle_schema.sql` → `sql/oracle_seed.sql` 실행
  2. `src/main/resources/application-oracle.properties`의 계정/비밀번호 확인
  3. 실행 옵션에 `--spring.profiles.active=oracle` 추가 (또는 `.\run-samcheok-ev.ps1 -Profile oracle`)
