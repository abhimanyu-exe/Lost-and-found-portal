package servlet;

import java.io.IOException;
import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/reports")
@MultipartConfig(maxFileSize = 5 * 1024 * 1024, maxRequestSize = 6 * 1024 * 1024)
public class LostReportServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException, ServletException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("email") == null) {
            response.sendRedirect(request.getContextPath() + "/account.html?error=login");
            return;
        }

        if (!"LOST".equals(request.getParameter("type"))) {
            response.sendRedirect(request.getContextPath() + "/report-found.html?error=not-supported");
            return;
        }

        String itemType = value(request, "itemType");
        String otherItemType = value(request, "otherItemDescription");
        String itemName = value(request, "itemName");
        String description = value(request, "description");
        String location = value(request, "lostLocation");
        String dateValue = value(request, "lostDate");
        String time = value(request, "lostTime");

        if (itemType.isEmpty() || itemName.isEmpty() || location.isEmpty()
                || dateValue.isEmpty() || !"on".equals(request.getParameter("confirmReport"))) {
            response.sendRedirect(request.getContextPath() + "/report-lost.html?error=required");
            return;
        }

        try {
            Date lostDate = Date.valueOf(LocalDate.parse(dateValue));
            LostReportStore.create((String) session.getAttribute("email"), itemType,
                    otherItemType, itemName, description, location, lostDate, time);
        } catch (IllegalArgumentException e) {
            response.sendRedirect(request.getContextPath() + "/report-lost.html?error=date");
            return;
        } catch (SQLException e) {
            throw new ServletException("Could not save your lost item report", e);
        }

        response.sendRedirect(request.getContextPath() + "/dashboard.html?submitted=true");
    }

    private String value(HttpServletRequest request, String name) {
        String value = request.getParameter(name);
        return value == null ? "" : value.trim();
    }
}
