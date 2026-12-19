import br.com.zenon.analysis.FraudAnalyzer;
import br.com.zenon.ingestion.TransactionIngestor;
import br.com.zenon.model.Transaction;
import br.com.zenon.model.TransactionCustomer;
import br.com.zenon.model.Transaction_Type;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

public class Main  {

    static void main() throws IOException {
        Transaction t1 = new Transaction(1, Transaction_Type.PAYMENT, new BigDecimal("9839.64"),
                new TransactionCustomer("C1231006815", new BigDecimal("170136.0"), new BigDecimal("160296.36")),
                new TransactionCustomer("M1979787155", new BigDecimal("0.00"), new BigDecimal("0.0")),
                false, false);

        Transaction t2 = new Transaction(743, Transaction_Type.CASH_OUT, new BigDecimal("850002.52"),
                new TransactionCustomer("C1280323807", new BigDecimal("850002.52"), new BigDecimal("0.0")),
                new TransactionCustomer("C873221189", new BigDecimal("6510099.11"), new BigDecimal("7360101.63")),
                true, false);

//        IO.println(t1);
//        IO.println(t2);

        IO.println("---------------------------------");

        TransactionIngestor ingestor = new TransactionIngestor();
        List<Transaction> transactions = ingestor.readFile("data/PS_20174392719_1491204439457_log.csv");

//        transactions.forEach(IO::println);
        System.out.println("Number of transactions: " + transactions.size());

        IO.println("---------------------------------");
        FraudAnalyzer analyzer = new FraudAnalyzer(transactions);
        analyzer.imprimeResultados();
//        analyzer.teste();


    }
}
