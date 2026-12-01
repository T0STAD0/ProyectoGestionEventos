<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titulo" value="Panel"/>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>
<h1>Hola, <c:out value="${sessionScope.usuario.nombre}"/></h1>
<p class="muted">
    <c:choose>
        <c:when test="${sessionScope.usuario.admin}">Panel de administración de congresos, talleres y seminarios.</c:when>
        <c:otherwise>Explora los eventos, inscríbete en sesiones y consulta tu historial.</c:otherwise>
    </c:choose>
</p>

<div class="grid">
    <a class="stat" href="${ctx}/eventos"><span class="num">${totalEventos}</span><span>Eventos</span></a>
    <a class="stat" href="${ctx}/sesiones"><span class="num">${totalSesiones}</span><span>Sesiones</span></a>
    <c:choose>
        <c:when test="${sessionScope.usuario.admin}">
            <a class="stat" href="${ctx}/ponentes"><span class="num">${totalPonentes}</span><span>Ponentes</span></a>
        </c:when>
        <c:otherwise>
            <a class="stat" href="${ctx}/registros"><span class="num">${totalMisRegistros}</span><span>Mis registros</span></a>
        </c:otherwise>
    </c:choose>
</div>
<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
