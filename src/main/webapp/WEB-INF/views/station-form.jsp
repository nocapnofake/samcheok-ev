<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="common/header.jsp" %>

<div class="page-header">
    <div>
        <h1>충전소 수동 등록 (관리자)</h1>
        <p>공공 API 미등록 신규 충전소나 테스트 충전소를 직접 추가합니다.</p>
    </div>
    <a href="/stations" class="btn btn-outline">목록으로</a>
</div>

<section class="card">
    <form action="/stations/create" method="post">
        <div class="form-grid">
            <div class="form-field">
                <label>충전소 ID (statId) *</label>
                <input type="text" name="statId" required placeholder="예: SC512399">
            </div>
            <div class="form-field">
                <label>읍·면·동 *</label>
                <select name="regionId" required>
                    <c:forEach var="reg" items="${regions}">
                        <option value="${reg.regionId}"><c:out value="${reg.regionName}"/></option>
                    </c:forEach>
                </select>
            </div>
            <div class="form-field">
                <label>충전소명 *</label>
                <input type="text" name="statNm" required placeholder="예: 노곡면 행정복지센터 공영주차장">
            </div>
            <div class="form-field">
                <label>운영기관명 *</label>
                <input type="text" name="busiNm" required value="환경부">
            </div>
            <div class="form-field">
                <label>상세 주소 *</label>
                <input type="text" name="addr" required placeholder="강원특별자치도 삼척시 ...">
            </div>
            <div class="form-field">
                <label>이용 가능 시간</label>
                <input type="text" name="useTime" value="24시간 이용가능">
            </div>
            <div class="form-field">
                <label>위도 (LAT)</label>
                <input type="number" step="0.000001" name="lat" value="37.449850">
            </div>
            <div class="form-field">
                <label>경도 (LNG)</label>
                <input type="number" step="0.000001" name="lng" value="129.165280">
            </div>
            <div class="form-field">
                <label>이용 제한 여부</label>
                <select name="limitYn">
                    <option value="N">개방 (제한 없음)</option>
                    <option value="Y">이용 제한 있음</option>
                </select>
            </div>
            <div class="form-field">
                <label>초기 충전기 타입</label>
                <select name="chgerType">
                    <option value="04">04 - DC콤보 (급속)</option>
                    <option value="06">06 - DC차데모+AC3상+DC콤보 (급속)</option>
                    <option value="02">02 - AC완속</option>
                </select>
            </div>
            <div class="form-field">
                <label>초기 충전기 출력 (kW)</label>
                <input type="number" name="outputKw" value="100" min="3" max="350">
            </div>
        </div>
        <button type="submit" class="btn btn-primary">충전소 등록</button>
    </form>
</section>

<%@ include file="common/footer.jsp" %>
