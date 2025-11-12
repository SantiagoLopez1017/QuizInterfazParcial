package com.edu.uptc.handlingobjeto.gui;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import com.edu.uptc.handlingobjeto.service.HotelService;

public class PanelRightLoginWindow extends JPanel {
    private static final long serialVersionUID = 1L;
    private JLabel lblTitle;
    private JLabel lblUserName;
    private StyledTextField inputUserName;
    private JLabel lblPassword;
    private StyledTextField inputPassword;
    private JLabel lblShowPassword;
    private JButton buttonLogin;
    private JLabel lblMessageError;
    private JLabel lblDefaultUser;
    
    private MainWindow mainWindow;
    private HotelService hotelService;
    private boolean passwordVisible = false;
    
    public PanelRightLoginWindow(MainWindow mainWindow, HotelService hotelService) {
        this.mainWindow = mainWindow;
        this.hotelService = hotelService;
        initializeUI();
    }
    
    private void initializeUI() {
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(500, 450));
        setLayout(new GridLayout(9, 1, 5, 5));
        
        this.lblTitle = new JLabel("LOGIN HOTEL");
        this.lblTitle.setHorizontalAlignment(SwingConstants.CENTER);
        this.lblTitle.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 20));
        
        // Usuario por defecto
        this.lblDefaultUser = new JLabel("Usuario: santi | Contraseña: 123");
        this.lblDefaultUser.setHorizontalAlignment(SwingConstants.CENTER);
        this.lblDefaultUser.setForeground(Color.GRAY);
        this.lblDefaultUser.setFont(new java.awt.Font("Arial", java.awt.Font.ITALIC, 12));
        
        this.lblUserName = new JLabel("Usuario:");
        this.inputUserName = new StyledTextField(false);
        
        this.lblPassword = new JLabel("Contraseña:");
        this.inputPassword = new StyledTextField(true);
        
        // Label para mostrar/ocultar contraseña
        this.lblShowPassword = new JLabel(" Mostrar contraseña");
        this.lblShowPassword.setForeground(Color.BLUE);
        this.lblShowPassword.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        this.lblShowPassword.setHorizontalAlignment(SwingConstants.CENTER);
        this.lblShowPassword.setFont(new java.awt.Font("Arial", java.awt.Font.PLAIN, 12));
        
        this.buttonLogin = new JButton("Ingresar");
        this.buttonLogin.setBackground(new Color(36, 110, 24));
        this.buttonLogin.setForeground(Color.WHITE);
        this.buttonLogin.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 14));
        
        this.buttonLogin.addActionListener(e -> validateLogin());
        
        this.lblMessageError = new JLabel("Credenciales incorrectas");
        this.lblMessageError.setForeground(Color.RED);
        this.lblMessageError.setHorizontalAlignment(SwingConstants.CENTER);
        this.lblMessageError.setVisible(false);
        
        // Configurar evento para mostrar/ocultar contraseña
        setupPasswordVisibility();
        
        // Agregar componentes en orden
        add(lblTitle);
        add(lblDefaultUser);
        add(lblUserName);
        add(inputUserName);
        add(lblPassword);
        add(inputPassword);
        add(lblShowPassword);
        add(buttonLogin);
        add(lblMessageError);
    }
    
    private void setupPasswordVisibility() {
        lblShowPassword.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                togglePasswordVisibility();
            }
            
            @Override
            public void mouseEntered(MouseEvent e) {
                lblShowPassword.setForeground(new Color(0, 100, 200));
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                lblShowPassword.setForeground(Color.BLUE);
            }
        });
    }
    
    private void togglePasswordVisibility() {
        passwordVisible = !passwordVisible;
        
        if (passwordVisible) {
            inputPassword.setEchoChar((char) 0);
            lblShowPassword.setText("Ocultar contraseña");
        } else {
            inputPassword.setEchoChar('*'); 
            lblShowPassword.setText("Mostrar contraseña");
        }
    }
    
    private void validateLogin() {
        String username = inputUserName.getText();
        String password = inputPassword.getText();
        
        if (username.isEmpty() || password.isEmpty()) {
            lblMessageError.setText("Usuario y contraseña requeridos");
            lblMessageError.setVisible(true);
            return;
        }
        
        if (hotelService.login(username, password)) {
            mainWindow.setVisible(true);
            // Cerrar ventana de login
            java.awt.Window window = javax.swing.SwingUtilities.getWindowAncestor(this);
            if (window != null) {
                window.dispose();
            }
        } else {
            lblMessageError.setText("Usuario o contraseña incorrectos");
            lblMessageError.setVisible(true);
        }
    }
}