package com.example.inventory;

import java.sql.*;
import java.util.*;
import org.springframework.stereotype.Service;

@Service
public class ProductService {

    private String url = "jdbc:mysql://localhost:3306/inventory_db";
    private String user = "root";
    private String password = "vaishu@123"; 

    private Connection connect() throws Exception {
        return DriverManager.getConnection(url, user, password);
    }
   public List<Product> getAll(){

    List<Product> list = new ArrayList<>();

    try{
        Connection con = connect();
        Statement st = con.createStatement();
        ResultSet rs = st.executeQuery("SELECT * FROM products");

        while(rs.next()){
            Product p = new Product();

            p.id = rs.getInt("id");
            p.name = rs.getString("name");
            p.category = rs.getString("category");
            p.mrp = rs.getInt("mrp");
            p.buyPrice = rs.getInt("buy_price");
            p.stock = rs.getInt("stock");
            p.minStock = rs.getInt("min_stock");
            p.profit = rs.getInt("profit");

            
            java.sql.Date mfg = rs.getDate("mfg_date");
            java.sql.Date exp = rs.getDate("expiry_date");

            if(mfg != null) p.mfgDate = mfg.toString();
            if(exp != null) p.expiryDate = exp.toString();

            //  EXPIRY LOGIC 
            if(exp != null){
                java.time.LocalDate today = java.time.LocalDate.now();
                java.time.LocalDate expDate = exp.toLocalDate();

                long days = java.time.temporal.ChronoUnit.DAYS.between(today, expDate);

                if(days < 0) p.status = "EXPIRED";
                else if(days <= 3) p.status = "EXPIRING SOON";
                else p.status = "OK";
            } else {
                p.status = "OK";
            }

            list.add(p);
        }

        con.close();

    }catch(Exception e){
        e.printStackTrace();
    }

    return list;
}
public void add(Product p){
    try{
        Connection con = connect();

        String sql = "INSERT INTO products(name, category, mrp, buy_price, stock, min_stock, profit, mfg_date, expiry_date) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        PreparedStatement ps = con.prepareStatement(sql);

        ps.setString(1, p.name);
        ps.setString(2, p.category);
        ps.setInt(3, p.mrp);
        ps.setInt(4, p.buyPrice);
        ps.setInt(5, p.stock);
        ps.setInt(6, p.minStock);
        ps.setInt(7, 0);

        //  FIX DATE 
        if(p.mfgDate == null || p.mfgDate.isEmpty()){
            ps.setNull(8, java.sql.Types.DATE);
        } else {
            ps.setDate(8, java.sql.Date.valueOf(p.mfgDate));
        }

        if(p.expiryDate == null || p.expiryDate.isEmpty()){
            ps.setNull(9, java.sql.Types.DATE);
        } else {
            ps.setDate(9, java.sql.Date.valueOf(p.expiryDate));
        }

        int rows = ps.executeUpdate();
        System.out.println("✅ Rows inserted: " + rows);

        con.close();

    }catch(Exception e){
        System.out.println("❌ INSERT ERROR:");
        e.printStackTrace();
    }
}
    // SELL
    public void sell(int id){
        try{
            Connection con = connect();

            String sql = "UPDATE products SET stock = stock - 1, profit = profit + (mrp - buy_price) WHERE id=? AND stock > 0";

            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, id);

            ps.executeUpdate();
            con.close();

        }catch(Exception e){
            e.printStackTrace();
        }
    }

    // CANCEL
    public void cancel(int id){
        try{
            Connection con = connect();

            String sql = "UPDATE products SET stock = stock + 1, profit = profit - (mrp - buy_price) WHERE id=?";

            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, id);

            ps.executeUpdate();
            con.close();

        }catch(Exception e){
            e.printStackTrace();
        }
    }

    // DELETE
    public void delete(int id){
        try{
            Connection con = connect();

            String sql = "DELETE FROM products WHERE id=?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, id);

            ps.executeUpdate();
            con.close();

        }catch(Exception e){
            e.printStackTrace();
        }
    }

    // INCREASE STOCK
    public void increase(int id){
        try{
            Connection con = connect();

            String sql = "UPDATE products SET stock = stock + 1 WHERE id=?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, id);

            ps.executeUpdate();
            con.close();

        }catch(Exception e){
            e.printStackTrace();
        }
    }

    // TOTAL PROFIT
    public int getTotalProfit(){

        int total = 0;

        try{
            Connection con = connect();
            Statement st = con.createStatement();

            ResultSet rs = st.executeQuery("SELECT SUM(profit) as total FROM products");
            if(rs.next()){
                total = rs.getInt("total");
            }

            con.close();

        }catch(Exception e){
            e.printStackTrace();
        }

        return total;
    }
}