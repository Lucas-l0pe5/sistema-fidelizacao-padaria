import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Scanner;


public class Pontos {

    public static Cliente buscarCliente(String cpf) {
        try {
            Connection conexao = Conexao.conectar();

            if (conexao == null) {
                System.out.println("Não foi possível estabelecer a conexão com o banco de dados.");
                return null;
            }

            String sql = "SELECT Nome, CPF, Pontos_Acumulados FROM cliente WHERE CPF = ?";
            PreparedStatement stmt = conexao.prepareStatement(sql);
            stmt.setString(1, cpf);

            ResultSet resultado = stmt.executeQuery();

            if (resultado.next()) {

                String nome = resultado.getString("Nome");
                double pontos = resultado.getDouble("Pontos_Acumulados");

                Cliente cliente = new Cliente(nome, cpf, pontos);

                resultado.close();
                stmt.close();
                conexao.close();    

                return cliente;

            } else {
                System.out.println("Cliente com o CPF " + cpf + " não encontrado.");

                resultado.close();
                stmt.close();
                conexao.close();

                return null;
            }
            
        } catch (Exception e) {
            System.out.println("Erro ao buscar cliente:");
            System.out.println(e.getMessage());
            return null;
        }
    }

    public static void main(String[] args) {

        System.out.println("Bem-vindo ao programa de pontos de fidelidade!");
        System.out.println("=============================");

        double pontosDaCompra;
        double valor = 0.0;
        
        // Criar um objeto Scanner para ler a entrada do usuário
        Scanner in = new Scanner(System.in);

        System.out.println("Digite o CPF do cliente:");
        // Ler o CPF do cliente
        String cpf = in.nextLine();
        // Buscar o cliente no banco de dados usando o CPF
        Cliente cliente = buscarCliente(cpf);

        double pontosTotais = 0.0;

        if (cliente != null) {
            System.out.println("Cliente encontrado: " + cliente.getNome());
            System.out.println("Pontos acumulados: " + String.format("%.2f", cliente.getPontos()) + " pontos\n");
            pontosTotais = cliente.getPontos();
        } else {
            System.out.println("Cliente não encontrado.");

            while (true) {
                System.out.println("Deseja fazer um novo cadastro? (S/N)");
                String respostaCadastro = in.nextLine();

                if("S".equalsIgnoreCase(respostaCadastro)) {
                    System.out.println("Digite o nome do cliente:");
                    String nome = in.nextLine();
                    
                    // Verificar se o CPF já está cadastrado e chama o método
                    boolean cadastroSucesso = InserirCliente.inserirCliente(nome, cpf);
                    if (cadastroSucesso) {
                        cliente = buscarCliente(cpf);
                    } else {
                        System.out.println("Erro ao cadastrar cliente. Encerrando o programa.");
                        return;
                    }
                    // Buscar o cliente novamente para obter os pontos acumulados
                    if (cliente != null) {
                        System.out.println("Cliente encontrado: " + cliente.getNome());
                        System.out.println("Pontos acumulados: " + String.format("%.2f", cliente.getPontos()) + 
                        " pontos (R$ " + String.format("%.2f", cliente.getPontos() * 0.1) + ")\n");
                        pontosTotais = cliente.getPontos();
                        break; // Sair do loop de cadastro
                    } else {
                        // Se o cliente não for encontrado após a tentativa de cadastro, exibir mensagem de erro e encerrar o programa
                        System.out.println("Erro ao cadastrar cliente. Encerrando o programa.");
                        return;
                    }  
                } else if ("N".equalsIgnoreCase(respostaCadastro)) {
                    System.out.println("Obrigado por usar o programa de pontos de fidelidade. Até a próxima!");
                    in.close();
                    return;
                } else {
                    // Se a resposta for diferente de "S" ou "N", exibir mensagem de opção inválida e solicitar novamente
                    System.out.println("Opção inválida. Por favor, digite 'S' para sim ou 'N' para não.\n");
                }
            } 
        }

        // Loop para permitir que o usuário calcule pontos para várias compras
        while (true) {
            System.out.println("Escolha o tipo de atendimento abaixo:");
            System.out.println("1. Nova compra? \n 2. Resgate de pontos \n 3. Sair");
            // Ler a resposta do usuário
            String resposta = in.nextLine();

            if ("1".equalsIgnoreCase(resposta)) {

                // Loop para garantir que o usuário insira um valor válido para a compra
                while (true) {
                    System.out.println("=============================");
                    System.out.println("Digite um valor da compra (R$):");
                    
                    // Scanner lê   o valor da compra
                    valor = in.nextDouble();

                    // Limpar o buffer do Scanner para evitar problemas na próxima leitura
                    in.nextLine();

                    // Validar se o valor é positivo
                    if (valor < 0) {
                        System.out.println("Valor inválido. Por favor, insira um valor positivo.\n");
                    } else {
                        break;
                    }
                }
                // Se a compra for menor que R$10, o cliente não ganha pontos
                if (valor < 10) {
                    System.out.println("Que pena, você não ganhou nenhum ponto.\n");
                    System.out.println("Total Acumulado: " + String.format("%.2f", pontosTotais) + " pontos\n");
                    System.out.println("=============================");
                
                } else {
                    // Calcular os pontos para compras de R$10 ou mais
                    pontosDaCompra = calcularPontos(valor);
                    pontosTotais = pontosTotais + pontosDaCompra;
                    AtualizarPontos.atualizarPontos(cpf, pontosTotais);
                    System.out.println("===== RESUMO DA COMPRA =====");
                    System.out.println("Você ganhou: " + String.format("%.2f", pontosDaCompra) + " pontos");
                    System.out.println("Total Acumulado: " + String.format("%.2f", pontosTotais) + 
                    " pontos (R$ " + String.format("%.2f", pontosTotais * 0.1) + ")");
                    System.out.println("=============================\n");

                }
            } else if ("2".equalsIgnoreCase(resposta)) {

                System.out.println("========= RESGATE DE PONTOS =========");
                System.out.println("Digite a quantia (em reais) que deseja resgatar:");
                double valorResgate = in.nextDouble();
                valorResgate = valorResgate * 10; // Converter o valor em reais para pontos

                in.nextLine(); // Limpar o buffer do Scanner

                while (true) {
                    if (valorResgate > pontosTotais) {
                        System.out.println("O número de pontos a resgatar é maior do que o total acumulado. Por favor, Tente novamente.\n");
                        continue;
                    } else if (valorResgate <= 0) {
                        System.out.println("Valor inválido. Por favor, insira um valor novamente.\n");
                        continue;
                    } else {
                        System.out.println("Você tem certeza que deseja resgatar " + String.format("%.2f", valorResgate) + 
                        " pontos (R$ " + String.format("%.2f", valorResgate * 0.1) + ")? (S/N)");

                        String respostaResgate = in.nextLine();

                        if ("S".equalsIgnoreCase(respostaResgate)) {
                            pontosTotais = pontosTotais - valorResgate;
                            AtualizarPontos.atualizarPontos(cpf, pontosTotais);
                            System.out.println("Você resgatou: " + String.format("%.2f", valorResgate) + " pontos");
                            System.out.println("Total restante: " + String.format("%.2f", pontosTotais) + " pontos\n");
                            System.out.println("=============================\n");
                            break; // Sair do loop de resgate e voltar para o menu principal
                        } else if ("N".equalsIgnoreCase(respostaResgate)) {
                            System.out.println("Resgate cancelado. Nenhum ponto foi resgatado.\n");
                            System.out.println("=============================\n");
                            break; // Sair do loop de resgate e voltar para o menu principal
                        } else {
                            System.out.println("Opção inválida. Por favor, digite 'S' para sim ou 'N' para não.\n");
                            continue; // Voltar para a confirmação do resgate
                        }
                        
                    }
                }
            } else if ("3".equalsIgnoreCase(resposta)) {
                System.out.println("Obrigado por usar o programa de pontos de fidelidade. Até a próxima!");
                break;
                
            } else {
                System.out.println("Opção inválida. Por favor, digite 'S' para sim ou 'N' para não.\n");
            }
        
        }

        in.close();
    }

    public static double calcularPontos(double valor) {
        // Calcula os pontos como 10% do valor da compra
        return valor * 0.1;
    }
}
