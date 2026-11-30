package electricityanalyzer;

public class StandardAppliance extends Appliance {
    public StandardAppliance(int id, String name, String category, double powerWatts, int quantity, double dailyHours)
            throws InvalidApplianceDataException {
        super(id, name, category, powerWatts, quantity, dailyHours);
    }

    @Override
    public String getApplianceType() {
        return "STANDARD";
    }

    @Override
    public double getEfficiencyMultiplier() {
        return 1.00;
    }
}