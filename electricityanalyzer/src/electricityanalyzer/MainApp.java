package electricityanalyzer;

import java.util.*;

public class MainApp {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        AnalyzerService service = new AnalyzerService();

        while (true) {
            System.out.println("\n=== HOME ELECTRICITY SAVINGS ANALYZER ===");
            System.out.println("1. Register Household Appliance");
            System.out.println("2. View All Appliances & Estimated Monthly Bill");
            System.out.println("3. Category-wise Consumption & High-Usage Filter (Streams)");
            System.out.println("4. Simulate Monthly Savings (Reduce Operating Hours)");
            System.out.println("5. Log & Compare Usage Across Two Months");
            System.out.println("6. Export Consumption Report to File");
            System.out.println("0. Exit");
            System.out.print("Enter choice: ");

            int choice;
            try {
                choice = Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Error: Please enter a valid menu number.");
                continue;
            }

            try {
                switch (choice) {
                    case 1:
                        System.out.print("Appliance Name (e.g., Split AC): ");
                        String name = sc.nextLine();
                        System.out.print("Category (Cooling/Lighting/Kitchen/Entertainment): ");
                        String cat = sc.nextLine();
                        System.out.print("Type (HEAVY or STANDARD): ");
                        String type = sc.nextLine();
                        System.out.print("Power Rating (Watts): ");
                        double watts = Double.parseDouble(sc.nextLine());
                        System.out.print("Quantity: ");
                        int qty = Integer.parseInt(sc.nextLine());
                        System.out.print("Estimated Daily Usage (Hours): ");
                        double hrs = Double.parseDouble(sc.nextLine());
                        System.out.print("Month-Year (e.g., 2026-11): ");
                        String month = sc.nextLine();

                        int id = service.registerAppliance(name, cat, type, watts, qty, hrs, month);
                        System.out.println("Appliance registered successfully with ID: " + id);
                        break;

                    case 2:
                        ArrayList<Appliance> list = service.fetchAllAppliances();
                        if (list.isEmpty()) {
                            System.out.println("No appliances registered yet.");
                        } else {
                            double totalKWh = 0;
                            for (Appliance a : list) {
                                System.out.println(a);
                                totalKWh += a.calculateMonthlyKWh();
                            }
                            double bill = service.calculateSlabBill(totalKWh, service.fetchTariffSlabs());
                            System.out.printf("\nTotal Monthly Consumption: %.2f kWh\n", totalKWh);
                            System.out.printf("Estimated Monthly Bill   : Rs. %.2f\n", bill);
                        }
                        break;

                    case 3:
                        System.out.println("\n--- Category-wise Consumption (kWh/month) ---");
                        service.getCategoryWiseConsumption()
                                .forEach((k, v) -> System.out.printf("%-15s : %.2f kWh\n", k, v));

                        System.out.print("\nFilter appliances above (kWh/month, e.g., 50): ");
                        double threshold = Double.parseDouble(sc.nextLine());
                        System.out.println("--- High Consumption Appliances (Sorted) ---");
                        service.getHighConsumptionAppliances(threshold).forEach(System.out::println);
                        break;

                    case 4:
                        System.out.print("Enter Appliance ID: ");
                        int simId = Integer.parseInt(sc.nextLine());
                        System.out.print("Reduce daily usage by how many hours?: ");
                        double redHrs = Double.parseDouble(sc.nextLine());
                        service.simulateSavings(simId, redHrs);
                        break;

                    case 5:
                        System.out.print("Log new month data? (y/n): ");
                        if (sc.nextLine().equalsIgnoreCase("y")) {
                            System.out.print("Appliance ID: ");
                            int logId = Integer.parseInt(sc.nextLine());
                            System.out.print("Month-Year (e.g., 2026-10): ");
                            String logMonth = sc.nextLine();
                            System.out.print("Daily Hours in that month: ");
                            double logHrs = Double.parseDouble(sc.nextLine());
                            service.addMonthlyLog(logId, logMonth, logHrs);
                            System.out.println("Monthly log saved.");
                        }
                        System.out.print("Enter First Month (e.g., 2026-10): ");
                        String m1 = sc.nextLine();
                        System.out.print("Enter Second Month (e.g., 2026-11): ");
                        String m2 = sc.nextLine();
                        service.compareMonths(m1, m2);
                        break;

                    case 6:
                        String filename = "Electricity_Savings_Report.txt";
                        service.exportReportToFile(filename);
                        System.out.println("Report exported successfully to: " + filename);
                        break;

                    case 0:
                        System.out.println("Exiting Home Electricity Savings Analyzer. Goodbye!");
                        sc.close();
                        return;

                    default:
                        System.out.println("Invalid option. Try again.");
                }
            } catch (InvalidApplianceDataException e) {
                System.out.println("Validation Error: " + e.getMessage());
            } catch (Exception e) {
                System.out.println("System Error: " + e.getMessage());
            }
        }
    }
}