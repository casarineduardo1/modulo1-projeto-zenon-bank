package br.com.zenon.adapter.out.persistence;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConnectionFactory {

    //construtor privado para evitar instanciação direta
    private ConnectionFactory() {}

    public static Connection getConnection() {
        // Implementação para obter uma conexão com o banco de dados
        try {
            return DriverManager.getConnection("jdbc:mysql://localhost:3307/zenon","root","root");
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao obter conexão com o banco de dados", e);
        }
    }
}
