package com.expense.tracker;
import javax.swing.*;
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try { Database db=new Database(); new MainFrame(db).setVisible(true); }
            catch(Exception e){JOptionPane.showMessageDialog(null,"Application could not start: "+e.getMessage());}
        });
    }
}
