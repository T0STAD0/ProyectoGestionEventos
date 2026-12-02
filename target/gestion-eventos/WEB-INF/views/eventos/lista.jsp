<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titulo" value="Eventos"/>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>
<div class="page-head">
    <h1>Eventos</h1>
    <c:if test="${sessionScope.usuario.admin}">
        <a class="btn" href="${ctx}/eventos?accion=nuevo">+ Nuevo evento</a>
    </c:if>
</div>

<div class="table-wrap">
<table>
    <thead>
        <tr><th>Nombre</th><th>Tipo</th><th>Fechas</th><th>Lugar</th><th>Acciones</th></tr>
    </thead>
    <tbody>
    <c:forEach var="e" items="${eventos}">
        <tr>
            <td data-label="Nombre"><strong><c:out value="${e.nombre}"/></strong>
                <c:if test="${not empty e.descripcion}"><br><span class="muted"><c:out value="${e.descripcion}"/></span></c:if></td>
            <td data-label="Tipo"><span class="badge">${e.tipo}</span></td>
            <td data-label="Fechas">${e.fechaInicio} → ${e.fechaFin}</td>
            <td data-label="Lugar"><c:out value="${e.lugar}"/></td>
            <td data-label="Acciones" class="actions">
                <a class="btn btn-sm btn-outline" href="${ctx}/sesiones?eventoId=${e.id}">Ver sesiones</a>
                <c:if test="${sessionScope.usuario.admin}">
                    <a class="btn btn-sm" href="${ctx}/eventos?accion=editar&id=${e.id}">Editar</a>
                    <form method="post" action="${ctx}/eventos" class="inline"
                          onsubmit="return confirm('¿Eliminar el evento y todas sus sesiones y registros?');">
                        <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                        <input type="hidden" name="accion" value="eliminar">
                        <input type="hidden" name="id" value="${e.id}">
                        <button type="submit" class="btn btn-sm btn-danger">Eliminar</button>
                    </form>
                </c:if>
            </td>
        </tr>
    </c:forEach>
    <c:if test="${empty eventos}">
        <tr><td colspan="5" class="center muted">No hay eventos registrados.</td></tr>
    </c:if>
    </tbody>
</table>
</div>
<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
