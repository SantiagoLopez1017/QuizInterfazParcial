package com.edu.uptc.handlingobjeto.main;

import com.edu.uptc.handlingobjeto.gui.LoginWindow;

public class HotelManagementSystem {
    public static void main(String[] args) {
        // Ejecutar la interfaz gráfica
        javax.swing.SwingUtilities.invokeLater(() -> {
            new LoginWindow().setVisible(true);
        });
    }
}