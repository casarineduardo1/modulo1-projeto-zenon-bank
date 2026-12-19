package br.com.zenon.ingestion;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import java.util.stream.Stream;

public class TransactionReport {

    public record ReportTransaction(
            BigDecimal amount,
            boolean isFraud) {}

    public record Statistics(
            int totalLines,
            int totalFrauds,
            BigDecimal totalAmount) {

        public static final Statistics ZERO = new Statistics(0, 0, BigDecimal.ZERO);

        private Statistics addRepostTransactional(ReportTransaction rt) {
            return new Statistics(
                    totalLines + 1,
                    totalFrauds + (rt.isFraud() ? 1 : 0),
                    totalAmount.add(rt.amount()));
        }

        private Statistics add(Statistics other) {
            return new Statistics(
                    totalLines + other.totalLines,
                    totalFrauds + other.totalFrauds,
                    totalAmount.add(other.totalAmount));
        }
    }


    public Statistics generateReport(String fileName) {
        Path path = Path.of(fileName);

        try (Stream<String> lines = Files.lines(path)) {
            return lines
                    .skip(1)
                    .map(this::parseReporTransaction)
                    .filter(Optional::isPresent)
                    .map(Optional::get)
                    .reduce(
                            Statistics.ZERO,
                            Statistics::addRepostTransactional,
                            Statistics::add
                    );
        } catch (Exception e) {
            throw new RuntimeException("Erro ao ler o arquivo " + path, e);
        }

    }

    private Optional<ReportTransaction> parseReporTransaction(String line) {
        String[] fields = line.split(",");
        if (fields[2] == null || fields[2].trim().isEmpty()) {
           throw new IllegalArgumentException("Valor nulo ou vazio não é permitido para amount");
        }
        BigDecimal amount = new BigDecimal(fields[2]);
        boolean isFraud = "1".equals(fields[9]);
        return Optional.of(new ReportTransaction(
                amount,
                isFraud
        ));

    }
}
