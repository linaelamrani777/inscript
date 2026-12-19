<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titre" value="Nouveau module" scope="request"/>
<%@ include file="fragments/entete.jspf" %>

<c:if test="${not empty erreur}">
    <div class="alert alert-danger"><c:out value="${erreur}"/></div>
</c:if>

<form action="${pageContext.request.contextPath}/admin/modules/nouveau" method="post" class="form-card">
    <label>
        Code du module (ex: M299)
        <input type="text" name="code" value="<c:out value='${param.code}'/>" required placeholder="M299"/>
    </label>

    <label>
        Intitulé
        <input type="text" name="intitule" value="<c:out value='${param.intitule}'/>" required placeholder="Ex: Cloud Computing"/>
    </label>

    <label>
        Filière
        <select name="filiere" required>
            <option value="GI" ${param.filiere == 'GI' ? 'selected' : ''}>GI</option>
            <option value="IID" ${param.filiere == 'IID' ? 'selected' : ''}>IID</option>
            <option value="IRIC" ${param.filiere == 'IRIC' ? 'selected' : ''}>IRIC</option>
            <option value="MGSI" ${param.filiere == 'MGSI' ? 'selected' : ''}>MGSI</option>
        </select>
    </label>

    <label>
        Semestre (1 à 6)
        <input type="number" name="semestre" min="1" max="6" value="${empty param.semestre ? 4 : param.semestre}" required/>
    </label>

    <label>
        Nombre de places
        <input type="number" name="places" min="0" value="${empty param.places ? 30 : param.places}" required/>
    </label>

    <div class="toolbar" style="margin-top: 1.25rem; margin-bottom: 0;">
        <button type="submit" class="btn btn-primary">Créer le module</button>
        <a class="btn" href="${pageContext.request.contextPath}/admin/inscrits">Annuler</a>
    </div>
</form>

<%@ include file="fragments/pied.jspf" %>