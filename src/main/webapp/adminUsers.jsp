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

  <c:if test="${not empty message}">
    <div class="alert alert-success">${message}</div>
  </c:if>
  <c:if test="${not empty error}">
    <div class="alert alert-danger">${error}</div>
  </c:if>

  <div class="card mb-4 border-0 shadow-sm rounded-3">
    <div class="card-header bg-light border-bottom py-3">
      <i class="bi bi-person-plus text-muted me-2"></i>
      <span class="fw-medium text-secondary">Ajouter un utilisateur</span>
    </div>
    <div class="card-body">
      <form class="row g-3" method="post" action="${pageContext.request.contextPath}/admin/users">
        <input type="hidden" name="action" value="create" />
        <div class="col-md-4">
          <input class="form-control" name="username" placeholder="Nom d'utilisateur" required />
        </div>
        <div class="col-md-4">
          <input class="form-control" name="password" type="password" placeholder="Mot de passe" required />
        </div>
        <div class="col-md-4 d-grid">
          <button class="btn btn-primary" type="submit">Ajouter</button>
        </div>
      </form>
    </div>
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
          <th class="text-muted small text-uppercase">Actions</th>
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
            <td>
              <c:choose>
                <c:when test="${u.username != 'admin'}">
                  <div class="d-flex flex-column gap-2">
                    <form method="post" class="d-flex gap-2" action="${pageContext.request.contextPath}/admin/users">
                      <input type="hidden" name="action" value="delete" />
                      <input type="hidden" name="id" value="${u.id}" />
                      <button class="btn btn-sm btn-danger" type="submit" onclick="return confirm('Supprimer cet utilisateur ?')">Supprimer</button>
                    </form>
                    <form method="post" class="d-flex gap-2" action="${pageContext.request.contextPath}/admin/users">
                      <input type="hidden" name="action" value="changePassword" />
                      <input type="hidden" name="id" value="${u.id}" />
                      <input class="form-control form-control-sm" name="newPassword" type="password" placeholder="Nouveau mot de passe" required />
                      <button class="btn btn-sm btn-outline-primary" type="submit">Modifier</button>
                    </form>
                  </div>
                </c:when>
                <c:otherwise>
                  <span class="text-muted small">Compte admin protégé</span>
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