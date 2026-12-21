<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%-- Pagina di registrazione: la form manda i dati a /registrazione, dove li controlla RegistrationController,
     che prepara anche i messaggi di errore nella lingua scelta. I testi stanno in messages.properties
     (italiano) e messages_en.properties (inglese) (GUI.1) --%>
<!DOCTYPE html>
<html lang="<spring:message code='lingua.codice'/>">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title><spring:message code="registrazione.titolo"/></title>
</head>
<body>
<%@ include file="lingua.jspf" %>
<h1><spring:message code="registrazione.intestazione"/></h1>
<c:if test="${not empty errors}">
    <ul>
        <c:forEach var="errore" items="${errors}"><li><c:out value="${errore}"/></li></c:forEach>
    </ul>
</c:if>
<form method="post" action="<c:url value='/registrazione'/>">
    <p><label><spring:message code="registrazione.nome"/>
        <input type="text" name="firstName" value="<c:out value='${form.firstName}'/>" required>
    </label></p>
    <p><label><spring:message code="registrazione.cognome"/>
        <input type="text" name="lastName" value="<c:out value='${form.lastName}'/>" required>
    </label></p>
    <p><label><spring:message code="campo.email"/>
        <input type="email" name="email" value="<c:out value='${form.email}'/>" required>
    </label></p>
    <p><label><spring:message code="campo.password"/>
        <input type="password" name="password" minlength="8" maxlength="72" required>
    </label></p>
    <p><spring:message code="registrazione.ruolo"/>
        <label>
            <input type="radio" name="role" value="driver" ${form.role == 'driver' ? 'checked' : ''} required>
            <spring:message code="registrazione.conducente"/>
        </label>
        <label>
            <input type="radio" name="role" value="passenger" ${form.role == 'passenger' ? 'checked' : ''}>
            <spring:message code="registrazione.passeggero"/>
        </label>
    </p>
    <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
    <p><button type="submit"><spring:message code="registrazione.pulsante"/></button></p>
</form>
<p><spring:message code="registrazione.giaRegistrato"/>
    <a href="<c:url value='/login'/>"><spring:message code="registrazione.accedi"/></a></p>
</body>
</html>