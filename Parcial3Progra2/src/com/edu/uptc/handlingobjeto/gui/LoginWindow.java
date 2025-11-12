package com.edu.uptc.handlingobjeto.gui;

import java.awt.BorderLayout;
import javax.swing.JFrame;
import com.edu.uptc.handlingobjeto.service.HotelService;

public class LoginWindow extends JFrame {
    private static final long serialVersionUID = 1L;
    private PanelLeftLoginWindow panelLeftLoginWindow;
    private PanelRightLoginWindow panelRightLoginWindow;
    private MainWindow mainWindow;
    private HotelService hotelService;
    
    public LoginWindow() {
        this.hotelService = new HotelService();
        this.mainWindow = new MainWindow(hotelService);
        this.initComponents();
        this.addComponents();
    }
    
    private void initComponents() {
        setUpScreen();
        initializeComponent();
    }
    
    private void setUpScreen() {
        setSize(800, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        setResizable(false);
        setTitle("Login - Sistema Hotelero");
    }
    
    private void initializeComponent() {
        this.panelLeftLoginWindow = new PanelLeftLoginWindow();
        this.panelRightLoginWindow = new PanelRightLoginWindow(mainWindow, hotelService);
    }
    
    public void addComponents() {
        add(panelLeftLoginWindow);
        add(panelRightLoginWindow, BorderLayout.CENTER);
    }

    public static void main(String[] args) {
        LoginWindow loginWindow = new LoginWindow();
        loginWindow.setVisible(true);
    }
}