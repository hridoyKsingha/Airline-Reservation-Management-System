
package com.airline;

import com.airline.ui.LoginFrame;
import com.formdev.flatlaf.FlatLightLaf;

import javax.swing.*;

public class Main {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(new FlatLightLaf());
            } catch (Exception e) {
                System.out.println("Theme could not be loaded.");
            }

            new LoginFrame().setVisible(true);
        });
    }
}
