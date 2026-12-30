<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%-- Pagina «Cerca un passaggio» (FUN.9 e GUI.7), anche per i visitatori: zone, giorno e orario, e sotto al
     massimo due passaggi con posti liberi. I risultati li prepara SearchController. I testi stanno in
     messages.properties (italiano) e messages_en.properties (inglese) (GUI.1) --%>
<!DOCTYPE html>
<html lang="<spring:message code='lingua.codice'/>">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title><spring:message code="cerca.titolo"/></title>
</head>
<body>
<%@ include file="lingua.jspf" %>
<p><a href="<c:url value='/'/>"><spring:message code="cerca.indietro"/></a></p>
<h1><spring:message code="cerca.intestazione"/></h1>
<form method="get" action="<c:url value='/passaggi/cerca'/>">
    <p><label><spring:message code="cerca.da"/>
        <select name="from" required>
            <option value="">-</option>
            <c:forEach var="zona" items="${zones}">
                <option ${from == zona.name ? 'selected' : ''}><c:out value="${zona.name}"/></option>
            </c:forEach>
        </select>
    </label></p>
    <p><label><spring:message code="cerca.a"/>
        <select name="to" required>
            <option value="">-</option>
            <c:forEach var="zona" items="${zones}">
                <option ${to == zona.name ? 'selected' : ''}><c:out value="${zona.name}"/></option>
            </c:forEach>
        </select>
    </label></p>
    <p><label><spring:message code="cerca.giorno"/>
        <select name="day" required>
            <c:forEach var="giorno" items="${days}">
                <option value="${giorno.value}" ${day == giorno.value ? 'selected' : ''}><c:out value="${giorno.label}"/></option>
            </c:forEach>
        </select>
    </label></p>
    <p><label><spring:message code="cerca.orario"/>
        <input type="time" name="time" value="<c:out value='${time}'/>" required>
    </label></p>
    <p><button type="submit"><spring:message code="cerca.cerca"/></button></p>
</form>
<c:if test="${incomplete}"><p><spring:message code="cerca.incompleta"/></p></c:if>
<c:if test="${results != null}">
    <c:choose>
        <c:when test="${empty results}">
            <p><spring:message code="cerca.nessuno"/></p>
        </c:when>
        <c:otherwise>
            <ul>
                <c:forEach var="passaggio" items="${results}">
                    <li>
                        <c:out value="${passaggio.route}"/> - <c:out value="${passaggio.time}"/><br>
                        <c:out value="${passaggio.days}"/><br>
                        <spring:message code="cerca.postiLiberi"/> <c:out value="${passaggio.freeSeats}"/><br>
                        <spring:message code="cerca.prezzo"/> <fmt:formatNumber value="${passaggio.price}" minFractionDigits="2" maxFractionDigits="2"/> &euro;<br>
                        <a href="<c:url value='/passaggi/dettaglio/${passaggio.id}'/>"><spring:message code="cerca.dettagli"/></a>
                    </li>
                </c:forEach>
            </ul>
        </c:otherwise>
    </c:choose>
</c:if>
</body>
</html>