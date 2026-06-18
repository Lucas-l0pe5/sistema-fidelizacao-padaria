import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLIntegrityConstraintViolationException; 

public class InserirCliente {
    
    public static boolean inserirCliente(String nome, String cpf) {
        try {
            // Estabelecer conexão com o banco de dados
            Connection conexao = Conexao.conectar();
            if (conexao == null) {
                System.out.println("Não foi possível estabelecer a conexão com o banco de dados.");
                return false;
            }
            // Comando SQL para inserir um novo cliente na tabela "cliente"
            String sql = "INSERT INTO cliente (Nome, CPF, Pontos_Acumulados) VALUES (?, ?, ?)";

            // Tentar executar o comando SQL e lidar com possíveis exceções, como CPF duplicado
            try(PreparedStatement stmt = conexao.prepareStatement(sql)) {
                
                stmt.setString(1, nome);
                stmt.setString(2, cpf);
                stmt.setDouble(3, 0.0); // Valor padrão para pontos
                int linhasAfetadas = stmt.executeUpdate();
                if (linhasAfetadas == 1) {
                    System.out.println("Cliente " + nome + " inserido com sucesso.");
                    return true;
                } else {
                    System.out.println("Erro ao inserir cliente.");
                    return false;
                }
            } catch (SQLIntegrityConstraintViolationException e) {
                System.out.println("Erro: O CPF " + cpf + " já está cadastrado no sistema.");
                return false;
            } catch (Exception e) {
                System.out.println("Erro ao inserir cliente:");
                System.out.println(e.getMessage()); 
                return false;
            } finally {
                if (conexao != null) {
                conexao.close();
                }
            }
        }
        catch (Exception e) {
            System.out.println("Erro ao conectar ao banco de dados:");
            System.out.println(e.getMessage());
            return false;
        }
    }
}
