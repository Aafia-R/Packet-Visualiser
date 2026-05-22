package com.example.packetvisualiser.engine;

/**
 * Represents a geographic range of IP addresses.
 * Implements Comparable to allow for high-speed Binary Searching.
 */
public class IPRange implements Comparable<IPRange> {
    private final long startIp;
    private final long endIp;
    private final String country;
    private final String city;
    private final double latitude;
    private final double longitude;

    /**
     * CONSTRUCTOR A: The Loader
     * Used when reading the 70MB CSV file into memory.
     */
    public IPRange(long startIp, long endIp, String country, String city, double latitude, double longitude) {
        this.startIp = startIp;
        this.endIp = endIp;
        this.country = country;
        this.city = city;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    /**
     * CONSTRUCTOR B: The Search Key
     * Used to create a "dummy" object to find a live packet's IP in the list.
     */
    public IPRange(long targetIp) {
        this.startIp = targetIp;
        this.endIp = 0;
        this.country = "";
        this.city = "";
        this.latitude = 0;
        this.longitude = 0;
    }

    /**
     * The "Brain" of Binary Search.
     * Compares the starting IP of this range with another.
     */
    @Override
    public int compareTo(IPRange other) {
        // Use the built-in Long helper to avoid "overflow" errors
        return Long.compare(this.startIp, other.startIp);
    }

    // --- GETTERS (Used by the UI and Engineer Mode) ---

    public long getStartIp() { return startIp; }
    public long getEndIp() { return endIp; }
    public String getCountry() { return country; }
    public String getCity() { return city; }
    public double getLatitude() { return latitude; }
    public double getLongitude() { return longitude; }

    @Override
    public String toString() {
        return String.format("%s, %s (Lat: %.2f, Lon: %.2f)", city, country, latitude, longitude);
    }
}
