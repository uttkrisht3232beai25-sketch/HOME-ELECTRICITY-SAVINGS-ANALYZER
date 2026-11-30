package electricityanalyzer;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.sql.SQLException;
import java.util.*;
import java.util.stream.Collectors;

public class AnalyzerService {
    private final ElectricityDAO dao = new ElectricityDAO();

    // Progressive slab-based bill calculation
    public double calculateSlabBill(double totalUnits, List<TariffSlab> slabs) {
        double bill = 0.0;
        for (TariffSlab slab : slabs) {
            if (totalUnits > slab.getMinUnits()) {
                double taxableUnits = Math.min(totalUnits, slab.getMaxUnits()) - slab.getMinUnits();
                bill += taxableUnits * slab.getRatePerUnit();
            }
        }
        return bill;
    }

    public int registerAppliance(String name, String category, String type, double watts, int qty, double hours, String monthYear)
            throws InvalidApplianceDataException, SQLException {
        Appliance app = "HEAVY".equalsIgnoreCase(type)
                ? new HeavyAppliance(0, name, category, watts, qty, hours)
                : new StandardAppliance(0, name, category, watts, qty, hours);

        List<TariffSlab> slabs = dao.getTariffSlabs();
        double avgRate = slabs.isEmpty() ? 5.50 : slabs.get(1).getRatePerUnit();
        double estCost = app.calculateMonthlyKWh() * avgRate;

        return dao.addApplianceWithInitialUsage(app, monthYear, estCost);
    }

    // Java Streams: groupingBy + summingDouble
    public Map<String, Double> getCategoryWiseConsumption() throws SQLException, InvalidApplianceDataException {
        ArrayList<Appliance> appliances = dao.getAllAppliances();
        return appliances.stream()
                .collect(Collectors.groupingBy(
                        Appliance::getCategory,
                        Collectors.summingDouble(Appliance::calculateMonthlyKWh)
                ));
    }

    // Java Streams: filtering + sorting
    public List<Appliance> getHighConsumptionAppliances(double minMonthlyKWh) throws SQLException, InvalidApplianceDataException {
        return dao.getAllAppliances().stream()
                .filter(a -> a.calculateMonthlyKWh() >= minMonthlyKWh)
                .sorted(Comparator.comparingDouble(Appliance::calculateMonthlyKWh).reversed())
                .collect(Collectors.toList());
    }

    // Potential savings simulation when reducing daily hours
    public void simulateSavings(int applianceId, double reduceByHours) throws SQLException, InvalidApplianceDataException {
        if (reduceByHours <= 0) {
            throw new InvalidApplianceDataException("Reduction hours must be greater than 0.");
        }
        ArrayList<Appliance> appliances = dao.getAllAppliances();
        Appliance target = appliances.stream()
                .filter(a -> a.getId() == applianceId)
                .findFirst()
                .orElseThrow(() -> new InvalidApplianceDataException("Appliance ID not found: " + applianceId));

        if (reduceByHours > target.getDailyHours()) {
            throw new InvalidApplianceDataException("Cannot reduce more hours than current daily usage (" + target.getDailyHours() + " hrs).");
        }

        List<TariffSlab> slabs = dao.getTariffSlabs();
        double totalBefore = appliances.stream().mapToDouble(Appliance::calculateMonthlyKWh).sum();
        double savedKWh = (target.getPowerWatts() * target.getQuantity() * reduceByHours * target.getEfficiencyMultiplier() / 1000.0) * 30.0;
        double totalAfter = totalBefore - savedKWh;

        double billBefore = calculateSlabBill(totalBefore, slabs);
        double billAfter = calculateSlabBill(totalAfter, slabs);

        System.out.printf("\n--- Savings Simulation for %s ---\n", target.getName());
        System.out.printf("Reduced Daily Usage : %.1f hrs -> %.1f hrs\n", target.getDailyHours(), target.getDailyHours() - reduceByHours);
        System.out.printf("Monthly Energy Saved: %.2f kWh\n", savedKWh);
        System.out.printf("Estimated Bill Drop : Rs. %.2f -> Rs. %.2f\n", billBefore, billAfter);
        System.out.printf("Monthly Savings     : Rs. %.2f\n", (billBefore - billAfter));
    }

    // HashMap: Compare appliance usage across two months
    public void compareMonths(String month1, String month2) throws SQLException {
        ArrayList<MonthlyUsageRecord> m1List = dao.getMonthlyUsageByMonth(month1);
        ArrayList<MonthlyUsageRecord> m2List = dao.getMonthlyUsageByMonth(month2);

        HashMap<String, Double> m1Map = new HashMap<>();
        for (MonthlyUsageRecord r : m1List) m1Map.put(r.getApplianceName(), r.getMonthlyKWh());

        HashMap<String, Double> m2Map = new HashMap<>();
        for (MonthlyUsageRecord r : m2List) m2Map.put(r.getApplianceName(), r.getMonthlyKWh());

        Set<String> allNames = new HashSet<>();
        allNames.addAll(m1Map.keySet());
        allNames.addAll(m2Map.keySet());

        System.out.printf("\n--- Usage Comparison: %s vs %s ---\n", month1, month2);
        System.out.printf("%-20s | %-12s | %-12s | %-12s\n", "Appliance", month1 + " (kWh)", month2 + " (kWh)", "Difference");
        System.out.println("------------------------------------------------------------------");
        for (String name : allNames) {
            double u1 = m1Map.getOrDefault(name, 0.0);
            double u2 = m2Map.getOrDefault(name, 0.0);
            System.out.printf("%-20s | %-12.2f | %-12.2f | %+12.2f\n", name, u1, u2, (u2 - u1));
        }
    }

    // File Handling: Export report to text file
    public void exportReportToFile(String filePath) throws SQLException, InvalidApplianceDataException, IOException {
        ArrayList<Appliance> appliances = dao.getAllAppliances();
        List<TariffSlab> slabs = dao.getTariffSlabs();
        double totalKWh = appliances.stream().mapToDouble(Appliance::calculateMonthlyKWh).sum();
        double totalBill = calculateSlabBill(totalKWh, slabs);

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            writer.write("============================================================\n");
            writer.write("      HOME ELECTRICITY SAVINGS ANALYZER - MONTHLY REPORT    \n");
            writer.write("============================================================\n\n");
            for (Appliance a : appliances) {
                writer.write(a.toString() + "\n");
            }
            writer.write("\n------------------------------------------------------------\n");
            writer.write(String.format("Total Monthly Consumption : %.2f kWh\n", totalKWh));
            writer.write(String.format("Estimated Monthly Bill    : Rs. %.2f\n", totalBill));
            writer.write("------------------------------------------------------------\n");
        }
    }

    public ArrayList<Appliance> fetchAllAppliances() throws SQLException, InvalidApplianceDataException {
        return dao.getAllAppliances();
    }

    public ArrayList<TariffSlab> fetchTariffSlabs() throws SQLException {
        return dao.getTariffSlabs();
    }

    public void addMonthlyLog(int applianceId, String monthYear, double dailyHours)
            throws SQLException, InvalidApplianceDataException {
        Appliance app = dao.getAllAppliances().stream()
                .filter(a -> a.getId() == applianceId)
                .findFirst()
                .orElseThrow(() -> new InvalidApplianceDataException("Appliance ID not found."));
        double monthlyKWh = (app.getPowerWatts() * app.getQuantity() * dailyHours * app.getEfficiencyMultiplier() / 1000.0) * 30.0;
        double estCost = monthlyKWh * 5.50;
        dao.logMonthlyUsage(applianceId, monthYear, dailyHours, monthlyKWh, estCost);
    }
}