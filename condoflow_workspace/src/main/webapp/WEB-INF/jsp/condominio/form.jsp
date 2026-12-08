<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<jsp:include page="/WEB-INF/jsp/layout/topo.jsp"><jsp:param name="titulo" value="Condomínio"/></jsp:include>
<jsp:include page="/WEB-INF/jsp/layout/alertas.jsp"/>
<c:if test="${not empty erros.geral}"><div class="alerta-erro"><c:out value="${erros.geral}"/></div></c:if>
	<form method="post" action="<c:url value='/condominio/salvar'/>" novalidate class="cartao max-w-2xl space-y-4">
	    <div>
	        <label for="nome" class="rotulo">Nome</label>
	        <input type="text" id="nome" name="nome" maxlength="100" class="campo" value="<c:out value='${condominio.nome}'/>">
	        <c:if test="${not empty erros.nome}"><p class="campo-erro"><c:out value="${erros.nome}"/></p></c:if>
	    </div>
	    <div>
	        <label for="cnpj" class="rotulo">CNPJ</label>
	        <input type="text" id="cnpj" name="cnpj" maxlength="18" class="campo" placeholder="00.000.000/0000-00" value="<c:out value='${condominio.cnpj}'/>">
	        <c:if test="${not empty erros.cnpj}"><p class="campo-erro"><c:out value="${erros.cnpj}"/></p></c:if>
	    </div>
	    <div>
	        <label for="endereco" class="rotulo">Endereço</label>
	        <input type="text" id="endereco" name="endereco" maxlength="200" class="campo" value="<c:out value='${condominio.endereco}'/>">
	        <c:if test="${not empty erros.endereco}"><p class="campo-erro"><c:out value="${erros.endereco}"/></p></c:if>
	    </div>
	
	    <%-- Localização vinda da base do IBGE: Região -> UF -> Município (selects em cascata) --%>
	    <div class="grid gap-4 sm:grid-cols-3">
	        <div>
	            <label for="regiaoId" class="rotulo">Região</label>
	            <select id="regiaoId" name="regiaoId" class="campo">
	                <option value="0">Selecione...</option>
	                <c:forEach var="r" items="${regioes}">
	                    <option value="${r.id}" ${r.id == condominio.regiaoId ? 'selected' : ''}><c:out value="${r.nome}"/></option>
	                </c:forEach>
	            </select>
	        </div>
	        <div>
	            <label for="ufId" class="rotulo">UF</label>
	            <select id="ufId" name="ufId" class="campo">
	                <option value="0">Selecione...</option>
	                <c:forEach var="u" items="${ufs}">
	                    <option value="${u.id}" ${u.id == condominio.ufId ? 'selected' : ''}><c:out value="${u.sigla}"/> - <c:out value="${u.nome}"/></option>
	                </c:forEach>
	            </select>
	        </div>
	        <div>
	            <label for="municipioId" class="rotulo">Município</label>
	            <select id="municipioId" name="municipioId" class="campo">
	                <option value="0">Selecione...</option>
	                <c:forEach var="m" items="${municipios}">
	                    <option value="${m.id}" ${m.id == condominio.municipioId ? 'selected' : ''}><c:out value="${m.nome}"/></option>
	                </c:forEach>
	            </select>
	        </div>
	    </div>
	    <c:if test="${not empty erros.municipioId}"><p class="campo-erro"><c:out value="${erros.municipioId}"/></p></c:if>
	
	    <div class="flex gap-3">
	        <button type="submit" class="btn-primario">Salvar</button>
	        <a href="<c:url value='/painel'/>" class="btn-neutro">Cancelar</a>
	    </div>
	</form>
	
	<script>
	    // Selects em cascata: ao trocar a região carrega as UFs; ao trocar a UF carrega os municípios (API JSON do IBGE).
	    (function () {
	        var base = '<c:url value="/api/ibge"/>';
	        var regiao = document.getElementById('regiaoId');
	        var uf = document.getElementById('ufId');
	        var mun = document.getElementById('municipioId');
	
	        function preencher(select, itens, rotulo) {
	            select.innerHTML = '<option value="0">Selecione...</option>';
	            itens.forEach(function (i) {
	                var o = document.createElement('option');
	                o.value = i.id;
	                o.textContent = rotulo(i);
	                select.appendChild(o);
	            });
	        }
	        function buscar(url, select, rotulo) {
	            fetch(url).then(function (r) { return r.json(); }).then(function (d) { preencher(select, d, rotulo); });
	        }
	        regiao.addEventListener('change', function () {
	            preencher(mun, [], String);
	            preencher(uf, [], String);
	            if (regiao.value !== '0') buscar(base + '/ufs?regiao=' + regiao.value, uf, function (i) { return i.sigla + ' - ' + i.nome; });
	        });
	        uf.addEventListener('change', function () {
	            preencher(mun, [], String);
	            if (uf.value !== '0') buscar(base + '/municipios?uf=' + uf.value, mun, function (i) { return i.nome; });
	        });
	    })();
	</script>
<jsp:include page="/WEB-INF/jsp/layout/rodape.jsp"/>
