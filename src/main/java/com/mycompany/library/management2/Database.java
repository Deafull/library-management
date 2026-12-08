package com.mycompany.library.management2;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class Database {

    private static final String DEFAULT_URL = "jdbc:sqlite:library.db";
private static String url = DEFAULT_URL;

public static void setUrl(String newUrl) { url = newUrl; }
public static void resetUrl() { url = DEFAULT_URL; }

    private static final String CREATE_BOOKS = """
        CREATE TABLE IF NOT EXISTS books (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            title TEXT NOT NULL,
            author TEXT NOT NULL,
            available INTEGER NOT NULL DEFAULT 1
        )
        """;

    private static final String CREATE_MEMBERS = """
        CREATE TABLE IF NOT EXISTS members (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            name TEXT NOT NULL,
            email TEXT UNIQUE
        )
        """;

    private static final String CREATE_LOANS = """
        CREATE TABLE IF NOT EXISTS loans (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            book_id INTEGER NOT NULL,
            member_id INTEGER NOT NULL,
            loan_date TEXT NOT NULL,
            return_date TEXT,
            FOREIGN KEY (book_id) REFERENCES books(id),
            FOREIGN KEY (member_id) REFERENCES members(id)
        )
        """;

    public static Connection connect() throws SQLException {
        Connection conn = DriverManager.getConnection(url);
        try (Statement st = conn.createStatement()) {
            st.execute("PRAGMA foreign_keys = ON");
        }
        return conn;
    }

    public static void init() throws SQLException {
        try (Connection conn = connect(); Statement st = conn.createStatement()) {
            st.execute(CREATE_BOOKS);
            st.execute(CREATE_MEMBERS);
            st.execute(CREATE_LOANS);
        }
    }
}