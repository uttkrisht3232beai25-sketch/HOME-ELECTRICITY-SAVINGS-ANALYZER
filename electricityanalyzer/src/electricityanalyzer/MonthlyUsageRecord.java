package electricityanalyzer;

public class MonthlyUsageRecord {
    private int usageId;
    private int applianceId;
    private String applianceName;
    private String monthYear;
    private double dailyHours;
    private double monthlyKWh;
    private double estimatedCost;

    public MonthlyUsageRecord(int usageId, int applianceId, String applianceName,
                              String monthYear, double dailyHours, double monthlyKWh, double estimatedCost) {
        this.usageId = usageId;
        this.applianceId = applianceId;
        this.applianceName = applianceName;
        this.monthYear = monthYear;
        this.dailyHours = dailyHours;
        this.monthlyKWh = monthlyKWh;
        this.estimatedCost = estimatedCost;
    }

    public int getUsageId() { return usageId; }
    public int getApplianceId() { return applianceId; }
    public String getApplianceName() { return applianceName; }
    public String getMonthYear() { return monthYear; }
    public double getDailyHours() { return dailyHours; }
    public double getMonthlyKWh() { return monthlyKWh; }
    public double getEstimatedCost() { return estimatedCost; }
}