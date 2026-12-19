package br.com.zenon.ingestion;

import br.com.zenon.model.Transaction;
import br.com.zenon.model.TransactionCustomer;
import br.com.zenon.model.Transaction_Type;

import java.io.BufferedReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class TransactionIngestor {

    public List<Transaction> readFileLimited(String fileName) throws IOException {
        List<Transaction> transactions = new LinkedList<>();
        Path path = Path.of(fileName);


        try(BufferedReader rd = Files.newBufferedReader(path)) {

            rd.readLine(); // Skip header line

            int count = 0;// limite de cem mil transações

            String line;// linha atual do arquivo

            while(count < 100_000 && (line = rd.readLine()) != null) {
                String[] fields = line.split(",");
                Optional<Transaction> transaction = parseTransactional(fields);
                transaction.ifPresent(transactions::add);

                count++;
            }
        } catch (RuntimeException e) {
            throw new RuntimeException("Erro ao ler o arquivo " + fileName, e);
        }
        return transactions.stream()
                .filter(Objects::nonNull)
                .toList();
    }

    //leitura do arquivo CSV e criação de objetos Transaction(arquivo completo)
    public List<Transaction> readFile(String fileName) throws IOException {
        List<Transaction> transactions = new LinkedList<>();
        Path path = Path.of(fileName);


        try(BufferedReader rd = Files.newBufferedReader(path)) {

            rd.readLine(); // Skip header line

            String line;// linha atual do arquivo

            while((line = rd.readLine()) != null) {
                String[] fields = line.split(",");
                Optional<Transaction> transaction = parseTransactional(fields);
                transaction.ifPresent(transactions::add);
            }
        } catch (RuntimeException e) {
            throw new RuntimeException("Erro ao ler o arquivo " + fileName, e);
        }
        return transactions.stream()
                .filter(Objects::nonNull)
                .toList();
    }

    public List<Transaction> readFileLoadAllLines(String fileName) throws IOException {
        Path path = Path.of(fileName);

        try {
            List<String> lines = Files.readAllLines(path);
            return lines.stream()
                    .skip(1) // Skip header line
                    .limit(1_000) // Limit to 1000 transactions
                    .map(line -> line.split(","))
                    .map(this::parseTransactional)
                    .filter(Optional::isPresent)
                    .map(Optional::get)
                    .toList();

        } catch (IOException e) {
            throw new RuntimeException("Erro ao ler o arquivo " + fileName, e);
        }
    }


    private Optional<Transaction> parseTransactional(String[] fields) {
        try {
            return Optional.of(new Transaction(
                    Integer.parseInt(fields[0]),
                    parseTransactionType(fields[1]),
                    parseBigDecimal(fields[2]),
                    parseTransactionCustomer(fields, 3),
                    parseTransactionCustomer(fields, 6),
                    parseBoolean(fields[9]),
                    parseBoolean(fields[10])
            ));

        } catch (Exception e) {
            System.err.println("Erro ao processar a linha: " + String.join(",", fields) + ". Erro: " + e +"\n");
            return Optional.empty();
        }

    }

    private TransactionCustomer parseTransactionCustomer(String[] fields, int startIndex) {
        return new TransactionCustomer(
                fields[startIndex],
                new BigDecimal(fields[startIndex + 1]),
                new BigDecimal(fields[startIndex + 2])
        );
    }

    private Transaction_Type parseTransactionType(String value) {
        try {
            return Transaction_Type.valueOf(value);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Tipo de transação inválido: " + value, e);
        }
    }

    private BigDecimal parseBigDecimal(String value) {
        if (value == null || value.isEmpty()) {
            throw new IllegalArgumentException("Valor nulo ou vazio não é permitido para BigDecimal");
        }
        return new BigDecimal(value);
    }

    private boolean parseBoolean(String value) {
        return switch (value) {
            case "1" -> true;
            case "0" -> false;
            default -> throw new IllegalArgumentException("Boolean inválido: " + value);
        };
    }

}
