<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%-- Pagina di conferma dopo la pubblicazione di un passaggio (GUI.12) --%>
<!DOCTYPE html>
<html lang="<spring:message code='lingua.codice'/>">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title><spring:message code="passaggio.titolo"/></title>
</head>
<body>
<%@ include file="lingua.jspf" %>
<h1><spring:message code="passaggio.pubblicato"/></h1>
<c:if test="${not empty ride}">
    <p><c:out value="${ride.route}"/> - <c:out value="${ride.time}"/><br>
        <c:out value="${ride.days}"/><br>
        <spring:message code="passaggio.posti"/>: <c:out value="${ride.seats}"/><br>
        <spring:message code="passaggio.prezzo"/>: <c:out value="${ride.price}"/> &euro;</p>
</c:if>
<p><a href="<c:url value='/passaggi/nuovo'/>"><spring:message code="passaggio.altro"/></a></p>
<p><a href="<c:url value='/'/>"><spring:message code="passaggio.indietro"/></a></p>
</body>
</html>