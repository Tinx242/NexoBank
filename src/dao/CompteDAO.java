package dao;

import model.Client;
import model.Compte;
import model.CompteCourant;
import model.CompteEpargne;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class CompteDAO {

    private final ClientDAO clientDAO = new ClientDAO();
    private final OperationDAO operationDAO = new OperationDAO();

    public void ajouter(Compte compte) throws SQLException {
        String type;
        BigDecimal decouvert = BigDecimal.ZERO;
        BigDecimal taux = BigDecimal.ZERO;

        if (compte instanceof CompteCourant courant) {
            type = "COURANT";
            decouvert = courant.getDecouvertAutorise();
        } else if (compte instanceof CompteEpargne epargne) {
            type = "EPARGNE";
            taux = epargne.getTauxInteret();
        } else {
            throw new IllegalArgumentException("Type de compte inconnu");
        }

        String sql = "INSERT INTO compte (numero_compte, type_compte, solde_compte, "
                + "date_ouverture_compte, decouvert_autorise_compte, taux_interet_compte, id_client) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, compte.getNumero());
            ps.setString(2, type);
            ps.setBigDecimal(3, compte.getSolde());
            ps.setDate(4, Date.valueOf(compte.getDateOuverture()));
            ps.setBigDecimal(5, decouvert);
            ps.setBigDecimal(6, taux);
            ps.setInt(7, compte.getClient().getIdClient());
            ps.executeUpdate();
        }
    }

    public Compte trouverParNumero(String numero) throws SQLException {
        String sql = "SELECT * FROM compte WHERE numero_compte = ?";

        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, numero);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return construireCompte(rs);
                }
            }
        }
        return null;
    }

    public List<Compte> trouverTous() throws SQLException {
        String sql = "SELECT * FROM compte ORDER BY numero_compte";
        List<Compte> comptes = new ArrayList<>();

        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                comptes.add(construireCompte(rs));
            }
        }
        return comptes;
    }

    public void mettreAJourSolde(Compte compte) throws SQLException {
        String sql = "UPDATE compte SET solde_compte = ? WHERE numero_compte = ?";

        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setBigDecimal(1, compte.getSolde());
            ps.setString(2, compte.getNumero());
            ps.executeUpdate();
        }
    }

    private Compte construireCompte(ResultSet rs) throws SQLException {
        Client client = clientDAO.trouverParId(rs.getInt("id_client"));
        String numero = rs.getString("numero_compte");
        BigDecimal solde = rs.getBigDecimal("solde_compte");
        LocalDate dateOuverture = rs.getDate("date_ouverture_compte").toLocalDate();

        Compte compte;
        if (rs.getString("type_compte").equals("COURANT")) {
            compte = new CompteCourant(numero, solde, dateOuverture, client,
                    rs.getBigDecimal("decouvert_autorise_compte"));
        } else {
            compte = new CompteEpargne(numero, solde, dateOuverture, client,
                    rs.getBigDecimal("taux_interet_compte"));
        }
        compte.chargerHistorique(operationDAO.trouverParCompte(numero));
        return compte;
    }
}