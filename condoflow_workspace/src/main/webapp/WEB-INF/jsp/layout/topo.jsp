<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%-- Início do layout: <head>, barra lateral (menu) e cabeçalho. O título vem de <jsp:param name="titulo"> --%>
<fmt:setLocale value="pt_BR" scope="request"/>
<!DOCTYPE html>
<html lang="pt-BR" class="h-full bg-slate-50">
	<head>
	    <meta charset="UTF-8">
	    <meta name="viewport" content="width=device-width, initial-scale=1">
	    <title>CondoFlow - <c:out value="${param.titulo}"/></title>
	    <link rel="stylesheet" href="<c:url value='/css/app.css'/>">
	</head>
	<body class="min-h-full text-slate-800 antialiased">
	<div class="lg:flex">
	
	    <%-- Celular: menu recolhível (sem JavaScript) --%>
	    <header class="bg-slate-900 text-white lg:hidden">
	        <details>
	            <summary class="flex cursor-pointer items-center justify-between px-4 py-3">
	                <span class="text-lg font-semibold tracking-tight">Condo<span class="text-indigo-400">Flow</span></span>
	                <span class="text-sm text-slate-300">Menu</span>
	            </summary>
	            <div class="px-3 pb-4"><jsp:include page="/WEB-INF/jsp/layout/menu.jsp"/></div>
	        </details>
	    </header>
	
	    <%-- Computador: barra lateral fixa --%>
	    <aside class="hidden bg-slate-900 lg:sticky lg:top-0 lg:flex lg:h-screen lg:w-64 lg:shrink-0 lg:flex-col lg:overflow-y-auto">
	        <div class="px-6 py-6 text-xl font-semibold tracking-tight text-white">
	            Condo<span class="text-indigo-400">Flow</span>
	        </div>
	        <div class="flex-1 px-3 pb-6"><jsp:include page="/WEB-INF/jsp/layout/menu.jsp"/></div>
	        <div class="border-t border-slate-800 px-6 py-4 text-sm">
	            <p class="truncate font-medium text-white"><c:out value="${sessionScope.usuarioLogado.nome}"/></p>
	            <p class="mb-3 text-xs text-slate-400"><c:out value="${sessionScope.usuarioLogado.perfil.rotulo}"/></p>
	            <form method="post" action="<c:url value='/logout'/>">
	                <button type="submit" class="text-xs font-medium text-slate-300 hover:text-white">Sair</button>
	            </form>
	        </div>
	    </aside>
	
	    <div class="min-w-0 flex-1">
	        <main class="mx-auto max-w-6xl px-4 py-6 sm:px-6 lg:px-8 lg:py-10">
	            <h1 class="mb-6 text-2xl font-semibold tracking-tight text-slate-900"><c:out value="${param.titulo}"/></h1>
