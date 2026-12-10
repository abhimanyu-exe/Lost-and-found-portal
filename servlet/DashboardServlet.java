package servlet;

import java.io.IOException;
import java.sql.SQLException;
import model.LostReport;
import java.util.List;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/dashboard.html")
public class DashboardServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException, ServletException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("username") == null) {
            response.sendRedirect(request.getContextPath() + "/account.html");
            return;
        }

        try {
            List<LostReport> reports = LostReportStore.findByOwner((String) session.getAttribute("email"));
            request.setAttribute("lostReports", reports);
        } catch (SQLException e) {
            throw new ServletException("Could not load your lost reports", e);
        }
        request.setAttribute("reportSubmitted", "true".equals(request.getParameter("submitted")));
        request.setAttribute("reportRetrieved", "true".equals(request.getParameter("retrieved")));

        request.getRequestDispatcher("/dashboard.jsp").forward(request, response);
    }
}
