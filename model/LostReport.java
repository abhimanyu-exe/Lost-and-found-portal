package model;

public class LostReport {
    private final long id;
    private final String itemType;
    private final String itemName;
    private final String description;
    private final String location;
    private final String date;
    private final String time;
    private final String status;

    public LostReport(long id, String itemType, String itemName, String description,
                      String location, String date, String time, String status) {
        this.id = id;
        this.itemType = itemType;
        this.itemName = itemName;
        this.description = description;
        this.location = location;
        this.date = date;
        this.time = time;
        this.status = status;
    }

    public String getItemType() { return itemType; }
    public long getId() { return id; }
    public String getItemName() { return itemName; }
    public String getDescription() { return description; }
    public String getLocation() { return location; }
    public String getDate() { return date; }
    public String getTime() { return time; }
    public String getStatus() { return status; }
}
