# 🥖 Sistema de Fidelização de Clientes — Padaria

![Java](https://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-005C84?style=for-the-badge&logo=mysql&logoColor=white)
![JDBC](https://img.shields.io/badge/JDBC-Connector-orange?style=for-the-badge)
![Status](https://img.shields.io/badge/Status-Concluído-brightgreen?style=for-the-badge)
![Tipo](https://img.shields.io/badge/Tipo-Projeto%20Acadêmico-blue?style=for-the-badge)

> Sistema desenvolvido como projeto de extensão acadêmica para digitalizar e automatizar o programa de fidelização de uma padaria local, substituindo controles manuais por uma solução orientada a dados com banco de dados relacional.

---

## 📋 Sobre o Projeto

O projeto nasceu da necessidade real de uma padaria local de controlar a fidelização de seus clientes de forma eficiente. O sistema permite cadastrar clientes, registrar compras, acumular pontos automaticamente e gerenciar resgates — tudo via console, com persistência de dados em banco relacional MySQL.

---

## ⚙️ Funcionalidades

- ✅ **Cadastro de clientes** — registro com nome e CPF, com validação de CPF duplicado
- ✅ **Busca de cliente por CPF** — localiza o cliente e exibe saldo de pontos atual
- ✅ **Registro de compras** — calcula e acumula pontos automaticamente com exibição do resumo
- ✅ **Resgate de recompensas** — baixa de pontos com confirmação e validação de saldo
- ✅ **Consulta de saldo** — exibição dos pontos acumulados e valor equivalente em reais
- ✅ **Regra de negócio** — acúmulo de 10% do valor da compra em pontos (compra mínima: R$ 10,00)

---

## 🧠 Regra de Pontuação

```
Compra de R$ 50,00 → +5,00 pontos
Compra de R$ 10,00 → +1,00 ponto   (mínimo aceito)
Compra de R$  9,99 → ❌ não pontua  (abaixo do mínimo)

10 pontos equivalem a R$ 1,00 no resgate
```

---

## 🛠️ Tecnologias Utilizadas

| Tecnologia | Versão | Finalidade |
|---|---|---|
| Java | JDK 11+ | Lógica de negócio e interface via console |
| MySQL | 8+ | Banco de dados relacional |
| JDBC | mysql-connector-j 9.7.0 | Conexão Java ↔ MySQL |
| VS Code | — | Ambiente de desenvolvimento |

---

## 🗄️ Modelagem do Banco de Dados

O banco `Fidelidade` possui **5 tabelas** com relacionamentos via foreign key:

```
Cliente ──< Venda ──< Itens_venda >── Produto
   └──────< Movimentacao_pontos
```

```sql
-- Clientes cadastrados no sistema
CREATE TABLE Cliente (
    ID               INT(11)      NOT NULL AUTO_INCREMENT PRIMARY KEY,
    Nome             VARCHAR(80)  NOT NULL,
    CPF              CHAR(11)     NOT NULL UNIQUE,
    Pontos_acumulados INT UNSIGNED,
    Data_cadastro    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Produtos disponíveis na padaria
CREATE TABLE Produto (
    ID           INT(11)                    NOT NULL AUTO_INCREMENT PRIMARY KEY,
    Nome         VARCHAR(50)                NOT NULL,
    Valor        DECIMAL(10,2)              NOT NULL,
    Estoque      INT UNSIGNED               NOT NULL DEFAULT 0,
    Tipo_unidade ENUM('KG', 'UND', 'LT')   NOT NULL
);

-- Registro de vendas realizadas
CREATE TABLE Venda (
    ID             INT(11)       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    Cliente_ID     INT(11)       NOT NULL,
    Valor_total    DECIMAL(10,2) NOT NULL,
    Data_transacao DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_venda_cliente FOREIGN KEY (Cliente_ID)
        REFERENCES Cliente(ID) ON DELETE RESTRICT ON UPDATE CASCADE
);

-- Itens de cada venda
CREATE TABLE Itens_venda (
    ID              INT(11)       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    Venda_ID        INT(11)       NOT NULL,
    Produto_ID      INT(11)       NOT NULL,
    Quantidade      INT UNSIGNED  NOT NULL,
    Preco_unitario  DECIMAL(10,2) NOT NULL,
    CONSTRAINT fk_item_venda    FOREIGN KEY (Venda_ID)    REFERENCES Venda(ID)    ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_item_produto  FOREIGN KEY (Produto_ID)  REFERENCES Produto(ID)  ON DELETE RESTRICT ON UPDATE CASCADE
);

-- Histórico de ganho e resgate de pontos
CREATE TABLE Movimentacao_pontos (
    ID               INT(11)                          NOT NULL AUTO_INCREMENT PRIMARY KEY,
    Cliente_ID       INT(11)                          NOT NULL,
    Quantidade_pontos INT UNSIGNED                    NOT NULL,
    Tipo             ENUM('GANHO','RESGATE','AJUSTE') NOT NULL DEFAULT 'GANHO',
    data_movimentacao DATETIME                        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_pontos_clientes FOREIGN KEY (Cliente_ID)
        REFERENCES Cliente(ID) ON DELETE RESTRICT ON UPDATE CASCADE
);
```

---

## 📁 Estrutura do Projeto

```
sistema-fidelizacao-padaria/
│
├── src/
│   ├── Pontos.java           # Classe principal — menu e fluxo do sistema
│   ├── Cliente.java          # Model do cliente (nome, CPF, pontos)
│   ├── Conexao.java          # Gerenciamento de conexão com o MySQL via JDBC
│   ├── InserirCliente.java   # Cadastro de novos clientes com validação de CPF
│   ├── AtualizarPontos.java  # Atualização de pontos no banco (compra e resgate)
│   └── TesteConexao.java     # Utilitário para testar a conexão com o banco
│
├── lib/
│   └── mysql-connector-j-9.7.0.jar   # Driver JDBC do MySQL
│
├── database/
│   └── banco_de_dados.sql    # Script completo de criação do banco
│
├── .vscode/
│   └── settings.json         # Configuração do VS Code para bibliotecas
│
└── README.md
```

---

## 🚀 Como Executar

### Pré-requisitos
- [Java JDK 11+](https://www.oracle.com/java/technologies/downloads/)
- [MySQL 8+](https://dev.mysql.com/downloads/)
- [VS Code](https://code.visualstudio.com/) com extensão Java

### Passo a passo

**1. Clone o repositório**
```bash
git clone https://github.com/Lucas-l0pes5/sistema-fidelizacao-padaria.git
cd sistema-fidelizacao-padaria
```

**2. Crie o banco de dados**
```bash
mysql -u root -p < database/banco_de_dados.sql
```

**3. Configure a conexão**

Edite o arquivo `src/Conexao.java` com suas credenciais do MySQL:
```java
String url     = "jdbc:mysql://localhost:3306/Fidelidade";
String usuario = "root";
String senha   = "SUA_SENHA_AQUI";
```

**4. Execute o sistema**

Abra o projeto no VS Code e execute a classe `Pontos.java` — ela contém o método `main` com o menu principal do sistema.

---

## 📚 Conceitos Aplicados

- Programação Orientada a Objetos em Java
- Banco de dados relacional com MySQL (5 tabelas, foreign keys, constraints)
- Conexão Java ↔ MySQL via JDBC com `PreparedStatement`
- Tratamento de exceções (`SQLIntegrityConstraintViolationException`)
- Validação de entradas e fluxo de navegação via console
- Separação de responsabilidades entre classes

---

## 👨‍💻 Autor

**Lucas Lopes**  
Estudante de Engenharia de Software — Anhanguera (CRA 9,10)

[![LinkedIn](https://img.shields.io/badge/LinkedIn-0077B5?style=for-the-badge&logo=linkedin&logoColor=white)](https://www.linkedin.com/in/lucasnascimento-lopes)
[![GitHub](https://img.shields.io/badge/GitHub-100000?style=for-the-badge&logo=github&logoColor=white)](https://github.com/Lucas-l0pes5)

---

> 💡 *Projeto desenvolvido como extensão acadêmica no curso de Engenharia de Software — Anhanguera, 2024.*
