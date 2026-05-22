package com.example.packetvisualiser.engine;

/**
 * Represents a specific IP range associated with a security risk (VPN, Proxy, Tor).
 */
public class IPRisk implements Comparable<IPRisk> {
    private final long startIp;
    private final long endIp;
    private final String proxyType;

    /**
     * CONSTRUCTOR 1: For loading the file.
     * We only keep the columns we need to save RAM.
     */
    public IPRisk(long startIp, long endIp, String proxyType) {
        this.startIp = startIp;
        this.endIp = endIp;
        this.proxyType = proxyType;
    }

    /**
     * CONSTRUCTOR 2: For searching.
     * Used as a "Search Key" to find an IP in the sorted list.
     */
    public IPRisk(long targetIp) {
        this.startIp = targetIp;
        this.endIp = 0;
        this.proxyType = "";
    }

    /**
     * The Logic that allows Binary Search.
     * We compare the incoming IP number against the start of our ranges.
     */
    @Override
    public int compareTo(IPRisk other) {
        return Long.compare(this.startIp, other.startIp);
    }

    // --- GETTERS ---
    public long getStartIp() { return startIp; }
    public long getEndIp() { return endIp; }
    public String getProxyType() { return proxyType; }

    @Override
    public String toString() {
        return "Risk: " + proxyType + " [" + startIp + "-" + endIp + "]";
    }
}