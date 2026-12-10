package servlet;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.LostReport;
import model.AdminReport;

public final class LostReportStore {
    private LostReportStore() { }

    public static void create(String ownerEmail, String itemType, String otherItemType,
                              String itemName, String description, String location,
                              Date lostDate, String lostTime) throws SQLException {
        String sql = "INSERT INTO lost_reports "
                + "(owner_email, item_type, other_item_type, item_name, description, "
                + "lost_location, lost_date, lost_time) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, ownerEmail);
            statement.setString(2, itemType);
            statement.setString(3, otherItemType);
            statement.setString(4, itemName);
            statement.setString(5, description);
            statement.setString(6, location);
            statement.setDate(7, lostDate);
            statement.setString(8, lostTime);
            statement.executeUpdate();
        }
    }

    public static List<LostReport> findByOwner(String ownerEmail) throws SQLException {
        List<LostReport> reports = new ArrayList<>();
        String sql = "SELECT id, item_type, other_item_type, item_name, description, "
                + "lost_location, lost_date, lost_time, review_status FROM lost_reports "
                + "WHERE owner_email = ? ORDER BY created_at DESC";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, ownerEmail);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    String itemType = result.getString("item_type");
                    String otherType = result.getString("other_item_type");
                    if ("Other".equals(itemType) && otherType != null && !otherType.isEmpty()) {
                        itemType = otherType;
                    }
                    reports.add(new LostReport(result.getLong("id"), itemType, result.getString("item_name"),
                            result.getString("description"), result.getString("lost_location"),
                            result.getDate("lost_date").toString(), result.getString("lost_time"),
                            result.getString("review_status")));
                }
            }
        }
        return reports;
    }

    public static List<AdminReport> findAll() throws SQLException {
        List<AdminReport> reports = new ArrayList<>();
        String sql = "SELECT id, owner_email, item_type, other_item_type, item_name, "
                + "description, lost_location, lost_date, review_status "
                + "FROM lost_reports ORDER BY created_at DESC";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            while (result.next()) {
                String itemType = result.getString("item_type");
                String otherType = result.getString("other_item_type");
                if ("Other".equals(itemType) && otherType != null && !otherType.isEmpty()) {
                    itemType = otherType;
                }
                reports.add(new AdminReport(result.getLong("id"), result.getString("owner_email"),
                        itemType, result.getString("item_name"), result.getString("description"),
                        result.getString("lost_location"), result.getDate("lost_date").toString(),
                        result.getString("review_status")));
            }
        }
        return reports;
    }

    public static void markReviewed(long reportId) throws SQLException {
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "UPDATE lost_reports SET review_status = 'Reviewed' "
                             + "WHERE id = ? AND review_status = 'Pending'")) {
            statement.setLong(1, reportId);
            statement.executeUpdate();
        }
    }

    public static void markRetrieved(long reportId, String ownerEmail) throws SQLException {
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "UPDATE lost_reports SET review_status = 'Retrieved' "
                             + "WHERE id = ? AND owner_email = ?")) {
            statement.setLong(1, reportId);
            statement.setString(2, ownerEmail);
            statement.executeUpdate();
        }
    }
}
