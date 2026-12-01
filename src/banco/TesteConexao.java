
package banco;

import java.sql.Connection;
import java.sql.SQLException;

public class TesteConexao {

    public static void main(String[] args) {

        System.out.println("=== TESTE DE CONEXAO ===");

        boolean conectado = Conexao.testarConexao();

        if (!conectado) {
            System.out.println("Nao foi possivel continuar.");
            return;
        }

        Conexao.verificarVersao();

        System.out.println("\n=== TESTE DO BANCO DO JOGO ===");

        try (Connection conexao = Conexao.conectar()) {

            if (conexao != null) {
                System.out.println("Banco professor_rogerio conectado!");
                System.out.println("Teste concluido!");
            } else {
                System.out.println("Falha ao conectar ao banco do jogo!");
            }

        } catch (SQLException e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }
}
