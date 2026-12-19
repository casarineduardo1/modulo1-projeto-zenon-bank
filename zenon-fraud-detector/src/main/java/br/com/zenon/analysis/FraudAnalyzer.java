package br.com.zenon.analysis;

import br.com.zenon.model.Transaction;
import br.com.zenon.model.TransactionCustomer;
import br.com.zenon.model.Transaction_Type;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.stream.Stream;

public class FraudAnalyzer {

    private final List<Transaction> transactions;

    public FraudAnalyzer(List<Transaction> transactions) {
        this.transactions = transactions;
    }

    public int retornaQuantidadeDeFraudes() {
       // Conta as transações marcadas como fraude e converte o resultado para int.
       return (int) transactions.stream().filter(Transaction::isFraud).count();
    }

    private List<BigDecimal> obterFraudesMaiorValor() {
        return oredenarTransacaoComFraudePorMaiorValor() // Obtém as fraudes ordenadas pelo valor, do maior para o menor.
                .limit(3) // Seleciona até três fraudes.
                .map(Transaction::amount) // Pega o valor de cada fraude.
                .toList(); // Reúne os valores em uma lista.
    }

    public List<String> imprimirFrauddesComMairValor() {

        return obterFraudesMaiorValor().stream()
                .map(BigDecimal::toPlainString) // Converte cada valor em texto sem notação científica.
                .toList(); // Reúne os textos em uma lista; não os imprime.
    }

    public List<String> imprimeCincoClientesSuspeitos() {
        return oredenarTransacaoComFraudePorMaiorValor() // Obtém as fraudes ordenadas pelo valor, do maior para o menor.
                .filter(Transaction::isFraud) // Confirma o filtro de fraudes, já aplicado pelo método acima.
                .map(Transaction::origin) // Pega o cliente de origem de cada fraude.
                .map(TransactionCustomer::name) // Pega o nome de cada cliente.
                .distinct() // Remove nomes repetidos, preservando a primeira ocorrência.
                .limit(5) // Seleciona até cinco nomes distintos.
                .toList(); // Reúne os nomes em uma lista.
    }

    public BigDecimal imprimePrejuizoTotal() {
        return fraudeStream()
                .map(Transaction::amount) // Pega o valor de cada fraude.
                .reduce(BigDecimal::add) // Soma os valores, se houver algum.
                .orElse(BigDecimal.ZERO); // Retorna zero se não houver fraudes.

    }

    public HashMap<Transaction_Type, Long>  fraudesPorTipoTransacao() {

        Stream<Transaction_Type> distinct = fraudeStream()
                .map(Transaction::type) // Pega o tipo de cada fraude.
                .distinct(); // Mantém cada tipo encontrado apenas uma vez.

        // Guarda a quantidade de fraudes para cada tipo.
        HashMap<Transaction_Type, Long> lista = new HashMap<>();

        // Para cada tipo encontrado, percorre novamente as fraudes e conta as desse tipo.
        distinct.forEach(tipoEncontrado -> {
            long count = fraudeStream()
                    .filter(fraudesEncontrada -> fraudesEncontrada.type().equals(tipoEncontrado)) // Mantém fraudes do tipo atual.
                    .count(); // Conta essas fraudes.
            lista.put(tipoEncontrado, count); // Guarda o tipo e sua quantidade no mapa.
        });
        return lista;
    }

    // Cria um stream para selecionar as transações marcadas como fraude.
    public Stream<Transaction> fraudeStream() {
        return transactions.stream()
                .filter(Transaction::isFraud);
    }

    // Cria um stream de fraudes ordenadas pelo valor, do maior para o menor.
    public Stream<Transaction> oredenarTransacaoComFraudePorMaiorValor() {
        return fraudeStream()
                .sorted((t1, t2) -> t2.amount().compareTo(t1.amount()));
    }

    // Exibe os resultados das análises no console.
    public void imprimeResultados() {
        System.out.println("1. Total de Fraudes: " + retornaQuantidadeDeFraudes());

        System.out.println("2. Top 3 Fraudes de Maior Valor: ");
        imprimirFrauddesComMairValor().forEach(IO::println);

        System.out.println("3. Cinco clientes suspeitos: ");
        imprimeCincoClientesSuspeitos().forEach(IO::println);

        System.out.println("4. Prejuízo total: ");
        System.out.println(imprimePrejuizoTotal());

        System.out.println("5. Fraudes por tipo de transação: ");
        fraudesPorTipoTransacao().forEach((tipo, count) -> System.out.println(tipo + ": " + count));
    }

    public void imprimeResultadosTotalLinhasFraudesETransicionado() {
        System.out.println("Total de transações: " + transactions.size());
        System.out.println("Total de fraudes: " + retornaQuantidadeDeFraudes());
        System.out.println("Total transacionado: " + calculaTotalTransicionado());
    }

    public BigDecimal calculaTotalTransicionado() {
        return transactions.stream()
                .map(Transaction::amount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }


    public void  teste() {

         List<Transaction_Type> distinct = fraudeStream()
                 .map(Transaction::type) // Pega o tipo de cada fraude.
                .distinct()
                 .toList(); // Mantém cada tipo encontrado apenas uma vez.

       distinct.forEach(IO::println);
    }

}
