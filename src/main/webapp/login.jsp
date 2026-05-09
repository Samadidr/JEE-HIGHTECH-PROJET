<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="header.jspf" %>

<div class="container">
  <div class="row justify-content-center" style="margin-top:3rem">
    <div class="col-md-5 col-lg-4">
      <div class="card border-0 shadow-sm rounded-4 p-4">
        <div class="mb-4">
          <div class="bg-dark rounded-3 d-inline-flex align-items-center justify-content-center mb-3"
               style="width:44px;height:44px">
            <i class="bi bi-book-half text-white fs-5"></i>
          </div>
          <h4 class="fw-semibold mb-1">Connexion</h4>
          <p class="text-muted small">Accédez à votre espace bibliothèque</p>
        </div>

        <% String error = (String) request.getAttribute("error"); if (error != null && "POST".equals(request.getMethod())) { %>
          <div class="alert alert-danger py-2 small"><i class="bi bi-exclamation-circle me-1"></i><%= error %></div>
        <% } %>

        <form action="<%= request.getContextPath() %>/login" method="post">
          <div class="mb-3">
            <label class="form-label fw-medium small">Nom d'utilisateur</label>
            <input class="form-control" type="text" name="username" placeholder="ex: user1" required>
          </div>
          <div class="mb-4">
            <label class="form-label fw-medium small">Mot de passe</label>
            <input class="form-control" type="password" name="password" placeholder="••••••••" required>
          </div>
          <button class="btn btn-dark w-100 py-2" type="submit">
            <i class="bi bi-box-arrow-in-right me-1"></i>Se connecter
          </button>
        </form>

        <p class="text-center text-muted small mt-3 mb-0">
          Pas encore inscrit ?
          <a href="<%= request.getContextPath() %>/register" class="text-dark fw-medium">S'inscrire</a>
        </p>
      </div>
    </div>
  </div>
</div>
<%@ include file="footer.jspf" %>