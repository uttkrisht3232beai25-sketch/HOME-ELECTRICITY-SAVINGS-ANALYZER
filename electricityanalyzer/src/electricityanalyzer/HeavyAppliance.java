package electricityanalyzer;

public class HeavyAppliance extends Appliance {
    public HeavyAppliance(int id, String name, String category, double powerWatts, int quantity, double dailyHours)
            throws InvalidApplianceDataException {
        super(id, name, category, powerWatts, quantity, dailyHours);
    }

    @Override
    public String getApplianceType() {
        return "HEAVY";
    }

    // Heavy appliances (AC, Geyser, Heater) often have surge/compressor overhead (~1.05x)
    @Override
    public double getEfficiencyMultiplier() {
        return 1.05;
    }
}