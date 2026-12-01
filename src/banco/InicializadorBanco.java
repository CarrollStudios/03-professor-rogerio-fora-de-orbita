
package banco;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class InicializadorBanco {

    // Nome do banco de dados utilizado pelo jogo.
    private static final String NOME_BANCO = "professor_rogerio";

    // Lista de tabelas que precisam existir para o funcionamento do jogo.
    private static final String[] TABELAS = {
        "fases",
        "tipos_puzzle",
        "partida",
        "pecas_nave",
        "tentativa_fase",
        "tentativa_puzzle",
        "evento_puzzle"
    };

    // Verifica se o banco de dados existe no MySQL.
    public boolean bancoExiste() throws SQLException {

        String sql = """
                SELECT SCHEMA_NAME
                FROM INFORMATION_SCHEMA.SCHEMATA
                WHERE SCHEMA_NAME = ?
                """;

        try (Connection conn = Conexao.conectarServidor()) {

            if (conn == null) {
                throw new SQLException("Falha na conexao com o MySQL.");
            }

            try (PreparedStatement stmt = conn.prepareStatement(sql)) {

                stmt.setString(1, NOME_BANCO);

                try (ResultSet rs = stmt.executeQuery()) {
                    return rs.next();
                }
            }
        }
    }

    // Cria o banco de dados caso ele ainda nao exista.
    public void criarBanco() throws SQLException {

        String sql = """
                CREATE DATABASE IF NOT EXISTS professor_rogerio
                CHARACTER SET utf8mb4
                COLLATE utf8mb4_unicode_ci
                """;

        try (Connection conn = Conexao.conectarServidor()) {

            if (conn == null) {
                throw new SQLException("Falha na conexao com o MySQL.");
            }

            try (Statement stmt = conn.createStatement()) {

                stmt.executeUpdate(sql);

                System.out.println(
                        "Banco de dados professor_rogerio criado com sucesso!");
            }
        }
    }

    // Verifica se o banco existe e solicita autorizacao antes de cria-lo.
    public boolean prepararBanco(boolean autorizarCriacao)
            throws SQLException {

        if (bancoExiste()) {
            System.out.println("Banco de dados professor_rogerio encontrado!");
            return true;
        }

        if (!autorizarCriacao) {
            System.out.println("Criacao do banco nao autorizada.");
            return false;
        }

        criarBanco();

        return bancoExiste();
    }

    // Verifica se uma tabela especifica existe no banco do jogo.
    public boolean tabelaExiste(String nomeTabela) throws SQLException {

        String sql = """
                SELECT TABLE_NAME
                FROM INFORMATION_SCHEMA.TABLES
                WHERE TABLE_SCHEMA = ?
                  AND TABLE_NAME = ?
                  AND TABLE_TYPE = 'BASE TABLE'
                """;

        try (Connection conn = Conexao.conectar()) {

            if (conn == null) {
                throw new SQLException(
                        "Nao foi possivel conectar ao banco do jogo.");
            }

            try (PreparedStatement stmt = conn.prepareStatement(sql)) {

                stmt.setString(1, NOME_BANCO);
                stmt.setString(2, nomeTabela);

                try (ResultSet rs = stmt.executeQuery()) {
                    return rs.next();
                }
            }
        }
    }

    // Cria uma tabela especifica de acordo com seu nome.
    public void criarTabela(String nomeTabela) throws SQLException {

        String sql;

        switch (nomeTabela) {

            case "fases":
                sql = """
                        CREATE TABLE IF NOT EXISTS fases (
                            id_fase INT AUTO_INCREMENT PRIMARY KEY,
                            numero_fase INT NOT NULL UNIQUE,
                            nome VARCHAR(100) NOT NULL,
                            descricao TEXT
                        )
                        """;
                break;

            case "tipos_puzzle":
                sql = """
                        CREATE TABLE IF NOT EXISTS tipos_puzzle (
                            id_tipo_puzzle INT AUTO_INCREMENT PRIMARY KEY,
                            nome VARCHAR(100) NOT NULL UNIQUE,
                            descricao TEXT
                        )
                        """;
                break;

            case "partida":
                sql = """
                        CREATE TABLE IF NOT EXISTS partida (
                            id_partida INT AUTO_INCREMENT PRIMARY KEY,
                            id_usuario INT NOT NULL,
                            status VARCHAR(30) NOT NULL DEFAULT 'em_andamento',
                            criada_em TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                            atualizada_em TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                                ON UPDATE CURRENT_TIMESTAMP
                        )
                        """;
                break;

            case "pecas_nave":
                sql = """
                        CREATE TABLE IF NOT EXISTS pecas_nave (
                            id_peca INT AUTO_INCREMENT PRIMARY KEY,
                            id_fase INT NOT NULL,
                            nome VARCHAR(100) NOT NULL UNIQUE,
                            descricao TEXT,
                            FOREIGN KEY (id_fase)
                                REFERENCES fases(id_fase)
                        )
                        """;
                break;

            case "tentativa_fase":
                sql = """
                        CREATE TABLE IF NOT EXISTS tentativa_fase (
                            id_tentativa_fase INT AUTO_INCREMENT PRIMARY KEY,
                            id_partida INT NOT NULL,
                            id_fase INT NOT NULL,
                            numero_tentativa INT NOT NULL,
                            status VARCHAR(30) NOT NULL DEFAULT 'em_andamento',
                            oxigenio_inicial INT NOT NULL DEFAULT 4,
                            iniciada_em TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                            finalizada_em TIMESTAMP NULL DEFAULT NULL,
                            UNIQUE (id_partida, id_fase, numero_tentativa),
                            FOREIGN KEY (id_partida)
                                REFERENCES partida(id_partida),
                            FOREIGN KEY (id_fase)
                                REFERENCES fases(id_fase)
                        )
                        """;
                break;

            case "tentativa_puzzle":
                sql = """
                        CREATE TABLE IF NOT EXISTS tentativa_puzzle (
                            id_tentativa_puzzle INT AUTO_INCREMENT PRIMARY KEY,
                            id_tentativa_fase INT NOT NULL,
                            id_tipo_puzzle INT NOT NULL,
                            id_peca INT NOT NULL,
                            ordem INT NOT NULL,
                            semente BIGINT NULL,
                            versao_conteudo INT,
                            status VARCHAR(30) NOT NULL DEFAULT 'em_andamento',
                            conteudo JSON NULL,
                            UNIQUE (id_tentativa_fase, ordem),
                            FOREIGN KEY (id_tentativa_fase)
                                REFERENCES tentativa_fase(id_tentativa_fase),
                            FOREIGN KEY (id_tipo_puzzle)
                                REFERENCES tipos_puzzle(id_tipo_puzzle),
                            FOREIGN KEY (id_peca)
                                REFERENCES pecas_nave(id_peca)
                        )
                        """;
                break;

            case "evento_puzzle":
                sql = """
                        CREATE TABLE IF NOT EXISTS evento_puzzle (
                            id_evento INT AUTO_INCREMENT PRIMARY KEY,
                            id_tentativa_puzzle INT NOT NULL,
                            tipo_evento VARCHAR(50) NOT NULL,
                            valor TEXT,
                            correto BOOLEAN,
                            custo_oxigenio INT NOT NULL DEFAULT 0,
                            oxigenio_depois INT,
                            criado_em TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                            FOREIGN KEY (id_tentativa_puzzle)
                                REFERENCES tentativa_puzzle(id_tentativa_puzzle)
                        )
                        """;
                break;

            default:
                throw new SQLException("Tabela desconhecida: " + nomeTabela);
        }

        try (Connection conn = Conexao.conectar()) {

            if (conn == null) {
                throw new SQLException(
                        "Nao foi possivel conectar ao banco do jogo.");
            }

            try (Statement stmt = conn.createStatement()) {

                stmt.executeUpdate(sql);

                System.out.println(
                        "Tabela " + nomeTabela + " criada com sucesso!");
            }
        }
    }

    // Verifica todas as tabelas e cria somente as que estiverem faltando.
    public boolean prepararTabelas(boolean autorizarCriacao)
            throws SQLException {

        boolean existemTodas = true;

        for (String tabela : TABELAS) {

            if (!tabelaExiste(tabela)) {
                existemTodas = false;

                System.out.println("Tabela " + tabela + " nao encontrada.");
            } else {
                System.out.println("Tabela " + tabela + " encontrada!");
            }
        }

        if (existemTodas) {
            System.out.println("Todas as tabelas foram encontradas!");
            return true;
        }

        if (!autorizarCriacao) {
            System.out.println("Criacao das tabelas nao autorizada.");
            return false;
        }

        // Cria apenas as tabelas que ainda nao existem.
        for (String tabela : TABELAS) {

            if (!tabelaExiste(tabela)) {
                criarTabela(tabela);
            }
        }

        // Confirma se todas as tabelas foram criadas.
        boolean todasCriadas = true;

        for (String tabela : TABELAS) {

            if (!tabelaExiste(tabela)) {
                todasCriadas = false;
                System.out.println("Tabela " + tabela + " ainda nao existe.");
            }
        }

        return todasCriadas;
    }

    // Insere os dados iniciais necessarios para o funcionamento do jogo.
    public void cadastrarDadosIniciais() throws SQLException {

        // Cadastra as tres fases do jogo, evitando registros duplicados.
        String sqlFases = """
                INSERT IGNORE INTO fases (numero_fase, nome)
                VALUES
                    (1, 'Fase 1'),
                    (2, 'Fase 2'),
                    (3, 'Fase 3')
                """;

        // Busca o ID de cada fase pelo numero correspondente.
        // Assim, as pecas nao dependem de IDs fixos.
        String sqlPecas = """
                INSERT IGNORE INTO pecas_nave (id_fase, nome)
                SELECT fases.id_fase, dados.nome
                FROM (
                    SELECT 1 AS numero_fase, 'Bico' AS nome
                    UNION ALL SELECT 1, 'Janela'
                    UNION ALL SELECT 2, 'Corpo'
                    UNION ALL SELECT 2, 'Motor'
                    UNION ALL SELECT 3, 'Asa esquerda'
                    UNION ALL SELECT 3, 'Asa direita'
                ) AS dados
                INNER JOIN fases
                    ON fases.numero_fase = dados.numero_fase
                """;

        // Cadastra os tipos de puzzles utilizados no jogo.
        String sqlTiposPuzzle = """
                INSERT IGNORE INTO tipos_puzzle (nome)
                VALUES
                    ('Quiz 1'),
                    ('Quiz 2'),
                    ('Luzes'),
                    ('Ordem'),
                    ('Rodas'),
                    ('Labirinto')
                """;

        // Executa os comandos de cadastro no banco de dados.
        try (Connection conn = Conexao.conectar()) {

            if (conn == null) {
                throw new SQLException(
                        "Nao foi possivel conectar ao banco do jogo.");
            }

            try (Statement stmt = conn.createStatement()) {

                stmt.executeUpdate(sqlFases);
                stmt.executeUpdate(sqlPecas);
                stmt.executeUpdate(sqlTiposPuzzle);

                System.out.println("Dados iniciais cadastrados!");
            }
        }
    }
}
