package ui;

import dao.CompteDAO;
import model.Compte;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Font;
import java.sql.SQLException;

public class FenetrePrincipale extends JFrame {

    private final CompteDAO compteDAO = new CompteDAO();

    private final DefaultTableModel modeleTable = new DefaultTableModel(
            new String[]{"Numéro", "Type", "Titulaire", "Solde (EUR)"}, 0) {
        @Override
        public boolean isCellEditable(int ligne, int colonne) {
            return false;
        }
    };

    public FenetrePrincipale() {
        setTitle("Nexo Bank");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 500);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JLabel titre = new JLabel("Nexo Bank - Comptes", SwingConstants.CENTER);
        titre.setFont(new Font("SansSerif", Font.BOLD, 22));
        add(titre, BorderLayout.NORTH);

        JTable table = new JTable(modeleTable);
        add(new JScrollPane(table), BorderLayout.CENTER);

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