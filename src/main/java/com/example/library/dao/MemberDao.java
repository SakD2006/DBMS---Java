package com.example.library.dao;

import com.example.library.db.Database;
import com.example.library.model.Member;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MemberDao {
    private final Database database;

    public MemberDao(Database database) {
        this.database = database;
    }

    public Member create(Member member) throws SQLException {
        String sql = "INSERT INTO members (name, email) VALUES (?, ?)";
        try (Connection conn = database.getConnection(); PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, member.getName());
            ps.setString(2, member.getEmail());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) member.setId(rs.getInt(1));
            }
            return member;
        }
    }

    public List<Member> listAll() throws SQLException {
        try (Connection conn = database.getConnection(); PreparedStatement ps = conn.prepareStatement("SELECT * FROM members ORDER BY id ASC"); ResultSet rs = ps.executeQuery()) {
            List<Member> result = new ArrayList<>();
            while (rs.next()) result.add(map(rs));
            return result;
        }
    }

    public Member findByEmail(String email) throws SQLException {
        try (Connection conn = database.getConnection(); PreparedStatement ps = conn.prepareStatement("SELECT * FROM members WHERE email = ?")) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
                return null;
            }
        }
    }

    public Member findById(int id) throws SQLException {
        try (Connection conn = database.getConnection(); PreparedStatement ps = conn.prepareStatement("SELECT * FROM members WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
                return null;
            }
        }
    }

    public void delete(int id) throws SQLException {
        try (Connection conn = database.getConnection(); PreparedStatement ps = conn.prepareStatement("DELETE FROM members WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    private Member map(ResultSet rs) throws SQLException {
        return new Member(
            rs.getInt("id"),
            rs.getString("name"),
            rs.getString("email")
        );
    }
}


