import javax.swing.*;
import java.awt.*;
import java.io.BufferedReader;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

class Spot {
    String name;
    double lat, lon, fee, timeToVisitHours = 2.0;
    List<String> tags;

    public Spot(String name, double lat, double lon, double fee, String tags) {
        this.name = name;
        this.lat = lat;
        this.lon = lon;
        this.fee = fee;
        this.tags = Arrays.asList(tags.replace("\"", "").split(";"));
    }
}

public class TouristSpotOptimizer extends JFrame {
    private List<Spot> spots = new ArrayList<>();
    private JTextField budgetField, timeField, tagsField;
    private JTextArea resultArea;
    private JPanel mapPanel;
    private List<Spot> itinerary = new ArrayList<>();

    public TouristSpotOptimizer() {
        setTitle("Tourist Spot Optimizer - Heuristic Planner");
        setSize(1000, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        loadData();

        JPanel inputPanel = new JPanel(new GridLayout(4, 2));
        inputPanel.add(new JLabel("Max Budget (Rs):"));
        budgetField = new JTextField("1000");
        inputPanel.add(budgetField);
        inputPanel.add(new JLabel("Total Time Available (Hours):"));
        timeField = new JTextField("8.0");
        inputPanel.add(timeField);
        inputPanel.add(new JLabel("Interests (comma separated):"));
        tagsField = new JTextField("culture,nature");
        inputPanel.add(tagsField);

        JButton runButton = new JButton("Generate Optimal Itinerary");
        runButton.addActionListener(e -> runOptimization());
        inputPanel.add(runButton);

        resultArea = new JTextArea();
        resultArea.setEditable(false);

        mapPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (spots.isEmpty()) return;
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                double minLat = spots.stream().mapToDouble(s -> s.lat).min().orElse(0);
                double maxLat = spots.stream().mapToDouble(s -> s.lat).max().orElse(0);
                double minLon = spots.stream().mapToDouble(s -> s.lon).min().orElse(0);
                double maxLon = spots.stream().mapToDouble(s -> s.lon).max().orElse(0);
                
                int padding = 40;
                int w = getWidth() - padding * 2;
                int h = getHeight() - padding * 2;
                
                g2.setColor(Color.LIGHT_GRAY);
                for (Spot s : spots) {
                    int x = padding + (int)((s.lon - minLon) / (maxLon - minLon) * w);
                    int y = getHeight() - padding - (int)((s.lat - minLat) / (maxLat - minLat) * h);
                    g2.fillOval(x - 5, y - 5, 10, 10);
                    g2.drawString(s.name, x + 10, y);
                }
                
                if (itinerary.size() > 0) {
                    g2.setColor(Color.BLUE);
                    g2.setStroke(new BasicStroke(2));
                    for (int i = 0; i < itinerary.size() - 1; i++) {
                        Spot s1 = itinerary.get(i);
                        Spot s2 = itinerary.get(i+1);
                        int x1 = padding + (int)((s1.lon - minLon) / (maxLon - minLon) * w);
                        int y1 = getHeight() - padding - (int)((s1.lat - minLat) / (maxLat - minLat) * h);
                        int x2 = padding + (int)((s2.lon - minLon) / (maxLon - minLon) * w);
                        int y2 = getHeight() - padding - (int)((s2.lat - minLat) / (maxLat - minLat) * h);
                        
                        g2.drawLine(x1, y1, x2, y2);
                        g2.setColor(Color.RED);
                        g2.fillOval(x1 - 6, y1 - 6, 12, 12);
                        g2.setColor(Color.BLUE);
                    }
                    Spot last = itinerary.get(itinerary.size() - 1);
                    int xL = padding + (int)((last.lon - minLon) / (maxLon - minLon) * w);
                    int yL = getHeight() - padding - (int)((last.lat - minLat) / (maxLat - minLat) * h);
                    g2.setColor(Color.RED);
                    g2.fillOval(xL - 6, yL - 6, 12, 12);
                }
            }
        };
        mapPanel.setPreferredSize(new Dimension(500, 600));

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, new JScrollPane(resultArea), mapPanel);
        splitPane.setDividerLocation(400);

        add(inputPanel, BorderLayout.NORTH);
        add(splitPane, BorderLayout.CENTER);
    }

    private String[] parseCsvLine(String line) {
        List<String> tokens = new ArrayList<>();
        StringBuilder sb = new StringBuilder();
        boolean inQuotes = false;
        for (char c : line.toCharArray()) {
            if (c == '"') { inQuotes = !inQuotes; }
            else if (c == ',' && !inQuotes) { tokens.add(sb.toString()); sb.setLength(0); }
            else { sb.append(c); }
        }
        tokens.add(sb.toString());
        return tokens.toArray(new String[0]);
    }

    private void loadData() {
        try (BufferedReader br = new BufferedReader(new FileReader("sample_tourist_spots.csv"))) {
            String line;
            br.readLine();
            while ((line = br.readLine()) != null && !line.isBlank()) {
                String[] vals = parseCsvLine(line);
                if (vals.length >= 7) {
                    spots.add(new Spot(vals[0], Double.parseDouble(vals[1]), Double.parseDouble(vals[2]), Double.parseDouble(vals[3]), vals[6]));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private double dist(Spot a, Spot b) {
        return Math.sqrt(Math.pow(a.lat - b.lat, 2) + Math.pow(a.lon - b.lon, 2)) * 100;
    }

    private void runOptimization() {
        double maxBudget = Double.parseDouble(budgetField.getText());
        double maxTime = Double.parseDouble(timeField.getText());
        List<String> userTags = Arrays.asList(tagsField.getText().toLowerCase().split(","));

        resultArea.setText("🏃 Running Optimization...\n\n");
        
        List<Spot> unvisited = new ArrayList<>(spots);
        itinerary.clear();
        double currentCost = 0;
        double currentTime = 0;
        Spot currentLoc = unvisited.remove(0);
        itinerary.add(currentLoc);
        currentCost += currentLoc.fee;
        currentTime += currentLoc.timeToVisitHours;
        
        StringBuilder sbHeuristic = new StringBuilder("--- HEURISTIC SOLUTION (GREEDY) ---\n");
        
        while (!unvisited.isEmpty()) {
            Spot bestChoice = null;
            double bestScore = -1;

            for (Spot s : unvisited) {
                double travelCost = dist(currentLoc, s) * 50; 
                double travelTime = dist(currentLoc, s) * 0.5; 

                if (currentCost + travelCost + s.fee <= maxBudget && currentTime + travelTime + s.timeToVisitHours <= maxTime) {
                    int matchTags = 0;
                    for (String t : s.tags) if (userTags.contains(t.trim())) matchTags++;

                    double score = (matchTags * 100) - (travelCost + s.fee) - (travelTime * 10);
                    if (score > bestScore || bestChoice == null) {
                        bestScore = score;
                        bestChoice = s;
                    }
                }
            }

            if (bestChoice != null) {
                double tCost = dist(currentLoc, bestChoice) * 50;
                double tTime = dist(currentLoc, bestChoice) * 0.5;
                
                currentCost += tCost + bestChoice.fee;
                currentTime += tTime + bestChoice.timeToVisitHours;
                itinerary.add(bestChoice);
                unvisited.remove(bestChoice);
                currentLoc = bestChoice;

                sbHeuristic.append("-> ").append(bestChoice.name).append("\n");
                sbHeuristic.append("   (Selected due to high interest match & cost efficiency. Cost: ").append(currentCost).append(", Time: ").append(currentTime).append(")\n");
            } else {
                break;
            }
        }

        sbHeuristic.append(String.format("\nTOTAL HEURISTIC: %d Spots | Cost: Rs%.1f | Time: %.1f hours\n\n", itinerary.size(), currentCost, currentTime));
        resultArea.append(sbHeuristic.toString());
        mapPanel.repaint();

        runBruteForce(maxBudget, maxTime, userTags);
    }

    private void runBruteForce(double maxBudget, double maxTime, List<String> userTags) {
        StringBuilder sbBrute = new StringBuilder("--- BRUTE FORCE SOLUTION (Comparing all " + spots.size() + " spots) ---\n");
        List<List<Spot>> allPaths = new ArrayList<>();
        generatePermutations(spots, new ArrayList<>(), allPaths);

        List<Spot> bestPath = null;
        int maxMatchedTags = -1;
        double minCost = Double.MAX_VALUE;

        for (List<Spot> path : allPaths) {
            double cost = 0;
            double time = 0;
            int tagsMatched = 0;
            Spot cur = path.get(0);
            cost += cur.fee;
            time += cur.timeToVisitHours;
            for (String t : cur.tags) if (userTags.contains(t.trim())) tagsMatched++;

            List<Spot> validPath = new ArrayList<>();
            validPath.add(cur);

            for (int i = 1; i < path.size(); i++) {
                Spot s = path.get(i);
                double tCost = dist(cur, s) * 50;
                double tTime = dist(cur, s) * 0.5;

                if (cost + tCost + s.fee <= maxBudget && time + tTime + s.timeToVisitHours <= maxTime) {
                    cost += tCost + s.fee;
                    time += tTime + s.timeToVisitHours;
                    for (String str : s.tags) if (userTags.contains(str.trim())) tagsMatched++;
                    validPath.add(s);
                    cur = s;
                } else break;
            }

            if (tagsMatched > maxMatchedTags || (tagsMatched == maxMatchedTags && cost < minCost)) {
                maxMatchedTags = tagsMatched;
                minCost = cost;
                bestPath = validPath;
            }
        }

        if (bestPath != null) {
            for (Spot s : bestPath) sbBrute.append("-> ").append(s.name).append("\n");
            sbBrute.append(String.format("\nTOTAL BRUTE FORCE: %d Spots | Matched Tags: %d | Cost: Rs%.1f\n",
                bestPath.size(), maxMatchedTags, minCost));
        }
        sbBrute.append("\n--- Accuracy vs Performance Trade-off ---\n");
        sbBrute.append("Heuristic (Greedy): O(N^2) — fast, near-optimal. May miss a globally better route.\n");
        sbBrute.append("Brute Force:        O(N!) — exact optimal, but unscalable (5 spots = 120 paths, 10 spots = 3.6M paths).\n");
        sbBrute.append("For Nepal tourism scenarios (20+ spots), heuristic is the practical choice.\n");
        resultArea.append(sbBrute.toString());
    }

    private void generatePermutations(List<Spot> original, List<Spot> current, List<List<Spot>> allPaths) {
        if (current.size() == original.size()) {
            allPaths.add(new ArrayList<>(current));
            return;
        }
        for (Spot s : original) {
            if (!current.contains(s)) {
                current.add(s);
                generatePermutations(original, current, allPaths);
                current.remove(s);
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new TouristSpotOptimizer().setVisible(true);
        });
    }
}
