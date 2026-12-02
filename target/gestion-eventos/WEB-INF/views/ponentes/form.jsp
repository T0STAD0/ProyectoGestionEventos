<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titulo" value="${ponente.id == 0 ? 'Nuevo ponente' : 'Editar ponente'}"/>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>
<section class="card">
    <h1><c:out value="${titulo}"/></h1>
    <form method="post" action="${ctx}/ponentes">
        <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
        <input type="hidden" name="accion" value="guardar">
        <input type="hidden" name="id" value="${ponente.id}">

        <label for="nombre">Nombre</label>
        <input type="text" id="nombre" name="nombre" maxlength="120" value="<c:out value='${ponente.nombre}'/>" required>

        <label for="email">Correo electrónico</label>
        <input type="email" id="email" name="email" maxlength="120" value="<c:out value='${ponente.email}'/>" required>

        <label for="institucion">Institución</label>
        <input type="text" id="institucion" name="institucion" maxlength="150" value="<c:out value='${ponente.institucion}'/>" required>

        <label for="biografia">Biografía</label>
        <textarea id="biografia" name="biografia" rows="5"><c:out value="${ponente.biografia}"/></textarea>

        <div class="form-actions">
            <button type="submit" class="btn">Guardar</button>
            <a class="btn btn-outline" href="${ctx}/ponentes">Cancelar</a>
        </div>
    </form>
</section>
<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
