<%@ page import="com.inventory.model.User" %>
<%
    User navUser = (User) session.getAttribute("loggedUser");
%>
<nav class="navbar">
    <div class="nav-brand">
        <a href="${pageContext.request.contextPath}/dashboard">&#128230; IMS</a>
    </div>
    <ul class="nav-links">
        <li><a href="${pageContext.request.contextPath}/dashboard">Dashboard</a></li>
        <li><a href="${pageContext.request.contextPath}/products">Products</a></li>
        <li><a href="${pageContext.request.contextPath}/products?action=lowstock">Low Stock</a></li>
        <% if (navUser != null && (navUser.isAdmin() || navUser.isManager())) { %>
        <li><a href="${pageContext.request.contextPath}/users">Users</a></li>
        <% } %>
    </ul>
    <div class="nav-user">
        <span>&#128100; <%= navUser != null ? navUser.getFullName() : "" %>
        (<%= navUser != null ? navUser.getRole() : "" %>)</span>
        <a href="${pageContext.request.contextPath}/logout" class="btn-logout">Logout</a>
    </div>
</nav>
