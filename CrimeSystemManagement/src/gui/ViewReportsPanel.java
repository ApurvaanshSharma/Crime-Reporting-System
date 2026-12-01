package gui;

import model.CrimeReport;
import model.Person;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ViewReportsPanel extends JPanel {
    private MainFrame parent;
    private JTable reportsTable;
    private DefaultTableModel tableModel;
    private JTextArea reportDetailsArea;
    private JLabel accessInfoLabel;

    public ViewReportsPanel(MainFrame parent) {
        this.parent = parent;
        setLayout(new BorderLayout());

        // Create menu panel
        JPanel menuPanel = createMenuPanel();
        add(menuPanel, BorderLayout.NORTH);

        // Create table panel
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBorder(BorderFactory.createTitledBorder("Crime Reports"));

        // Add access information label
        accessInfoLabel = new JLabel();
        updateAccessInfoLabel();
        tablePanel.add(accessInfoLabel, BorderLayout.NORTH);

        // Table model
        String[] columnNames = {"ID", "Title", "Date", "Reporter"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Make table cells non-editable
            }
        };

        reportsTable = new JTable(tableModel);
        reportsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        reportsTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                displaySelectedReport();
            }
        });

        JScrollPane tableScrollPane = new JScrollPane(reportsTable);
        tablePanel.add(tableScrollPane, BorderLayout.CENTER);

        // Report details area
        reportDetailsArea = new JTextArea(10, 30);
        reportDetailsArea.setEditable(false);
        reportDetailsArea.setLineWrap(true);
        reportDetailsArea.setWrapStyleWord(true);
        JScrollPane detailsScrollPane = new JScrollPane(reportDetailsArea);
        detailsScrollPane.setBorder(BorderFactory.createTitledBorder("Report Details"));

        // Create a split pane
        JSplitPane splitPane = new JSplitPane(
                JSplitPane.VERTICAL_SPLIT,
                tablePanel,
                detailsScrollPane
        );
        splitPane.setDividerLocation(300);

        add(splitPane, BorderLayout.CENTER);

        // Add status panel at the bottom
        JPanel statusPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JLabel statusLabel = new JLabel("Logged in as: " + parent.getLoggedInUser().getName() +
                " (" + parent.getLoggedInUser().getRole() + ")");
        statusPanel.add(statusLabel);
        add(statusPanel, BorderLayout.SOUTH);

        // Load reports
        loadReports();
    }

    private void updateAccessInfoLabel() {
        Person currentUser = parent.getLoggedInUser();
        if (currentUser.getRole().equals("Police")) {
            accessInfoLabel.setText("Access Level: Showing all reports (Police Officer)");
            accessInfoLabel.setForeground(new Color(0, 100, 0)); // Dark green
        } else {
            accessInfoLabel.setText("Access Level: Showing only your reports (Citizen)");
            accessInfoLabel.setForeground(new Color(128, 0, 0)); // Dark red
        }
        accessInfoLabel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        accessInfoLabel.setFont(accessInfoLabel.getFont().deriveFont(Font.BOLD));
    }

    private JPanel createMenuPanel() {
        JPanel menuPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        JButton newReportButton = new JButton("New Report");
        newReportButton.addActionListener(e -> parent.navigateTo(MainFrame.REPORTING_PANEL));
        menuPanel.add(newReportButton);

        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> loadReports());
        menuPanel.add(refreshButton);

        JButton logoutButton = new JButton("Logout");
        logoutButton.addActionListener(e -> logout());
        menuPanel.add(logoutButton);

        return menuPanel;
    }

    private void loadReports() {
        tableModel.setRowCount(0);
        reportDetailsArea.setText("");

        // Access control is enforced by CrimeSystem (by unique username, not display name).
        Person currentUser = parent.getLoggedInUser();
        List<CrimeReport> reports = parent.getCrimeSystem().getReportsVisibleTo(currentUser);

        for (CrimeReport report : reports) {
            tableModel.addRow(new Object[]{
                    report.getId(), report.getTitle(), report.getDate(), report.getReporter().toString()});
        }

        if (reports.isEmpty()) {
            if ("Police".equals(currentUser.getRole())) {
                reportDetailsArea.setText("No reports available in the system.");
            } else {
                reportDetailsArea.setText("You haven't submitted any reports yet.");
            }
        }
    }

    private void displaySelectedReport() {
        int selectedRow = reportsTable.getSelectedRow();
        if (selectedRow < 0) {
            reportDetailsArea.setText("");
            return;
        }
        int reportId = (Integer) tableModel.getValueAt(selectedRow, 0);
        CrimeReport report = parent.getCrimeSystem().findVisibleReport(reportId, parent.getLoggedInUser());
        reportDetailsArea.setText(report != null ? report.toString() : "Report not available.");
    }

    private void logout() {
        int option = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to logout?",
                "Confirm Logout",
                JOptionPane.YES_NO_OPTION);

        if (option == JOptionPane.YES_OPTION) {
            parent.logout();
        }
    }
}