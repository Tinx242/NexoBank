package ui;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JTabbedPane;
import javax.swing.SwingConstants;

public class FenetrePrincipale extends JFrame {

    public FenetrePrincipale() {
        setTitle("Nexo Bank");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 550);
        setLocationRelativeTo(null);

        JTabbedPane onglets = new JTabbedPane();
        onglets.addTab("Clients", new PanneauClients());
        onglets.addTab("Comptes", new PanneauComptes());
        onglets.addTab("Opérations", new JLabel("À venir (étape 9.5)", SwingConstants.CENTER));
        add(onglets);
    }
}