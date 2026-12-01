
package banco;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

public class Conexao {

    private static Properties carregarConfiguracoes() {

        Properties propriedades = new Properties();

        try (FileInputStream arquivo =
                new FileInputStream("config.properties")) {

            propriedades.load(arquivo);
            return propriedades;

        } catch (IOException e) {
            System.out.println("Erro ao carregar as configuracoes: "
                    + e.getMessage());
            return null;
        }
    }

    public static Connection conectar() {

        Properties propriedades = carregarConfiguracoes();

        if (propriedades == null) {
            return null;
        }

        String url = propriedades.getProperty("URL");
        String usuario = propriedades.getProperty("USUARIO");
        String senha = propriedades.getProperty("SENHA");

        if (url == null || usuario == null || senha == null) {
            System.out.println("Configuracoes do banco incompletas.");
            return null;
        }

        try {
            Connection conexao =
                    DriverManager.getConnection(url, usuario, senha);

            System.out.println("Conexao com o banco realizada com sucesso!");

            return conexao;

        } catch (SQLException e) {
            System.out.println("Erro ao conectar: " + e.getMessage());
            return null;
        }
    }

    public static Connection conectarServidor() {

        Properties propriedades = carregarConfiguracoes();

        if (propriedades == null) {
            return null;
        }

        String url = propriedades.getProperty("URL_SERVIDOR");
        String usuario = propriedades.getProperty("USUARIO");
        String senha = propriedades.getProperty("SENHA");

        if (url == null || usuario == null || senha == null) {
            System.out.println("Configuracoes do servidor incompletas.");
            return null;
        }

        try {
            return DriverManager.getConnection(url, usuario, senha);

        } catch (SQLException e) {
            System.out.println("Erro ao conectar ao MySQL: "
                    + e.getMessage());
            return null;
        }
    }

    public static boolean testarConexao() {

        try (Connection conexao = conectarServidor()) {

            if (conexao == null) {
                return false;
            }

            System.out.println("Conexao com MySQL estabelecida!");
            return true;

        } catch (SQLException e) {
            System.out.println("Falha na conexao com MySQL: "
                    + e.getMessage());
            return false;
        }
    }

    public static void verificarVersao() {

        try (Connection conexao = conectarServidor()) {

            if (conexao == null) {
                return;
            }

            String versao = conexao.getMetaData()
                    .getDatabaseProductVersion();

            System.out.println("Versao do MySQL: " + versao);

        } catch (SQLException e) {
            System.out.println("Nao foi possivel verificar a versao.");
        }
    }
}
