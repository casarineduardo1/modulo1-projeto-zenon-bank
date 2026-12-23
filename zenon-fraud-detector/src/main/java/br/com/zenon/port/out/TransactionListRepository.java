package br.com.zenon.port.out;

import br.com.zenon.model.Transaction;

import java.util.Map;
import java.util.Optional;

public interface TransactionListRepository {
    Optional<Transaction> findByOriginName(String customerName);

    void save(Transaction transaction);
}
