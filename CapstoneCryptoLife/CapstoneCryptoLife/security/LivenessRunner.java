package security;

import java.io.BufferedReader;
import java.io.InputStreamReader;

public class LivenessRunner {

    public static boolean runLivenessCheck() {
        try {
            // Use absolute path for safety (adjust if needed)
            ProcessBuilder pb = new ProcessBuilder(
    "C:\\Users\\BEST SOLUTIONS\\AppData\\Local\\Programs\\Python\\Python311\\python.exe",
    "security/LivenessCheck.py");

            pb.redirectErrorStream(true);
            Process process = pb.start();

            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            String line;
            boolean liveDetected = false;

            while ((line = reader.readLine()) != null) {
                System.out.println("[Liveness] " + line.trim());

                // Capture LIVE result properly
                if (line.trim().contains("LIVENESS_RESULT: LIVE")) {
                    liveDetected = true;
                }
                else if (line.trim().contains("LIVENESS_RESULT: FAIL")) {
                    liveDetected = false;
                }
            }

            int exitCode = process.waitFor();
            System.out.println("[Liveness] Script exited with code: " + exitCode);

            // ✅ Return based on Python result, not just exit code
            return liveDetected;

        } catch (Exception e) {
            System.err.println("[Liveness] Error during liveness check: " + e.getMessage());
            return false;
        }
    }
}
