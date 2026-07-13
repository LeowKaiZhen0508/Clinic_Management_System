package utility;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ReportUtil {

    public static String getReportHeader(String title) {
        StringBuilder sb = new StringBuilder();
        sb.append("-------------------------------------------------------------------------------\n");
        sb.append("TUNKU ABDUL RAHMAN UNIVERSITY OF MANAGEMENT AND TECHNOLOGY\n");
        sb.append("CLINIC MANAGEMENT SYSTEM\n");
        sb.append("-------------------------------------------------------------------------------\n");
        sb.append(String.format("%s\n", title));
        sb.append("-------------------------------------------------------------------------------\n");
        sb.append("Generated at: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("EEEE, MMM dd yyyy, hh:mm a")) + "\n");
        sb.append("-------------------------------------------------------------------------------\n");
        return sb.toString();
    }

    public static String getReportFooter() {
        return "-------------------------------------------------------------------------------\nEND OF THE REPORT\n-------------------------------------------------------------------------------\n";
    }

    public static boolean exportToFile(String filename, String content) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filename))) {
            writer.write(content);
            return true;
        } catch (IOException e) {
            System.err.println("Failed to export report to \"" + filename + "\": " + e.getMessage());
            return false;
        }
    }
}