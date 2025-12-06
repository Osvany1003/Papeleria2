package org.example;

import com.formdev.flatlaf.FlatDarkLaf; // O FlatLightLaf
import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        // 1. Estilo Visual Moderno
        try {
            UIManager.setLookAndFeel(new FlatDarkLaf());
        } catch (Exception ex) {
            System.err.println("No se pudo cargar el tema visual");
        }

        // 2. Iniciar la Ventana
        SwingUtilities.invokeLater(() -> {
            PantallaPrincipal pantalla = new PantallaPrincipal();
            pantalla.setVisible(true);
        });
    }
}