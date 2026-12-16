<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- Pagina iniziale: mostra il nome preparato da HomeController. Chi ha fatto l'accesso vede la sua email e il
     pulsante per uscire, gli altri i collegamenti alla registrazione e all'accesso --%>
<!DOCTYPE html>
<html lang="it">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Viavai</title>
</head>
<body>
<h1>Benvenuto in <c:out value="${nome}"/></h1>
<c:choose>
    <c:when test="${not empty utente}">
        <p>Hai fatto l'accesso come <c:out value="${utente}"/>.</p>
        <form method="post" action="<c:url value='/logout'/>">
            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
            <button type="submit">Esci</button>
        </form>
    </c:when>
    <c:otherwise>
        <p>
            <a href="<c:url value='/registrazione'/>">Registrati</a> oppure
            <a href="<c:url value='/login'/>">accedi</a>.
        </p>
    </c:otherwise>
</c:choose>
</body>
</html>