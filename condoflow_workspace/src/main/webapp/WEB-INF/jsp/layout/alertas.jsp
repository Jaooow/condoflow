<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- Mensagens de sucesso e de erro (vindas da sessão pelo padrão PRG) --%>
<c:if test="${not empty aviso}">
    <div class="alerta-ok" role="status"><c:out value="${aviso}"/></div>
</c:if>
<c:if test="${not empty erro}">
    <div class="alerta-erro" role="alert"><c:out value="${erro}"/></div>
</c:if>
