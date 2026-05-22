package com.example.packetvisualiser.engine;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GeoCityService {
    // Stores the parsed ranges for Binary Search
    private static final List<IPRange> ipDatabase = new ArrayList<>(1200000);

    // Cache to store IPs we've already looked up (huge performance boost!)
    private static final Map<String, IPRange> cache = new HashMap<>();

    private GeoCityService() {}

    static {
        System.out.println("Loading City Database (70MB)... Please wait.");
        long startTime = System.currentTimeMillis();

        // Path to your CSV inside src/main/resources/data/
        try (InputStream is = GeoCityService.class.getResourceAsStream("/data/locations.csv")) {
            if (is == null) {
                System.err.println("CRITICAL: cities.csv not found!");
            } else {
                BufferedReader reader = new BufferedReader(new InputStreamReader(is));
                String line;
                while ((line = reader.readLine()) != null) {
                    String[] parts = line.split(",");
                    if (parts.length < 6) continue;

                    // Skip rows that have no city or country data (the "-" in your file)
                    if (parts[2].equals("-") || parts[3].equals("-")) continue;

                    try {
                        long start = Long.parseLong(parts[0]);
                        long end = Long.parseLong(parts[1]);
                        String country = parts[2].trim();
                        String city = parts[3].trim();
                        double lat = Double.parseDouble(parts[4]);
                        double lon = Double.parseDouble(parts[5]);

                        ipDatabase.add(new IPRange(start, end, country, city, lat, lon));
                    } catch (NumberFormatException e) {
                        // Skip header or corrupted lines
                    }
                }
                // Ensure the list is sorted for Binary Search
                Collections.sort(ipDatabase);

                long endTime = System.currentTimeMillis();
                System.out.println("City Database loaded in " + (endTime - startTime) + "ms. Rows: " + ipDatabase.size());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static IPRange findLocation(String ipStr) {
        // 1. Guard Clause: Don't search for local traffic
        if (IPUtills.isPrivateIP(ipStr)) {
            return new IPRange(0, 0, "Local", "Home Network", 0, 0);
        }

        // 2. Cache Check: Did we find this IP recently?
        if (cache.containsKey(ipStr)) {
            return cache.get(ipStr);
        }

        // 3. Binary Search Logic
        long targetIpNum = IPUtills.ipToLong(ipStr);
        IPRange searchKey = new IPRange(targetIpNum);

        int result = Collections.binarySearch(ipDatabase, searchKey);

        // If result is negative, it means we didn't find the exact start point.
        // We calculate the index of the range that *contains* our IP.
        int index = result;
        if (index < 0) {
            index = -(index + 1) - 1;
        }

        // 4. Verify we are within the range
        if (index >= 0 && index < ipDatabase.size()) {
            IPRange matchedRange = ipDatabase.get(index);
            if (targetIpNum <= matchedRange.getEndIp()) {
                // Save to cache for next time
                cache.put(ipStr, matchedRange);
                return matchedRange;
            }
        }

        return null; // Not found in database
    }
}