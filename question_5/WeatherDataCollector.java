import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

public class WeatherDataCollector extends JFrame {
    private JTable weatherTable;
    private DefaultTableModel tableModel;
    private JButton fetchButton;
    private JPanel chartPanel;
    private JLabel statusLabel;
    
    private long seqTime = 0;
    private long parTime = 0;

    private final String[] CITIES = {"Kathmandu", "Pokhara", "Biratnagar", "Nepalgunj", "Dhangadhi"};
    private final String API_KEY = "dummy_key"; 

    public WeatherDataCollector() {
        setTitle("Weather Data Collector - Observer");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        JPanel topPanel = new JPanel();
        fetchButton = new JButton("Fetch Weather (Mock/API)");
        statusLabel = new JLabel("Ready...");
        topPanel.add(fetchButton);
        topPanel.add(statusLabel);

        String[] columns = {"City", "Temperature (°C)", "Humidity (%)", "Pressure (hPa)"};
        tableModel = new DefaultTableModel(columns, 0);
        weatherTable = new JTable(tableModel);
        JScrollPane tableScroll = new JScrollPane(weatherTable);
        tableScroll.setPreferredSize(new Dimension(800, 200));

        chartPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (seqTime == 0 && parTime == 0) return;

                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight();
                int maxVal = (int) Math.max(seqTime, parTime) + 100;
                
                g2.setColor(Color.LIGHT_GRAY);
                g2.drawLine(50, h - 50, w - 50, h - 50);
                g2.drawLine(50, 50, 50, h - 50);

                int seqHeight = (int) (((double) seqTime / maxVal) * (h - 100));
                int parHeight = (int) (((double) parTime / maxVal) * (h - 100));

                g2.setColor(Color.RED);
                g2.fillRect(150, h - 50 - seqHeight, 100, seqHeight);
                g2.setColor(Color.BLACK);
                g2.drawString("Sequential (" + seqTime + " ms)", 150, h - 30);

                g2.setColor(Color.BLUE);
                g2.fillRect(w - 250, h - 50 - parHeight, 100, parHeight);
                g2.setColor(Color.BLACK);
                g2.drawString("Parallel (" + parTime + " ms)", w - 250, h - 30);
            }
        };
        chartPanel.setPreferredSize(new Dimension(800, 300));

        add(topPanel, BorderLayout.NORTH);
        add(tableScroll, BorderLayout.CENTER);
        add(chartPanel, BorderLayout.SOUTH);

        fetchButton.addActionListener(e -> startFetchingProcess());
    }

    private void startFetchingProcess() {
        fetchButton.setEnabled(false);
        tableModel.setRowCount(0);
        seqTime = 0;
        parTime = 0;
        chartPanel.repaint();

        new Thread(() -> {
            try {
                updateStatus("Running Sequential Fetch...");
                long startSeq = System.currentTimeMillis();
                for (String city : CITIES) {
                    String[] data = fetchWeatherData(city);
                    updateTable(data);
                }
                seqTime = System.currentTimeMillis() - startSeq;

                updateStatus("Waiting briefly...");
                Thread.sleep(1000); 

                SwingUtilities.invokeLater(() -> tableModel.setRowCount(0));

                updateStatus("Running Parallel Fetch...");
                long startPar = System.currentTimeMillis();
                CountDownLatch latch = new CountDownLatch(CITIES.length);
                ExecutorService executor = Executors.newFixedThreadPool(CITIES.length);

                for (String city : CITIES) {
                    executor.submit(() -> {
                        String[] data = fetchWeatherData(city);
                        updateTable(data);
                        latch.countDown();
                    });
                }

                latch.await();
                executor.shutdown();
                parTime = System.currentTimeMillis() - startPar;

                updateStatus("Done! Check the bar chart below.");
                SwingUtilities.invokeLater(() -> {
                    chartPanel.repaint();
                    fetchButton.setEnabled(true);
                });

            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }).start();
    }

    private void updateStatus(String msg) {
        SwingUtilities.invokeLater(() -> statusLabel.setText(msg));
    }

    private void updateTable(String[] rowData) {
        SwingUtilities.invokeLater(() -> tableModel.addRow(rowData));
    }

    private String[] fetchWeatherData(String city) {
        try {
            String urlStr = "https://api.openweathermap.org/data/2.5/weather?q=" + city + "&appid=" + API_KEY + "&units=metric";
            URL url = new URL(urlStr);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");

            if (conn.getResponseCode() == 200) {
                BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder response = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) response.append(line);
                reader.close();

                String json = response.toString();
                String temp = extractJsonValue(json, "\"temp\":");
                String humidity = extractJsonValue(json, "\"humidity\":");
                String pressure = extractJsonValue(json, "\"pressure\":");
                return new String[]{city, temp, humidity, pressure};
            }
        } catch (Exception e) {
        }
        
        try { Thread.sleep(800 + (long)(Math.random() * 400)); } catch (InterruptedException ignored) {}
        return new String[]{
            city, 
            String.format("%.1f", 15.0 + Math.random() * 15), 
            String.valueOf(50 + (int)(Math.random() * 40)), 
            String.valueOf(1000 + (int)(Math.random() * 20))
        };
    }

    private String extractJsonValue(String json, String key) {
        int idx = json.indexOf(key);
        if (idx == -1) return "N/A";
        int start = idx + key.length();
        int end = start;
        while (end < json.length() && (Character.isDigit(json.charAt(end)) || json.charAt(end) == '.')) {
            end++;
        }
        return json.substring(start, end).replaceAll("[^0-9.]", "");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new WeatherDataCollector().setVisible(true));
    }
}
