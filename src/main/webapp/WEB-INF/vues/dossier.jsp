<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titre" value="Mon dossier étudiant" scope="request"/>
<%@ include file="fragments/entete.jspf" %>

<c:if test="${not empty flash}">
    <div class="alert alert-ok"><c:out value="${flash}"/></div>
</c:if>

<div class="card" style="margin-bottom: 1.5rem;">
    <p><strong>CNE :</strong> <c:out value="${etudiant.cne}"/></p>
    <p><strong>Nom complet :</strong> <c:out value="${etudiant.prenom} ${etudiant.nom}"/></p>
    <p><strong>Filière :</strong> <c:out value="${etudiant.filiere}"/></p>
    <p style="margin-top: 0.75rem; font-size: 0.9rem; color: #475569;">
        Panier : <strong>${nbPanier}</strong> module(s) |
        Étudiants connectés : <strong>${connectes}</strong> |
        Session expire après <strong>${pageContext.session.maxInactiveInterval} s</strong> d'inactivité
    </p>
</div>

<h2 style="font-size: 1.25rem; margin-bottom: 0.75rem; color: #1e3a5f;">
    Mes modules validés (${inscriptions.size()})
</h2>

<c:choose>
    <c:when test="${empty inscriptions}">
        <p>Vous n'êtes inscrit(e) à aucun module pour le moment.
            <a href="${pageContext.request.contextPath}/modules">Parcourir le catalogue</a>.
        </p>
    </c:when>
    <c:otherwise>
        <table>
            <thead>
            <tr>
                <th>Code</th>
                <th>Intitulé</th>
                <th>Filière</th>
                <th>Semestre</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach var="m" items="${inscriptions}">
                <tr>
                    <td><strong><c:out value="${m.code}"/></strong></td>
                    <td><c:out value="${m.intitule}"/></td>
                    <td><c:out value="${m.filiere}"/></td>
                    <td>S<c:out value="${m.semestre}"/></td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </c:otherwise>
</c:choose>

<%@ include file="fragments/pied.jspf" %>