package com.example.packetvisualiser.engine;

import org.pcap4j.core.Pcaps;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;

public class SystemGuardian {

    // Private constructor: This is a static utility class, no need to create objects.
    private SystemGuardian() {}

    /**
     * TIER 1: Permission Check
     * Checks if the app was started with "Run as Administrator."
     * On Windows, the 'net session' command only works for Admins.
     */
    public static boolean isRunAsAdmin() {
        try {
            // Executing 'net session' and checking the exit code
            Process process = Runtime.getRuntime().exec("net session");
            process.waitFor();
            // Exit code 0 means success (Admin), anything else means denied (Normal User).
            return process.exitValue() == 0;
        } catch (Exception e) {
            return false; // If the command crashes, we assume we aren't admin.
        }
    }

    /**
     * TIER 2: Driver Check (Npcap)
     * This is the most bulletproof way to check for the driver.
     * We don't look for a folder; we try to use the library.
     */
    public static boolean isNpcapAvailable() {
        try {
            // We attempt to list the network cards.
            // If the Npcap driver (.dll) is missing from the system,
            // Java will throw a Link Error immediately.
            Pcaps.findAllDevs();
            return true;
        } catch (NoClassDefFoundError | UnsatisfiedLinkError | Exception e) {
            // This happens if Npcap is not installed in ANY folder known to the OS.
            return false;
        }
    }

    public static void launchNpcapInstaller() {
        try {
            InputStream is = SystemGuardian.class.getResourceAsStream("/data/npcap-installer.exe");
            if (is == null) {
                System.err.println("Installer not found inside JAR!");
                return;
            }
            File tempInstaller = File.createTempFile("npcap_setup", ".exe");
            tempInstaller.deleteOnExit();
            java.nio.file.Files.copy(is, tempInstaller.toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            System.out.println("Launching Npcap setup from: " + tempInstaller.getAbsolutePath());
            ProcessBuilder pb = new ProcessBuilder(tempInstaller.getAbsolutePath());
            pb.start();
        } catch (IOException e) {
            System.err.println("Error launching installer: " + e.getMessage());
        }
    }
}