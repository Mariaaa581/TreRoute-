<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%-- Pagina «Le mie notifiche» (FUN.13 e GUI.11): dalla più recente alla meno recente. L'elenco lo prepara
     NotificationController. I testi della pagina stanno in messages.properties (italiano) e
     messages_en.properties (inglese) (GUI.1), il testo di ogni notifica lo scrive NotificationService --%>
<!DOCTYPE html>
<html lang="<spring:message code='lingua.codice'/>">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title><spring:message code="notifiche.titolo"/></title>
</head>
<body>
<%@ include file="lingua.jspf" %>
<p><a href="<c:url value='/'/>"><spring:message code="notifiche.indietro"/></a></p>
<h1><spring:message code="notifiche.intestazione"/></h1>
<c:choose>
    <c:when test="${empty notifications}">
        <p><spring:message code="notifiche.nessuna"/></p>
    </c:when>
    <c:otherwise>
        <ul>
            <c:forEach var="notifica" items="${notifications}">
                <li><c:out value="${notifica.time}"/> - <c:out value="${notifica.text}"/></li>
            </c:forEach>
        </ul>
    </c:otherwise>
</c:choose>
</body>
</html>