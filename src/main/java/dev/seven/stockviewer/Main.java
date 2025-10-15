package dev.seven.stockviewer;

import com.formdev.flatlaf.FlatDarculaLaf;
import dev.seven.stockviewer.gui.Ricerca;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(new FlatDarculaLaf());
        } catch (Exception e) {
            e.printStackTrace();
        }
        SwingUtilities.invokeLater(() -> new Ricerca());

    }
}