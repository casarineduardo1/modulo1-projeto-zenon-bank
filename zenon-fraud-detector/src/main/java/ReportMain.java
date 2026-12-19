import br.com.zenon.analysis.FraudAnalyzer;
import br.com.zenon.ingestion.TransactionIngestor;
import br.com.zenon.ingestion.TransactionReport;
import br.com.zenon.model.Transaction;

import java.io.IOException;
import java.util.List;

public class ReportMain {
    static void main() {
        TransactionIngestor ingestor = new TransactionIngestor();
        try {

            TransactionReport report = new TransactionReport();
            TransactionReport.Statistics statistics = report.generateReport("data/PS_20174392719_1491204439457_log.csv");

            IO.println("""
                    Total de linhas: %d
                    Total de fraudes: %d
                    valor total transicionado: %.2f
                    """.formatted(statistics.totalLines(), statistics.totalFrauds(), statistics.totalAmount())
                    );

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
