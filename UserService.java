package com.example.inventory;

import java.sql.*;

public class UserService {

    private String url = "jdbc:mysql://localhost:3306/inventory_db";
    private String dbUser = "root";
    private String dbPassword = "vaishu@123";

    private Connection connect() throws Exception {
        return DriverManager.getConnection(url, dbUser, dbPassword);
    }

    // SIGNUP 
    public void register(String username, String password) throws Exception {
        Connection con = connect();
        String sql = "INSERT INTO users(username, password) VALUES (?, ?)";
        PreparedStatement ps = con.prepareStatement(sql);
        ps.setString(1, username);
        ps.setString(2, password);
        ps.executeUpdate();
        con.close();
    }

    // LOGIN 
    public boolean login(String username, String password) throws Exception {
        Connection con = connect();
        String sql = "SELECT * FROM users WHERE username=? AND password=?";
        PreparedStatement ps = con.prepareStatement(sql);
        ps.setString(1, username);
        ps.setString(2, password);

        ResultSet rs = ps.executeQuery();
        boolean found = rs.next();

        con.close();
        return found;
    }
}