package br.com.zenon.model;

import java.math.BigDecimal;
import java.util.Objects;

public record TransactionCustomer(
        String name,
        BigDecimal oldBalance,
        BigDecimal newBalance
) {
    public TransactionCustomer {
        //checagem de valores nulos
        Objects.requireNonNull(name);
        Objects.requireNonNull(oldBalance);
        Objects.requireNonNull(newBalance);

        //checagem de valores negativos e string vazia
        if (oldBalance.signum() < 0) throw new IllegalArgumentException("Valor de oldBalance deve ser positivo ou zero." + oldBalance);
        if (newBalance.signum() < 0) throw new IllegalArgumentException("Valor de newBalance deve ser positivo ou zero." + newBalance);
        if (name.trim().isEmpty()) throw new IllegalArgumentException("Valor de name não pode ser vazio.");
    }
}
