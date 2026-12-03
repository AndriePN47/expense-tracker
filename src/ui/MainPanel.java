package ui;

import controller.DataHandler;
import data.Data;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.io.IOException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

public class MainPanel extends JPanel {
    private final DataHandler handler;

    // Input fields
    private final JTextField categoryField = new JTextField();
    private final JTextField descriptionField = new JTextField();
    private final JTextField amountField = new JTextField();

    // Table
    private final DefaultTableModel tableModel;
    private final JTable table;

    // Tracks the currently selected row's ID for Update and Delete
    private String selectedId = null;

    public MainPanel(DataHandler handler) {
        this.handler = handler;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 1. TOP: Form Panel
        JPanel formPanel = new JPanel(new GridLayout(3, 2, 5, 5));
        formPanel.add(new JLabel("Category:"));
        formPanel.add(categoryField);
        formPanel.add(new JLabel("Description:"));
        formPanel.add(descriptionField);
        formPanel.add(new JLabel("Amount:"));
        formPanel.add(amountField);
        add(formPanel, BorderLayout.NORTH);

        // 2. CENTER: Table Panel (read-only cells so edits go through the form)
        String[] columns = {"ID", "Category", "Description", "Amount"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // Click a table row -> fill the form fields for inline updating/deleting
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() != -1) {
                int row = table.getSelectedRow();
                selectedId = tableModel.getValueAt(row, 0).toString();
                categoryField.setText(tableModel.getValueAt(row, 1).toString());
                descriptionField.setText(tableModel.getValueAt(row, 2).toString());
                amountField.setText(tableModel.getValueAt(row, 3).toString());
            }
        });

        // 3. BOTTOM: Action Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 5));
        JButton addButton = new JButton("Add");
        JButton updateButton = new JButton("Update");
        JButton deleteButton = new JButton("Delete");
        JButton clearButton = new JButton("Clear");
        JButton saveButton = new JButton("Save CSV");
        JButton loadButton = new JButton("Load CSV");

        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(clearButton);
        buttonPanel.add(saveButton);
        buttonPanel.add(loadButton);
        add(buttonPanel, BorderLayout.SOUTH);

        // Button Actions
        addButton.addActionListener(e -> handleAdd());
        updateButton.addActionListener(e -> handleUpdate());
        deleteButton.addActionListener(e -> handleDelete());
        clearButton.addActionListener(e -> clearForm());
        saveButton.addActionListener(e -> handleSave());
        loadButton.addActionListener(e -> handleLoad());

        refreshTable();
    }

    private void handleAdd() {
        try {
            handler.addData(
                    categoryField.getText(),
                    descriptionField.getText(),
                    amountField.getText()
            );
            refreshTable();
            clearForm();
        } catch (NumberFormatException ex) {
            showError("Amount harus berupa angka yang valid.");
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
        }
    }

    private void handleUpdate() {
        if (selectedId == null) {
            showError("Pilih baris di tabel terlebih dahulu untuk di-update.");
            return;
        }

        try {
            handler.updateData(
                    selectedId,
                    categoryField.getText(),
                    descriptionField.getText(),
                    amountField.getText()
            );
            refreshTable();
            clearForm();
        } catch (NumberFormatException ex) {
            showError("Amount harus berupa angka yang valid.");
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
        }
    }

    private void handleDelete() {
        if (selectedId == null) {
            showError("Pilih baris di tabel terlebih dahulu untuk dihapus.");
            return;
        }

        try {
            handler.removeData(selectedId);
            refreshTable();
            clearForm();
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
        }
    }

    private void handleSave() {
        try {
            handler.save();
            JOptionPane.showMessageDialog(this, "Data berhasil disimpan ke CSV.");
        } catch (IOException ex) {
            showError("Gagal menyimpan file: " + ex.getMessage());
        }
    }

    private void handleLoad() {
        try {
            handler.load();
            refreshTable();
            clearForm();
            JOptionPane.showMessageDialog(this, "Data berhasil dimuat dari CSV.");
        } catch (IOException ex) {
            showError("Gagal memuat file: " + ex.getMessage());
        }
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        for (Data item : handler.getListData()) {
            tableModel.addRow(new Object[]{
                    item.getId(),
                    item.getCategory(),
                    item.getDescription(),
                    item.getAmount()
            });
        }
    }

    private void clearForm() {
        selectedId = null;
        categoryField.setText("");
        descriptionField.setText("");
        amountField.setText("");
        table.clearSelection();
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
