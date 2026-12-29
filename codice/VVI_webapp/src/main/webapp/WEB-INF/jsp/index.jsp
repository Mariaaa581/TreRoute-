<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%-- Pagina iniziale: mostra il nome preparato da HomeController. Chi ha fatto l'accesso vede la sua email e il
     pulsante per uscire, gli altri i collegamenti alla registrazione e all'accesso. I testi stanno in
     messages.properties (italiano) e messages_en.properties (inglese): la lingua la sceglie chi guarda (GUI.1) --%>
<!DOCTYPE html>
<html lang="<spring:message code='lingua.codice'/>">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Viavai</title>
</head>
<body>
<%@ include file="lingua.jspf" %>
<h1><spring:message code="home.benvenuto"/> <c:out value="${nome}"/></h1>
<c:choose>
    <c:when test="${not empty utente}">
        <p><spring:message code="home.accessoCome"/> <c:out value="${utente}"/>.</p>
				<p><a href="<c:url value='/notifiche'/>"><spring:message code="home.notifiche"/></a></p>
		<c:if test="${not conducente}">
			<p><a href="<c:url value='/prenotazioni'/>"><spring:message code="home.miePrenotazioni"/></a></p>
		</c:if>
        <c:if test="${conducente}">
            <p><a href="<c:url value='/veicoli'/>"><spring:message code="home.mieiVeicoli"/></a></p>
        </c:if>
        <form method="post" action="<c:url value='/logout'/>">
            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
            <button type="submit"><spring:message code="home.esci"/></button>
        </form>
    </c:when>
    <c:otherwise>
        <p>
            <a href="<c:url value='/registrazione'/>"><spring:message code="home.registrati"/></a>
            <spring:message code="home.oppure"/>
            <a href="<c:url value='/login'/>"><spring:message code="home.accedi"/></a>.
        </p>
    </c:otherwise>
</c:choose>
</body>
</html>