package model;

import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

public class CrimeReport {
    private static final String SEPARATOR = ";";
    private static final int FIELD_COUNT = 7;

    private final int id;
    private final String title;
    private final String description;
    private final String date;  // dd-mm-yyyy
    private final Person reporter;

    public CrimeReport(int id, String title, String description, String date, Person reporter) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.date = date;
        this.reporter = reporter;
    }

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getDate() {
        return date;
    }

    public Person getReporter() {
        return reporter;
    }

    /** Police see every report; everyone else sees only the reports filed under their own username. */
    public boolean isVisibleTo(Person viewer) {
        return "Police".equals(viewer.getRole())
                || reporter.getUsername().equals(viewer.getUsername());
    }

    /**
     * One line per report: id;title;description;date;username;name;role
     * Every text field is URL-encoded, so user input containing ';' or line breaks
     * cannot split a record or forge extra ones.
     */
    public String toFileString() {
        return String.join(SEPARATOR,
                String.valueOf(id),
                encode(title),
                encode(description),
                encode(date),
                encode(reporter.getUsername()),
                encode(reporter.getName()),
                encode(reporter.getRole()));
    }

    /** Returns null for lines that are not valid records. */
    public static CrimeReport fromFileString(String line) {
        String[] parts = line.split(SEPARATOR, -1);
        if (parts.length != FIELD_COUNT) {
            return null;
        }
        try {
            int id = Integer.parseInt(parts[0]);
            String username = decode(parts[4]);
            String name = decode(parts[5]);
            Person reporter = "Police".equals(decode(parts[6]))
                    ? new PoliceOfficer(username, name)
                    : new Citizen(username, name);
            return new CrimeReport(id, decode(parts[1]), decode(parts[2]), decode(parts[3]), reporter);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private static String encode(String s) {
        return URLEncoder.encode(s, StandardCharsets.UTF_8);
    }

    private static String decode(String s) {
        return URLDecoder.decode(s, StandardCharsets.UTF_8);
    }

    @Override
    public String toString() {
        return "ID: " + id + "\nTitle: " + title +
                "\nDescription: " + description +
                "\nDate: " + date +
                "\nReporter: " + reporter;
    }
}
