package com.expense.tracker;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;

public class MainFrame extends JFrame {
    private final Database db;
    private final JLabel incomeValue=new JLabel("৳ 0.00"), expenseValue=new JLabel("৳ 0.00"), balanceValue=new JLabel("৳ 0.00");
    private final DefaultTableModel model=new DefaultTableModel(new String[]{"ID","Date","Type","Category","Description","Amount (BDT)"},0) {
        public boolean isCellEditable(int r,int c){return false;}
    };
    private final JTable table=new JTable(model);

    public MainFrame(Database db) {
        this.db=db; setTitle("Personal Expense Tracker"); setSize(900,560);
        setDefaultCloseOperation(EXIT_ON_CLOSE); setLocationRelativeTo(null); setLayout(new BorderLayout(10,10));
        JLabel heading=new JLabel("PERSONAL EXPENSE TRACKER",SwingConstants.CENTER);
        heading.setFont(new Font("Arial",Font.BOLD,24)); heading.setBorder(BorderFactory.createEmptyBorder(15,5,5,5));
        add(heading,BorderLayout.NORTH);
        JPanel cards=new JPanel(new GridLayout(1,3,12,12));
        cards.setBorder(BorderFactory.createEmptyBorder(8,15,8,15));
        cards.add(card("TOTAL INCOME",incomeValue)); cards.add(card("TOTAL EXPENSE",expenseValue)); cards.add(card("CURRENT BALANCE",balanceValue));
        JPanel middle=new JPanel(new BorderLayout(8,8)); middle.add(cards,BorderLayout.NORTH);
        table.setRowHeight(26); middle.add(new JScrollPane(table),BorderLayout.CENTER); add(middle,BorderLayout.CENTER);
        JButton income=new JButton("Add Income"), expense=new JButton("Add Expense"), delete=new JButton("Delete Selected"), refresh=new JButton("Refresh");
        income.addActionListener(e->addTransaction("Income")); expense.addActionListener(e->addTransaction("Expense"));
        delete.addActionListener(e->deleteSelected()); refresh.addActionListener(e->refreshData());
        JPanel actions=new JPanel(); actions.add(income); actions.add(expense); actions.add(delete); actions.add(refresh);
        actions.setBorder(BorderFactory.createEmptyBorder(5,5,12,5)); add(actions,BorderLayout.SOUTH); refreshData();
    }
    private JPanel card(String name,JLabel value) {
        JPanel p=new JPanel(new GridLayout(2,1,4,4)); p.setBorder(BorderFactory.createTitledBorder(name));
        value.setHorizontalAlignment(SwingConstants.CENTER); value.setFont(new Font("Arial",Font.BOLD,21));
        p.add(new JLabel(name,SwingConstants.CENTER)); p.add(value); return p;
    }
    private void addTransaction(String type) {
        JTextField category=new JTextField(), description=new JTextField(), amount=new JTextField();
        JPanel form=new JPanel(new GridLayout(0,1,5,5));
        form.add(new JLabel("Category (e.g. Salary, Food, Travel):")); form.add(category);
        form.add(new JLabel("Description:")); form.add(description); form.add(new JLabel("Amount (BDT):")); form.add(amount);
        int choice=JOptionPane.showConfirmDialog(this,form,"Add "+type,JOptionPane.OK_CANCEL_OPTION);
        if(choice!=JOptionPane.OK_OPTION)return;
        try {
            String cat=category.getText().trim(); double value=Double.parseDouble(amount.getText().trim());
            if(cat.isEmpty()||value<=0)throw new IllegalArgumentException();
            db.add(new Expense(0,LocalDate.now().toString(),type,cat,description.getText().trim(),value));
            refreshData(); JOptionPane.showMessageDialog(this,type+" added successfully.");
        } catch(IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this,"Enter a category and a valid amount greater than 0.");
        } catch(SQLException ex){showError(ex);}
    }
    private void deleteSelected() {
        int row=table.getSelectedRow();
        if(row<0){JOptionPane.showMessageDialog(this,"Select a transaction first.");return;}
        int id=(int)model.getValueAt(row,0);
        if(JOptionPane.showConfirmDialog(this,"Delete selected transaction?","Confirm",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION) {
            try{db.delete(id);refreshData();}catch(SQLException ex){showError(ex);}
        }
    }
    private void refreshData() {
        try {
            model.setRowCount(0);
            for(Expense e:db.getAll()) model.addRow(new Object[]{e.getId(),e.getDate(),e.getType(),e.getCategory(),e.getDescription(),String.format("%.2f",e.getAmount())});
            double in=db.total("Income"), out=db.total("Expense");
            incomeValue.setText(String.format("৳ %.2f",in)); expenseValue.setText(String.format("৳ %.2f",out));
            balanceValue.setText(String.format("৳ %.2f",in-out));
        }catch(SQLException ex){showError(ex);}
    }
    private void showError(Exception ex){JOptionPane.showMessageDialog(this,ex.getMessage(),"Database Error",JOptionPane.ERROR_MESSAGE);}
}
