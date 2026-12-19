<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titre" value="${module.code} — ${module.intitule}" scope="request"/>
<%@ include file="fragments/entete.jspf" %>

<div class="card">
    <p><strong>Filière :</strong> <c:out value="${module.filiere}"/></p>
    <p><strong>Semestre :</strong> S<c:out value="${module.semestre}"/></p>
    <p>
        <strong>Places restantes :</strong>
        <c:choose>
            <c:when test="${module.complet}">
                <span class="badge badge-danger">Complet</span>
            </c:when>
            <c:otherwise>
                <span class="badge badge-ok"><c:out value="${module.places}"/></span>
            </c:otherwise>
        </c:choose>
    </p>

    <c:if test="${not empty sessionScope.etudiant and not module.complet}">
        <form action="${pageContext.request.contextPath}/etudiant/panier" method="post" style="margin-top: 1rem;">
            <input type="hidden" name="action" value="ajouter"/>
            <input type="hidden" name="code" value="${module.code}"/>
            <button type="submit" class="btn btn-primary">Ajouter à mon panier</button>
        </form>
    </c:if>
</div>

<p style="margin-top: 1rem;">
    <a class="btn" href="${pageContext.request.contextPath}/modules">&laquo; Retour au catalogue</a>
</p>

<%@ include file="fragments/pied.jspf" %>