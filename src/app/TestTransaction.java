package app;

import dao.ClientDAO;
import dao.CompteDAO;
import model.Client;
import model.Compte;
import model.CompteCourant;
import model.CompteEpargne;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;

public class TestTransaction {

    public static void main(String[] args) throws Exception {
        ClientDAO clientDAO = new ClientDAO();
        CompteDAO compteDAO = new CompteDAO();

        Client client = clientDAO.trouverTous().get(0);
        String numA = "TA" + System.currentTimeMillis();
        String numB = "TB" + System.currentTimeMillis();

        Compte a = new CompteCourant(numA, new BigDecimal("300.00"), LocalDate.now(),
                client, new BigDecimal("200.00"));
        Compte b = new CompteEpargne(numB, new BigDecimal("1000.00"), LocalDate.now(),
                client, new BigDecimal("0.02"));
        compteDAO.ajouter(a);
        compteDAO.ajouter(b);

        // 1) Virement réussi : tout est enregistré
        a.virer(b, new BigDecimal("50"));
        compteDAO.sauvegarder(a, b);
        System.out.println("Après virement : " + compteDAO.trouverParNumero(numA).getSolde()
                + " / " + compteDAO.trouverParNumero(numB).getSolde());
        System.out.println("Opérations de A en base : "
                + compteDAO.trouverParNumero(numA).getHistorique().size());

        // 2) Échec : le compte "INCONNU" n'existe pas en base
        Compte fantome = new CompteCourant("INCONNU", new BigDecimal("100.00"), LocalDate.now(),
                client, BigDecimal.ZERO);
        a.deposer(new BigDecimal("10"));
        fantome.deposer(new BigDecimal("10"));
        try {
            compteDAO.sauvegarder(a, fantome);
        } catch (SQLException e) {
            System.out.println("Échec : " + e.getMessage());
        }
        System.out.println("Solde de A en base : " + compteDAO.trouverParNumero(numA).getSolde());
        System.out.println("Opérations de A en base : "
                + compteDAO.trouverParNumero(numA).getHistorique().size());
    }
}