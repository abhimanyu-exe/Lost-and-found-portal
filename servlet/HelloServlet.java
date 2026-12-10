package servlet;

import java.io.IOException;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import model.User;
import model.UserValidationException;

@WebServlet("/hello")
public class HelloServlet extends HttpServlet {

    @Override
protected void doGet(HttpServletRequest request, HttpServletResponse response)
        throws IOException {

    String username = request.getParameter("username");
    String password = request.getParameter("password");
    String email = request.getParameter("email");

    User user = new User(username, password, email);

    try {
        user.ValidateUser();

        response.getWriter().println("User is valid!");

    } catch (UserValidationException e) {
        response.getWriter().println("Validation Error:");
        response.getWriter().println(e.getMessage());
    }
}
}