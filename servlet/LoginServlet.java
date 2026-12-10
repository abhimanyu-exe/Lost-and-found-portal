package servlet;

import java.io.IOException;
import java.sql.SQLException;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.ServletException;
import model.User;
import model.UserValidationException;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException, ServletException {
        String email = request.getParameter("email");
        String password = request.getParameter("password");

        if (email == null || password == null) {
            response.sendRedirect(request.getContextPath() + "/account.html?error=invalid");
            return;
        }

        email = email.trim().toLowerCase();
        try {
            new User(email, password, email).ValidateUser();
        } catch (UserValidationException e) {
            response.sendRedirect(request.getContextPath() + "/account.html?error=login");
            return;
        }

        String username;
        String role;
        try {
            username = AccountStore.authenticate(email, password);
            role = username == null ? "USER" : AccountStore.getRole(email);
        } catch (SQLException e) {
            throw new ServletException("Could not check the account", e);
        }
        if (username == null) {
            response.sendRedirect(request.getContextPath() + "/account.html?error=login");
            return;
        }

        HttpSession oldSession = request.getSession(false);
        if (oldSession != null) oldSession.invalidate();
        HttpSession session = request.getSession(true);
        session.setMaxInactiveInterval(30 * 60);
        session.setAttribute("username", username);
        session.setAttribute("email", email);
        session.setAttribute("role", role);
        response.sendRedirect(request.getContextPath() + "/dashboard.html");
    }
}
