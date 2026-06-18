import java.sql.Connection;
import java.sql.DriverManager;

public class TesteConexao {
    public static void main(String[] args) {

        String url = "jdbc:mysql://localhost:3306/Fidelidade";
        String usuario = "root";
        String senha = "SUA_SENHA_AQUI";

        try {
            Connection conexao = DriverManager.getConnection(url, usuario, senha);
            System.out.println("Conectado com sucesso!");
        } catch (Exception e) {
            System.out.println("Erro ao conectar:");
            System.out.println(e.getMessage());
        }
    }
}