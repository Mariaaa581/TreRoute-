<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%-- Pagina di conferma dopo la richiesta di un posto (GUI.12, FUN.10) --%>
<!DOCTYPE html>
<html lang="<spring:message code='lingua.codice'/>">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title><spring:message code="inviata.titolo"/></title>
</head>
<body>
<%@ include file="lingua.jspf" %>
<h1><spring:message code="inviata.intestazione"/></h1>
<c:if test="${not empty booking}">
    <p><c:out value="${booking.route}"/> - <c:out value="${booking.time}"/><br>
        <c:out value="${booking.days}"/></p>
    <p><spring:message code="inviata.attesa"/></p>
</c:if>
<p><a href="<c:url value='/prenotazioni'/>"><spring:message code="inviata.prenotazioni"/></a></p>
<p><a href="<c:url value='/passaggi/cerca'/>"><spring:message code="inviata.cerca"/></a></p>
</body>
</html>