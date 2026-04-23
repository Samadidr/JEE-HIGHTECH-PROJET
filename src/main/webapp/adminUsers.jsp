<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="header.jspf" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<div class="container">
  <div class="d-flex justify-content-between align-items-center mb-4">
    <div>
      <p class="text-muted small text-uppercase fw-semibold mb-1">Administration</p>
      <h2 class="fw-semibold mb-0">Gestion des utilisateurs</h2>
    </div>
    <span class="badge bg-primary fs-6 px-3 py-2">
      <i class="bi bi-people me-1"></i>${totalUsers} utilisateur(s)
    </span>
  </div>

  <div class="card border-0 shadow-sm rounded-3 overflow-hidden">
    <div class="card-header bg-light border-bottom py-3">
      <i class="bi bi-people text-muted me-2"></i>
      <span class="fw-medium text-secondary">Liste des membres</span>
    </div>
    <table class="table table-hover mb-0">
      <thead class="table-light">
        <tr>
          <th class="text-muted small text-uppercase px-4" style="width:80px">ID</th>
          <th class="text-muted small text-uppercase">Username</th>
          <th class="text-muted small text-uppercase">Rôle</th>
        </tr>
      </thead>
      <tbody>
        <c:forEach var="u" items="${users}">
          <tr>
            <td class="px-4 text-muted small">#${u.id}</td>
            <td class="fw-medium">${u.username}</td>
            <td>
              <c:choose>
                <c:when test="${u.role == 'admin'}">
                  <span class="badge text-bg-warning">${u.role}</span>
                </c:when>
                <c:otherwise>
                  <span class="badge text-bg-success">${u.role}</span>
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