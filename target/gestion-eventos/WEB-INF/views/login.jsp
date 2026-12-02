<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titulo" value="Iniciar sesión"/>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>
<section class="card auth">
    <h1>Iniciar sesión</h1>
    <form method="post" action="${ctx}/login">
        <label for="email">Correo electrónico</label>
        <input type="email" id="email" name="email" value="<c:out value='${email}'/>" required autofocus>

        <label for="password">Contraseña</label>
        <input type="password" id="password" name="password" required>

        <button type="submit" class="btn btn-block">Entrar</button>
    </form>
    <p class="muted center">¿No tienes cuenta? <a href="${ctx}/registrarse">Regístrate como asistente</a></p>
</section>
<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
