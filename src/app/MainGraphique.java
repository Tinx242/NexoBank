package app;

import ui.FenetrePrincipale;

import javax.swing.SwingUtilities;

public class MainGraphique {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FenetrePrincipale().setVisible(true));
    }
}