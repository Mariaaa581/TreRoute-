<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%-- «I miei passaggi» del conducente (GUI.13): i passaggi attivi, con il collegamento ai dettagli e il pulsante
     per annullarli (FUN.14). L'elenco lo prepara MyRidesController. I testi stanno in messages.properties
     (italiano) e messages_en.properties (inglese) (GUI.1) --%>
<!DOCTYPE html>
<html lang="<spring:message code='lingua.codice'/>">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title><spring:message code="miei.titolo"/></title>
</head>
<body>
<%@ include file="lingua.jspf" %>
<h1><spring:message code="miei.intestazione"/></h1>
<c:if test="${param.cancelled != null}"><p><spring:message code="miei.annullato"/></p></c:if>
<c:choose>
    <c:when test="${empty rides}">
        <p><spring:message code="miei.nessuno"/></p>
    </c:when>
    <c:otherwise>
        <ul>
            <c:forEach var="passaggio" items="${rides}">
                <li>
                    <c:out value="${passaggio.route}"/> - <c:out value="${passaggio.time}"/><br>
                    <c:out value="${passaggio.days}"/><br>
                    <spring:message code="cerca.postiLiberi"/> <c:out value="${passaggio.freeSeats}"/><br>
                    <spring:message code="cerca.prezzo"/> <fmt:formatNumber value="${passaggio.price}" minFractionDigits="2" maxFractionDigits="2"/> &euro;<br>
                    <a href="<c:url value='/passaggi/dettaglio/${passaggio.id}'/>"><spring:message code="cerca.dettagli"/></a>
                    <form method="post" action="<c:url value='/passaggi/miei/annulla'/>">
                        <input type="hidden" name="id" value="${passaggio.id}">
                        <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
                        <button type="submit"><spring:message code="miei.annulla"/></button>
                    </form>
                </li>
            </c:forEach>
        </ul>
    </c:otherwise>
</c:choose>
</body>
</html>