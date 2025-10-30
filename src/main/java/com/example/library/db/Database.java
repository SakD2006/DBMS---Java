package com.example.library.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class Database {
    private final String url;

    public Database(String fileName) {
        this.url = "jdbc:sqlite:" + fileName;
    }

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url);
    }

    public void migrate() {
        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS books (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "title TEXT NOT NULL, " +
                    "author TEXT NOT NULL, " +
                    "isbn TEXT UNIQUE NOT NULL, " +
                    "total_copies INTEGER NOT NULL, " +
                    "available_copies INTEGER NOT NULL" +
                ")"
            );

            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS members (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "name TEXT NOT NULL, " +
                    "email TEXT UNIQUE NOT NULL" +
                ")"
            );

            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS loans (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "book_id INTEGER NOT NULL, " +
                    "member_id INTEGER NOT NULL, " +
                    "loan_date TEXT NOT NULL, " +
                    "return_date TEXT, " +
                    "FOREIGN KEY(book_id) REFERENCES books(id), " +
                    "FOREIGN KEY(member_id) REFERENCES members(id)" +
                ")"
            );
        } catch (SQLException e) {
            throw new RuntimeException("Failed to run DB migrations", e);
        }
    }
}


