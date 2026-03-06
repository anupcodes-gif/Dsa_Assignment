import java.util.HashMap;
import java.util.Map;

public class RepeaterPlacement {
    public int maxCoveredHomes(int[][] customerLocations) {
        int n = customerLocations.length;
        if (n <= 2) {
            return n;
        }
        int maxPoints = 0;
        for (int i = 0; i < n; i++) {
            Map<String, Integer> slopes = new HashMap<>();
            int duplicates = 0;
            int currentMax = 0;
            for (int j = i + 1; j < n; j++) {
                int dx = customerLocations[j][0] - customerLocations[i][0];
                int dy = customerLocations[j][1] - customerLocations[i][1];
                if (dx == 0 && dy == 0) {
                    duplicates++;
                    continue;
                }
                int gcd = gcd(dx, dy);
                dx /= gcd;
                dy /= gcd;
                if (dx < 0 || (dx == 0 && dy < 0)) {
                    dx = -dx;
                    dy = -dy;
                }
                String slope = dx + "," + dy;
                slopes.put(slope, slopes.getOrDefault(slope, 0) + 1);
                currentMax = Math.max(currentMax, slopes.get(slope));
            }
            maxPoints = Math.max(maxPoints, currentMax + duplicates + 1);
        }
        return maxPoints;
    }

    private int gcd(int a, int b) {
        if (b == 0) {
            return a;
        }
        return gcd(b, a % b);
    }
    
    public static void main(String[] args) {
        RepeaterPlacement rp = new RepeaterPlacement();
        int[][] locations1 = {{1,1}, {2,2}, {3,3}};
        System.out.println(rp.maxCoveredHomes(locations1));
        
        int[][] locations2 = {{1,1}, {3,2}, {5,3}, {4,1}, {2,3}, {1,4}};
        System.out.println(rp.maxCoveredHomes(locations2));
    }
}
