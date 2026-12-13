# SamcheokEV 최종 검증 보고서

- **프로젝트**: 삼척 전기차 충전 인프라 현황 진단과 불편 제보 시스템 (4인 팀)
- **검증 요약**: JUnit 5 테스트 **10/10 통과**, 내장 Tomcat 전 엔드포인트 **12/12 HTTP 200**
- **Apache Commons Math 실측**: 12개 읍·면·동 평균 `2.33대`, 표준편차 `3.23대`, 심각 부족 `5곳`, 평균 미만 `4곳`, 고장·점검 vs 제보 상관계수 `r = 0.908`
- **Apache POI 실측**: 4시트(`요약 KPI`, `읍면동별 진단표`, `충전소 및 좌표 현황`, `불편 제보 목록`) `.xlsx` (`9,486 bytes`) 동적 생성 및 역파싱 검증 완료
- **오류 개선**: `RestClient` 기본 `JdkClientHttpRequestFactory` 초기화 실패 → `SimpleClientHttpRequestFactory` + 타임아웃 설정으로 해결
