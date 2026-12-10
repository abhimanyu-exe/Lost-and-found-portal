package servlet;

import java.io.IOException;
import java.sql.SQLException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/my-reports/retrieved")
public class RetrievedReportServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException, ServletException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("email") == null) {
            response.sendRedirect(request.getContextPath() + "/account.html?error=login");
            return;
        }

        try {
            long reportId = Long.parseLong(request.getParameter("reportId"));
            LostReportStore.markRetrieved(reportId, (String) session.getAttribute("email"));
            response.sendRedirect(request.getContextPath() + "/dashboard.html?retrieved=true");
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid report number");
        } catch (SQLException e) {
            throw new ServletException("Could not update the report", e);
        }
    }
}
