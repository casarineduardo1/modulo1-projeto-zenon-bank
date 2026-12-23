package br.com.zenon.adapter.out.persistence;

import br.com.zenon.ingestion.TransactionIngestor;
import br.com.zenon.model.Transaction;
import br.com.zenon.port.out.TransactionListRepository;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class TransactionListRepositoryAdapter implements TransactionListRepository {

    TransactionIngestor ingestor = new TransactionIngestor();
    List<Transaction> transactions;

    public TransactionListRepositoryAdapter() throws IOException {
        transactions = ingestor.readFile("data/PS_20174392719_1491204439457_log.csv");
    }

    @Override
    public Optional<Transaction> findByOriginName(String customerName) {
        return transactions.stream()
                .filter(t -> t.origin().name().equals(customerName))
                .findFirst();

    }

    @Override
    public void save(Transaction transaction) {

    }
}
