package view;

import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import domain.Caregiver;
import domain.Visit;
import domain.VisitAssignmentController;

public class AssignCaregiverUI extends JPanel {
    private final VisitAssignmentController controller = new VisitAssignmentController();
    private final CardLayout cards = new CardLayout();
    private final JPanel cardPanel = new JPanel(cards);

    private final DefaultTableModel visitsModel = new DefaultTableModel(
        new String[]{"Visit ID", "Member", "Date", "Time", "Service Type", "Status"}, 0) {
        public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable visitsTable = new JTable(visitsModel);

    private final JLabel ui09Header = new JLabel();
    private final JPanel candidatesPanel = new JPanel();
    private final JLabel ui09ErrorLabel = new JLabel(" ");
    private Visit selectedVisit;

    private final JTextArea ui10Details = new JTextArea();
    private final JLabel ui11Message = new JLabel();

    public AssignCaregiverUI() {
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);

        cardPanel.add(buildUI08(), "UI-08");
        cardPanel.add(buildUI09(), "UI-09");
        cardPanel.add(buildUI10(), "UI-10");
        cardPanel.add(buildUI11(), "UI-11");
        add(cardPanel, BorderLayout.CENTER);

        openVisitsAwaitingAssignment();
    }

    private JPanel buildUI08() {
        JPanel p = new JPanel(new BorderLayout(12, 12));
        p.setBorder(new EmptyBorder(16, 16, 16, 16));
        p.setBackground(Color.WHITE);

        JLabel title = new JLabel("UI-08: Visits Awaiting Assignment (Caregiver Team Lead)");
        title.setFont(new Font("SansSerif", Font.BOLD, 16));
        p.add(title, BorderLayout.NORTH);

        visitsTable.setRowHeight(28);
        visitsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        p.add(new JScrollPane(visitsTable), BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actions.setBackground(Color.WHITE);
        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.addActionListener(e -> openVisitsAwaitingAssignment());
        JButton reviewBtn = new JButton("Review & Assign");
        reviewBtn.setBackground(new Color(15, 118, 110));
        reviewBtn.setForeground(Color.WHITE);
        reviewBtn.addActionListener(e -> {
            int row = visitsTable.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Select a visit first.");
                return;
            }
            String visitID = (String) visitsModel.getValueAt(row, 0);
            selectVisit(visitID);
        });
        actions.add(refreshBtn);
        actions.add(reviewBtn);
        p.add(actions, BorderLayout.SOUTH);
        return p;
    }

    private JPanel buildUI09() {
        JPanel p = new JPanel(new BorderLayout(12, 12));
        p.setBorder(new EmptyBorder(16, 16, 16, 16));
        p.setBackground(Color.WHITE);

        JPanel top = new JPanel(new GridLayout(2, 1, 4, 4));
        top.setBackground(Color.WHITE);
        ui09Header.setFont(new Font("SansSerif", Font.BOLD, 15));
        ui09ErrorLabel.setForeground(new Color(185, 28, 28));
        ui09ErrorLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        top.add(ui09Header);
        top.add(ui09ErrorLabel);
        p.add(top, BorderLayout.NORTH);

        candidatesPanel.setLayout(new BoxLayout(candidatesPanel, BoxLayout.Y_AXIS));
        candidatesPanel.setBackground(Color.WHITE);
        p.add(new JScrollPane(candidatesPanel), BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.setBackground(Color.WHITE);
        JButton cancelBtn = new JButton("Cancel");
        cancelBtn.addActionListener(e -> openVisitsAwaitingAssignment());
        bottom.add(cancelBtn);
        p.add(bottom, BorderLayout.SOUTH);
        return p;
    }

    private JPanel buildUI10() {
        JPanel p = new JPanel(new BorderLayout(12, 12));
        p.setBorder(new EmptyBorder(24, 24, 24, 24));
        p.setBackground(Color.WHITE);

        JLabel title = new JLabel("UI-10: Caregiver Assignment Confirmed");
        title.setFont(new Font("SansSerif", Font.BOLD, 17));
        title.setForeground(new Color(21, 128, 61));
        p.add(title, BorderLayout.NORTH);

        ui10Details.setEditable(false);
        ui10Details.setFont(new Font("Monospaced", Font.PLAIN, 14));
        ui10Details.setBackground(new Color(248, 250, 252));
        ui10Details.setBorder(new EmptyBorder(16, 16, 16, 16));
        p.add(ui10Details, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.setBackground(Color.WHITE);
        JButton doneBtn = new JButton("Done");
        doneBtn.setBackground(new Color(15, 118, 110));
        doneBtn.setForeground(Color.WHITE);
        doneBtn.addActionListener(e -> openVisitsAwaitingAssignment());
        bottom.add(doneBtn);
        p.add(bottom, BorderLayout.SOUTH);
        return p;
    }

    private JPanel buildUI11() {
        JPanel p = new JPanel(new BorderLayout(12, 12));
        p.setBorder(new EmptyBorder(24, 24, 24, 24));
        p.setBackground(Color.WHITE);

        JLabel title = new JLabel("UI-11: No Eligible Caregiver Available");
        title.setFont(new Font("SansSerif", Font.BOLD, 17));
        title.setForeground(new Color(185, 28, 28));
        p.add(title, BorderLayout.NORTH);

        ui11Message.setFont(new Font("SansSerif", Font.PLAIN, 14));
        p.add(ui11Message, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.setBackground(Color.WHITE);
        JButton backBtn = new JButton("Back to Awaiting Assignment");
        backBtn.addActionListener(e -> openVisitsAwaitingAssignment());
        bottom.add(backBtn);
        p.add(bottom, BorderLayout.SOUTH);
        return p;
    }

    public void openVisitsAwaitingAssignment() {
        displayVisits(controller.getVisitsAwaitingAssignment());
        cards.show(cardPanel, "UI-08");
    }

    public void selectVisit(String visitID) {
        selectedVisit = controller.getVisitDetails(visitID);
        List<Caregiver> eligible = controller.findEligibleCaregivers(visitID);
        if (eligible.isEmpty()) {
            ui11Message.setText("<html>No caregiver matches district (" +
                (selectedVisit != null ? selectedVisit.getRequiredDistrict() : "") +
                "), skills, language, and availability.<br>Visit " + visitID + " remains UNASSIGNED.</html>");
            cards.show(cardPanel, "UI-11");
        } else {
            displayEligibleCaregivers(eligible);
            cards.show(cardPanel, "UI-09");
        }
    }

    public void selectCaregiver(String visitID, String caregiverID) {
        boolean ok = controller.assignCaregiver(visitID, caregiverID);
        showAssignmentResult(ok);
    }

    public void displayVisits(List<Visit> visits) {
        visitsModel.setRowCount(0);
        for (Visit v : visits) {
            visitsModel.addRow(new Object[]{
                v.getVisitID(),
                v.getMemberName(),
                v.getVisitDate(),
                v.getScheduledTime() + " - " + v.getScheduledEndTime(),
                v.getServiceType(),
                v.getStatus()
            });
        }
    }

    public void displayEligibleCaregivers(List<Caregiver> caregivers) {
        ui09ErrorLabel.setText(" ");
        ui09Header.setText("UI-09: Eligible Caregivers - " + selectedVisit.getVisitID() +
            " (" + selectedVisit.getMemberName() + " · " + selectedVisit.getServiceType() +
            " · " + selectedVisit.calculateDurationHours() + " hrs)");

        candidatesPanel.removeAll();
        for (Caregiver cg : caregivers) {
            double dailyHrs = cg.calculateDailyHours(selectedVisit.getVisitDate());
            boolean exceeds = cg.wouldExceedDailyLimit(selectedVisit);

            JPanel card = new JPanel(new BorderLayout(8, 8));
            card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(203, 213, 225)),
                new EmptyBorder(10, 12, 10, 12)));
            card.setBackground(new Color(248, 250, 252));
            card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));

            String info = "<html><b>" + cg.getName() + "</b> (" + cg.getCaregiverID() + ")<br>" +
                "District: " + cg.getDistrict() + " · Skills: " + String.join(", ", cg.getSkills()) + "<br>" +
                "Daily Hours on " + selectedVisit.getVisitDate() + ": <b>" + dailyHrs + " / 10.0 hrs</b>" +
                (exceeds ? " <font color='#b91c1c'>(Would exceed 10-hour daily limit)</font>" : "") + "</html>";
            card.add(new JLabel(info), BorderLayout.CENTER);

            JButton assignBtn = new JButton("Assign");
            assignBtn.setBackground(exceeds ? Color.LIGHT_GRAY : new Color(15, 118, 110));
            assignBtn.setForeground(exceeds ? Color.DARK_GRAY : Color.WHITE);
            assignBtn.addActionListener(e -> selectCaregiver(selectedVisit.getVisitID(), cg.getCaregiverID()));
            card.add(assignBtn, BorderLayout.EAST);

            candidatesPanel.add(card);
            candidatesPanel.add(Box.createVerticalStrut(8));
        }
        candidatesPanel.revalidate();
        candidatesPanel.repaint();
    }

    public void showAssignmentResult(boolean success) {
        if (!success) {
            ui09ErrorLabel.setText("Assignment blocked: exceeds 10 working hours daily limit.");
            return;
        }
        Visit updated = controller.getVisitDetails(selectedVisit.getVisitID());
        ui10Details.setText(
            "Visit ID:           " + updated.getVisitID() + "\n" +
            "Member:             " + updated.getMemberName() + "\n" +
            "Service:            " + updated.getServiceType() + "\n" +
            "Assigned Caregiver: " + updated.getCaregiverName() + "\n" +
            "Status:             " + updated.getStatus() + "\n" +
            "Check-In Code:      " + updated.getCheckInCode() + "\n" +
            "Check-Out Code:     " + updated.getCheckOutCode() + "\n"
        );
        cards.show(cardPanel, "UI-10");
    }
}