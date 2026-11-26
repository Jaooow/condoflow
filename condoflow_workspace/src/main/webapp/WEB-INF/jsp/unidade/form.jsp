<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="pt-BR">
	<head>
	    <meta charset="UTF-8">
	    <title>CondoFlow - Unidade</title>
	</head>
	<body>
	    <h1><c:out value="${unidade.id == 0 ? 'Nova unidade' : 'Editar unidade'}"/></h1>
	    <jsp:include page="/WEB-INF/jsp/layout/menu.jsp"/>
	
	    <c:if test="${not empty erros.geral}">
	        <p style="color: #b00020;"><c:out value="${erros.geral}"/></p>
	    </c:if>
	
	    <c:choose>
	        <c:when test="${empty blocos}">
	            <p>Cadastre um bloco antes de criar unidades.</p>
	            <p><a href="<c:url value='/blocos/novo'/>">Novo bloco</a></p>
	        </c:when>
	        <c:otherwise>
	            <form method="post" action="<c:url value='/unidades/salvar'/>" novalidate>
	                <input type="hidden" name="id" value="${unidade.id}">
	                <p>
	                    <label for="blocoId">Bloco</label><br>
	                    <select id="blocoId" name="blocoId">
	                        <option value="0">Selecione...</option>
	                        <c:forEach var="b" items="${blocos}">
	                            <option value="${b.id}" ${b.id == unidade.blocoId ? 'selected' : ''}>
	                                <c:out value="${b.nome}"/>
	                            </option>
	                        </c:forEach>
	                    </select>
	                    <c:if test="${not empty erros.blocoId}">
	                        <br><small style="color: #b00020;"><c:out value="${erros.blocoId}"/></small>
	                    </c:if>
	                </p>
	                <p>
	                    <label for="numero">Número</label><br>
	                    <input type="text" id="numero" name="numero" maxlength="10" value="<c:out value='${unidade.numero}'/>">
	                    <c:if test="${not empty erros.numero}">
	                        <br><small style="color: #b00020;"><c:out value="${erros.numero}"/></small>
	                    </c:if>
	                </p>
	                <button type="submit">Salvar</button>
	                <a href="<c:url value='/unidades'/>">Cancelar</a>
	            </form>
	        </c:otherwise>
	    </c:choose>
	</body>
</html>