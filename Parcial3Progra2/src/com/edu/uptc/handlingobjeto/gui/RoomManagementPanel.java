package com.edu.uptc.handlingobjeto.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import com.edu.uptc.handlingobjeto.enums.RoomStatus;
import com.edu.uptc.handlingobjeto.enums.RoomType;
import com.edu.uptc.handlingobjeto.model.HotelRoom;
import com.edu.uptc.handlingobjeto.service.HotelService;

public class RoomManagementPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    
    private JLabel lblTitle;
    private JButton btnAddRoom;
    private JTable table;
    private DefaultTableModel tableModel;
    private HotelService hotelService;
    
    public RoomManagementPanel(HotelService hotelService) {
        this.hotelService = hotelService;
        initializeUI();
        loadRoomsData();
    }
    
    private void initializeUI() {
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);
        
        // Panel Norte - Título y botones
        JPanel northPanel = new JPanel(new BorderLayout());
        northPanel.setBackground(Color.WHITE);
        northPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        
        lblTitle = new JLabel("Gestión de Habitaciones");
        lblTitle.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 18));
        
        JPanel buttonPanel = new JPanel(new FlowLayout());
        btnAddRoom = new JButton("Agregar Habitación");
        
        btnAddRoom.addActionListener(e -> showAddRoomDialog());
        
        buttonPanel.add(btnAddRoom);
        
        northPanel.add(lblTitle, BorderLayout.WEST);
        northPanel.add(buttonPanel, BorderLayout.EAST);
        
        // Panel Central - Tabla
        String[] columnNames = {"Número", "Tipo", "Estado", "Empleado"};
        tableModel = new DefaultTableModel(columnNames, 0);
        table = new JTable(tableModel);
        table.setBackground(Color.WHITE);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(new EmptyBorder(10, 10, 10, 10));
        
        add(northPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
    }
    
    private void loadRoomsData() {
        tableModel.setRowCount(0);
        List<HotelRoom> rooms = hotelService.getAllRooms();
        
        for (HotelRoom room : rooms) {
            Object[] row = {
                room.getRoomNumber(),
                room.getTypeOfRoom(),
                room.getStatus(),
                room.getEmployeeName()
            };
            tableModel.addRow(row);
        }
    }
    
    private void showAddRoomDialog() {
        JDialog dialog = new JDialog((JFrame) SwingUtilities.getWindowAncestor(this), "Agregar Habitación", true);
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());
        
        JPanel formPanel = new JPanel(new GridLayout(5, 2, 10, 10));
        formPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        formPanel.setBackground(Color.WHITE);
        
        JLabel lblNumber = new JLabel("Número:");
        JTextField txtNumber = new JTextField();
        
        JLabel lblType = new JLabel("Tipo:");
        JComboBox<RoomType> comboType = new JComboBox<>(RoomType.values());
        
        formPanel.add(lblNumber);
        formPanel.add(txtNumber);
        formPanel.add(lblType);
        formPanel.add(comboType);
        
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton btnSave = new JButton("Guardar");
        JButton btnCancel = new JButton("Cancelar");
        
        btnSave.addActionListener(e -> {
            String roomNumber = txtNumber.getText().trim();
            RoomType roomType = (RoomType) comboType.getSelectedItem();
            
            if (roomNumber.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "El número de habitación es obligatorio", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            if (hotelService.createRoom(roomNumber, roomType)) {
                JOptionPane.showMessageDialog(dialog, "Habitación creada exitosamente", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                loadRoomsData();
                dialog.dispose();
            } else {
                JOptionPane.showMessageDialog(dialog, "Error al crear la habitación", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        
        btnCancel.addActionListener(e -> dialog.dispose());
        
        buttonPanel.add(btnSave);
        buttonPanel.add(btnCancel);
        
        dialog.add(formPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }
}