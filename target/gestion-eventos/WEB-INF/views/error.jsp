<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titulo" value="Error"/>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>
<section class="card auth center">
    <h1>Error ${pageContext.errorData.statusCode}</h1>
    <p>
        <c:choose>
            <c:when test="${pageContext.errorData.statusCode == 403}">No tienes permiso para acceder a este recurso.</c:when>
            <c:when test="${pageContext.errorData.statusCode == 404}">La página solicitada no existe.</c:when>
            <c:otherwise>Ocurrió un error inesperado. Intenta de nuevo más tarde.</c:otherwise>
        </c:choose>
    </p>
    <a class="btn" href="${ctx}/dashboard">Volver al inicio</a>
</section>
<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
