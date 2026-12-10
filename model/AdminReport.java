package model;

public class AdminReport {
    private final long id;
    private final String ownerEmail;
    private final String itemType;
    private final String itemName;
    private final String description;
    private final String location;
    private final String date;
    private final String status;

    public AdminReport(long id, String ownerEmail, String itemType, String itemName,
                       String description, String location, String date, String status) {
        this.id = id;
        this.ownerEmail = ownerEmail;
        this.itemType = itemType;
        this.itemName = itemName;
        this.description = description;
        this.location = location;
        this.date = date;
        this.status = status;
    }

    public long getId() { return id; }
    public String getOwnerEmail() { return ownerEmail; }
    public String getItemType() { return itemType; }
    public String getItemName() { return itemName; }
    public String getDescription() { return description; }
    public String getLocation() { return location; }
    public String getDate() { return date; }
    public String getStatus() { return status; }
}
