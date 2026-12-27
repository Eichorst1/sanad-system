package dataaccess;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseConnection {
    private static final String DB_URL = "jdbc:sqlite:sanad.db";
    private static boolean initialized = false;

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            throw new SQLException("SQLite JDBC driver not found on classpath.", e);
        }
        Connection conn = DriverManager.getConnection(DB_URL);
        if (!initialized) {
            initialized = true;
            initializeSchemaAndSeed(conn);
        }
        return conn;
    }

    private static void initializeSchemaAndSeed(Connection conn) throws SQLException {
        try (Statement st = conn.createStatement()) {
            st.executeUpdate(
                "CREATE TABLE IF NOT EXISTS members (" +
                "member_id TEXT PRIMARY KEY, name TEXT NOT NULL, phone TEXT, age INTEGER, " +
                "address TEXT, street TEXT, district TEXT, city TEXT, health_contact TEXT, " +
                "monitoring_status TEXT, speaker_language TEXT)"
            );
            st.executeUpdate(
                "CREATE TABLE IF NOT EXISTS caregivers (" +
                "caregiver_id TEXT PRIMARY KEY, name TEXT NOT NULL, phone TEXT, " +
                "skills TEXT, languages TEXT, district TEXT, availability_status TEXT, " +
                "background_check_expiry TEXT, daily_verified_hours REAL DEFAULT 0.0)"
            );
            st.executeUpdate(
                "CREATE TABLE IF NOT EXISTS visits (" +
                "visit_id TEXT PRIMARY KEY, member_id TEXT NOT NULL, caregiver_id TEXT, " +
                "visit_type TEXT, visit_date TEXT, scheduled_time TEXT, scheduled_end_time TEXT, " +
                "service_type TEXT, status TEXT, check_in_code TEXT, check_out_code TEXT, " +
                "check_in_time TEXT, check_out_time TEXT, verified_hours REAL DEFAULT 0.0, " +
                "visit_note TEXT, payroll_finalized INTEGER DEFAULT 0, " +
                "FOREIGN KEY(member_id) REFERENCES members(member_id), " +
                "FOREIGN KEY(caregiver_id) REFERENCES caregivers(caregiver_id))"
            );
        }

        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM members")) {
            if (rs.next() && rs.getInt(1) > 0) {
                return;
            }
        }

        String insertMember = "INSERT INTO members VALUES (?,?,?,?,?,?,?,?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(insertMember)) {
            Object[][] members = {
                {"MEM-01", "Hajja Fatma", "01001112233", 78, "14 Road 9, Maadi", "Road 9", "Maadi", "Cairo", "Dr. Sami", "ACTIVE", "Arabic"},
                {"MEM-02", "Ustaz Mahmoud", "01004445566", 81, "8 Brazil St, Zamalek", "Brazil St", "Zamalek", "Cairo", "Dr. Nadia", "ACTIVE", "Arabic"},
                {"MEM-03", "Sayeda Nadia", "01007778899", 75, "22 El-Mirghany, Heliopolis", "El-Mirghany", "Heliopolis", "Cairo", "Dr. Karim", "ACTIVE", "Arabic"}
            };
            for (Object[] m : members) {
                for (int i = 0; i < m.length; i++) ps.setObject(i + 1, m[i]);
                ps.executeUpdate();
            }
        }

        String insertCg = "INSERT INTO caregivers VALUES (?,?,?,?,?,?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(insertCg)) {
            Object[][] cgs = {
                {"CG-01", "Nadia Samir", "01112223344", "Companionship,Medication Support,Shopping", "Arabic,English", "Maadi", "AVAILABLE", "2027-06-30", 4.0},
                {"CG-02", "Heba Mostafa", "01115556677", "Companionship,Mobility Assistance", "Arabic", "Maadi", "AVAILABLE", "2027-08-15", 5.0},
                {"CG-03", "Karim Adel", "01118889900", "Shopping,Cleaning,Companionship", "Arabic,English", "Zamalek", "AVAILABLE", "2027-05-01", 2.0},
                {"CG-04", "Salma Hassan", "01119990011", "Cleaning,Companionship", "Arabic", "Heliopolis", "AVAILABLE", "2027-09-10", 0.0}
            };
            for (Object[] c : cgs) {
                for (int i = 0; i < c.length; i++) ps.setObject(i + 1, c[i]);
                ps.executeUpdate();
            }
        }

        String insertVisit = "INSERT INTO visits VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(insertVisit)) {
            Object[][] visits = {
                {"VST-2048", "MEM-01", null, "Scheduled", "2026-12-27", "10:00", "12:00", "Companionship", "UNASSIGNED", null, null, null, null, 0.0, null, 0},
                {"VST-2049", "MEM-02", null, "Scheduled", "2026-12-27", "14:00", "16:00", "Shopping", "UNASSIGNED", null, null, null, null, 0.0, null, 0},
                {"VST-2050", "MEM-03", null, "Scheduled", "2026-12-28", "09:30", "11:30", "Cleaning", "UNASSIGNED", null, null, null, null, 0.0, null, 0},
                {"VST-2041", "MEM-01", "CG-01", "Scheduled", "2026-12-27", "08:00", "10:00", "Companionship", "IN_PROGRESS", "482910", "739104", "2026-12-27T08:02:00", null, 0.0, null, 0},
                {"VST-2042", "MEM-01", "CG-01", "Scheduled", "2026-12-27", "13:00", "17:00", "Shopping", "ASSIGNED", "112233", "445566", null, null, 0.0, null, 0},
                {"VST-2043", "MEM-01", "CG-02", "Scheduled", "2026-12-27", "07:00", "16:00", "Companionship", "ASSIGNED", "223344", "556677", null, null, 0.0, null, 0},
                {"VST-2044", "MEM-02", "CG-03", "Scheduled", "2026-12-27", "10:00", "12:00", "Shopping", "IN_PROGRESS", "334455", "667788", "2026-12-27T10:05:00", null, 0.0, null, 0}
            };
            for (Object[] v : visits) {
                for (int i = 0; i < v.length; i++) ps.setObject(i + 1, v[i]);
                ps.executeUpdate();
            }
        }
    }

    public static void resetDemoData() throws SQLException {
        try (Connection conn = getConnection(); Statement st = conn.createStatement()) {
            st.executeUpdate("DELETE FROM visits");
            st.executeUpdate("DELETE FROM caregivers");
            st.executeUpdate("DELETE FROM members");
            initialized = false;
        }
        getConnection().close();
    }
}