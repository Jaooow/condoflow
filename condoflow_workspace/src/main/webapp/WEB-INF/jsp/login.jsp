<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="pt-BR">
	<head>
	    <meta charset="UTF-8">
	    <title>CondoFlow - Entrar</title>
	</head>
	<body>
	    <h1>CondoFlow</h1>
	    <p>Gestão condominial</p>
	
	    <c:if test="${not empty erros.geral}">
	        <p style="color: #b00020;"><c:out value="${erros.geral}"/></p>
	    </c:if>
	
	    <%-- novalidate: a validação fica a cargo do servidor (LoginValidator) --%>
	    <form method="post" action="<c:url value='/login'/>" novalidate>
	        <p>
	            <label for="email">E-mail</label><br>
	            <input type="email" id="email" name="email" value="<c:out value='${email}'/>">
	            <c:if test="${not empty erros.email}">
	                <br><small style="color: #b00020;"><c:out value="${erros.email}"/></small>
	            </c:if>
	        </p>
	        <p>
	            <label for="senha">Senha</label><br>
	            <input type="password" id="senha" name="senha">
	            <c:if test="${not empty erros.senha}">
	                <br><small style="color: #b00020;"><c:out value="${erros.senha}"/></small>
	            </c:if>
	        </p>
            <p>
	            <label>
	                <input type="checkbox" name="lembrar" ${lembrar ? 'checked' : ''}>
                	Lembrar meu e-mail
	            </label>
        	</p>
	        <button type="submit">Entrar</button>
	    </form>
	</body>
</html>