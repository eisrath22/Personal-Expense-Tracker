package com.expense.tracker;
import java.sql.*;
import java.util.*;
public class Database {
    private static final String URL = "jdbc:sqlite:expenses.db";
    public Database() throws SQLException {
        try(Connection c=connect(); Statement s=c.createStatement()) {
            s.executeUpdate("CREATE TABLE IF NOT EXISTS transactions (id INTEGER PRIMARY KEY AUTOINCREMENT, date TEXT NOT NULL, type TEXT NOT NULL, category TEXT NOT NULL, description TEXT, amount REAL NOT NULL)");
        }
    }
    private Connection connect() throws SQLException { return DriverManager.getConnection(URL); }
    public void add(Expense e) throws SQLException {
        String q="INSERT INTO transactions(date,type,category,description,amount) VALUES(?,?,?,?,?)";
        try(Connection c=connect(); PreparedStatement p=c.prepareStatement(q)) {
            p.setString(1,e.getDate()); p.setString(2,e.getType()); p.setString(3,e.getCategory());
            p.setString(4,e.getDescription()); p.setDouble(5,e.getAmount()); p.executeUpdate();
        }
    }
    public List<Expense> getAll() throws SQLException {
        List<Expense> list=new ArrayList<>();
        try(Connection c=connect(); Statement s=c.createStatement(); ResultSet r=s.executeQuery("SELECT * FROM transactions ORDER BY id DESC")) {
            while(r.next()) list.add(new Expense(r.getInt("id"),r.getString("date"),r.getString("type"),r.getString("category"),r.getString("description"),r.getDouble("amount")));
        }
        return list;
    }
    public void delete(int id) throws SQLException {
        try(Connection c=connect(); PreparedStatement p=c.prepareStatement("DELETE FROM transactions WHERE id=?")) { p.setInt(1,id); p.executeUpdate(); }
    }
    public double total(String type) throws SQLException {
        try(Connection c=connect(); PreparedStatement p=c.prepareStatement("SELECT COALESCE(SUM(amount),0) FROM transactions WHERE type=?")) {
            p.setString(1,type); try(ResultSet r=p.executeQuery()){return r.getDouble(1);}
        }
    }
}
