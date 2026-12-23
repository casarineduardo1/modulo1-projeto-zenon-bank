package br.com.zenon.adapter.out.persistence;

import br.com.zenon.model.Transaction;
import br.com.zenon.model.TransactionCustomer;
import br.com.zenon.model.Transaction_Type;
import br.com.zenon.port.out.TransactionListRepository;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class TransactionSQLRepositoryAdapter implements TransactionListRepository {

    @Override
    public Optional<Transaction> findByOriginName(String customerName) {

        String sql = """
                    SELECT 
                        id, step, type, amount, origin_name, origin_old_balance, 
                        origin_new_balance, recipient_name, recipient_old_balance, 
                        recipient_new_balance, is_fraud, is_flagged_fraud 
                    FROM transaction 
                    WHERE origin_name = ?
                    ORDER BY step
                    LIMIT 1
                """;

        try (Connection connection = ConnectionFactory.getConnection()) {
            PreparedStatement preparedStatement = connection.prepareStatement(sql);
            preparedStatement.setString(1, customerName);
            try (ResultSet resultSet = preparedStatement.executeQuery()) {

                if(resultSet.next()) {
                    Transaction transaction = mapResultSetToTransaction(resultSet);
                    return Optional.of(transaction);
                }

            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar a transação pelo nome do cliente", e);
        }
        return Optional.empty();
    }

    private Transaction mapResultSetToTransaction(ResultSet resultSet) {
        try {
            long step = resultSet.getInt("step");
            Transaction_Type type = Transaction_Type.valueOf(resultSet.getString("type"));
            BigDecimal amount = resultSet.getBigDecimal("amount");

            //Mapa para os campos de origem
            String originName = resultSet.getString("origin_name");
            BigDecimal originOldBalance = resultSet.getBigDecimal("origin_old_balance");
            BigDecimal originNewBalance = resultSet.getBigDecimal("origin_new_balance");
            //Mapa para os campos de destinatário
            String recipientName = resultSet.getString("recipient_name");
            BigDecimal recipientOldBalance = resultSet.getBigDecimal("recipient_old_balance");
            BigDecimal recipientNewBalance = resultSet.getBigDecimal("recipient_new_balance");
            //Mapa para os campos de fraude
            boolean isFraud = resultSet.getBoolean("is_fraud");
            boolean isFlaggedFraud = resultSet.getBoolean("is_flagged_fraud");

            return new Transaction(
                    (int) step,
                    type,
                    amount,
                    new TransactionCustomer(originName, originOldBalance, originNewBalance),
                    new TransactionCustomer(recipientName, recipientOldBalance, recipientNewBalance),
                    isFraud,
                    isFlaggedFraud
            );
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }


    @Override
    public void save(Transaction transaction) {

        String sql = """
                INSERT INTO transaction (
                    step,
                    type,
                    amount,
                    origin_name,
                    origin_old_balance,
                    origin_new_balance,
                    recipient_name,
                    recipient_old_balance,
                    recipient_new_balance,
                    is_fraud,
                    is_flagged_fraud)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (Connection connection = ConnectionFactory.getConnection()){

            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setInt(1, transaction.step());
            ps.setString(2, transaction.type().name());
            ps.setBigDecimal(3, transaction.amount());
            ps.setString(4, transaction.origin().name());
            ps.setBigDecimal(5, transaction.origin().oldBalance());
            ps.setBigDecimal(6, transaction.origin().newBalance());
            ps.setString(7, transaction.recipient().name());
            ps.setBigDecimal(8, transaction.recipient().oldBalance());
            ps.setBigDecimal(9, transaction.recipient().newBalance());
            ps.setBoolean(10, transaction.isFraud());
            ps.setBoolean(11, transaction.isFlaggedFraud());

            int rowsAffected = ps.executeUpdate();

            if (rowsAffected == 0) {
                throw new SQLException("Falha ao inserir a transação no banco de dados.");
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao salvar a transação", e);
        }

    }
}

