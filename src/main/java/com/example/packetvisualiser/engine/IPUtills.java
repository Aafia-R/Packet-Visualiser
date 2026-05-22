package com.example.packetvisualiser.engine;

public class IPUtills {

    // Private constructor stops people from creating an object of this utility
    private IPUtills() {}

    /**
     * Converts a String IP (8.8.8.8) to a Long (134744072)
     */
    public static long ipToLong(String ipAddress) {
        if (ipAddress == null || ipAddress.isEmpty()) return 0;

        // 1. Split the IP by the dots
        String[] octets = ipAddress.split("\\.");

        // Safety: If it's not a valid IPv4, return 0 to avoid crashing
        if (octets.length != 4) return 0;

        long result = 0;
        try {
            for (int i = 0; i < 4; i++) {
                // The power of 256 we need (3, 2, 1, or 0)
                int power = 3 - i;

                // Parse the number (e.g., "8")
                long ipPart = Long.parseLong(octets[i]);

                // BIT SHIFTING:
                // Move the number into its 8-bit slot.
                // i=0 (24 bits), i=1 (16 bits), i=2 (8 bits), i=3 (0 bits)
                result |= (ipPart << (power * 8));
            }
        } catch (NumberFormatException e) {
            return 0; // Return 0 if the IP contains letters
        }

        // We use & 0xFFFFFFFFL to make sure the number stays positive
        return result & 0xFFFFFFFFL;
    }

    /**
     * Returns true if the IP is inside your home network.
     * We use "Guard Clauses" to return immediately for speed.
     */
    public static boolean isPrivateIP(String ip) {
        if (ip == null) return false;

        // Localhost (Your own machine)
        if (ip.startsWith("127.")) return true;

        // Standard Private Ranges
        if (ip.startsWith("192.168.")) return true;
        if (ip.startsWith("10.")) return true;

        // The 172.16.x.x range is also private
        if (ip.startsWith("172.")) {
            // A bit more complex, but we check if the 2nd part is 16-31
            String[] parts = ip.split("\\.");
            if (parts.length > 1) {
                int secondPart = Integer.parseInt(parts[1]);
                return secondPart >= 16 && secondPart <= 31;
            }
        }

        return false;
    }
}