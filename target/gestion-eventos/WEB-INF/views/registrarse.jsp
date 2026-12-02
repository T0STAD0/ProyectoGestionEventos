<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titulo" value="Crear cuenta"/>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>
<section class="card auth">
    <h1>Crear cuenta de asistente</h1>
    <form method="post" action="${ctx}/registrarse">
        <label for="nombre">Nombre completo</label>
        <input type="text" id="nombre" name="nombre" maxlength="100" value="<c:out value='${nombre}'/>" required autofocus>

        <label for="email">Correo electrónico</label>
        <input type="email" id="email" name="email" maxlength="120" value="<c:out value='${email}'/>" required>

        <label for="password">Contraseña (mínimo 8 caracteres)</label>
        <input type="password" id="password" name="password" minlength="8" required>

        <button type="submit" class="btn btn-block">Crear cuenta</button>
    </form>
    <p class="muted center"><a href="${ctx}/login">Volver a iniciar sesión</a></p>
</section>
<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
