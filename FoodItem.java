package canteenfoodordering;

public abstract class FoodItem {

    private final int id;
    private final String name;
    private final double price;
    private final String emoji;

    public FoodItem(int id, String name, double price, String emoji) {
        if (price < 0) {
            throw new IllegalArgumentException("Price cannot be negative.");
        }
        this.id = id;
        this.name = name;
        this.price = price;
        this.emoji = emoji;
    }

    public int getId()        { return id; }
    public String getName()   { return name; }
    public double getPrice()  { return price; }
    public String getEmoji()  { return emoji; }

    public abstract String getCategory();

    /** Short label shown beside the item name, e.g. "🌱 Veg" or "500 ml". */
    public abstract String getBadge();

    public String getDescription() {
        return getCategory() + " - " + name;
    }

    @Override
    public String toString() {
        return emoji + " " + name + " | " + getCategory() + " | Tk " + String.format("%.2f", price);
    }
}