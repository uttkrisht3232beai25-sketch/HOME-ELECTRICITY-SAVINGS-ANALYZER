package electricityanalyzer;

public class TariffSlab {
    private int slabId;
    private double minUnits;
    private double maxUnits;
    private double ratePerUnit;

    public TariffSlab(int slabId, double minUnits, double maxUnits, double ratePerUnit) {
        this.slabId = slabId;
        this.minUnits = minUnits;
        this.maxUnits = maxUnits;
        this.ratePerUnit = ratePerUnit;
    }

    public int getSlabId() { return slabId; }
    public double getMinUnits() { return minUnits; }
    public double getMaxUnits() { return maxUnits; }
    public double getRatePerUnit() { return ratePerUnit; }
}