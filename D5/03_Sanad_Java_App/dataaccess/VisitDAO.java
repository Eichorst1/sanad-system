package dataaccess;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import domain.Caregiver;
import domain.Member;
import domain.Visit;

public class VisitDAO {

    public Visit findVisit(String visitID) {
        String sql = "SELECT * FROM visits WHERE visit_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, visitID);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding visit: " + visitID, e);
        }
        return null;
    }

    public List<Visit> findUnassignedVisits() {
        List<Visit> list = new ArrayList<>();
        String sql = "SELECT * FROM visits WHERE status = 'UNASSIGNED' ORDER BY visit_date, scheduled_time";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding unassigned visits", e);
        }
        return list;
    }

    public List<Visit> findAssignedVisits(String caregiverID) {
        List<Visit> list = new ArrayList<>();
        String sql = "SELECT * FROM visits WHERE caregiver_id = ? ORDER BY visit_date, scheduled_time";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, caregiverID);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding assigned visits for: " + caregiverID, e);
        }
        return list;
    }

    public List<Visit> findVisitsByCaregiverAndDate(String caregiverID, LocalDate date) {
        List<Visit> list = new ArrayList<>();
        String sql = "SELECT * FROM visits WHERE caregiver_id = ? AND visit_date = ? ORDER BY scheduled_time";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, caregiverID);
            ps.setString(2, date.toString());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding visits for caregiver/date", e);
        }
        return list;
    }

    public List<Visit> findCompletedVisits(LocalDate startDate, LocalDate endDate) {
        List<Visit> list = new ArrayList<>();
        String sql = "SELECT * FROM visits WHERE status = 'COMPLETED' AND visit_date BETWEEN ? AND ? ORDER BY visit_date";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, startDate.toString());
            ps.setString(2, endDate.toString());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding completed visits", e);
        }
        return list;
    }

    public boolean updateAssignment(Visit visit) {
        String sql = "UPDATE visits SET caregiver_id = ?, status = ?, check_in_code = ?, check_out_code = ? WHERE visit_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, visit.getAssignedCaregiver() != null ? visit.getAssignedCaregiver().getCaregiverID() : null);
            ps.setString(2, visit.getStatus());
            ps.setString(3, visit.getCheckInCode());
            ps.setString(4, visit.getCheckOutCode());
            ps.setString(5, visit.getVisitID());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error updating assignment", e);
        }
    }

    public boolean updateCheckOut(Visit visit) {
        String sql = "UPDATE visits SET status = ?, check_out_time = ?, verified_hours = ? WHERE visit_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, visit.getStatus());
            ps.setString(2, visit.getCheckOutTime() != null ? visit.getCheckOutTime().toString() : null);
            ps.setDouble(3, visit.getVerifiedHours());
            ps.setString(4, visit.getVisitID());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error updating check-out", e);
        }
    }

    public void saveVisit(Visit visit) {
        String sql = "INSERT OR REPLACE INTO visits (visit_id, member_id, caregiver_id, visit_type, visit_date, scheduled_time, scheduled_end_time, service_type, status, check_in_code, check_out_code, check_in_time, check_out_time, verified_hours, visit_note, payroll_finalized) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, visit.getVisitID());
            ps.setString(2, visit.getMember() != null ? visit.getMember().getMemberID() : null);
            ps.setString(3, visit.getAssignedCaregiver() != null ? visit.getAssignedCaregiver().getCaregiverID() : null);
            ps.setString(4, visit.getVisitType());
            ps.setString(5, visit.getVisitDate() != null ? visit.getVisitDate().toString() : null);
            ps.setString(6, visit.getScheduledTime() != null ? visit.getScheduledTime().toString() : null);
            ps.setString(7, visit.getScheduledEndTime() != null ? visit.getScheduledEndTime().toString() : null);
            ps.setString(8, visit.getServiceType());
            ps.setString(9, visit.getStatus());
            ps.setString(10, visit.getCheckInCode());
            ps.setString(11, visit.getCheckOutCode());
            ps.setString(12, visit.getCheckInTime() != null ? visit.getCheckInTime().toString() : null);
            ps.setString(13, visit.getCheckOutTime() != null ? visit.getCheckOutTime().toString() : null);
            ps.setDouble(14, visit.getVerifiedHours());
            ps.setString(15, visit.getVisitNote());
            ps.setInt(16, visit.isPayrollFinalized() ? 1 : 0);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error saving visit", e);
        }
    }

    public boolean deleteVisit(String visitID) {
        String sql = "DELETE FROM visits WHERE visit_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, visitID);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error deleting visit", e);
        }
    }

    private Visit mapRow(ResultSet rs) throws SQLException {
        Visit v = new Visit();
        v.setVisitID(rs.getString("visit_id"));
        v.setVisitType(rs.getString("visit_type"));
        String vd = rs.getString("visit_date");
        if (vd != null) v.setVisitDate(LocalDate.parse(vd));
        String st = rs.getString("scheduled_time");
        if (st != null) v.setScheduledTime(LocalTime.parse(st));
        String et = rs.getString("scheduled_end_time");
        if (et != null) v.setScheduledEndTime(LocalTime.parse(et));
        v.setServiceType(rs.getString("service_type"));
        v.setStatus(rs.getString("status"));
        v.setCheckInCode(rs.getString("check_in_code"));
        v.setCheckOutCode(rs.getString("check_out_code"));
        String cit = rs.getString("check_in_time");
        if (cit != null) v.setCheckInTime(LocalDateTime.parse(cit));
        String cot = rs.getString("check_out_time");
        if (cot != null) v.setCheckOutTime(LocalDateTime.parse(cot));
        v.setVerifiedHours(rs.getDouble("verified_hours"));
        v.setVisitNote(rs.getString("visit_note"));
        v.setPayrollFinalized(rs.getInt("payroll_finalized") == 1);

        String memberId = rs.getString("member_id");
        if (memberId != null) {
            Member m = new MemberDAO().findMember(memberId);
            v.setMember(m);
        }
        String cgId = rs.getString("caregiver_id");
        if (cgId != null) {
            Caregiver c = new CaregiverDAO().findCaregiver(cgId);
            v.setAssignedCaregiver(c);
        }
        return v;
    }
}