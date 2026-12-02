<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titulo" value="Ponentes"/>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>
<div class="page-head">
    <h1>Ponentes</h1>
    <a class="btn" href="${ctx}/ponentes?accion=nuevo">+ Nuevo ponente</a>
</div>

<div class="table-wrap">
<table>
    <thead>
        <tr><th>Nombre</th><th>Correo</th><th>Institución</th><th>Acciones</th></tr>
    </thead>
    <tbody>
    <c:forEach var="p" items="${ponentes}">
        <tr>
            <td data-label="Nombre"><strong><c:out value="${p.nombre}"/></strong></td>
            <td data-label="Correo"><c:out value="${p.email}"/></td>
            <td data-label="Institución"><c:out value="${p.institucion}"/></td>
            <td data-label="Acciones" class="actions">
                <a class="btn btn-sm" href="${ctx}/ponentes?accion=editar&id=${p.id}">Editar</a>
                <form method="post" action="${ctx}/ponentes" class="inline"
                      onsubmit="return confirm('¿Eliminar este ponente?');">
                    <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                    <input type="hidden" name="accion" value="eliminar">
                    <input type="hidden" name="id" value="${p.id}">
                    <button type="submit" class="btn btn-sm btn-danger">Eliminar</button>
                </form>
            </td>
        </tr>
    </c:forEach>
    <c:if test="${empty ponentes}">
        <tr><td colspan="4" class="center muted">No hay ponentes registrados.</td></tr>
    </c:if>
    </tbody>
</table>
</div>
<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
