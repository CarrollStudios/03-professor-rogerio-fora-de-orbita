
package banco;

import java.util.Scanner;

public class TesteInicializador {

    public static void main(String[] args) {

        InicializadorBanco inicializador = new InicializadorBanco();

        try (Scanner scanner = new Scanner(System.in)) {

            System.out.println("=== INICIALIZACAO DO JOGO ===");

            if (!Conexao.testarConexao()) {
                System.out.println("MySQL indisponivel. Encerrando.");
                return;
            }

            Conexao.verificarVersao();

            System.out.println("\n=== VERIFICACAO DO BANCO ===");

            boolean bancoExiste = inicializador.bancoExiste();

            boolean autorizarBanco = false;

            if (!bancoExiste) {

                System.out.println("Banco professor_rogerio nao encontrado.");
                System.out.print("Deseja criar o banco? (s/n): ");

                String resposta = scanner.nextLine();

                autorizarBanco = resposta.equalsIgnoreCase("s");

            }

            if (!inicializador.prepararBanco(autorizarBanco)) {
                System.out.println("Nao foi possivel preparar o banco.");
                return;
            }

            System.out.println("\n=== VERIFICACAO DAS TABELAS ===");

            boolean tabelasCompletas =
                    inicializador.prepararTabelas(false);

            if (!tabelasCompletas) {

                System.out.print(
                        "Deseja criar as tabelas que estao faltando? (s/n): ");

                String resposta = scanner.nextLine();

                if (!resposta.equalsIgnoreCase("s")) {
                    System.out.println("Criacao das tabelas cancelada.");
                    return;
                }

                inicializador.prepararTabelas(true);
            }

            System.out.println("\n=== INICIALIZACAO CONCLUIDA ===");
            System.out.println("Banco e tabelas preparados com sucesso!");

        } catch (Exception e) {

            System.out.println("Erro na inicializacao: " + e.getMessage());
        }
    }
}
