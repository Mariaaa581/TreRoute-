<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- Pagina di accesso: la form manda email e password a /login, dove le controlla Spring Security --%>
<!DOCTYPE html>
<html lang="it">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Accedi - Viavai</title>
</head>
<body>
<h1>Accedi a Viavai</h1>
<c:if test="${param.error != null}"><p>Email o password non corrette.</p></c:if>
<c:if test="${param.logout != null}"><p>Disconnessione effettuata.</p></c:if>
<c:if test="${param.registered != null}"><p>Registrazione completata: ora puoi accedere.</p></c:if>
<form method="post" action="<c:url value='/login'/>">
    <p><label>Email <input type="email" name="email" required></label></p>
    <p><label>Password <input type="password" name="password" required></label></p>
    <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
    <p><button type="submit">Accedi</button></p>
</form>
<p>Non hai un account? <a href="<c:url value='/registrazione'/>">Registrati</a></p>
</body>
</html>