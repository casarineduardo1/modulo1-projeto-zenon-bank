package br.com.zenon.ingestion;

import br.com.zenon.model.Transaction;
import br.com.zenon.model.TransactionCustomer;
import br.com.zenon.model.Transaction_Type;

import java.io.BufferedReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class TransactionIngestor {

    public List<Transaction> readFile(String fileName) throws IOException {
        List<Transaction> transactions = new ArrayList<>();
        Path path = Path.of(fileName);


        try(BufferedReader rd = Files.newBufferedReader(path)) {

            rd.readLine(); // Skip header line

            int count = 0;// Limit to 1000 transactions
            String line;// Read each line of the file

            while(count < 1_000 && (line = rd.readLine()) != null) {
                String[] fields = line.split(",");
                Transaction transaction = createTransactional(fields);
                transactions.add(transaction);

                count++;
            }
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
        return transactions;
    }

    public List<Transaction> readFileLoadAllLines(String fileName) throws IOException {
        Path path = Path.of(fileName);

        try {
            List<String> lines = Files.readAllLines(path);
            return lines.stream()
                    .skip(1) // Skip header line
                    .limit(1_000) // Limit to 1000 transactions
                    .map(line -> line.split(","))
                    .map(this::createTransactional)
                    .toList();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }


    private  Transaction createTransactional(String[] fields) {
        return new  Transaction(
                Integer.parseInt(fields[0]),
                Transaction_Type.valueOf(fields[1]),
                new BigDecimal(fields[2]),
                createTransactionCustomer(fields, 3),
                createTransactionCustomer(fields, 6),
                Boolean.parseBoolean(fields[9]),
                Boolean.parseBoolean(fields[10])
        );
    }

    private TransactionCustomer createTransactionCustomer(String[] fields, int startIndex) {
        return new TransactionCustomer(
                fields[startIndex],
                new BigDecimal(fields[startIndex + 1]),
                new BigDecimal(fields[startIndex + 2])
        );
    }

}
