import br.com.zenon.adapter.out.persistence.TransactionListRepositoryAdapter;
import br.com.zenon.adapter.out.persistence.TransactionMapRepositoryAdapter;
import br.com.zenon.model.Transaction;
import br.com.zenon.port.out.TransactionListRepository;

import java.io.IOException;
import java.util.Optional;

public class mainRepository {
    static void main() {


        try {
            TransactionListRepository lista = new TransactionListRepositoryAdapter();
            TransactionListRepository mapa = new TransactionMapRepositoryAdapter();

            String customerName = "C1868032458";
            long inicioLista = System.nanoTime();

            Optional<Transaction> result = lista.findByOriginName(customerName);

            long elapsedNanos = System.nanoTime() - inicioLista;

            result.ifPresentOrElse(
                    System.out::println,
                    () -> System.out.println("Transação não encontrada para o cliente " + customerName)
            );

            System.out.println("Tempo de busca em ms: " + elapsedNanos/1_000_000 + " ms");

            System.out.println("---------------------------------------------------");

            long inicioMapa = System.nanoTime();
            Optional<Transaction> resultadoMapa = mapa.findByOriginName(customerName);
            long tempoMapa = System.nanoTime() - inicioMapa;

           resultadoMapa.ifPresentOrElse(
                    System.out::println,
                    () -> System.out.println("Transação não encontrada para o cliente " + customerName)
            );

            System.out.println("Tempo de busca em ms: " + tempoMapa/1_000_000 + " ms");


        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
