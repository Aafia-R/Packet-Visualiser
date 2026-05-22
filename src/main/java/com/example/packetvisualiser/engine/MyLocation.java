package com.example.packetvisualiser.engine;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class MyLocation {
    private static volatile double lat = 20.0;
    private static volatile double lon = 0.0;
    private static volatile boolean resolved = false;
    private static volatile boolean loading = false;

    private MyLocation() {}

    public static synchronized void resolve() {
        if (resolved || loading) return;
        loading = true;
        new Thread(() -> {
            try {
                URL url = new URL("http://ip-api.com/json/");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setConnectTimeout(4000);
                conn.setReadTimeout(4000);
                conn.setRequestProperty("User-Agent", "PacketVisualiser/1.0");

                String json = new BufferedReader(new InputStreamReader(conn.getInputStream())).readLine();
                if (json != null) {
                    double l = extractDouble(json, "\"lon\":");
                    double la = extractDouble(json, "\"lat\":");
                    String status = extractString(json, "\"status\":");
                    if ("\"success\"".equals(status) && la != 0.0) {
                        lat = la;
                        lon = l;
                        System.out.println("MyLocation: resolved to " + lat + ", " + lon);
                    }
                }
            } catch (Exception e) {
                System.err.println("MyLocation: could not resolve, using fallback");
            }
            resolved = true;
            loading = false;
        }).start();
    }

    private static double extractDouble(String json, String key) {
        int idx = json.indexOf(key);
        if (idx < 0) return 0;
        int start = idx + key.length();
        int end = start;
        while (end < json.length() && (Character.isDigit(json.charAt(end)) || json.charAt(end) == '.' || json.charAt(end) == '-')) end++;
        try { return Double.parseDouble(json.substring(start, end)); } catch (NumberFormatException e) { return 0; }
    }

    private static String extractString(String json, String key) {
        int idx = json.indexOf(key);
        if (idx < 0) return "";
        int start = idx + key.length();
        if (start >= json.length() || json.charAt(start) != '"') return "";
        int end = start + 1;
        while (end < json.length() && json.charAt(end) != '"') end++;
        return json.substring(start, end + 1);
    }

    public static double getLat() { return lat; }
    public static double getLon() { return lon; }
}
