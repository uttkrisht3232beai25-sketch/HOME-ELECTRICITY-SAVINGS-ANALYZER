package electricityanalyzer;

public abstract class Appliance {
    private int id;
    private String name;
    private String category;
    private double powerWatts;
    private int quantity;
    private double dailyHours;

    public Appliance(int id, String name, String category, double powerWatts, int quantity, double dailyHours)
            throws InvalidApplianceDataException {
        if (name == null || name.trim().isEmpty()) {
            throw new InvalidApplianceDataException("Appliance name cannot be empty.");
        }
        if (powerWatts <= 0) {
            throw new InvalidApplianceDataException("Power rating (Watts) must be greater than 0.");
        }
        if (quantity <= 0) {
            throw new InvalidApplianceDataException("Quantity must be at least 1.");
        }
        if (dailyHours < 0 || dailyHours > 24) {
            throw new InvalidApplianceDataException("Daily usage hours must be between 0 and 24.");
        }
        this.id = id;
        this.name = name.trim();
        this.category = category.trim();
        this.powerWatts = powerWatts;
        this.quantity = quantity;
        this.dailyHours = dailyHours;
    }

    // Abstract methods for polymorphism
    public abstract String getApplianceType();
    public abstract double getEfficiencyMultiplier();

    // Daily consumption in kWh = (Watts * Qty * Hours * EfficiencyFactor) / 1000
    public double calculateDailyKWh() {
        return (powerWatts * quantity * dailyHours * getEfficiencyMultiplier()) / 1000.0;
    }

    public double calculateMonthlyKWh() {
        return calculateDailyKWh() * 30.0;
    }

    // Getters & Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public double getPowerWatts() { return powerWatts; }
    public int getQuantity() { return quantity; }
    public double getDailyHours() { return dailyHours; }

    @Override
    public String toString() {
        return String.format("[%d] %s (%s | %s) - %.0fW x %d | %.1f hrs/day | Monthly: %.2f kWh",
                id, name, category, getApplianceType(), powerWatts, quantity, dailyHours, calculateMonthlyKWh());
    }
}