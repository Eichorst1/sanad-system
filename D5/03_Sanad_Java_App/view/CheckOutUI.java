package view;

import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import domain.CheckOutVisitController;
import domain.Visit;

public class CheckOutUI extends JPanel {
    private final CheckOutVisitController controller = new CheckOutVisitController();
    private final CardLayout cards = new CardLayout();
    private final JPanel cardPanel = new JPanel(cards);

    private String currentCaregiverID = "CG-01";
    private Visit selectedVisit;

    private final JComboBox<String> caregiverSelector = new JComboBox<>(new String[]{"CG-01 (Nadia Samir)", "CG-03 (Karim Adel)", "CG-04 (Salma Hassan)"});
    private final DefaultTableModel visitsModel = new DefaultTableModel(
        new String[]{"Visit ID", "Member", "Date", "Time", "Service", "Status", "Check-Out Code (Demo)"}, 0) {
        public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable visitsTable = new JTable(visitsModel);
    private final JLabel emptyStateLabel = new JLabel(" ");

    private final JLabel ui13Header = new JLabel();
    private final JTextField codeField = new JTextField(12);
    private final JLabel ui13ErrorLabel = new JLabel(" ");

    private final JTextArea ui14Details = new JTextArea();

    public CheckOutUI() {
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);

        cardPanel.add(buildUI12(), "UI-12");
        cardPanel.add(buildUI13(), "UI-13");
        cardPanel.add(buildUI14(), "UI-14");
        add(cardPanel, BorderLayout.CENTER);

        openMyVisits(currentCaregiverID);
    }

    private JPanel buildUI12() {
        JPanel p = new JPanel(new BorderLayout(12, 12));
        p.setBorder(new EmptyBorder(16, 16, 16, 16));
        p.setBackground(Color.WHITE);

        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(Color.WHITE);
        JLabel title = new JLabel("UI-12: My Assigned Visits (Field Caregiver)");
        title.setFont(new Font("SansSerif", Font.BOLD, 16));
        top.add(title, BorderLayout.WEST);

        JPanel cgPick = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        cgPick.setBackground(Color.WHITE);
        cgPick.add(new JLabel("Caregiver: "));
        caregiverSelector.addActionListener(e -> {
            String sel = (String) caregiverSelector.getSelectedItem();
            if (sel != null) {
                currentCaregiverID = sel.split(" ")[0];
                openMyVisits(currentCaregiverID);
            }
        });
        cgPick.add(caregiverSelector);
        top.add(cgPick, BorderLayout.EAST);
        p.add(top, BorderLayout.NORTH);

        visitsTable.setRowHeight(28);
        visitsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        p.add(new JScrollPane(visitsTable), BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setBackground(Color.WHITE);
        emptyStateLabel.setForeground(new Color(185, 28, 28));
        bottom.add(emptyStateLabel, BorderLayout.WEST);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btns.setBackground(Color.WHITE);
        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.addActionListener(e -> openMyVisits(currentCaregiverID));
        JButton checkOutBtn = new JButton("Check Out");
        checkOutBtn.setBackground(new Color(15, 118, 110));
        checkOutBtn.setForeground(Color.WHITE);
        checkOutBtn.addActionListener(e -> {
            int row = visitsTable.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Select an IN_PROGRESS visit first.");
                return;
            }
            String visitID = (String) visitsModel.getValueAt(row, 0);
            String status = (String) visitsModel.getValueAt(row, 5);
            if (!"IN_PROGRESS".equalsIgnoreCase(status)) {
                JOptionPane.showMessageDialog(this, "Only IN_PROGRESS visits can be checked out (selected status: " + status + ").");
                return;
            }
            selectedVisit = controller.getVisitDetails(visitID);
            ui13Header.setText("UI-13: Check Out of Visit - " + selectedVisit.getVisitID() +
                " (" + selectedVisit.getMemberName() + " · " + selectedVisit.getServiceType() + ")");
            codeField.setText("");
            ui13ErrorLabel.setText(" ");
            cards.show(cardPanel, "UI-13");
        });
        btns.add(refreshBtn);
        btns.add(checkOutBtn);
        bottom.add(btns, BorderLayout.EAST);
        p.add(bottom, BorderLayout.SOUTH);
        return p;
    }

    private JPanel buildUI13() {
        JPanel p = new JPanel(new BorderLayout(12, 12));
        p.setBorder(new EmptyBorder(24, 24, 24, 24));
        p.setBackground(Color.WHITE);

        ui13Header.setFont(new Font("SansSerif", Font.BOLD, 16));
        p.add(ui13Header, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.gridx = 0; gbc.gridy = 0;
        form.add(new JLabel("Enter 6-digit check-out code:"), gbc);
        gbc.gridx = 1;
        form.add(codeField, gbc);
        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 2;
        ui13ErrorLabel.setForeground(new Color(185, 28, 28));
        ui13ErrorLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
        form.add(ui13ErrorLabel, gbc);
        p.add(form, BorderLayout.CENTER);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btns.setBackground(Color.WHITE);
        JButton cancelBtn = new JButton("Cancel");
        cancelBtn.addActionListener(e -> openMyVisits(currentCaregiverID));
        JButton submitBtn = new JButton("Check Out");
        submitBtn.setBackground(new Color(15, 118, 110));
        submitBtn.setForeground(Color.WHITE);
        submitBtn.addActionListener(e -> {
            String code = codeField.getText().trim();
            if (code.isEmpty()) {
                ui13ErrorLabel.setText("Please enter the check-out code.");
                return;
            }
            submitCheckOutCode(currentCaregiverID, selectedVisit.getVisitID(), code);
        });
        btns.add(cancelBtn);
        btns.add(submitBtn);
        p.add(btns, BorderLayout.SOUTH);
        return p;
    }

    private JPanel buildUI14() {
        JPanel p = new JPanel(new BorderLayout(12, 12));
        p.setBorder(new EmptyBorder(24, 24, 24, 24));
        p.setBackground(Color.WHITE);

        JLabel title = new JLabel("UI-14: Checked Out Successfully");
        title.setFont(new Font("SansSerif", Font.BOLD, 17));
        title.setForeground(new Color(21, 128, 61));
        p.add(title, BorderLayout.NORTH);

        ui14Details.setEditable(false);
        ui14Details.setFont(new Font("Monospaced", Font.PLAIN, 14));
        ui14Details.setBackground(new Color(248, 250, 252));
        ui14Details.setBorder(new EmptyBorder(16, 16, 16, 16));
        p.add(ui14Details, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.setBackground(Color.WHITE);
        JButton backBtn = new JButton("Back to My Visits");
        backBtn.setBackground(new Color(15, 118, 110));
        backBtn.setForeground(Color.WHITE);
        backBtn.addActionListener(e -> openMyVisits(currentCaregiverID));
        bottom.add(backBtn);
        p.add(bottom, BorderLayout.SOUTH);
        return p;
    }

    public void openMyVisits(String caregiverID) {
        displayAssignedVisits(controller.getAssignedVisits(caregiverID));
        cards.show(cardPanel, "UI-12");
    }

    public void submitCheckOutCode(String caregiverID, String visitID, String code) {
        boolean ok = controller.submitCheckOutCode(caregiverID, visitID, code);
        showCheckOutConfirmation(ok);
    }

    public void displayAssignedVisits(List<Visit> visits) {
        visitsModel.setRowCount(0);
        if (visits.isEmpty()) {
            emptyStateLabel.setText("No assigned visits right now.");
        } else {
            emptyStateLabel.setText(" ");
            for (Visit v : visits) {
                visitsModel.addRow(new Object[]{
                    v.getVisitID(),
                    v.getMemberName(),
                    v.getVisitDate(),
                    v.getScheduledTime() + " - " + v.getScheduledEndTime(),
                    v.getServiceType(),
                    v.getStatus(),
                    v.getCheckOutCode()
                });
            }
        }
    }

    public void showCheckOutConfirmation(boolean success) {
        if (!success) {
            ui13ErrorLabel.setText("invalid code, please enter it again");
            return;
        }
        Visit updated = controller.getVisitDetails(selectedVisit.getVisitID());
        ui14Details.setText(
            "Visit ID:       " + updated.getVisitID() + "\n" +
            "Member:         " + updated.getMemberName() + "\n" +
            "Check-out time: " + updated.getCheckOutTime() + "\n" +
            "Status:         " + updated.getStatus() + "\n" +
            "Hours counted:  " + updated.getVerifiedHours() + " hrs\n"
        );
        cards.show(cardPanel, "UI-14");
    }
}