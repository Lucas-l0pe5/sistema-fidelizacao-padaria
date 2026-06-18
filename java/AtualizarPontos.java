import java.sql.Connection;
import java.sql.PreparedStatement;

public class AtualizarPontos {
    public static void atualizarPontos(String cpf, double pontosTotais) {
        try {
            Connection conexao = Conexao.conectar();
            if (conexao == null) {
            System.out.println("Não foi possível estabelecer a conexão com o banco de dados.");
            return;
            }
            String sql = "UPDATE cliente SET Pontos_Acumulados = ? WHERE CPF = ?";
            PreparedStatement stmt = conexao.prepareStatement(sql);
            stmt.setDouble(1, pontosTotais);
            stmt.setString(2, cpf);
            int linhasAfetadas = stmt.executeUpdate();

            if (linhasAfetadas == 1) { 
                System.out.println("Pontos atualizados com sucesso para o CPF: " + cpf);
                System.out.println("Novo total de pontos: " + String.format("%.2f", pontosTotais) + " pontos");

                stmt.close();
                conexao.close();
            } else {
                System.out.println("Nenhum cliente encontrado com o CPF: " + cpf);
            }
            stmt.close();
            conexao.close();  
        } catch (Exception e) {
            System.out.println("Erro ao atualizar pontos:");
            System.out.println(e.getMessage()); 
        }
    }
}
