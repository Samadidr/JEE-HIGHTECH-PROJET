<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="header.jspf" %>
<div class="container">
  <div class="row justify-content-center">
    <div class="col-md-6">
      <div class="card">
        <div class="card-body">
          <h4 class="card-title mb-3">S'inscrire</h4>
          <% String error = (String) request.getAttribute("error"); if (error != null) { %>
            <div class="alert alert-danger"><%= error %></div>
          <% } %>
          <form action="<%= request.getContextPath() %>/register" method="post">
            <div class="mb-3">
              <label class="form-label">Nom d'utilisateur</label>
              <input class="form-control" type="text" name="username" required>
            </div>
            <div class="mb-3">
              <label class="form-label">Mot de passe</label>
              <input class="form-control" type="password" name="password" required>
            </div>
            <div class="mb-3">
              <label class="form-label">Confirmer mot de passe</label>
              <input class="form-control" type="password" name="password_confirm" required>
            </div>
            <button class="btn btn-primary" type="submit">S'inscrire</button>
          </form>
        </div>
      </div>
    </div>
  </div>
</div>

<%@ include file="footer.jspf" %>