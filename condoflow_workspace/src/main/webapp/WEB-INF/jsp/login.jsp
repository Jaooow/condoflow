<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="pt-BR" class="h-full bg-slate-50">
	<head>
	    <meta charset="UTF-8">
	    <meta name="viewport" content="width=device-width, initial-scale=1">
	    <title>CondoFlow - Entrar</title>
	    <link rel="stylesheet" href="<c:url value='/css/app.css'/>">
	</head>
	<body class="flex min-h-full items-center justify-center px-4 py-10 text-slate-800 antialiased">
		<div class="w-full max-w-sm">
		    <div class="mb-8 text-center">
		        <h1 class="text-3xl font-semibold tracking-tight text-slate-900">Condo<span class="text-indigo-600">Flow</span></h1>
		        <p class="mt-1 text-sm text-slate-500">Gestão condominial</p>
		    </div>
		
		    <div class="cartao">
		        <c:if test="${not empty erros.geral}">
		            <div class="alerta-erro" role="alert"><c:out value="${erros.geral}"/></div>
		        </c:if>
		
		        <%-- novalidate: a validação fica a cargo do servidor (LoginValidator) --%>
		        <form method="post" action="<c:url value='/login'/>" novalidate class="space-y-4">
		            <div>
		                <label for="email" class="rotulo">E-mail</label>
		                <input type="email" id="email" name="email" class="campo" autofocus value="<c:out value='${email}'/>">
		                <c:if test="${not empty erros.email}"><p class="campo-erro"><c:out value="${erros.email}"/></p></c:if>
		            </div>
		            <div>
		                <label for="senha" class="rotulo">Senha</label>
		                <input type="password" id="senha" name="senha" class="campo">
		                <c:if test="${not empty erros.senha}"><p class="campo-erro"><c:out value="${erros.senha}"/></p></c:if>
		            </div>
		            <label class="flex items-center gap-2 text-sm text-slate-600">
		                <input type="checkbox" name="lembrar" class="rounded border-slate-300" ${lembrar ? 'checked' : ''}>
		                Lembrar meu e-mail
		            </label>
		            <button type="submit" class="btn-primario w-full">Entrar</button>
		        </form>
		    </div>
		</div>
	</body>
</html>
