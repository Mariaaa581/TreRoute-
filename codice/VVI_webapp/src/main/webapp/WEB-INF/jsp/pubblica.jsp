<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%-- Pagina «Pubblica un passaggio» del conducente (FUN.5). I dati li controlla RideController. Le zone si
     scelgono da un elenco (GUI.4) e accanto al prezzo c'è il massimo consentito (GUI.5) --%>
<!DOCTYPE html>
<html lang="<spring:message code='lingua.codice'/>">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title><spring:message code="passaggio.titolo"/></title>
</head>
<body>
<%@ include file="lingua.jspf" %>
<p><a href="<c:url value='/'/>"><spring:message code="passaggio.indietro"/></a></p>
<h1><spring:message code="passaggio.intestazione"/></h1>
<c:if test="${not empty errors}">
    <ul>
        <c:forEach var="errore" items="${errors}"><li><c:out value="${errore}"/></li></c:forEach>
    </ul>
</c:if>
<c:if test="${empty vehicles}">
    <p><spring:message code="passaggio.senzaVeicolo"/>
        <a href="<c:url value='/veicoli'/>"><spring:message code="home.mieiVeicoli"/></a></p>
</c:if>
<form method="post" action="<c:url value='/passaggi/nuovo'/>">
    <p><label><spring:message code="passaggio.veicolo"/>
        <select name="vehicle">
            <c:forEach var="veicolo" items="${vehicles}">
                <option value="${veicolo.value}" ${form.vehicle == veicolo.value ? 'selected' : ''}><c:out value="${veicolo.label}"/></option>
            </c:forEach>
        </select>
    </label></p>
    <p><label><spring:message code="passaggio.da"/>
        <select name="from" id="from" required>
            <option value="">-</option>
            <c:forEach var="zona" items="${zones}">
                <option ${form.from == zona.name ? 'selected' : ''}><c:out value="${zona.name}"/></option>
            </c:forEach>
        </select>
    </label></p>
    <p><label><spring:message code="passaggio.a"/>
        <select name="to" id="to" required>
            <option value="">-</option>
            <c:forEach var="zona" items="${zones}">
                <option ${form.to == zona.name ? 'selected' : ''}><c:out value="${zona.name}"/></option>
            </c:forEach>
        </select>
    </label></p>
    <p><label><spring:message code="passaggio.orario"/>
        <input type="time" name="time" value="<c:out value='${form.time}'/>" required>
    </label></p>
    <p><spring:message code="passaggio.giorni"/>:<br>
        <c:forEach var="giorno" items="${days}">
            <label><input type="checkbox" name="days" value="${giorno.value}" ${giorno.checked ? 'checked' : ''} style="width: auto">
                <c:out value="${giorno.label}"/></label><br>
        </c:forEach>
    </p>
    <p><label><spring:message code="passaggio.posti"/>
        <input type="number" name="seats" id="seats" value="<c:out value='${form.seats}'/>" min="1" max="8" required>
    </label></p>
    <p><label><spring:message code="passaggio.prezzo"/>
        <input type="number" name="price" value="<c:out value='${form.price}'/>" min="0" step="0.01" required>
    </label><br>
        <spring:message code="passaggio.massimo"/>: <strong id="max"><c:out value="${empty max ? '-' : max}"/></strong> &euro;</p>
    <p><label><spring:message code="passaggio.ritrovo"/>
        <input type="text" name="meetingPoint" value="<c:out value='${form.meetingPoint}'/>" maxlength="200">
    </label></p>
    <p><label><spring:message code="passaggio.note"/>
        <input type="text" name="notes" value="<c:out value='${form.notes}'/>" maxlength="200">
    </label></p>
    <p><label><spring:message code="passaggio.pedaggi"/>
        <input type="text" name="tolls" value="<c:out value='${form.tolls}'/>" maxlength="200">
    </label></p>
    <p><label><spring:message code="passaggio.bagagli"/>
        <input type="text" name="luggage" value="<c:out value='${form.luggage}'/>" maxlength="200">
    </label></p>
    <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
    <p><button type="submit"><spring:message code="passaggio.pulsante"/></button></p>
</form>
<script>
    // il prezzo massimo si aggiorna quando si scelgono le zone o i posti (GUI.5)
    var fields = ['from', 'to', 'seats'].map(function (id) { return document.getElementById(id); });
    function updateMaxPrice() {
        var query = new URLSearchParams({ from: fields[0].value, to: fields[1].value, seats: fields[2].value });
        fetch("<c:url value='/passaggi/nuovo/massimo'/>?" + query)
            .then(function (response) { return response.ok ? response.text() : ''; })
            .then(function (max) { document.getElementById('max').textContent = max || '-'; });
    }
    fields.forEach(function (field) { field.addEventListener('input', updateMaxPrice); });
    updateMaxPrice();
</script>
</body>
</html>