<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="pt-BR">
	<head>
	    <meta charset="UTF-8">
	    <title>CondoFlow - Bloco</title>
	</head>
	<body>
	    <h1><c:out value="${bloco.id == 0 ? 'Novo bloco' : 'Editar bloco'}"/></h1>
	    <jsp:include page="/WEB-INF/jsp/layout/menu.jsp"/>
	
	    <c:if test="${not empty erros.geral}">
	        <p style="color: #b00020;"><c:out value="${erros.geral}"/></p>
	    </c:if>
	
	    <form method="post" action="<c:url value='/blocos/salvar'/>" novalidate>
	        <input type="hidden" name="id" value="${bloco.id}">
	        <p>
	            <label for="nome">Nome</label><br>
	            <input type="text" id="nome" name="nome" maxlength="50" value="<c:out value='${bloco.nome}'/>">
	            <c:if test="${not empty erros.nome}">
	                <br><small style="color: #b00020;"><c:out value="${erros.nome}"/></small>
	            </c:if>
	        </p>
	        <button type="submit">Salvar</button>
	        <a href="<c:url value='/blocos'/>">Cancelar</a>
	    </form>
	</body>
</html>