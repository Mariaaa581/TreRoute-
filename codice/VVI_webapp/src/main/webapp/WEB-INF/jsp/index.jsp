<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- Pagina iniziale: mostra il nome preparato da HomeController --%>
<!DOCTYPE html>
<html lang="it">
<head><meta charset="UTF-8"><title>Viavai</title></head>
<body><h1>Benvenuto in <c:out value="${nome}"/></h1></body>
</html>