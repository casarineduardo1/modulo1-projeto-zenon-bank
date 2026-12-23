package br.com.zenon.adapter.out.persistence;

import br.com.zenon.ingestion.TransactionIngestor;
import br.com.zenon.model.Transaction;
import br.com.zenon.port.out.TransactionListRepository;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public class TransactionMapRepositoryAdapter implements TransactionListRepository {

    private Map<String, Transaction> transactions = new HashMap<>();

    public TransactionMapRepositoryAdapter() throws IOException {

        TransactionIngestor ingestor = new TransactionIngestor();

        List<Transaction> transactionsList = ingestor.readFile("data/PS_20174392719_1491204439457_log.csv");

        transactions = transactionsList.stream()
                .collect(Collectors.toMap(
                                //key nome
                                transaction -> transaction.origin().name(),
                                //transacao completa
                                transaction -> transaction
                ));

        // outra forma de fazer o mesmo que o código acima, mas com um for loop
//        for (Transaction transaction : ingestor.readFile(
//                "data/PS_20174392719_1491204439457_log.csv")) {
//
//            transactions.put(transaction.origin().name(), transaction);
//        }
    }

    @Override
    public Optional<Transaction> findByOriginName(String customerName) {
        return Optional.ofNullable(transactions.get(customerName));
    }

    @Override
    public void save(Transaction transaction) {

    }
}
