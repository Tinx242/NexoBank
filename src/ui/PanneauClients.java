package ui;

import dao.ClientDAO;
import model.Client;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.sql.SQLException;

public class PanneauClients extends JPanel {

    private final ClientDAO clientDAO = new ClientDAO();

    private final DefaultTableModel modeleTable = new DefaultTableModel(
            new String[]{"ID", "Nom complet", "Ville", "Email", "Téléphone", "Pièce"}, 0) {
        @Override
        public boolean isCellEditable(int ligne, int colonne) {
            return false;
        }
    };

    public PanneauClients() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        add(new JScrollPane(new JTable(modeleTable)), BorderLayout.CENTER);

        JButton boutonActualiser = new JButton("Actualiser");
        boutonActualiser.addActionListener(e -> chargerClients());
        JPanel panneauBas = new JPanel();
        panneauBas.add(boutonActualiser);
        add(panneauBas, BorderLayout.SOUTH);

        chargerClients();
    }

    private void chargerClients() {
        modeleTable.setRowCount(0);
        try {
            for (Client c : clientDAO.trouverTous()) {
                modeleTable.addRow(new Object[]{
                        c.getIdClient(),
                        c.getNomComplet(),
                        c.getVille(),
                        vide(c.getEmail()),
                        vide(c.getTelephone()),
                        c.getTypePiece() + " " + c.getNumeroPiece()
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Erreur de base de données : " + e.getMessage(),
                    "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private String vide(String texte) {
        return texte == null ? "" : texte;
    }
}