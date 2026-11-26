<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="pt-BR">
	<head>
	    <meta charset="UTF-8">
	    <title>CondoFlow - Usuário</title>
	</head>
	<body>
	    <h1><c:out value="${usuario.id == 0 ? 'Novo usuário' : 'Editar usuário'}"/></h1>
	    <jsp:include page="/WEB-INF/jsp/layout/menu.jsp"/>
	
	    <c:if test="${not empty erros.geral}">
	        <p style="color: #b00020;"><c:out value="${erros.geral}"/></p>
	    </c:if>
	
	    <form method="post" action="<c:url value='/usuarios/salvar'/>" novalidate autocomplete="off">
	        <input type="hidden" name="id" value="${usuario.id}">
	        <p>
	            <label for="nome">Nome</label><br>
	            <input type="text" id="nome" name="nome" maxlength="100" value="<c:out value='${usuario.nome}'/>">
	            <c:if test="${not empty erros.nome}">
	                <br><small style="color: #b00020;"><c:out value="${erros.nome}"/></small>
	            </c:if>
	        </p>
	        <p>
	            <label for="email">E-mail</label><br>
	            <input type="email" id="email" name="email" maxlength="120" value="<c:out value='${usuario.email}'/>">
	            <c:if test="${not empty erros.email}">
	                <br><small style="color: #b00020;"><c:out value="${erros.email}"/></small>
	            </c:if>
	        </p>
	        <p>
	            <label for="perfil">Perfil</label><br>
	            <select id="perfil" name="perfil">
	                <option value="">Selecione...</option>
	                <c:forEach var="p" items="${perfis}">
	                    <option value="${p}" ${p == usuario.perfil ? 'selected' : ''}>
	                        <c:out value="${p.rotulo}"/>
	                    </option>
	                </c:forEach>
	            </select>
	            <c:if test="${not empty erros.perfil}">
	                <br><small style="color: #b00020;"><c:out value="${erros.perfil}"/></small>
	            </c:if>
	        </p>
	        <p>
	            <label for="senha">Senha</label>
	            <c:if test="${usuario.id != 0}"><small>(deixe em branco para manter a atual)</small></c:if>
	            <br>
	            <input type="password" id="senha" name="senha" maxlength="100" autocomplete="new-password">
	            <c:if test="${not empty erros.senha}">
	                <br><small style="color: #b00020;"><c:out value="${erros.senha}"/></small>
	            </c:if>
	        </p>
	        <p>
	            <label>
	                <input type="checkbox" name="ativo" ${usuario.ativo ? 'checked' : ''}>
	                Ativo (usuário inativo não consegue entrar)
	            </label>
	        </p>
	        <button type="submit">Salvar</button>
	        <a href="<c:url value='/usuarios'/>">Cancelar</a>
	    </form>
	</body>
</html>