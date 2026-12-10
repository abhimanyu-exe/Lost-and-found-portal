package servlet;

import java.io.IOException;
import java.sql.SQLException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/admin/reports")
public class AdminReviewServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException, ServletException {
        if (!requireAdmin(request, response)) return;
        try {
            request.setAttribute("reports", LostReportStore.findAll());
            request.getRequestDispatcher("/admin-reports.jsp").forward(request, response);
        } catch (SQLException e) {
            throw new ServletException("Could not load reports for review", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException, ServletException {
        if (!requireAdmin(request, response)) return;
        try {
            long reportId = Long.parseLong(request.getParameter("reportId"));
            LostReportStore.markReviewed(reportId);
            response.sendRedirect(request.getContextPath() + "/admin/reports?updated=true");
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid report number");
        } catch (SQLException e) {
            throw new ServletException("Could not update the report", e);
        }
    }

    private boolean requireAdmin(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        HttpSession session = request.getSession(false);
        if (session == null) {
            response.sendRedirect(request.getContextPath() + "/account.html?error=login");
            return false;
        }
        if (!"ADMIN".equals(session.getAttribute("role"))) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Admin access required");
            return false;
        }
        return true;
    }
}
