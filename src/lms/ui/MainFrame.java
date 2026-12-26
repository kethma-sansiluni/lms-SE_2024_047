package lms.ui;

import lms.model.Book;
import lms.model.DVD;
import lms.model.LibraryItem;
import lms.model.Magazine;
import lms.service.Library;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class MainFrame extends JFrame {
    private final Library library;
    private DefaultTableModel tableModel;
    private JTable itemTable;
    private JComboBox<String> typeBox;
    private JTextField idField;
    private JTextField titleField;
    private JTextField detailField;
    private JButton addButton;
    private JButton borrowButton;
    private JButton returnButton;
    private JLabel statusLabel;

    public MainFrame(Library library) {
        this.library = library;

        // Task 1: Window setup
        setTitle("Library Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(820, 460);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));

        // Task 4: Heading (NORTH)
        JLabel headingLabel = new JLabel("Library Management System", SwingConstants.CENTER);
        headingLabel.setFont(new Font("SansSerif", Font.BOLD, 20));
        headingLabel.setBorder(BorderFactory.createEmptyBorder(8, 8, 4, 8));
        add(headingLabel, BorderLayout.NORTH);

        // Task 2: Table (CENTER)
        String[] columns = {"ID", "Title", "Type", "Detail", "Status"};
        tableModel = new DefaultTableModel(columns, 0);
        itemTable = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(itemTable);
        add(scrollPane, BorderLayout.CENTER);

        // Task 3: Add-Item Form (WEST)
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
        formPanel.add(new JLabel("")); // empty cell on left
        formPanel.add(addButton);

        // Wrapper so the form keeps its natural height at the top-left
        JPanel westWrapper = new JPanel(new BorderLayout());
        westWrapper.add(formPanel, BorderLayout.NORTH);
        add(westWrapper, BorderLayout.WEST);

        // Task 4: Status + Buttons (SOUTH)
        JPanel southPanel = new JPanel(new BorderLayout());
        statusLabel = new JLabel("Ready");
        statusLabel.setBorder(BorderFactory.createEmptyBorder(0, 8, 4, 0));

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        borrowButton = new JButton("Borrow");
        returnButton = new JButton("Return");
        buttonPanel.add(borrowButton);
        buttonPanel.add(returnButton);

        southPanel.add(statusLabel, BorderLayout.WEST);
        southPanel.add(buttonPanel, BorderLayout.EAST);
        add(southPanel, BorderLayout.SOUTH);

        refreshTable();
    }

    public void refreshTable() {
        tableModel.setRowCount(0);
        for (LibraryItem item : library.getItems()) {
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
            String status = item.isBorrowed() ? "Borrowed" : "Available";
            tableModel.addRow(new Object[]{item.getId(), item.getTitle(), type, detail, status});
        }
    }
}