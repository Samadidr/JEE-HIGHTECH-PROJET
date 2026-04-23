<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="header.jspf" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<div class="container">
  <div class="d-flex justify-content-between align-items-center mb-4">
    <div>
      <p class="text-muted small text-uppercase fw-semibold mb-1">Administration</p>
      <h2 class="fw-semibold mb-0">Gestion des emprunts</h2>
    </div>
  </div>

  <div class="card border-0 shadow-sm rounded-3 overflow-hidden">
    <div class="card-header bg-light border-bottom py-3">
      <i class="bi bi-list-check text-muted me-2"></i>
      <span class="fw-medium text-secondary">Historique des emprunts</span>
    </div>
    <table class="table table-hover mb-0">
      <thead class="table-light">
        <tr>
          <th class="text-muted small text-uppercase px-4" style="width:60px">ID</th>
          <th class="text-muted small text-uppercase">Utilisateur</th>
          <th class="text-muted small text-uppercase">Livre</th>
          <th class="text-muted small text-uppercase">Date emprunt</th>
          <th class="text-muted small text-uppercase">Date retour</th>
        </tr>
      </thead>
      <tbody>
        <c:forEach var="e" items="${emprunts}">
          <tr>
            <td class="px-4 text-muted small">#${e.id}</td>
            <td class="fw-medium">${e.username}</td>
            <td>${e.titre}</td>
            <td>${e.date_emprunt}</td>
            <td>
              <c:choose>
                <c:when test="${not empty e.date_retour}">
                  <span class="badge text-bg-secondary">${e.date_retour}</span>
                </c:when>
                <c:otherwise>
                  <span class="badge text-bg-success">En cours</span>
                </c:otherwise>
              </c:choose>
            </td>
          </tr>
        </c:forEach>
      </tbody>
    </table>
  </div>

  <a class="btn btn-outline-secondary mt-3" href="${pageContext.request.contextPath}/livres">
    <i class="bi bi-arrow-left me-1"></i>Retour
  </a>
</div>
<%@ include file="footer.jspf" %>