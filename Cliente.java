public class Cliente {

    private String nome;
    private String cpf;
    private double pontos;

    public Cliente(String nome, String cpf, double pontos) {
        this.nome = nome;
        this.cpf = cpf;
        this.pontos = pontos;
    }

    public String getNome() {
        return nome;
    }

    public double getPontos() {
        return pontos;
    }
}

