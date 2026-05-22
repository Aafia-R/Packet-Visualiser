package com.example.packetvisualiser.ui;

import com.example.packetvisualiser.engine.StatsAggregator;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.TextArea;
import javafx.scene.shape.Circle;
import javafx.util.Duration;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class DashboardController {

    @FXML private Label lblTotalPackets;
    @FXML private Label lblBandwidth;
    @FXML private Label lblUniqueIps;
    @FXML private ProgressBar bandwidthBar;

    @FXML private Label lblHealthScore;
    @FXML private Label lblHealthStatus;
    @FXML private Circle healthRing;
    @FXML private PieChart chartProtocols;
    @FXML private BarChart<String, Number> chartCountries;
    @FXML private CategoryAxis countryAxis;

    @FXML private TextArea txtSecurityLog;
    @FXML private TextArea txtTopTalkers;

    @FXML
    public void initialize() {
        countryAxis.setTickLabelRotation(-45);
        countryAxis.setTickLabelGap(2);

        refreshDashboard();

        Timeline heartbeat = new Timeline(new KeyFrame(Duration.seconds(8), event -> refreshDashboard()));
        heartbeat.setCycleCount(Timeline.INDEFINITE);
        heartbeat.play();
    }

    private void refreshDashboard() {
        Platform.runLater(() -> {
            updateMetricCards();
            updateHealthScore();
            updateCountryChart();
            updateProtocolChart();
            updateSecurityLog();
            updateTopTalkers();
        });
    }

    private void updateMetricCards() {
        lblTotalPackets.setText(String.format("%,d", StatsAggregator.getPacketsPerSecond() / 5));

        int bandwidthPct = StatsAggregator.getBandwidthUtilizationPercent();
        lblBandwidth.setText(bandwidthPct + "%");
        bandwidthBar.setProgress(bandwidthPct / 100.0);

        lblUniqueIps.setText(String.format("%,d", StatsAggregator.getUniqueIpCount()));
    }

    private void updateHealthScore() {
        double score = StatsAggregator.getHealthScore();
        lblHealthScore.setText((int) score + "%");

        if (score >= 85) {
            lblHealthScore.setStyle("-fx-text-fill: #52dc93;");
            lblHealthStatus.setText("SAFE");
            lblHealthStatus.setStyle("-fx-text-fill: #52dc93;");
            healthRing.setStyle("-fx-stroke: #52dc93; -fx-stroke-width: 14;");
        } else if (score >= 60) {
            lblHealthScore.setStyle("-fx-text-fill: #f4be57;");
            lblHealthStatus.setText("WARNING");
            lblHealthStatus.setStyle("-fx-text-fill: #f4be57;");
            healthRing.setStyle("-fx-stroke: #f4be57; -fx-stroke-width: 14;");
        } else {
            lblHealthScore.setStyle("-fx-text-fill: #f06a5f;");
            lblHealthStatus.setText("DANGER");
            lblHealthStatus.setStyle("-fx-text-fill: #f06a5f;");
            healthRing.setStyle("-fx-stroke: #f06a5f; -fx-stroke-width: 14;");
        }
    }

    private void updateCountryChart() {
        chartCountries.getData().clear();
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        Map<String, Long> stats = StatsAggregator.getCountryStats();
        Set<String> usedLabels = new HashSet<>();

        stats.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(4)
                .forEach(entry -> {
                    String countryLabel = makeUniqueLabel(normalizeCountryLabel(entry.getKey()), usedLabels);
                    series.getData().add(new XYChart.Data<>(countryLabel, entry.getValue()));
                });

        chartCountries.getData().add(series);
    }

    private String normalizeCountryLabel(String country) {
        if (country == null) return "Unknown";
        String c = country.trim();
        if (c.equalsIgnoreCase("United States")) return "USA";
        if (c.equalsIgnoreCase("United Kingdom")) return "UK";
        if (c.equalsIgnoreCase("United Arab Emirates")) return "UAE";
        if (c.equalsIgnoreCase("Australia")) return "AUS";
        if (c.equalsIgnoreCase("Canada")) return "CAN";
        if (c.equalsIgnoreCase("Ireland")) return "IRL";
        if (c.length() > 8) {
            int mid = c.length() / 2;
            int space = c.lastIndexOf(' ', mid);
            if (space > 0) mid = space;
            return c.substring(0, mid).trim() + "\n" + c.substring(mid).trim();
        }
        return c;
    }

    private String makeUniqueLabel(String base, Set<String> usedLabels) {
        String candidate = base;
        int i = 2;
        while (usedLabels.contains(candidate)) {
            candidate = base + i;
            i++;
        }
        usedLabels.add(candidate);
        return candidate;
    }

    private void updateProtocolChart() {
        chartProtocols.getData().clear();
        StatsAggregator.getProtocolStats().forEach((name, count) -> {
            chartProtocols.getData().add(new PieChart.Data(name, count));
        });
    }

    private void updateTopTalkers() {
        StringBuilder sb = new StringBuilder();
        long totalBytes = StatsAggregator.getTotalBytes();
        String totalStr = totalBytes > 1_000_000
                ? String.format("%.1f MB", totalBytes / 1_000_000.0)
                : String.format("%.1f KB", totalBytes / 1_000.0);
        sb.append("Total Traffic: ").append(totalStr);
        sb.append("  |  Total Packets: ").append(String.format("%,d", StatsAggregator.getTotalPackets()));
        sb.append("  |  Threats: ").append(StatsAggregator.getActiveThreatCount()).append("\n\n");

        sb.append("── Most Active Sources ──\n");
        for (Map.Entry<String, Long> entry : StatsAggregator.getTopTalkers(10)) {
            sb.append(entry.getKey()).append("  →  ").append(entry.getValue()).append(" packets\n");
        }
        txtTopTalkers.setText(sb.toString().stripTrailing());
    }

    private void updateSecurityLog() {
        StringBuilder sb = new StringBuilder();
        for (String threat : StatsAggregator.getRecentThreats()) {
            sb.append("⚠ ").append(threat).append("\n\n");
        }
        if (sb.length() == 0) {
            sb.append("No threats detected. All traffic is ✅ Safe.");
        }
        txtSecurityLog.setText(sb.toString().stripTrailing());
    }
}
