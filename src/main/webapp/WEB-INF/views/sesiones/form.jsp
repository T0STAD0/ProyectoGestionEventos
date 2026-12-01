<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titulo" value="${sesion.id == 0 ? 'Nueva sesión' : 'Editar sesión'}"/>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>
<section class="card">
    <h1><c:out value="${titulo}"/></h1>
    <form method="post" action="${ctx}/sesiones">
        <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
        <input type="hidden" name="accion" value="guardar">
        <input type="hidden" name="id" value="${sesion.id}">

        <label for="titulo">Título</label>
        <input type="text" id="titulo" name="titulo" maxlength="200" value="<c:out value='${sesion.titulo}'/>" required>

        <div class="row">
            <div>
                <label for="eventoId">Evento</label>
                <select id="eventoId" name="eventoId" required>
                    <option value="">— Selecciona —</option>
                    <c:forEach var="e" items="${eventos}">
                        <option value="${e.id}" ${sesion.eventoId == e.id ? 'selected' : ''}><c:out value="${e.nombre}"/></option>
                    </c:forEach>
                </select>
            </div>
            <div>
                <label for="ponenteId">Ponente</label>
                <select id="ponenteId" name="ponenteId" required>
                    <option value="">— Selecciona —</option>
                    <c:forEach var="p" items="${ponentes}">
                        <option value="${p.id}" ${sesion.ponenteId == p.id ? 'selected' : ''}><c:out value="${p.nombre}"/></option>
                    </c:forEach>
                </select>
            </div>
        </div>

        <div class="row">
            <div>
                <label for="inicio">Inicio</label>
                <input type="datetime-local" id="inicio" name="inicio" value="${sesion.inicioInput}" required>
            </div>
            <div>
                <label for="fin">Fin</label>
                <input type="datetime-local" id="fin" name="fin" value="${sesion.finInput}" required>
            </div>
        </div>

        <div class="row">
            <div>
                <label for="sala">Sala</label>
                <input type="text" id="sala" name="sala" maxlength="80" value="<c:out value='${sesion.sala}'/>" required>
            </div>
            <div>
                <label for="cupoMaximo">Cupo máximo</label>
                <input type="number" id="cupoMaximo" name="cupoMaximo" min="1"
                       value="${sesion.cupoMaximo > 0 ? sesion.cupoMaximo : ''}" required>
            </div>
        </div>

        <div class="form-actions">
            <button type="submit" class="btn">Guardar</button>
            <a class="btn btn-outline" href="${ctx}/sesiones">Cancelar</a>
        </div>
    </form>
</section>
<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
