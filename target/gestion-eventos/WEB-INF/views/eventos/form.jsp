<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titulo" value="${evento.id == 0 ? 'Nuevo evento' : 'Editar evento'}"/>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>
<section class="card">
    <h1><c:out value="${titulo}"/></h1>
    <form method="post" action="${ctx}/eventos">
        <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
        <input type="hidden" name="accion" value="guardar">
        <input type="hidden" name="id" value="${evento.id}">

        <label for="nombre">Nombre</label>
        <input type="text" id="nombre" name="nombre" maxlength="150" value="<c:out value='${evento.nombre}'/>" required>

        <label for="tipo">Tipo</label>
        <select id="tipo" name="tipo" required>
            <option value="">— Selecciona —</option>
            <c:forEach var="t" items="${tipos}">
                <option value="${t}" ${evento.tipo == t ? 'selected' : ''}>${t}</option>
            </c:forEach>
        </select>

        <div class="row">
            <div>
                <label for="fechaInicio">Fecha de inicio</label>
                <input type="date" id="fechaInicio" name="fechaInicio" value="${evento.fechaInicio}" required>
            </div>
            <div>
                <label for="fechaFin">Fecha de fin</label>
                <input type="date" id="fechaFin" name="fechaFin" value="${evento.fechaFin}" required>
            </div>
        </div>

        <label for="lugar">Lugar</label>
        <input type="text" id="lugar" name="lugar" maxlength="150" value="<c:out value='${evento.lugar}'/>" required>

        <label for="descripcion">Descripción</label>
        <textarea id="descripcion" name="descripcion" rows="4"><c:out value="${evento.descripcion}"/></textarea>

        <div class="form-actions">
            <button type="submit" class="btn">Guardar</button>
            <a class="btn btn-outline" href="${ctx}/eventos">Cancelar</a>
        </div>
    </form>
</section>
<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
