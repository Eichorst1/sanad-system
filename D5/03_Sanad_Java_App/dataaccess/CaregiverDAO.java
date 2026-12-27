package dataaccess;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import domain.Caregiver;

public class CaregiverDAO {

    public Caregiver findCaregiver(String caregiverID) {
        String sql = "SELECT * FROM caregivers WHERE caregiver_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, caregiverID);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding caregiver: " + caregiverID, e);
        }
        return null;
    }

    public Caregiver findCaregiverByVisitID(String visitID) {
        String sql = "SELECT c.* FROM caregivers c INNER JOIN visits v ON c.caregiver_id = v.caregiver_id WHERE v.visit_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, visitID);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding caregiver for visit: " + visitID, e);
        }
        return null;
    }

    public List<Caregiver> findAllCaregivers() {
        List<Caregiver> list = new ArrayList<>();
        String sql = "SELECT * FROM caregivers ORDER BY caregiver_id";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error listing caregivers", e);
        }
        return list;
    }

    public List<Caregiver> findAvailable(String criteria) {
        List<Caregiver> list = new ArrayList<>();
        String sql = "SELECT * FROM caregivers WHERE availability_status = 'AVAILABLE' ORDER BY caregiver_id";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error listing available caregivers", e);
        }
        return list;
    }

    public void updateDailyHours(Caregiver caregiver) {
        String sql = "UPDATE caregivers SET daily_verified_hours = ?, availability_status = ? WHERE caregiver_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, caregiver.getDailyVerifiedHours());
            ps.setString(2, caregiver.getAvailabilityStatus());
            ps.setString(3, caregiver.getCaregiverID());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error updating caregiver hours", e);
        }
    }

    public void saveCaregiver(Caregiver caregiver) {
        String sql = "INSERT OR REPLACE INTO caregivers (caregiver_id, name, phone, skills, languages, district, availability_status, background_check_expiry, daily_verified_hours) VALUES (?,?,?,?,?,?,?,?,?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, caregiver.getCaregiverID());
            ps.setString(2, caregiver.getName());
            ps.setString(3, caregiver.getPhone());
            ps.setString(4, caregiver.getSkills() == null ? "" : String.join(",", caregiver.getSkills()));
            ps.setString(5, caregiver.getLanguages() == null ? "" : String.join(",", caregiver.getLanguages()));
            ps.setString(6, caregiver.getDistrict());
            ps.setString(7, caregiver.getAvailabilityStatus());
            ps.setString(8, caregiver.getBackgroundCheckExpiryDate() == null ? null : caregiver.getBackgroundCheckExpiryDate().toString());
            ps.setDouble(9, caregiver.getDailyVerifiedHours());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error saving caregiver", e);
        }
    }

    private Caregiver mapRow(ResultSet rs) throws SQLException {
        Caregiver c = new Caregiver();
        c.setCaregiverID(rs.getString("caregiver_id"));
        c.setName(rs.getString("name"));
        c.setPhone(rs.getString("phone"));
        String skillsStr = rs.getString("skills");
        c.setSkills(skillsStr == null || skillsStr.isEmpty() ? new ArrayList<>() : Arrays.asList(skillsStr.split(",")));
        String langsStr = rs.getString("languages");
        c.setLanguages(langsStr == null || langsStr.isEmpty() ? new ArrayList<>() : Arrays.asList(langsStr.split(",")));
        c.setDistrict(rs.getString("district"));
        c.setAvailabilityStatus(rs.getString("availability_status"));
        String exp = rs.getString("background_check_expiry");
        if (exp != null && !exp.isEmpty()) {
            c.setBackgroundCheckExpiryDate(LocalDate.parse(exp));
        }
        c.setDailyVerifiedHours(rs.getDouble("daily_verified_hours"));
        return c;
    }
}