<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%-- Pagina «Richieste» del conducente (FUN.11 e GUI.10): le richieste in attesa per i suoi passaggi, con i
     pulsanti Accetta e Rifiuta. L'elenco lo prepara RequestController. I testi stanno in messages.properties
     (italiano) e messages_en.properties (inglese) (GUI.1) --%>
<!DOCTYPE html>
<html lang="<spring:message code='lingua.codice'/>">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title><spring:message code="richieste.titolo"/></title>
</head>
<body>
<%@ include file="lingua.jspf" %>
<p><a href="<c:url value='/'/>"><spring:message code="richieste.indietro"/></a></p>
<h1><spring:message code="richieste.intestazione"/></h1>
<c:if test="${param.accepted != null}"><p><spring:message code="richieste.accettata"/></p></c:if>
<c:if test="${param.rejected != null}"><p><spring:message code="richieste.rifiutata"/></p></c:if>
<c:if test="${param.full != null}"><p><spring:message code="richieste.postiFiniti"/></p></c:if>
<c:if test="${param.notPending != null}"><p><spring:message code="richieste.nonPiuInAttesa"/></p></c:if>
<c:choose>
    <c:when test="${empty requests}">
        <p><spring:message code="richieste.nessuna"/></p>
    </c:when>
    <c:otherwise>
        <ul>
            <c:forEach var="richiesta" items="${requests}">
                <li>
                    <c:out value="${richiesta.route}"/> - <c:out value="${richiesta.time}"/><br>
                    <c:out value="${richiesta.days}"/><br>
                    <spring:message code="richieste.passeggero"/> <c:out value="${richiesta.passenger}"/><br>
                    <spring:message code="richieste.postiLiberi"/> <c:out value="${richiesta.freeSeats}"/>
                    <form method="post" action="<c:url value='/richieste/accetta'/>">
                        <input type="hidden" name="id" value="<c:out value='${richiesta.id}'/>">
                        <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
                        <button type="submit"><spring:message code="richieste.accetta"/></button>
                    </form>
                    <form method="post" action="<c:url value='/richieste/rifiuta'/>">
                        <input type="hidden" name="id" value="<c:out value='${richiesta.id}'/>">
                        <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
                        <button type="submit"><spring:message code="richieste.rifiuta"/></button>
                    </form>
                </li>
            </c:forEach>
        </ul>
    </c:otherwise>
</c:choose>
</body>
</html>