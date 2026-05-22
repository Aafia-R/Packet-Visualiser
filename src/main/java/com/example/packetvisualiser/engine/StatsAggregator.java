package com.example.packetvisualiser.engine;

import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

public class StatsAggregator {
    private static final AtomicLong totalBytes = new AtomicLong(0);
    private static final AtomicLong totalPackets = new AtomicLong(0);
    private static final AtomicLong activeThreats = new AtomicLong(0);
    private static double networkHealthScore = 100.0;
    private static long firstPacketTs = 0L;

    private static final Map<String, Long> countryStats = new ConcurrentHashMap<>();
    private static final Map<String, Long> protocolStats = new ConcurrentHashMap<>();
    private static final Set<String> uniqueIps = ConcurrentHashMap.newKeySet();
    private static final Map<String, Long> srcIpCounts = new ConcurrentHashMap<>();
    private static final LinkedList<Long> packetTimestamps = new LinkedList<>();
    private static final LinkedList<long[]> packetSizeTimeline = new LinkedList<>();
    private static final LinkedList<String> recentThreats = new LinkedList<>();
    private static final int MAX_THREAT_LOG = 50;
    private static int packetsSincePrune = 0;
    private static final int PRUNE_INTERVAL = 100;
    private static final ConcurrentHashMap<String, DestPoint> destPoints = new ConcurrentHashMap<>();

    public static class DestPoint {
        public final double lat;
        public final double lon;
        public final String riskType;
        public final String activity;
        public final String ip;
        public long count;

        public DestPoint(double lat, double lon, String riskType, String activity, String ip) {
            this.lat = lat; this.lon = lon; this.riskType = riskType;
            this.activity = activity; this.ip = ip; this.count = 1;
        }
    }

    public static List<DestPoint> getDestPoints() {
        return destPoints.values().stream()
                .sorted((a, b) -> Long.compare(b.count, a.count))
                .limit(50)
                .collect(Collectors.toList());
    }

    private StatsAggregator() {}

    public static Map<String, Long> getProtocolStats() {
        return protocolStats;
    }

    public static Map<String, Long> getCountryStats() {
        return countryStats;
    }

    public static synchronized double getHealthScore() {
        return networkHealthScore;
    }

    public static long getTotalPackets() {
        return totalPackets.get();
    }

    public static synchronized long getPacketsPerSecond() {
        long cutoff = System.currentTimeMillis() - 5_000L;
        long count = 0;
        for (int i = packetTimestamps.size() - 1; i >= 0; i--) {
            if (packetTimestamps.get(i) >= cutoff) {
                count++;
            } else {
                break;
            }
        }
        return count;
    }

    public static List<Map.Entry<String, Long>> getTopTalkers(int limit) {
        return srcIpCounts.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(limit)
                .toList();
    }

    public static long getTotalBytes() {
        return totalBytes.get();
    }

    public static long getActiveThreatCount() {
        return activeThreats.get();
    }

    public static long getUniqueIpCount() {
        return uniqueIps.size();
    }

    public static synchronized List<String> getRecentThreats() {
        return new LinkedList<>(recentThreats);
    }

    public static synchronized int getBandwidthUtilizationPercent() {
        if (firstPacketTs == 0L || packetSizeTimeline.isEmpty()) {
            return 0;
        }
        long now = System.currentTimeMillis();
        long windowMs = 5_000L;
        long cutoff = now - windowMs;
        long bytesInWindow = 0L;
        for (int i = packetSizeTimeline.size() - 1; i >= 0; i--) {
            long[] sample = packetSizeTimeline.get(i);
            if (sample[0] < cutoff) break;
            bytesInWindow += sample[1];
        }

        double bytesPerSecond = bytesInWindow / 5.0;
        // 100 Mbps reference link ~= 12.5 MB/s
        double baselineBytesPerSecond = 12_500_000.0;
        double pct = (bytesPerSecond / baselineBytesPerSecond) * 100.0;
        return (int) Math.max(0, Math.min(100, Math.round(pct)));
    }

    public static synchronized void processEventForStats(NetworkEvent event) {
        long now = System.currentTimeMillis();
        if (firstPacketTs == 0L) {
            firstPacketTs = now;
        }

        totalBytes.addAndGet(event.getPacketSize());
        totalPackets.incrementAndGet();
        packetTimestamps.addLast(now);
        packetSizeTimeline.addLast(new long[]{now, event.getPacketSize()});
        packetsSincePrune++;
        if (packetsSincePrune >= PRUNE_INTERVAL) {
            pruneOldPackets(now);
            packetsSincePrune = 0;
        }

        if (event.getSrcIp() != null) {
            srcIpCounts.merge(event.getSrcIp(), 1L, Long::sum);
        }

        String proto = event.getProtocol();
        protocolStats.put(proto, protocolStats.getOrDefault(proto, 0L) + 1);

        if (event.getSrcIp() != null) uniqueIps.add(event.getSrcIp());
        if (event.getDstIp() != null) uniqueIps.add(event.getDstIp());

        String loc = event.getLocation();
        String country = "Local";
        if (loc != null && loc.contains(",")) {
            country = loc.split(",")[1].trim();
        }
        countryStats.put(country, countryStats.getOrDefault(country, 0L) + 1);

        String risk = event.getRiskStatus() == null ? "" : event.getRiskStatus().toLowerCase();
        boolean isSafe = risk.contains("safe") || risk.contains("✅");
        if (!isSafe) {
            networkHealthScore = Math.max(0, networkHealthScore - 0.9);
            activeThreats.incrementAndGet();
            String threatLine = "[" + event.getTimestamp() + "] " + event.getActivity() + " from " + event.getLocation() + " — " + event.getRiskStatus();
            recentThreats.addFirst(threatLine);
            if (recentThreats.size() > MAX_THREAT_LOG) {
                recentThreats.removeLast();
            }
        } else {
            // Gradual recovery on safe traffic so score doesn't only trend downward.
            networkHealthScore = Math.min(100, networkHealthScore + 0.15);
        }

        // Track destination points for map visualization
        if (event.getLat() != 0 && event.getDstIp() != null) {
            String riskType;
            if (isSafe) riskType = "secure";
            else if (risk.contains("vpn") || risk.contains("tor") || risk.contains("proxy")) riskType = "privacy";
            else riskType = "malicious";

            String key = event.getDstIp();
            DestPoint existing = destPoints.get(key);
            if (existing != null) {
                existing.count++;
            } else {
                destPoints.put(key, new DestPoint(event.getLat(), event.getLon(),
                        riskType, event.getActivity(), key));
            }
        }

    }

    private static void pruneOldPackets(long nowMs) {
        long cutoff = nowMs - 60_000L;
        while (!packetTimestamps.isEmpty() && packetTimestamps.getFirst() < cutoff) {
            packetTimestamps.removeFirst();
        }
        while (!packetSizeTimeline.isEmpty() && packetSizeTimeline.getFirst()[0] < cutoff) {
            packetSizeTimeline.removeFirst();
        }
    }
}
