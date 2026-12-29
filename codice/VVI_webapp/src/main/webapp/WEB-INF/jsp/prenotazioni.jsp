<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%-- Pagina «Le mie prenotazioni» del passeggero (FUN.12 e GUI.9): passaggio, giorni e stato di ogni
     prenotazione, con il pulsante per annullare quelle ancora attive. L'elenco lo prepara BookingController.
     I testi stanno in messages.properties (italiano) e messages_en.properties (inglese) (GUI.1) --%>
<!DOCTYPE html>
<html lang="<spring:message code='lingua.codice'/>">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title><spring:message code="prenotazioni.titolo"/></title>
</head>
<body>
<%@ include file="lingua.jspf" %>
<p><a href="<c:url value='/'/>"><spring:message code="prenotazioni.indietro"/></a></p>
<h1><spring:message code="prenotazioni.intestazione"/></h1>
<c:if test="${param.cancelled != null}"><p><spring:message code="prenotazioni.annullata"/></p></c:if>
<c:if test="${param.notCancelled != null}"><p><spring:message code="prenotazioni.nonAnnullabile"/></p></c:if>
<c:choose>
    <c:when test="${empty bookings}">
        <p><spring:message code="prenotazioni.nessuna"/></p>
    </c:when>
    <c:otherwise>
        <ul>
            <c:forEach var="prenotazione" items="${bookings}">
                <li>
                    <c:out value="${prenotazione.route}"/> - <c:out value="${prenotazione.time}"/><br>
                    <c:out value="${prenotazione.days}"/><br>
                    <strong><c:out value="${prenotazione.status}"/></strong>
                    <c:if test="${prenotazione.active}">
                        <form method="post" action="<c:url value='/prenotazioni/annulla'/>">
                            <input type="hidden" name="id" value="<c:out value='${prenotazione.id}'/>">
                            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
                            <button type="submit"><spring:message code="prenotazioni.annulla"/></button>
                        </form>
                    </c:if>
                </li>
            </c:forEach>
        </ul>
    </c:otherwise>
</c:choose>
</body>
</html>