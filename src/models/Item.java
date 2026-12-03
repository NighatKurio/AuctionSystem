package models;

/** The thing being sold. */
public class Item {

    private int itemId;
    private String title;
    private String description;
    private double startingPrice;

    public Item(int itemId, String title, String description, double startingPrice) {
        this.itemId = itemId;
        this.title = title;
        this.description = description;
        this.startingPrice = startingPrice;
    }

    public int getItemId() { return itemId; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public double getStartingPrice() { return startingPrice; }
}
