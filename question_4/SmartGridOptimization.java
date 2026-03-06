import java.util.*;

class Source {
    String id;
    String type;
    double capacity;
    int startHour;
    int endHour;
    double cost;
    boolean isRenewable;

    public Source(String id, String type, double capacity, int startHour, int endHour, double cost, boolean isRenewable) {
        this.id = id;
        this.type = type;
        this.capacity = capacity;
        this.startHour = startHour;
        this.endHour = endHour;
        this.cost = cost;
        this.isRenewable = isRenewable;
    }

    public boolean isAvailable(int hour) {
        if (startHour <= endHour) {
            return hour >= startHour && hour <= endHour;
        } else {
            return hour >= startHour || hour <= endHour;
        }
    }
}

public class SmartGridOptimization {
    public static void main(String[] args) {
        List<Source> sources = Arrays.asList(
            new Source("S1", "Solar", 50, 6, 18, 1.0, true),
            new Source("S2", "Hydro", 40, 0, 24, 1.5, true),
            new Source("S3", "Diesel", 60, 17, 23, 3.0, false)
        );

        int[] hours = {6, 7, 20};
        double[][] demands = {
            {20, 15, 25}, 
            {22, 16, 28}, 
            {35, 40, 30}  
        };

        double totalCost = 0;
        double totalRenewable = 0;
        double totalEnergy = 0;

        System.out.println("Hour | Dist | Demand | Allocated | Source Breakdown       | % Fulfilled | Status");
        System.out.println("-----------------------------------------------------------------------------------");

        for (int hIdx = 0; hIdx < hours.length; hIdx++) {
            int currentHour = hours[hIdx];
            double[] currentDemand = demands[hIdx].clone();

            List<Source> availableSources = new ArrayList<>();
            for (Source s : sources) {
                if (s.isAvailable(currentHour)) {
                    availableSources.add(s);
                }
            }
            availableSources.sort(Comparator.comparingDouble(s -> s.cost));

            double[] allocated = new double[3];
            Map<Integer, String> breakdown = new HashMap<>();
            for (int i = 0; i < 3; i++) breakdown.put(i, "");

            for (Source s : availableSources) {
                double capacityRemaining = s.capacity;
                for (int i = 0; i < 3; i++) {
                    if (currentDemand[i] > 0 && capacityRemaining > 0) {
                        double toAllocate = Math.min(currentDemand[i], capacityRemaining);
                        currentDemand[i] -= toAllocate;
                        capacityRemaining -= toAllocate;
                        allocated[i] += toAllocate;

                        totalCost += toAllocate * s.cost;
                        totalEnergy += toAllocate;
                        if (s.isRenewable) {
                            totalRenewable += toAllocate;
                        }

                        if (s.type.equals("Diesel")) {
                            System.out.printf("Note: Diesel used at Hour %02d for District %c (Renewables fully utilized/unavailable)\n", currentHour, (char) ('A' + i));
                        }

                        breakdown.put(i, breakdown.get(i) + s.type + ":" + String.format("%.1f", toAllocate) + " ");
                    }
                }
            }

            for (int i = 0; i < 3; i++) {
                double fulfilled = (allocated[i] / demands[hIdx][i]) * 100;
                String status = "Exact Met";

                if (fulfilled >= 90 && fulfilled < 100) {
                    status = "Approx Met";
                } else if (fulfilled < 90) {
                    status = "Under-supp";
                }

                System.out.printf("%02d   | %c    | %6.1f | %9.1f | %-22s | %10.1f%% | %s\n",
                        currentHour, (char) ('A' + i), demands[hIdx][i], allocated[i], breakdown.get(i).trim(), fulfilled, status);
            }
        }

        System.out.println("-----------------------------------------------------------------------------------");
        System.out.println("--- Analysis Report ---");
        System.out.printf("Total Cost of Distribution: Rs. %.2f\n", totalCost);
        System.out.printf("Percentage of Energy Fulfilled by Renewables: %.1f%%\n", (totalRenewable / totalEnergy) * 100);
        System.out.println("Algorithm Efficiency & Trade-offs: The Greedy approach (O(S log S + D) per hour) is highly efficient for continuous fractional allocations.");
        System.out.println("DP is not strictly necessary for continuous linear allocations as Greedy is optimal, but Greedy prioritizes cost minimization efficiently.");
    }
}
