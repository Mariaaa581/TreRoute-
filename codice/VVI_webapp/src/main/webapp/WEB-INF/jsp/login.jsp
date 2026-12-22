<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%-- Pagina di accesso: la form manda email e password a /login, dove le controlla Spring Security.
     I testi stanno in messages.properties (italiano) e messages_en.properties (inglese) (GUI.1) --%>
<!DOCTYPE html>
<html lang="<spring:message code='lingua.codice'/>">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title><spring:message code="login.titolo"/></title>
</head>
<body>
<%@ include file="lingua.jspf" %>
<h1><spring:message code="login.intestazione"/></h1>
<c:if test="${param.error != null}"><p><spring:message code="login.errore"/></p></c:if>
<c:if test="${param.logout != null}"><p><spring:message code="login.disconnesso"/></p></c:if>
<c:if test="${param.registered != null}"><p><spring:message code="login.registrato"/></p></c:if>
<form method="post" action="<c:url value='/login'/>">
    <p><label><spring:message code="campo.email"/> <input type="email" name="email" required></label></p>
    <p><label><spring:message code="campo.password"/> <input type="password" name="password" required></label></p>
    <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
    <p><button type="submit"><spring:message code="login.pulsante"/></button></p>
</form>
<p><spring:message code="login.senzaAccount"/>
    <a href="<c:url value='/registrazione'/>"><spring:message code="login.registrati"/></a></p>
</body>
</html>