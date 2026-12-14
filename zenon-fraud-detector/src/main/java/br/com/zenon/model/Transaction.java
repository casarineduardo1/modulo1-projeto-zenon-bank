package br.com.zenon.model;

import java.math.BigDecimal;
import java.util.Objects;

public record Transaction(
        int step,
        Transaction_Type type,
        BigDecimal amount,
        TransactionCustomer origin,
        TransactionCustomer recipient,
        boolean isFraud,
        boolean isFlaggedFraud
) {

    public Transaction {
        //checagem de valores nulos
        Objects.requireNonNull(type);
        Objects.requireNonNull(amount);
        Objects.requireNonNull(origin);
        Objects.requireNonNull(recipient);

        //checagem de valores negativos e string vazia
        if (step <= 0) throw new IllegalArgumentException("Valor de step deve ser positivo." + step);
        if (amount.signum() < 0) throw new IllegalArgumentException("Valor de amount deve ser positivo ou zero." + amount);
    }
}
