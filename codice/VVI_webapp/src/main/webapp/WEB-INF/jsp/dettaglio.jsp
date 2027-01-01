<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%-- Dettaglio di un passaggio (GUI.8), anche per i visitatori: tratta, orario, giorni, posti, prezzo e, se il
     conducente li ha scritti, punto d'incontro, note, pedaggi e bagagli. Il passeggero da qui chiede un posto
     (FUN.10). I dati li prepara SearchController.
     I testi stanno in messages.properties (italiano) e messages_en.properties (inglese) (GUI.1) --%>
<!DOCTYPE html>
<html lang="<spring:message code='lingua.codice'/>">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title><spring:message code="dettaglio.titolo"/></title>
</head>
<body>
<%@ include file="lingua.jspf" %>
<p><a href="<c:url value='/passaggi/cerca'/>"><spring:message code="dettaglio.indietro"/></a></p>
<h1><c:out value="${ride.departureZone.name}"/> - <c:out value="${ride.arrivalZone.name}"/></h1>
<p><spring:message code="dettaglio.orario"/> <c:out value="${ride.departureTime}"/></p>
<p><spring:message code="dettaglio.giorni"/> <c:out value="${days}"/></p>
<p><spring:message code="dettaglio.postiLiberi"/> <c:out value="${ride.freeSeats}"/></p>
<p><spring:message code="dettaglio.prezzo"/> <fmt:formatNumber value="${ride.price}" minFractionDigits="2" maxFractionDigits="2"/> &euro;</p>
<c:if test="${not empty ride.meetingPoint}">
    <p><spring:message code="dettaglio.puntoIncontro"/> <c:out value="${ride.meetingPoint}"/></p>
</c:if>
<c:if test="${not empty ride.notes}">
    <p><spring:message code="dettaglio.note"/> <c:out value="${ride.notes}"/></p>
</c:if>
<c:if test="${not empty ride.tolls}">
    <p><spring:message code="dettaglio.pedaggi"/> <c:out value="${ride.tolls}"/></p>
</c:if>
<c:if test="${not empty ride.luggage}">
    <p><spring:message code="dettaglio.bagagli"/> <c:out value="${ride.luggage}"/></p>
</c:if>
<%-- il passeggero chiede un posto scegliendo i giorni (FUN.10), il visitatore viene mandato all'accesso --%>
<c:if test="${param.noDays != null}"><p><spring:message code="dettaglio.errore.giorni"/></p></c:if>
<c:if test="${param.noSeats != null}"><p><spring:message code="dettaglio.errore.postiFiniti"/></p></c:if>
<c:if test="${param.alreadyRequested != null}"><p><spring:message code="dettaglio.errore.giaChiesto"/></p></c:if>
<c:choose>
    <c:when test="${passenger and ride.freeSeats > 0}">
        <h2><spring:message code="dettaglio.chiedi"/></h2>
        <form method="post" action="<c:url value='/prenotazioni/nuova'/>">
            <input type="hidden" name="ride" value="<c:out value='${ride.id}'/>">
            <p><spring:message code="dettaglio.chiedi.giorni"/><br>
                <c:forEach var="giorno" items="${rideDays}">
                    <label><input type="checkbox" name="days" value="${giorno.value}" checked>
                        <c:out value="${giorno.label}"/></label><br>
                </c:forEach>
            </p>
            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
            <p><button type="submit"><spring:message code="dettaglio.chiedi"/></button></p>
        </form>
    </c:when>
    <c:when test="${passenger and param.noSeats == null}">
        <p><spring:message code="dettaglio.senzaPosti"/></p>
    </c:when>
    <c:when test="${empty pageContext.request.userPrincipal}">
        <p><a href="<c:url value='/login'/>"><spring:message code="dettaglio.chiedi.accedi"/></a></p>
    </c:when>
</c:choose>
</body>
</html>