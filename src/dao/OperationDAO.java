package dao;

import model.Operation;
import model.TypeOperation;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class OperationDAO {

    public void ajouter(Operation operation, String numeroCompte) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection()) {
            ajouter(operation, numeroCompte, c);
        }
    }

    public void ajouter(Operation operation, String numeroCompte, Connection c) throws SQLException {
        String sql = "INSERT INTO operation (type_operation, montant_operation, "
                + "date_operation, libelle_operation, numero_compte) VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, operation.getType().name());
            ps.setBigDecimal(2, operation.getMontant());
            ps.setTimestamp(3, Timestamp.valueOf(operation.getDate()));
            ps.setString(4, operation.getLibelle());
            ps.setString(5, numeroCompte);
            ps.executeUpdate();

            try (ResultSet cles = ps.getGeneratedKeys()) {
                if (cles.next()) {
                    operation.setIdOperation(cles.getInt(1));
                }
            }
        }
    }

    public List<Operation> trouverParCompte(String numeroCompte) throws SQLException {
        String sql = "SELECT * FROM operation WHERE numero_compte = ? "
                + "ORDER BY date_operation, id_operation";
        List<Operation> operations = new ArrayList<>();

        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, numeroCompte);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    operations.add(construireOperation(rs));
                }
            }
        }
        return operations;
    }

    private Operation construireOperation(ResultSet rs) throws SQLException {
        Operation operation = new Operation(
                TypeOperation.valueOf(rs.getString("type_operation")),
                rs.getBigDecimal("montant_operation"),
                rs.getTimestamp("date_operation").toLocalDateTime(),
                rs.getString("libelle_operation"));
        operation.setIdOperation(rs.getInt("id_operation"));
        return operation;
    }
}