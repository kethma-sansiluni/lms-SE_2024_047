package lms.ui;

import lms.exception.ItemNotAvailableException;
import lms.exception.MemberNotFoundException;
import lms.model.Book;
import lms.model.DVD;
import lms.model.LibraryItem;
import lms.model.Magazine;
import lms.model.Member;
import lms.service.LibraryController;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class MainFrame extends JFrame {
    private final LibraryController controller;
    private DefaultTableModel tableModel;
    private JTable itemTable;
    private JComboBox<String> typeBox;
    private JTextField idField;
    private JTextField titleField;
    private JTextField detailField;
    private JButton addButton;
    private JComboBox<String> memberBox;
    private JButton borrowButton;
    private JButton returnButton;
    private JLabel statusLabel;

    public MainFrame(LibraryController controller) {
        this.controller = controller;

        setTitle("Library Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(820, 460);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));

        // NORTH: Heading
        JLabel headingLabel = new JLabel("Library Management System", SwingConstants.CENTER);
        headingLabel.setFont(new Font("SansSerif", Font.BOLD, 20));
        headingLabel.setBorder(BorderFactory.createEmptyBorder(8, 8, 4, 8));
        add(headingLabel, BorderLayout.NORTH);

        // CENTER: Table
        String[] columns = {"ID", "Title", "Type", "Detail", "Status"};
        tableModel = new DefaultTableModel(columns, 0);
        itemTable = new JTable(tableModel);
        add(new JScrollPane(itemTable), BorderLayout.CENTER);

        // WEST: Add-Item Form
        JPanel formPanel = new JPanel(new GridLayout(0, 2, 6, 8));
        formPanel.setBorder(new TitledBorder("New item"));

        typeBox = new JComboBox<>(new String[]{"Book", "DVD", "Magazine"});
        idField = new JTextField(12);
        titleField = new JTextField(12);
        detailField = new JTextField(12);
        addButton = new JButton("Add Item");

        formPanel.add(new JLabel("Type:"));
        formPanel.add(typeBox);
        formPanel.add(new JLabel("ID:"));
        formPanel.add(idField);
        formPanel.add(new JLabel("Title:"));
        formPanel.add(titleField);
        formPanel.add(new JLabel("Detail:"));
        formPanel.add(detailField);
        formPanel.add(new JLabel(""));
        formPanel.add(addButton);

        JPanel westWrapper = new JPanel(new BorderLayout());
        westWrapper.add(formPanel, BorderLayout.NORTH);
        add(westWrapper, BorderLayout.WEST);

        // SOUTH: Status + Member Picker + Borrow/Return
        JPanel southPanel = new JPanel(new BorderLayout());
        statusLabel = new JLabel("Ready");
        statusLabel.setBorder(BorderFactory.createEmptyBorder(0, 8, 4, 0));

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        memberBox = new JComboBox<>();
        for (Member m : controller.getMembers()) {
            memberBox.addItem(m.getMemberId() + " - " + m.getName());
        }
        borrowButton = new JButton("Borrow");
        returnButton = new JButton("Return");

        buttonPanel.add(new JLabel("Member:"));
        buttonPanel.add(memberBox);
        buttonPanel.add(borrowButton);
        buttonPanel.add(returnButton);

        southPanel.add(statusLabel, BorderLayout.WEST);
        southPanel.add(buttonPanel, BorderLayout.EAST);
        add(southPanel, BorderLayout.SOUTH);

        // Task 4: Wire button listeners
        addButton.addActionListener(e -> onAdd());
        borrowButton.addActionListener(e -> onBorrow());
        returnButton.addActionListener(e -> onReturn());

        refreshTable();
    }

    private void onAdd() {
        String type = (String) typeBox.getSelectedItem();
        String id = idField.getText();
        String title = titleField.getText();
        String detail = detailField.getText();

        try {
            controller.addItem(type, id, title, detail);
            idField.setText("");
            titleField.setText("");
            detailField.setText("");
            refreshTable();
            statusLabel.setText("Added " + id.trim());
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Invalid Input", JOptionPane.WARNING_MESSAGE);
            statusLabel.setText("Invalid input: " + e.getMessage());
        }
    }

    private void onBorrow() {
        int row = itemTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select an item from the table first.", "No Selection", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        String itemId = (String) tableModel.getValueAt(row, 0);
        String selectedMember = (String) memberBox.getSelectedItem();
        if (selectedMember == null) {
            JOptionPane.showMessageDialog(this, "Please select a member.", "No Member", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String memberId = selectedMember.split(" - ")[0];

        try {
            controller.borrow(itemId, memberId);
            statusLabel.setText(itemId + " borrowed by " + memberId);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.WARNING_MESSAGE);
            statusLabel.setText("Error: " + e.getMessage());
        } finally {
            refreshTable();
        }
    }

    private void onReturn() {
        int row = itemTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select an item from the table first.", "No Selection", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        String itemId = (String) tableModel.getValueAt(row, 0);

        try {
            controller.giveBack(itemId);
            statusLabel.setText(itemId + " returned");
        } catch (ItemNotAvailableException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Cannot Return", JOptionPane.WARNING_MESSAGE);
            statusLabel.setText("Cannot return: " + e.getMessage());
        } finally {
            refreshTable();
        }
    }

    public void refreshTable() {
        tableModel.setRowCount(0);
        for (LibraryItem item : controller.getItems()) {
            String type = item.getClass().getSimpleName();
            String detail;
            if (item instanceof Book b) {
                detail = b.getAuthor();
            } else if (item instanceof DVD d) {
                detail = d.getDurationMinutes() + " min";
            } else if (item instanceof Magazine m) {
                detail = "Issue " + m.getIssueNumber();
            } else {
                detail = "";
            }
            String status = item.isBorrowed() && item.getBorrower() != null
                    ? "On loan: " + item.getBorrower().getName()
                    : "Available";
            tableModel.addRow(new Object[]{item.getId(), item.getTitle(), type, detail, status});
        }
    }
}