package main;

import gui.LoginFrame;

import javax.swing.*;

public class AppLauncher {
    public static void main(String[] args) {
        System.out.println("App started..."); // DEBUG

        SwingUtilities.invokeLater(() -> {
            try {
                new LoginFrame();
                System.out.println("Login window opened"); // DEBUG
            } catch (Exception e) {
                e.printStackTrace(); // SHOW ERROR
            }
        });
    }
}