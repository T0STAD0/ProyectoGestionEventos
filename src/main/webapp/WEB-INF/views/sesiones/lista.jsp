<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titulo" value="Sesiones"/>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>
<div class="page-head">
    <h1>Sesiones</h1>
    <div>
        <c:if test="${eventoId > 0}"><a class="btn btn-outline" href="${ctx}/sesiones">Ver todas</a></c:if>
        <c:if test="${sessionScope.usuario.admin}">
            <a class="btn" href="${ctx}/sesiones?accion=nuevo&eventoId=${eventoId}">+ Nueva sesión</a>
        </c:if>
    </div>
</div>

<div class="table-wrap">
<table>
    <thead>
        <tr><th>Sesión</th><th>Evento</th><th>Ponente</th><th>Horario</th><th>Sala</th><th>Cupo</th><th>Acciones</th></tr>
    </thead>
    <tbody>
    <c:forEach var="s" items="${sesiones}">
        <tr>
            <td data-label="Sesión"><strong><c:out value="${s.titulo}"/></strong></td>
            <td data-label="Evento"><c:out value="${s.evento.nombre}"/></td>
            <td data-label="Ponente"><c:out value="${s.ponente.nombre}"/></td>
            <td data-label="Horario">${s.inicioFormateado}<br><span class="muted">a ${s.finFormateado}</span></td>
            <td data-label="Sala"><c:out value="${s.sala}"/></td>
            <td data-label="Cupo">
                <span class="badge ${s.cupoDisponible == 0 ? 'badge-full' : ''}">${s.cupoActual} / ${s.cupoMaximo}</span>
            </td>
            <td data-label="Acciones" class="actions">
                <c:choose>
                    <c:when test="${sessionScope.usuario.admin}">
                        <a class="btn btn-sm" href="${ctx}/sesiones?accion=editar&id=${s.id}">Editar</a>
                        <form method="post" action="${ctx}/sesiones" class="inline"
                              onsubmit="return confirm('¿Eliminar la sesión y sus registros?');">
                            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                            <input type="hidden" name="accion" value="eliminar">
                            <input type="hidden" name="id" value="${s.id}">
                            <button type="submit" class="btn btn-sm btn-danger">Eliminar</button>
                        </form>
                    </c:when>
                    <c:when test="${inscritas.contains(s.id)}"><span class="badge badge-ok">Inscrito</span></c:when>
                    <c:when test="${s.cupoDisponible <= 0}"><span class="badge badge-full">Sin cupo</span></c:when>
                    <c:otherwise>
                        <form method="post" action="${ctx}/registros" class="inline">
                            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                            <input type="hidden" name="accion" value="inscribir">
                            <input type="hidden" name="sesionId" value="${s.id}">
                            <button type="submit" class="btn btn-sm">Inscribirme</button>
                        </form>
                    </c:otherwise>
                </c:choose>
            </td>
        </tr>
    </c:forEach>
    <c:if test="${empty sesiones}">
        <tr><td colspan="7" class="center muted">No hay sesiones registradas.</td></tr>
    </c:if>
    </tbody>
</table>
</div>
<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
