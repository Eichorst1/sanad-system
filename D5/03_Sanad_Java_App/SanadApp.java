import java.awt.*;
import java.sql.SQLException;
import javax.swing.*;
import dataaccess.DatabaseConnection;
import view.AssignCaregiverUI;
import view.CheckOutUI;

public class SanadApp {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                DatabaseConnection.getConnection().close();
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(null,
                    "Database error: " + e.getMessage(),
                    "Sanad DB Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            JFrame frame = new JFrame("Sanad Home Care Services - Complex UCs (UC-E06 & UC-E08)");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(960, 600);
            frame.setLocationRelativeTo(null);

            JTabbedPane tabs = new JTabbedPane();
            AssignCaregiverUI assignUI = new AssignCaregiverUI();
            CheckOutUI checkOutUI = new CheckOutUI();
            tabs.addTab("UC-E06: Assign Caregiver to Visit", assignUI);
            tabs.addTab("UC-E08: Check Out of Visit", checkOutUI);

            JPanel topBar = new JPanel(new BorderLayout());
            topBar.setBackground(new Color(15, 118, 110));
            topBar.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
            JLabel brand = new JLabel("Sanad Home Care - 3-Layer Java + SQLite App");
            brand.setForeground(Color.WHITE);
            brand.setFont(new Font("SansSerif", Font.BOLD, 15));
            topBar.add(brand, BorderLayout.WEST);

            JButton resetBtn = new JButton("Reset Demo DB");
            resetBtn.addActionListener(e -> {
                try {
                    DatabaseConnection.resetDemoData();
                    assignUI.openVisitsAwaitingAssignment();
                    checkOutUI.openMyVisits("CG-01");
                    JOptionPane.showMessageDialog(frame, "Demo database reset!");
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(frame, "Reset failed: " + ex.getMessage());
                }
            });
            topBar.add(resetBtn, BorderLayout.EAST);

            frame.add(topBar, BorderLayout.NORTH);
            frame.add(tabs, BorderLayout.CENTER);
            frame.setVisible(true);
        });
    }
}