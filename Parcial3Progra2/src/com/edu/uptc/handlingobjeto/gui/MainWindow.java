package com.edu.uptc.handlingobjeto.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import javax.swing.JFrame;
import javax.swing.JTabbedPane;
import com.edu.uptc.handlingobjeto.service.HotelService;

public class MainWindow extends JFrame {
    private static final long serialVersionUID = 1L;

    private JTabbedPane tabbedPane;
    private RoomManagementPanel roomPanel;
    private ReservationManagementPanel reservationPanel;
    private HotelService hotelService;

    public MainWindow(HotelService hotelService) {
        this.hotelService = hotelService;
        
        setTitle("Sistema de Gestión Hotelera");
        setSize(1024, 690);
        setLocationRelativeTo(null);
        setResizable(false);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setBackground(Color.WHITE);

        initializeComponents();
        setupTabs();
    }

    private void initializeComponents() {
        this.roomPanel = new RoomManagementPanel(hotelService);
        this.reservationPanel = new ReservationManagementPanel(hotelService);
    }

    private void setupTabs() {
        this.tabbedPane = new JTabbedPane();
        this.tabbedPane.addTab("Habitaciones", roomPanel);
        this.tabbedPane.addTab("Reservas", reservationPanel);
        
        add(tabbedPane, BorderLayout.CENTER);
    }

    public HotelService getHotelService() {
        return hotelService;
    }
}