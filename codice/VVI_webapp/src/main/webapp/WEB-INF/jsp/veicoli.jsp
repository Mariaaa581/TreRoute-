<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%-- Pagina «I miei veicoli» del conducente (FUN.4 e GUI.13): l'elenco dei veicoli e la form per aggiungerne
     uno. I dati li controlla VehicleController. I testi stanno in messages.properties (italiano) e
     messages_en.properties (inglese) (GUI.1) --%>
<!DOCTYPE html>
<html lang="<spring:message code='lingua.codice'/>">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title><spring:message code="veicoli.titolo"/></title>
</head>
<body>
<%@ include file="lingua.jspf" %>
<p><a href="<c:url value='/'/>"><spring:message code="veicoli.indietro"/></a></p>
<h1><spring:message code="veicoli.intestazione"/></h1>
<c:if test="${param.added != null}"><p><spring:message code="veicoli.aggiunto"/></p></c:if>
<c:choose>
    <c:when test="${empty vehicles}">
        <p><spring:message code="veicoli.nessuno"/></p>
    </c:when>
    <c:otherwise>
        <ul>
            <c:forEach var="veicolo" items="${vehicles}">
                <li><c:out value="${veicolo.model}"/> - <c:out value="${veicolo.plate}"/> -
                    <spring:message code="veicoli.posti"/>: <c:out value="${veicolo.seats}"/></li>
            </c:forEach>
        </ul>
    </c:otherwise>
</c:choose>
<h2><spring:message code="veicoli.aggiungi"/></h2>
<c:if test="${not empty errors}">
    <ul>
        <c:forEach var="errore" items="${errors}"><li><c:out value="${errore}"/></li></c:forEach>
    </ul>
</c:if>
<form method="post" action="<c:url value='/veicoli'/>">
    <p><label><spring:message code="veicoli.modello"/>
        <input type="text" name="model" value="<c:out value='${form.model}'/>" maxlength="50" required>
    </label></p>
    <p><label><spring:message code="veicoli.targa"/>
        <input type="text" name="plate" value="<c:out value='${form.plate}'/>" maxlength="12" required>
    </label></p>
    <p><label><spring:message code="veicoli.posti"/>
        <input type="number" name="seats" value="<c:out value='${form.seats}'/>" min="2" max="9" required>
    </label></p>
    <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
    <p><button type="submit"><spring:message code="veicoli.pulsante"/></button></p>
</form>
</body>
</html>