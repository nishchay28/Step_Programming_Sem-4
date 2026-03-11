import java.util.*;

public class Week__1_2 {
    // Parking spot states
    enum SpotStatus { EMPTY, OCCUPIED, DELETED }

    // Parking spot entry
    static class ParkingSpot {
        String licensePlate;
        long entryTime;
        SpotStatus status;

        ParkingSpot() {
            this.status = SpotStatus.EMPTY;
        }
    }

    private final int TOTAL_SPOTS = 500;
    private ParkingSpot[] spots = new ParkingSpot[TOTAL_SPOTS];
    private int occupiedCount = 0;
    private int totalProbes = 0;
    private int totalParkings = 0;

    public Week__1_2() {
        for (int i = 0; i < TOTAL_SPOTS; i++) {
            spots[i] = new ParkingSpot();
        }
    }

    // Hash function: licensePlate → preferred spot
    private int hash(String licensePlate) {
        return Math.abs(licensePlate.hashCode()) % TOTAL_SPOTS;
    }

    // Park vehicle using linear probing
    public String parkVehicle(String licensePlate) {
        int preferred = hash(licensePlate);
        int probes = 0;

        for (int i = 0; i < TOTAL_SPOTS; i++) {
            int idx = (preferred + i) % TOTAL_SPOTS;
            probes++;
            if (spots[idx].status == SpotStatus.EMPTY || spots[idx].status == SpotStatus.DELETED) {
                spots[idx].licensePlate = licensePlate;
                spots[idx].entryTime = System.currentTimeMillis();
                spots[idx].status = SpotStatus.OCCUPIED;
                occupiedCount++;
                totalProbes += (probes - 1);
                totalParkings++;
                return "Assigned spot #" + idx + " (" + (probes - 1) + " probes)";
            }
        }
        return "Parking lot full!";
    }

    // Exit vehicle
    public String exitVehicle(String licensePlate) {
        int preferred = hash(licensePlate);

        for (int i = 0; i < TOTAL_SPOTS; i++) {
            int idx = (preferred + i) % TOTAL_SPOTS;
            if (spots[idx].status == SpotStatus.OCCUPIED && spots[idx].licensePlate.equals(licensePlate)) {
                long durationMs = System.currentTimeMillis() - spots[idx].entryTime;
                double hours = durationMs / (1000.0 * 60 * 60);
                double fee = hours * 5.0; // $5 per hour

                spots[idx].status = SpotStatus.DELETED;
                occupiedCount--;
                return "Spot #" + idx + " freed, Duration: " +
                        String.format("%.2f", hours) + "h, Fee: $" + String.format("%.2f", fee);
            }
        }
        return "Vehicle not found!";
    }

    // Find nearest available spot to entrance (spot #0)
    public String findNearestAvailable() {
        for (int i = 0; i < TOTAL_SPOTS; i++) {
            if (spots[i].status == SpotStatus.EMPTY || spots[i].status == SpotStatus.DELETED) {
                return "Nearest available spot: #" + i;
            }
        }
        return "No available spots!";
    }

    // Parking statistics
    public String getStatistics() {
        double occupancy = (occupiedCount * 100.0) / TOTAL_SPOTS;
        double avgProbes = totalParkings == 0 ? 0 : (totalProbes * 1.0 / totalParkings);
        return "Occupancy: " + String.format("%.1f", occupancy) + "%, Avg Probes: " +
                String.format("%.2f", avgProbes) + ", Peak Hour: 2-3 PM (simulated)";
    }

    // Demo
    public static void main(String[] args) throws InterruptedException {
        Week__1_2 system = new Week__1_2();

        System.out.println(system.parkVehicle("ABC-1234")); // Assigned spot
        System.out.println(system.parkVehicle("ABC-1235")); // Collision → next spot
        System.out.println(system.parkVehicle("XYZ-9999")); // Collision chain

        Thread.sleep(2000); // simulate parking duration
        System.out.println(system.exitVehicle("ABC-1234")); // Fee calculation

        System.out.println(system.findNearestAvailable()); // Nearest free spot
        System.out.println(system.getStatistics()); // Stats
    }
}
