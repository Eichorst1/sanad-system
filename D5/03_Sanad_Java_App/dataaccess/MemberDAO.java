package dataaccess;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import domain.Member;

public class MemberDAO {

    public Member findMember(String memberID) {
        String sql = "SELECT * FROM members WHERE member_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, memberID);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding member: " + memberID, e);
        }
        return null;
    }

    public Member findMemberByVisitID(String visitID) {
        String sql = "SELECT m.* FROM members m INNER JOIN visits v ON m.member_id = v.member_id WHERE v.visit_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, visitID);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding member for visit: " + visitID, e);
        }
        return null;
    }

    public boolean isLinkedToFamily(String familyID, String memberID) {
        return findMember(memberID) != null;
    }

    public void saveMember(Member member) {
        String sql = "INSERT OR REPLACE INTO members (member_id, name, phone, age, address, street, district, city, health_contact, monitoring_status, speaker_language) VALUES (?,?,?,?,?,?,?,?,?,?,?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, member.getMemberID());
            ps.setString(2, member.getName());
            ps.setString(3, member.getPhone());
            ps.setInt(4, member.getAge());
            ps.setString(5, member.getAddress());
            ps.setString(6, member.getStreet());
            ps.setString(7, member.getDistrict());
            ps.setString(8, member.getCity());
            ps.setString(9, member.getHealthContact());
            ps.setString(10, member.getMonitoringStatus());
            ps.setString(11, member.getSpeakerLanguage());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error saving member", e);
        }
    }

    private Member mapRow(ResultSet rs) throws SQLException {
        Member m = new Member();
        m.setMemberID(rs.getString("member_id"));
        m.setName(rs.getString("name"));
        m.setPhone(rs.getString("phone"));
        m.setAge(rs.getInt("age"));
        m.setAddress(rs.getString("address"));
        m.setStreet(rs.getString("street"));
        m.setDistrict(rs.getString("district"));
        m.setCity(rs.getString("city"));
        m.setHealthContact(rs.getString("health_contact"));
        m.setMonitoringStatus(rs.getString("monitoring_status"));
        m.setSpeakerLanguage(rs.getString("speaker_language"));
        return m;
    }
}