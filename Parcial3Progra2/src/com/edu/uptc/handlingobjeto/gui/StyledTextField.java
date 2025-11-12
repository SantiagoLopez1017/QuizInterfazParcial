package com.edu.uptc.handlingobjeto.gui;

import java.awt.Color;
import java.awt.Dimension;
import javax.swing.BorderFactory;
import javax.swing.JPasswordField;
import javax.swing.border.EmptyBorder;

public class StyledTextField extends JPasswordField {
    private static final long serialVersionUID = 1L;
    private boolean passwordMode;
    
    public StyledTextField(boolean passwordMode) {
        this.passwordMode = passwordMode;
        
        if (passwordMode) {
            setEchoChar('*'); 
        } else {
            setEchoChar((char) 0);
        }
        initializeUI();
    }
    
    private void initializeUI() {
        setPreferredSize(new Dimension(200, 35));
        setBackground(Color.WHITE);
        setForeground(Color.BLACK);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 1, 1, 1, Color.GRAY),
                new EmptyBorder(5, 10, 5, 10)
        ));
        setCaretColor(Color.BLACK);
    }
    
    @Override
    public String getText() {
        if (passwordMode) {
            char[] password = getPassword();
            return new String(password);
        } else {
            return super.getText();
        }
    }
    
    // Método para cambiar la visibilidad de la contraseña
    public void setPasswordVisible(boolean visible) {
        if (passwordMode) {
            if (visible) {
                setEchoChar((char) 0);
            } else {
                setEchoChar('*');
            }
        }
    }
}