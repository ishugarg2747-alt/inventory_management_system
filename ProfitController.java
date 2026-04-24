package com.example.inventory;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;

import java.sql.*;
import java.util.*;

@Controller
public class ProfitController {

    @Autowired
    ProductService service;

    private String url = "jdbc:mysql://localhost:3306/inventory_db";
    private String user = "root";
    private String password = "vaishu@123"; 

    private Connection connect() throws Exception {
        return DriverManager.getConnection(url, user, password);
    }

    @GetMapping("/profit")
    public String profitPage(Model model){
        List<Map<String,Object>> expenses = new ArrayList<>();
        int totalExpense = 0;

        try{
            Connection con = connect();
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery("SELECT * FROM expenses");

            while(rs.next()){
                Map<String,Object> e = new HashMap<>();
                e.put("reason", rs.getString("reason"));
                e.put("amount", rs.getInt("amount"));
                e.put("date", rs.getString("date"));

                totalExpense += rs.getInt("amount");

                expenses.add(e);
            }

            con.close();

        }catch(Exception e){
            e.printStackTrace();
        }

        int totalProfit = service.getTotalProfit();
        int finalProfit = totalProfit - totalExpense;

        model.addAttribute("totalProfit", totalProfit);
        model.addAttribute("expense", totalExpense);
        model.addAttribute("finalProfit", finalProfit);
        model.addAttribute("expenses", expenses);

        return "profit";
    }

    @PostMapping("/addExpense")
    public String addExpense(@RequestParam String reason,
                             @RequestParam int amount){

        try{
            Connection con = connect();

            String sql = "INSERT INTO expenses(reason, amount, date) VALUES (?, ?, CURDATE())";

            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, reason);
            ps.setInt(2, amount);

            ps.executeUpdate();
            con.close();

        }catch(Exception e){
            e.printStackTrace();
        }

        return "redirect:/profit";
    }
}