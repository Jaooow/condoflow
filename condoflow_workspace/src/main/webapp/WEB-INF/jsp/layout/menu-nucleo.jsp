<%-- Itens de menu do módulo Núcleo --%>
<c:if test="${sessionScope.usuarioLogado.perfil == 'SINDICO'}">
    <li><a href="<c:url value='/blocos'/>">Blocos</a></li>
    <li><a href="<c:url value='/unidades'/>">Unidades</a></li>
    <li><a href="<c:url value='/usuarios'/>">Usuários</a></li>
</c:if>