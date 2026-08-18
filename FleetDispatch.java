class CampusVehicle {
    protected String vehicleId;
    protected String driverName;
    protected double baseKmRate;
    protected double kilometresDriven;
    protected int jobsCompleted;

    private static int totalVehiclesCreated = 0;
    private static double totalFleetRevenue = 0.0;

    public CampusVehicle(String vehicleId, String driverName, double baseKmRate) {
        this.vehicleId = (vehicleId == null || vehicleId.trim().isEmpty())
                ? "UNKNOWN" : vehicleId;

        this.driverName = (driverName == null || driverName.trim().isEmpty())
                ? "UNKNOWN" : driverName;

        this.baseKmRate = (baseKmRate <= 0) ? 1.0 : baseKmRate;

        kilometresDriven = 0;
        jobsCompleted = 0;

        totalVehiclesCreated++;
    }

    protected double calculateFare(double km, boolean peak) {
        double fare = km * baseKmRate;

        if (peak) {
            fare += fare * 0.15;
        }

        return fare;
    }

    protected boolean canServe(String zone) {
        return zone != null && !zone.trim().isEmpty();
    }

    public final boolean completeJob(String zone, double km, boolean peak) {
        if (km <= 0 || km > 120) {
            return false;
        }

        if (!canServe(zone)) {
            return false;
        }

        double fare = calculateFare(km, peak);

        kilometresDriven += km;
        jobsCompleted++;
        totalFleetRevenue += fare;

        System.out.printf(
                "DISPATCH %-6s %-10s %6.2f %10.2f%n",
                vehicleId, zone, km, fare
        );

        return true;
    }

    // Getters
    public String getVehicleId() {
        return vehicleId;
    }

    public int getJobsCompleted() {
        return jobsCompleted;
    }

    public double getKilometresDriven() {
        return kilometresDriven;
    }

    public static int getTotalVehiclesCreated() {
        return totalVehiclesCreated;
    }

    public static double getTotalFleetRevenue() {
        return totalFleetRevenue;
    }

    public String getCategory() {
        return "CampusVehicle";
    }

    @Override
    public String toString() {
        return String.format(
                "%-8s | %-3d | %6.2f |",
                vehicleId, jobsCompleted, kilometresDriven
        );
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }

        if (!(o instanceof CampusVehicle)) {
            return false;
        }

        CampusVehicle v = (CampusVehicle) o;

        return vehicleId.equalsIgnoreCase(v.vehicleId);
    }
}


/* ---------------- SHUTTLE BUS ---------------- */

class ShuttleBus extends CampusVehicle {
    private int seatCount;

    public ShuttleBus(String id, String name, int seats) {
        super(id, name, 900.0);

        seatCount = (seats < 10) ? 10 : Math.min(seats, 60);
    }

    @Override
    protected boolean canServe(String zone) {
        return zone != null &&
                (zone.equalsIgnoreCase("MAIN")
                || zone.equalsIgnoreCase("HOSTEL")
                || zone.equalsIgnoreCase("LIBRARY"));
    }

    @Override
    protected double calculateFare(double km, boolean peak) {
        return super.calculateFare(km, peak) + seatCount * 25.0;
    }

    @Override
    public String getCategory() {
        return "ShuttleBus";
    }
}


/* ---------------- MOTORBIKE ---------------- */

class Motorbike extends CampusVehicle {
    private boolean insulated;

    public Motorbike(String id, String name, boolean insulated) {
        super(id, name, 650.0);

        this.insulated = insulated;
    }

    @Override
    protected boolean canServe(String zone) {
        return super.canServe(zone)
                && !zone.equalsIgnoreCase("HEAVY")
                && !zone.equalsIgnoreCase("AIRPORT");
    }

    @Override
    protected double calculateFare(double km, boolean peak) {
        double fare = super.calculateFare(km, peak) * 0.90;

        if (insulated) {
            fare += 800.0;
        }

        return fare;
    }

    @Override
    public String getCategory() {
        return "Motorbike";
    }
}


/* ---------------- DELIVERY VAN ---------------- */

class DeliveryVan extends CampusVehicle {
    private double load;

    public DeliveryVan(String id, String name, double load) {
        super(id, name, 1200.0);

        this.load = Math.max(100, Math.min(load, 2000));
    }

    @Override
    protected boolean canServe(String zone) {
        return super.canServe(zone)
                && !zone.equalsIgnoreCase("MEDICAL");
    }

    @Override
    protected double calculateFare(double km, boolean peak) {
        return super.calculateFare(km, peak) + load * 0.75;
    }

    @Override
    public String getCategory() {
        return "DeliveryVan";
    }
}


/* ---------------- EMERGENCY VAN ---------------- */

class EmergencyVan extends DeliveryVan {

    public EmergencyVan(String id, String name, double load) {
        super(id, name, load);
    }

    @Override
    protected boolean canServe(String zone) {
        return zone != null && !zone.trim().isEmpty();
    }

    @Override
    protected double calculateFare(double km, boolean peak) {
        return super.calculateFare(km, false) + 5000.0;
    }

    @Override
    public String getCategory() {
        return "EmergencyVan";
    }
}


/* ---------------- MAIN ---------------- */

public class FleetDispatch {

    public static void main(String[] args) {

        ShuttleBus bus =
                new ShuttleBus("BUS-12", "Asha Mwinyi", 42);

        Motorbike bike =
                new Motorbike("BIKE-7", "Juma Omari", true);

        DeliveryVan van =
                new DeliveryVan("VAN-3", "Neema Kato", 750);

        EmergencyVan med =
                new EmergencyVan("MED-1", "Dr. Salim", 500);

        CampusVehicle[] fleet = {
                bus, bike, van, med
        };


        // Shuttle Bus jobs
        bus.completeJob("MAIN", 12.0, true);
        bus.completeJob("AIRPORT", 20.0, false);


        // Motorbike jobs
        bike.completeJob("HOSTEL", 4.0, true);
        bike.completeJob("HEAVY", 8.0, false);


        // Delivery Van jobs
        van.completeJob("LIBRARY", 15.5, false);
        van.completeJob("MEDICAL", 5.0, false);


        // Emergency Van jobs
        med.completeJob("MEDICAL", 9.0, true);
        med.completeJob("AIRPORT", 130.0, false);


        // Fleet Report
        System.out.println("\n========== FLEET REPORT ==========");

        for (CampusVehicle v : fleet) {
            System.out.printf(
                    "%-10s | %-1d | %6.2f | %n",
                    v.getVehicleId(),
                    v.getJobsCompleted(),
                    v.getKilometresDriven()
            );
        }


        // Total information
        System.out.println(
                "\nTotal Vehicles Created : "
                + CampusVehicle.getTotalVehiclesCreated()
        );

        System.out.printf(
                "Total Fleet Revenue    : %.2f%n",
                CampusVehicle.getTotalFleetRevenue()
        );
    }
}