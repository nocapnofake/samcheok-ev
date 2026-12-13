<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="common/header.jsp" %>

<div class="page-header">
    <div>
        <h1>${mode == 'edit' ? '불편 제보 수정' : '새 불편 제보 등록'}</h1>
        <p>충전소에서 겪은 고장·요금·주차 방해 등 불편 사항을 등록합니다. 작성한 본인은 언제든 수정·삭제할 수 있습니다.</p>
    </div>
    <a href="/reports" class="btn btn-outline">목록으로</a>
</div>

<section class="card">
    <form action="${mode == 'edit' ? '/reports/'.concat(report.reportId).concat('/update') : '/reports/create'}" method="post">
        <div class="form-grid">
            <div class="form-field">
                <label>대상 충전소 *</label>
                <select name="stationId" required>
                    <option value="">-- 충전소 선택 --</option>
                    <c:forEach var="s" items="${stations}">
                        <option value="${s.stationId}" ${report.stationId == s.stationId ? 'selected' : ''}>
                            [<c:out value="${s.regionName}"/>] <c:out value="${s.statNm}"/>
                        </option>
                    </c:forEach>
                </select>
            </div>
            <div class="form-field">
                <label>불편 유형 *</label>
                <select name="category" required>
                    <option value="BROKEN" ${report.category == 'BROKEN' ? 'selected' : ''}>고장·통신이상</option>
                    <option value="FEE" ${report.category == 'FEE' ? 'selected' : ''}>요금·결제 오류</option>
                    <option value="PARKING" ${report.category == 'PARKING' ? 'selected' : ''}>주차 방해·점유</option>
                    <option value="FACILITY" ${report.category == 'FACILITY' ? 'selected' : ''}>시설·진입 불편</option>
                </select>
            </div>
        </div>
        <div class="form-field" style="margin-bottom:14px;">
            <label>제목 *</label>
            <input type="text" name="title" required maxlength="150" value="<c:out value='${report.title}'/>" placeholder="예: 삼척해수욕장 급속 02번 커넥터 인식 불가">
        </div>
        <div class="form-field" style="margin-bottom:16px;">
            <label>상세 내용 *</label>
            <textarea name="content" required maxlength="1500" placeholder="발생 시간, 충전기 번호, 구체적인 불편 상황을 적어주세요."><c:out value="${report.content}"/></textarea>
        </div>
        <button type="submit" class="btn btn-primary">${mode == 'edit' ? '수정 완료' : '제보 등록'}</button>
    </form>
</section>

<%@ include file="common/footer.jsp" %>
