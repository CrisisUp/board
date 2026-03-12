package br.com.dio.persistence.config;

import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Optional;

import static lombok.AccessLevel.PRIVATE;

@NoArgsConstructor(access = PRIVATE)
@Slf4j
public final class ConnectionConfig {

    public static Connection getConnection() throws SQLException {
        // Busca as variáveis de ambiente (definidas no docker-compose) ou usa o padrão
        // (localhost)
        var url = Optional.ofNullable(System.getenv("DB_URL"))
                .orElse("jdbc:mysql://localhost:3306/board");

        var user = Optional.ofNullable(System.getenv("DB_USER"))
                .orElse("board");

        var password = Optional.ofNullable(System.getenv("DB_PASSWORD"))
                .orElse("board");

        try {
            var connection = DriverManager.getConnection(url, user, password);
            connection.setAutoCommit(false);
            return connection;
        } catch (SQLException e) {
            log.error("ERRO DE INFRAESTRUTURA: Não foi possível conectar ao banco em {}", url);
            throw e;
        }
    }
}