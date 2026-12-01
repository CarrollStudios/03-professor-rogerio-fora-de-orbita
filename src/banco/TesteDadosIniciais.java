
package banco;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

public class TesteDadosIniciais {

    public static void main(String[] args) {

        InicializadorBanco inicializador = new InicializadorBanco();

        System.out.println("=== TESTE DOS DADOS INICIAIS ===");

        try {

            // Verifica se o banco existe.
            if (!inicializador.bancoExiste()) {
                System.out.println("Banco de dados nao encontrado.");
                return;
            }

            // Verifica se todas as tabelas existem.
            if (!inicializador.prepararTabelas(false)) {
                System.out.println("Existem tabelas faltando.");
                return;
            }

            // Cadastra os dados iniciais sem duplicar registros.
            inicializador.cadastrarDadosIniciais();

            // Consulta a quantidade de registros cadastrados.
            try (Connection conn = Conexao.conectar();
                 Statement stmt = conn.createStatement()) {

                String sql = """
                        SELECT 'fases' AS tabela, COUNT(*) AS total FROM fases
                        UNION ALL
                        SELECT 'pecas_nave', COUNT(*) FROM pecas_nave
                        UNION ALL
                        SELECT 'tipos_puzzle', COUNT(*) FROM tipos_puzzle
                        """;

                try (ResultSet rs = stmt.executeQuery(sql)) {

                    System.out.println("\n=== QUANTIDADE DE REGISTROS ===");

                    while (rs.next()) {
                        System.out.println(
                                rs.getString("tabela") + ": "
                                + rs.getInt("total"));
                    }
                }
            }

            System.out.println("\nTeste concluido!");

        } catch (Exception e) {
            System.out.println("Erro no teste: " + e.getMessage());
        }
    }
}
