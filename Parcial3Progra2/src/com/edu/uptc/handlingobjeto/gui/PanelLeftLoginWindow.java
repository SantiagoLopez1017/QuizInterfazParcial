package com.edu.uptc.handlingobjeto.gui;

import java.awt.Color;
import java.awt.Dimension;
import javax.swing.JPanel;

public class PanelLeftLoginWindow extends JPanel {
    private static final long serialVersionUID = 1L;
    
    public PanelLeftLoginWindow() {
        setPreferredSize(new Dimension(300, 400)); // Agregué altura específica
        setBackground(new Color(36, 110, 24)); // Verde hotelero
    }
}