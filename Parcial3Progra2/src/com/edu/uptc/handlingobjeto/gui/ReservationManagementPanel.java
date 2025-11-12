package com.edu.uptc.handlingobjeto.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import com.edu.uptc.handlingobjeto.model.RoomReservation;
import com.edu.uptc.handlingobjeto.service.HotelService;

public class ReservationManagementPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    
    private JLabel lblTitle;
    private JButton btnAddReservation;
    private JButton btnUpdateReservation;
    private JButton btnUpdateDeparture;
    private JButton btnDeleteReservation;
    private JTable table;
    private DefaultTableModel tableModel;
    private HotelService hotelService;
    
    public ReservationManagementPanel(HotelService hotelService) {
        this.hotelService = hotelService;
        initializeUI();
        loadReservationsData();
    }
    
    private void initializeUI() {
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);
        
        // Panel Norte - Título y botones
        JPanel northPanel = new JPanel(new BorderLayout());
        northPanel.setBackground(Color.WHITE);
        northPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        
        lblTitle = new JLabel("Gestión de Reservas");
        lblTitle.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 18));
        
        JPanel buttonPanel = new JPanel(new FlowLayout());
        btnAddReservation = new JButton("Nueva Reserva");
        btnUpdateReservation = new JButton("Actualizar Reserva");
        btnUpdateDeparture = new JButton("Asignar Salida");
        btnDeleteReservation = new JButton("Eliminar Reserva");
        
        btnAddReservation.addActionListener(e -> showAddReservationDialog());
        btnUpdateReservation.addActionListener(e -> showUpdateReservationDialog());
        btnUpdateDeparture.addActionListener(e -> showUpdateDepartureDialog());
        btnDeleteReservation.addActionListener(e -> deleteReservation());
        
        buttonPanel.add(btnAddReservation);
        buttonPanel.add(btnUpdateReservation);
        buttonPanel.add(btnUpdateDeparture);
        buttonPanel.add(btnDeleteReservation);
        
        northPanel.add(lblTitle, BorderLayout.WEST);
        northPanel.add(buttonPanel, BorderLayout.EAST);
        
        // Panel Central - Tabla
        String[] columnNames = {"Código", "Fecha Entrada", "Fecha Salida", "Cliente", "Habitación", "Activa"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setBackground(Color.WHITE);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(new EmptyBorder(10, 10, 10, 10));
        
        add(northPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
    }
    
    private void loadReservationsData() {
        tableModel.setRowCount(0);
        List<RoomReservation> reservations = hotelService.getAllReservations();
        
        for (RoomReservation reservation : reservations) {
            Object[] row = {
                reservation.getReservationCode(),
                reservation.getEntryDate(),
                reservation.getDepartureDate() != null ? reservation.getDepartureDate() : "No asignada",
                reservation.getCustomerName(),
                reservation.getRoomNumber(),
                reservation.isActive() ? "Sí" : "No"
            };
            tableModel.addRow(row);
        }
    }
    
    private void showAddReservationDialog() {
        JDialog dialog = new JDialog((JFrame) SwingUtilities.getWindowAncestor(this), "Nueva Reserva", true);
        dialog.setSize(400, 350);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());
        
        JPanel formPanel = new JPanel(new GridLayout(6, 2, 10, 10));
        formPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        formPanel.setBackground(Color.WHITE);
        
        JLabel lblCode = new JLabel("Código Reserva:");
        JTextField txtCode = new JTextField();
        
        JLabel lblEntryDate = new JLabel("Fecha Entrada (YYYY-MM-DD):");
        JTextField txtEntryDate = new JTextField();
        
        JLabel lblCustomer = new JLabel("Nombre Cliente:");
        JTextField txtCustomer = new JTextField();
        
        JLabel lblRoom = new JLabel("Número Habitación:");
        JTextField txtRoom = new JTextField();
        
        formPanel.add(lblCode);
        formPanel.add(txtCode);
        formPanel.add(lblEntryDate);
        formPanel.add(txtEntryDate);
        formPanel.add(lblCustomer);
        formPanel.add(txtCustomer);
        formPanel.add(lblRoom);
        formPanel.add(txtRoom);
        
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton btnSave = new JButton("Guardar");
        JButton btnCancel = new JButton("Cancelar");
        
        btnSave.addActionListener(e -> {
            String code = txtCode.getText().trim();
            String entryDateStr = txtEntryDate.getText().trim();
            String customer = txtCustomer.getText().trim();
            String room = txtRoom.getText().trim();
            
            if (code.isEmpty() || entryDateStr.isEmpty() || customer.isEmpty() || room.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Todos los campos son obligatorios", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            try {
                LocalDate entryDate = LocalDate.parse(entryDateStr);
                if (hotelService.createReservation(code, entryDate, customer, room)) {
                    JOptionPane.showMessageDialog(dialog, "Reserva creada exitosamente", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                    loadReservationsData();
                    dialog.dispose();
                } else {
                    JOptionPane.showMessageDialog(dialog, "Error al crear la reserva", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Formato de fecha inválido. Use YYYY-MM-DD", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        
        btnCancel.addActionListener(e -> dialog.dispose());
        
        buttonPanel.add(btnSave);
        buttonPanel.add(btnCancel);
        
        dialog.add(formPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }
    
    private void showUpdateReservationDialog() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione una reserva de la tabla", "Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String reservationCode = table.getValueAt(selectedRow, 0).toString();
        String currentEntryDate = table.getValueAt(selectedRow, 1).toString();
        String currentCustomer = table.getValueAt(selectedRow, 3).toString();
        String currentRoom = table.getValueAt(selectedRow, 4).toString();
        
        JDialog dialog = new JDialog((JFrame) SwingUtilities.getWindowAncestor(this), "Actualizar Reserva", true);
        dialog.setSize(400, 350);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());
        
        JPanel formPanel = new JPanel(new GridLayout(6, 2, 10, 10));
        formPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        formPanel.setBackground(Color.WHITE);
        
        JLabel lblCode = new JLabel("Código Reserva:");
        JLabel lblCodeValue = new JLabel(reservationCode);
        lblCodeValue.setForeground(Color.BLUE);
        
        JLabel lblEntryDate = new JLabel("Fecha Entrada (YYYY-MM-DD):");
        JTextField txtEntryDate = new JTextField(currentEntryDate);
        
        JLabel lblCustomer = new JLabel("Nombre Cliente:");
        JTextField txtCustomer = new JTextField(currentCustomer);
        
        JLabel lblRoom = new JLabel("Número Habitación:");
        JTextField txtRoom = new JTextField(currentRoom);
        
        formPanel.add(lblCode);
        formPanel.add(lblCodeValue);
        formPanel.add(lblEntryDate);
        formPanel.add(txtEntryDate);
        formPanel.add(lblCustomer);
        formPanel.add(txtCustomer);
        formPanel.add(lblRoom);
        formPanel.add(txtRoom);
        
        JLabel lblInfo = new JLabel("Nota: Puede actualizar fecha entrada, cliente y habitación");
        lblInfo.setForeground(Color.GRAY);
        lblInfo.setHorizontalAlignment(SwingConstants.CENTER);
        
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton btnSave = new JButton("Guardar Cambios");
        JButton btnCancel = new JButton("Cancelar");
        
        btnSave.addActionListener(e -> {
            String entryDateStr = txtEntryDate.getText().trim();
            String customer = txtCustomer.getText().trim();
            String room = txtRoom.getText().trim();
            
            if (entryDateStr.isEmpty() || customer.isEmpty() || room.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Todos los campos son obligatorios", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            try {
                LocalDate entryDate = LocalDate.parse(entryDateStr);
                
            
                if (hotelService.updateReservation(reservationCode, entryDate, customer, room)) {
                    JOptionPane.showMessageDialog(dialog, "Reserva actualizada exitosamente", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                    loadReservationsData();
                    dialog.dispose();
                } else {
                    JOptionPane.showMessageDialog(dialog, "Error al actualizar la reserva. Verifique:\n- Que la nueva habitación exista\n- Que la nueva habitación esté disponible", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Formato de fecha inválido. Use YYYY-MM-DD", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        
        btnCancel.addActionListener(e -> dialog.dispose());
        
        buttonPanel.add(btnSave);
        buttonPanel.add(btnCancel);
        
        dialog.add(lblInfo, BorderLayout.NORTH);
        dialog.add(formPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }
    
    private void showUpdateDepartureDialog() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione una reserva de la tabla", "Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String reservationCode = table.getValueAt(selectedRow, 0).toString();
        String currentDeparture = table.getValueAt(selectedRow, 2).toString();
        
        JDialog dialog = new JDialog((JFrame) SwingUtilities.getWindowAncestor(this), "Asignar Fecha de Salida", true);
        dialog.setSize(350, 200);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());
        
        JPanel formPanel = new JPanel(new GridLayout(3, 2, 10, 10));
        formPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        formPanel.setBackground(Color.WHITE);
        
        JLabel lblReservation = new JLabel("Reserva:");
        JLabel lblReservationCode = new JLabel(reservationCode);
        
        JLabel lblCurrent = new JLabel("Salida actual:");
        JLabel lblCurrentDeparture = new JLabel(currentDeparture);
        
        JLabel lblDeparture = new JLabel("Nueva fecha salida:");
        JTextField txtDeparture = new JTextField();
        
        formPanel.add(lblReservation);
        formPanel.add(lblReservationCode);
        formPanel.add(lblCurrent);
        formPanel.add(lblCurrentDeparture);
        formPanel.add(lblDeparture);
        formPanel.add(txtDeparture);
        
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton btnSave = new JButton("Asignar Salida");
        JButton btnCancel = new JButton("Cancelar");
        
        btnSave.addActionListener(e -> {
            String departureDateStr = txtDeparture.getText().trim();
            
            if (departureDateStr.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "La fecha de salida es obligatoria", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            try {
                LocalDate departureDate = LocalDate.parse(departureDateStr);
                if (hotelService.updateReservationDeparture(reservationCode, departureDate)) {
                    JOptionPane.showMessageDialog(dialog, "Fecha de salida asignada exitosamente", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                    loadReservationsData();
                    dialog.dispose();
                } else {
                    JOptionPane.showMessageDialog(dialog, 
                        "Error al asignar la fecha de salida.\n" +
                        "Verifique que la fecha de salida sea posterior a la fecha de entrada.", 
                        "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Formato de fecha inválido. Use YYYY-MM-DD", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        
        btnCancel.addActionListener(e -> dialog.dispose());
        
        buttonPanel.add(btnSave);
        buttonPanel.add(btnCancel);
        
        dialog.add(formPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }
    
    private void deleteReservation() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione una reserva de la tabla", "Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String reservationCode = table.getValueAt(selectedRow, 0).toString();
        
        int confirm = JOptionPane.showConfirmDialog(this, 
            "¿Está seguro de eliminar la reserva " + reservationCode + "?\n\n" +
            "NOTA: Esta es una eliminación LÓGICA", 
            "Confirmar Eliminación", JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            if (hotelService.deleteReservation(reservationCode)) {
                JOptionPane.showMessageDialog(this, "Reserva eliminada exitosamente", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                loadReservationsData();
            } else {
                JOptionPane.showMessageDialog(this, "Error al eliminar la reserva", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}