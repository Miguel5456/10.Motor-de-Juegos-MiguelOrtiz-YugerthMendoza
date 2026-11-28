

package com.motorjuegos.ui;

import com.formdev.flatlaf.FlatDarkLaf;
import com.motorjuegos.MotorJuego;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class App {

    public static void main(String[] args) {

        try {
            UIManager.setLookAndFeel(new FlatDarkLaf());

        } catch (Exception e) {
            System.err.println("No se pudo cargar FlatLaf.");
            e.printStackTrace();
        }

        SwingUtilities.invokeLater(() -> {

            MotorJuego motor = new MotorJuego();

            AccesoWindow ventana = new AccesoWindow(motor);
            ventana.setVisible(true);

        });
    }
}

