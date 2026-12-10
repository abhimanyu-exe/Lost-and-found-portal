package servlet;

import java.io.IOException;
import java.sql.SQLException;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.ServletException;
import model.User;
import model.UserValidationException;

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException, ServletException {
        String username = request.getParameter("username");
        String email = request.getParameter("email");
        String password = request.getParameter("password");

        if (username != null) username = username.trim();
        if (email != null) email = email.trim().toLowerCase();
        User user = new User(username, password, email);
        try {
            user.ValidateUser();
        } catch (UserValidationException e) {
            response.sendRedirect(request.getContextPath() + "/account.html?error=invalid");
            return;
        }

        try {
            if (!AccountStore.create(email, username, password)) {
                response.sendRedirect(request.getContextPath() + "/account.html?error=exists");
                return;
            }
        } catch (SQLException e) {
            throw new ServletException("Could not create the account", e);
        }

        response.sendRedirect(request.getContextPath() + "/account.html?registered=true");
    }
}
