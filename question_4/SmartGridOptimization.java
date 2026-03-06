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

    static double[] greedyAllocate(double[] demand, List<Source> sortedSources, int hour,
                                    double[] totalCostRef, double[] totalRenewableRef, double[] totalEnergyRef,
                                    List<String> dieselLog) {
        double[] remaining = demand.clone();
        double[] allocated = new double[demand.length];
        double[][] sourceUsage = new double[sortedSources.size()][demand.length];
        boolean[] usedDiesel = new boolean[demand.length];

        for (int s = 0; s < sortedSources.size(); s++) {
            Source src = sortedSources.get(s);
            double cap = src.capacity;
            for (int i = 0; i < demand.length; i++) {
                if (remaining[i] > 0 && cap > 0) {
                    double give = Math.min(remaining[i], cap);
                    remaining[i] -= give;
                    cap -= give;
                    allocated[i] += give;
                    sourceUsage[s][i] = give;
                    totalCostRef[0] += give * src.cost;
                    totalEnergyRef[0] += give;
                    if (src.isRenewable) totalRenewableRef[0] += give;
                    if (!src.isRenewable) usedDiesel[i] = true;
                }
            }
        }

        for (int i = 0; i < demand.length; i++) {
            if (usedDiesel[i]) {
                dieselLog.add(String.format(
                    "  Hour %02d, District %c: Diesel used (renewables exhausted; renewables max = Solar+Hydro = 90 kWh, demand high)",
                    hour, (char)('A' + i)));
            }
        }
        return allocated;
    }

    public static void main(String[] args) {
        List<Source> sources = Arrays.asList(
            new Source("S1", "Solar",  50, 6,  18, 1.0, true),
            new Source("S2", "Hydro",  40, 0,  24, 1.5, true),
            new Source("S3", "Diesel", 60, 17, 23, 3.0, false)
        );

        int[] hours = {
            0,  1,  2,  3,  4,  5,
            6,  7,  8,  9,  10, 11,
            12, 13, 14, 15, 16, 17,
            18, 19, 20, 21, 22, 23
        };

        double[][] demands = {
            {12, 10, 15}, {10,  8, 12}, {10,  8, 12}, {10,  8, 12}, {12, 10, 14}, {15, 12, 18},
            {20, 15, 25}, {22, 16, 28}, {25, 20, 30}, {28, 22, 32}, {30, 25, 35}, {32, 28, 38},
            {35, 30, 40}, {35, 30, 40}, {33, 28, 38}, {30, 25, 35}, {28, 22, 32}, {35, 30, 45},
            {40, 35, 50}, {38, 32, 48}, {35, 40, 30}, {30, 35, 28}, {25, 28, 22}, {18, 15, 20}
        };

        double[] totalCostRef      = {0};
        double[] totalRenewableRef = {0};
        double[] totalEnergyRef    = {0};
        List<String> dieselLog     = new ArrayList<>();

        System.out.println("=== Smart Energy Grid Load Distribution Report ===\n");
        System.out.printf("%-4s | %-4s | %7s | %9s | %-24s | %11s | %-10s%n",
            "Hour", "Dist", "Demand", "Allocated", "Source Breakdown", "% Fulfilled", "Status");
        System.out.println("_".repeat(80));

        for (int hIdx = 0; hIdx < hours.length; hIdx++) {
            int h = hours[hIdx];
            double[] demand = demands[hIdx];

            List<Source> available = new ArrayList<>();
            for (Source s : sources) if (s.isAvailable(h)) available.add(s);
            available.sort(Comparator.comparingDouble(s -> s.cost));

            double[] allocated = greedyAllocate(demand, available, h,
                totalCostRef, totalRenewableRef, totalEnergyRef, dieselLog);

            Map<Integer, StringBuilder> breakdown = new HashMap<>();
            for (int i = 0; i < 3; i++) breakdown.put(i, new StringBuilder());
            double[] tmpAlloc = demand.clone();
            for (Source src : available) {
                double cap = src.capacity;
                for (int i = 0; i < 3; i++) {
                    if (tmpAlloc[i] > 0 && cap > 0) {
                        double give = Math.min(tmpAlloc[i], cap);
                        tmpAlloc[i] -= give;
                        cap -= give;
                        breakdown.get(i).append(src.type).append(":").append(String.format("%.0f", give)).append(" ");
                    }
                }
            }

            for (int i = 0; i < 3; i++) {
                double pct     = (allocated[i] / demand[i]) * 100;
                double lower   = demand[i] * 0.90;
                double actual  = allocated[i];
                String status;
                if (actual >= demand[i] - 0.001) {
                    status = "Exact Met";
                } else if (actual >= lower) {
                    status = "Approx Met (±10%)";
                } else {
                    status = "Under-supplied";
                }
                System.out.printf("%04d | %c    | %7.1f | %9.1f | %-24s | %10.1f%% | %s%n",
                    h, (char)('A' + i), demand[i], actual,
                    breakdown.get(i).toString().trim(), pct, status);
            }
        }

        System.out.println("_".repeat(80));
        System.out.println("\n=== Analysis Report ===");
        System.out.printf("Total Cost of Distribution       : Rs. %.2f%n", totalCostRef[0]);
        System.out.printf("Total Energy Distributed         : %.1f kWh%n", totalEnergyRef[0]);
        System.out.printf("Energy from Renewables           : %.1f kWh (%.1f%%)%n",
            totalRenewableRef[0], (totalRenewableRef[0] / totalEnergyRef[0]) * 100);
        System.out.printf("Energy from Diesel               : %.1f kWh (%.1f%%)%n",
            totalEnergyRef[0] - totalRenewableRef[0],
            ((totalEnergyRef[0] - totalRenewableRef[0]) / totalEnergyRef[0]) * 100);

        System.out.println("\nDiesel Usage Details:");
        if (dieselLog.isEmpty()) {
            System.out.println("  No diesel was used.");
        } else {
            Set<String> seen = new LinkedHashSet<>(dieselLog);
            for (String entry : seen) System.out.println(entry);
        }

        System.out.println("\nAlgorithm Efficiency & Trade-offs:");
        System.out.println("  Greedy Strategy: O(S log S + D) per hour, where S = #sources, D = #districts.");
        System.out.println("  Cheapest sources (Solar Rs.1.0, then Hydro Rs.1.5) are used first each hour.");
        System.out.println("  Diesel (Rs.3.0) is a last resort, available only 17:00-23:00.");
        System.out.println("  ±10% flexibility ensures feasibility when total renewable capacity < total demand.");
        System.out.println("  Trade-off: Greedy minimises cost per hour independently; it is globally optimal here");
        System.out.println("  because the cost function is linear and source capacities are non-overlapping per hour.");
    }
}
