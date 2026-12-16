<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- Pagina di registrazione: la form manda i dati a /registrazione, dove li controlla RegistrationController --%>
<!DOCTYPE html>
<html lang="it">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Registrati - Viavai</title>
</head>
<body>
<h1>Registrati a Viavai</h1>
<c:if test="${not empty errors}">
    <ul>
        <c:forEach var="errore" items="${errors}"><li><c:out value="${errore}"/></li></c:forEach>
    </ul>
</c:if>
<form method="post" action="<c:url value='/registrazione'/>">
    <p><label>Nome
        <input type="text" name="firstName" value="<c:out value='${form.firstName}'/>" required>
    </label></p>
    <p><label>Cognome
        <input type="text" name="lastName" value="<c:out value='${form.lastName}'/>" required>
    </label></p>
    <p><label>Email
        <input type="email" name="email" value="<c:out value='${form.email}'/>" required>
    </label></p>
    <p><label>Password
        <input type="password" name="password" minlength="8" maxlength="72" required>
    </label></p>
    <p>Ruolo:
        <label>
            <input type="radio" name="role" value="driver" ${form.role == 'driver' ? 'checked' : ''} required>
            Conducente
        </label>
        <label>
            <input type="radio" name="role" value="passenger" ${form.role == 'passenger' ? 'checked' : ''}>
            Passeggero
        </label>
    </p>
    <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
    <p><button type="submit">Registrati</button></p>
</form>
<p>Hai già un account? <a href="<c:url value='/login'/>">Accedi</a></p>
</body>
</html>