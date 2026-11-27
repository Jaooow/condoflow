<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="pt-BR">
	<head>
	    <meta charset="UTF-8">
	    <title>CondoFlow - Painel</title>
	</head>
	<body>
	    <h1>Painel</h1>
	    <jsp:include page="/WEB-INF/jsp/layout/menu.jsp"/>
	
	    <p>
	        Olá, <c:out value="${sessionScope.usuarioLogado.nome}"/>
	        (<c:out value="${sessionScope.usuarioLogado.perfil.rotulo}"/>)
	    </p>
	
	    <p>Usuários online: <strong><c:out value="${totalOnline}"/></strong></p>
	    <c:if test="${not empty nomesOnline}">
	        <ul>
	            <c:forEach var="nome" items="${nomesOnline}">
	                <li><c:out value="${nome}"/></li>
	            </c:forEach>
	        </ul>
	    </c:if>
	
	    <form method="post" action="<c:url value='/logout'/>">
	        <button type="submit">Sair</button>
	    </form>
	</body>
</html>