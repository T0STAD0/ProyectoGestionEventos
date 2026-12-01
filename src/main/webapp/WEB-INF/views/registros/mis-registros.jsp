<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titulo" value="Mis registros"/>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>
<div class="page-head">
    <h1>Mis registros</h1>
    <a class="btn" href="${ctx}/sesiones">Buscar sesiones</a>
</div>

<div class="table-wrap">
<table>
    <thead>
        <tr><th>Sesión</th><th>Evento</th><th>Ponente</th><th>Horario</th><th>Sala</th><th>Registrado</th><th>Acciones</th></tr>
    </thead>
    <tbody>
    <c:forEach var="r" items="${registros}">
        <tr>
            <td data-label="Sesión"><strong><c:out value="${r.sesion.titulo}"/></strong></td>
            <td data-label="Evento"><c:out value="${r.sesion.evento.nombre}"/></td>
            <td data-label="Ponente"><c:out value="${r.sesion.ponente.nombre}"/></td>
            <td data-label="Horario">${r.sesion.inicioFormateado}<br><span class="muted">a ${r.sesion.finFormateado}</span></td>
            <td data-label="Sala"><c:out value="${r.sesion.sala}"/></td>
            <td data-label="Registrado">${r.fechaRegistroFormateada}</td>
            <td data-label="Acciones" class="actions">
                <form method="post" action="${ctx}/registros" class="inline"
                      onsubmit="return confirm('¿Cancelar tu registro en esta sesión?');">
                    <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                    <input type="hidden" name="accion" value="cancelar">
                    <input type="hidden" name="registroId" value="${r.id}">
                    <button type="submit" class="btn btn-sm btn-danger">Cancelar registro</button>
                </form>
            </td>
        </tr>
    </c:forEach>
    <c:if test="${empty registros}">
        <tr><td colspan="7" class="center muted">Aún no te has inscrito en ninguna sesión.</td></tr>
    </c:if>
    </tbody>
</table>
</div>
<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
