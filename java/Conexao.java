import java.sql.Connection;
import java.sql.DriverManager;

public class Conexao {

    public static Connection conectar() {

        String url = "jdbc:mysql://localhost:3306/Fidelidade";
        String usuario = "root";
        String senha = "2505";

        try {
            Connection conexao = DriverManager.getConnection(url, usuario, senha);
            return conexao;
        } catch (Exception e) {
            System.out.println("Erro ao conectar:");
            System.out.println(e.getMessage());
            return null;
        }
    }
}

