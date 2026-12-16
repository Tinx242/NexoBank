package ui;

import dao.CompteDAO;
import model.Compte;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.sql.SQLException;

public class PanneauComptes extends JPanel {

    private final CompteDAO compteDAO = new CompteDAO();

    private final DefaultTableModel modeleTable = new DefaultTableModel(
            new String[]{"Numéro", "Type", "Titulaire", "Solde (EUR)"}, 0) {
        @Override
        public boolean isCellEditable(int ligne, int colonne) {
            return false;
        }
    };

    public PanneauComptes() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        add(new JScrollPane(new JTable(modeleTable)), BorderLayout.CENTER);

        JButton boutonActualiser = new JButton("Actualiser");
        boutonActualiser.addActionListener(e -> chargerComptes());
        JPanel panneauBas = new JPanel();
        panneauBas.add(boutonActualiser);
        add(panneauBas, BorderLayout.SOUTH);

        chargerComptes();
    }

    private void chargerComptes() {
        modeleTable.setRowCount(0);
        try {
            for (Compte c : compteDAO.trouverTous()) {
                modeleTable.addRow(new Object[]{
                        c.getNumero(),
                        c.getClass().getSimpleName(),
                        c.getClient().getNomComplet(),
                        c.getSolde()
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Erreur de base de données : " + e.getMessage(),
                    "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }
}