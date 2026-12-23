import br.com.zenon.adapter.out.persistence.ConnectionFactory;
import br.com.zenon.adapter.out.persistence.TransactionSQLRepositoryAdapter;
import br.com.zenon.ingestion.TransactionIngestor;
import br.com.zenon.model.Transaction;
import br.com.zenon.model.TransactionCustomer;
import br.com.zenon.model.Transaction_Type;
import br.com.zenon.port.out.TransactionListRepository;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public class DBMain {
    void main() throws IOException {
        ConnectionFactory.getConnection();
        // Leitura do arquivo CSV e criação de objetos Transaction
        TransactionIngestor ingestor = new TransactionIngestor();

        long inicio = System.nanoTime();

        IO.println("Iniciando a inserção das transações no banco de dados...");
        List<Transaction> transactions = ingestor.readFileLimited("data/PS_20174392719_1491204439457_log.csv");

        // Salvar as transações no banco de dados
        TransactionListRepository repository = new TransactionSQLRepositoryAdapter();
        IO.println("Conexão com o banco de dados estabelecida com sucesso!");

        transactions.forEach(repository::save);

        long elapsedNanos = System.nanoTime() - inicio;
        IO.println("Tempo de inserção em ms: " + elapsedNanos / 1_000_000.0 + " ms");


        String customerName1 = "C1231006815";

        repository.findByOriginName(customerName1)
                .ifPresentOrElse(
                        DBMain::mostrarTransacaoEncontrada,
                        () -> IO.println("Nenhuma transação encontrada para o cliente " + customerName1)
                );

        String customerName2 = "C12345";

        repository.findByOriginName(customerName2)
                .ifPresentOrElse(
                        DBMain::mostrarTransacaoEncontrada,
                        () -> IO.println("Nenhuma transação encontrada para o cliente " + customerName2)
                );


        repository.save(new Transaction(
                1,
                Transaction_Type.CASH_IN,
                new BigDecimal("100.00"),
                new TransactionCustomer("C1231006815", new BigDecimal("500.00"), new BigDecimal("600.00")),
                new TransactionCustomer("C1231006815", new BigDecimal("500.00"), new BigDecimal("600.00")),
                false,
                false
        ));


    }

    static void mostrarTransacaoEncontrada(Transaction transacao) {
        IO.println("Transação encontrada:");
        IO.println(transacao);
    }
}
