package system;

import model.CrimeReport;
import model.Person;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class CrimeSystem {
    private static final String FILE_NAME = "reports.txt";

    private final List<CrimeReport> reports = new ArrayList<>();
    private int lastId = 0;

    public CrimeSystem() {
        loadReports();
    }

    /** Creates a report with the next free ID and keeps it in memory. Persist it with a ReportSaver. */
    public synchronized CrimeReport createReport(String title, String description, String date, Person reporter) {
        CrimeReport report = new CrimeReport(++lastId, title, description, date, reporter);
        reports.add(report);
        return report;
    }

    /** Reports the given user is allowed to see (access control lives here, not in the GUI). */
    public synchronized List<CrimeReport> getReportsVisibleTo(Person viewer) {
        List<CrimeReport> visible = new ArrayList<>();
        for (CrimeReport report : reports) {
            if (report.isVisibleTo(viewer)) {
                visible.add(report);
            }
        }
        return visible;
    }

    /** Returns the report only if the viewer may see it, otherwise null. */
    public synchronized CrimeReport findVisibleReport(int id, Person viewer) {
        for (CrimeReport report : reports) {
            if (report.getId() == id) {
                return report.isVisibleTo(viewer) ? report : null;
            }
        }
        return null;
    }

    /** Called by ReportSaver threads; synchronized so concurrent saves cannot interleave lines. */
    public synchronized void saveReportToFile(CrimeReport report) {
        try (BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(
                new FileOutputStream(FILE_NAME, true), StandardCharsets.UTF_8))) {
            bw.write(report.toFileString());
            bw.newLine();
        } catch (IOException e) {
            System.err.println("Error saving report: " + e.getMessage());
        }
    }

    private void loadReports() {
        File file = new File(FILE_NAME);
        if (!file.exists()) {
            return;
        }
        try (BufferedReader br = new BufferedReader(new InputStreamReader(
                new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                CrimeReport report = CrimeReport.fromFileString(line);
                if (report != null) {
                    reports.add(report);
                    lastId = Math.max(lastId, report.getId());
                } else if (!line.isBlank()) {
                    System.err.println("Skipping malformed record in " + FILE_NAME);
                }
            }
        } catch (IOException e) {
            System.err.println("Could not read " + FILE_NAME + ": " + e.getMessage());
        }
    }
}
