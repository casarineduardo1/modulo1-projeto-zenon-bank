import br.com.zenon.analysis.FraudAnalyzer;
import br.com.zenon.ingestion.TransactionIngestor;
import br.com.zenon.ingestion.TransactionReport;
import br.com.zenon.ingestion.TransactionReport.Statistics;
import br.com.zenon.model.Transaction;

import java.io.IOException;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.Currency;
import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;

public class ReportMain {



    static void main(String[] args) {
        // Define o idioma padrão como português (pt) caso não seja especificado nos argumentos
        // argumentos são definidos na execução do programa, por exemplo: java ReportMain en
        // dentro de edit configurations, no campo "Program arguments", você pode colocar "en" para inglês ou "pt" para português
        String language = args.length > 0 ? args[0] : "pt";

        //seta o local para o idioma especificado, caso não seja especificado, o padrão será pt (português)
        Locale locale = Locale.of(language);

        NumberFormat integerFormatter = NumberFormat.getInstance(locale);
        DecimalFormat currencyFormatter = (DecimalFormat) DecimalFormat.getCurrencyInstance(locale);
        //mascara para formatar o valor monetário como moeda americana
        currencyFormatter.setCurrency(Currency.getInstance("USD"));

        ResourceBundle resourceBundle = ResourceBundle.getBundle("report", locale);

        TransactionIngestor ingestor = new TransactionIngestor();

        try {

            TransactionReport report = new TransactionReport();
            Statistics statistics = report.generateReport("data/PS_20174392719_1491204439457_log.csv");

            String formattedTotalLines = integerFormatter.format(statistics.totalLines());
            String formattedTotalFrauds = integerFormatter.format(statistics.totalFrauds());
            String formattedTotalAmount = currencyFormatter.format(statistics.totalAmount());


            String msgTitle = resourceBundle.getString("label.title");
            String msgTotalLines = resourceBundle.getString("label.total.lines");
            String msgTotalFrauds = resourceBundle.getString("label.total.frauds");
            String msgTotalAmount = resourceBundle.getString("label.total.amount");



            IO.println("""
                    %s
                    %s: %s
                    %s: %s
                    %s: %s
                    """.formatted(
                            msgTitle,
                            msgTotalLines, formattedTotalLines,
                            msgTotalFrauds, formattedTotalFrauds,
                            msgTotalAmount, formattedTotalAmount)
                    );

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
