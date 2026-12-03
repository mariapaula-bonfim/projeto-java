package school.sptech.middleearth;

import school.sptech.middleearth.dao.ArtefatoDAO;
import school.sptech.middleearth.dao.CriaturaDAO;
import school.sptech.middleearth.dao.LocalidadeDAO;
import school.sptech.middleearth.dao.PersonagemDAO;
import school.sptech.middleearth.model.Anao;
import school.sptech.middleearth.model.Artefato;
import school.sptech.middleearth.model.Criatura;
import school.sptech.middleearth.model.Elfo;
import school.sptech.middleearth.model.Hobbit;
import school.sptech.middleearth.model.Humano;
import school.sptech.middleearth.model.Localidade;
import school.sptech.middleearth.model.Personagem;
import school.sptech.middleearth.model.Raca;
import school.sptech.middleearth.model.TipoArtefato;
import school.sptech.middleearth.model.TipoCriatura;
import school.sptech.middleearth.model.TipoLocalidade;

import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;

public class Main {

    private static final Scanner teclado = new Scanner(System.in, StandardCharsets.UTF_8);

    private static final PersonagemDAO personagemDAO = new PersonagemDAO();
    private static final LocalidadeDAO localidadeDAO = new LocalidadeDAO();
    private static final CriaturaDAO criaturaDAO = new CriaturaDAO();
    private static final ArtefatoDAO artefatoDAO = new ArtefatoDAO();

    // Nomes dos tipos de personagem, na mesma ordem do menu de cadastro
    private static final String[] NOMES_TIPOS = {"Elfo", "Humano", "Anão", "Hobbit"};

    public static void main(String[] args) {
        System.out.println("==========================================");
        System.out.println("   ENCICLOPÉDIA DA TERRA-MÉDIA");
        System.out.println("==========================================");

        if (!testarConexao()) {
            return;
        }

        try {
            int opcao;
            do {
                exibirMenu();
                opcao = lerInteiro("Escolha uma opção", 1, 10);

                try {
                    executarOpcao(opcao);
                } catch (SQLException e) {
                    System.out.println("Erro ao acessar o banco de dados: " + e.getMessage());
                }
            } while (opcao != 10);
        } catch (NoSuchElementException e) {
            // a entrada do teclado foi encerrada (Ctrl+D / Ctrl+Z)
            System.out.println("\nEntrada encerrada.");
        }

        System.out.println("Até a próxima aventura!");
    }

    private static boolean testarConexao() {
        try (Connection conn = Conexao.getConexao()) {
            System.out.println("Conectado ao banco de dados com sucesso.");
            return conn.isValid(2);
        } catch (SQLException e) {
            System.out.println("Não foi possível conectar ao MySQL: " + e.getMessage());
            System.out.println("Verifique se o MySQL está ligado, se o script banco.sql foi executado");
            System.out.println("e se a URL, o usuário e a senha em Conexao.java estão corretos.");
            return false;
        }
    }

    private static void exibirMenu() {
        System.out.println();
        System.out.println("------------- MENU PRINCIPAL -------------");
        System.out.println(" 1 - Cadastrar personagem");
        System.out.println(" 2 - Listar personagens");
        System.out.println(" 3 - Pesquisar personagem");
        System.out.println(" 4 - Cadastrar localidade");
        System.out.println(" 5 - Listar localidades");
        System.out.println(" 6 - Cadastrar criatura");
        System.out.println(" 7 - Listar criaturas");
        System.out.println(" 8 - Cadastrar artefato");
        System.out.println(" 9 - Listar artefatos");
        System.out.println("10 - Sair");
        System.out.println("------------------------------------------");
    }

    private static void executarOpcao(int opcao) throws SQLException {
        switch (opcao) {
            case 1 -> cadastrarPersonagem();
            case 2 -> listarPersonagens();
            case 3 -> pesquisarPersonagem();
            case 4 -> cadastrarLocalidade();
            case 5 -> listarLocalidades();
            case 6 -> cadastrarCriatura();
            case 7 -> listarCriaturas();
            case 8 -> cadastrarArtefato();
            case 9 -> listarArtefatos();
            case 10 -> { /* o laço principal encerra o programa */ }
            default -> System.out.println("Opção inválida.");
        }
    }

    // ------------------------------------------------------------------
    // Personagens
    // ------------------------------------------------------------------

    private static void cadastrarPersonagem() throws SQLException {
        System.out.println("\n--- Cadastrar personagem ---");

        List<Raca> racas = personagemDAO.listarRacas();
        List<Localidade> localidades = localidadeDAO.listarTodos();
        if (racas.isEmpty() || localidades.isEmpty()) {
            System.out.println("É necessário ter ao menos uma raça e uma localidade cadastradas.");
            return;
        }

        System.out.println("Tipo de personagem:");
        System.out.println("  1 - Elfo");
        System.out.println("  2 - Humano");
        System.out.println("  3 - Anão");
        System.out.println("  4 - Hobbit");
        int tipo = lerInteiro("Escolha o tipo", 1, 4);

        // Atributos comuns (herdados de Personagem)
        String nome = lerTexto("Nome", 100);
        int idade = lerInteiro("Idade", 0, 100000);
        String descricao = lerTexto("Descrição", 500);
        String titulo = lerTexto("Título (ex.: Rei de Gondor)", 100);
        Raca raca = escolherRaca(racas, NOMES_TIPOS[tipo - 1]);
        Localidade origem = escolherDaLista("Localidade de origem:", localidades);

        // Atributos específicos de cada subclasse
        Personagem personagem;
        switch (tipo) {
            case 1 -> {
                int arco = lerInteiro("Habilidade com arco (1 a 10)", 1, 10);
                String reino = lerTexto("Reino de origem", 100);
                boolean imortal = lerSimNao("É imortal?");
                personagem = new Elfo(0, nome, idade, descricao, titulo, raca, origem, arco, reino, imortal);
            }
            case 2 -> {
                String linhagem = lerTexto("Linhagem", 100);
                String reino = lerTexto("Reino", 100);
                int combate = lerInteiro("Habilidade de combate (1 a 10)", 1, 10);
                personagem = new Humano(0, nome, idade, descricao, titulo, raca, origem, linhagem, reino, combate);
            }
            case 3 -> {
                String arma = lerTexto("Tipo de arma", 100);
                String reino = lerTexto("Reino de origem", 100);
                int resistencia = lerInteiro("Nível de resistência (1 a 10)", 1, 10);
                personagem = new Anao(0, nome, idade, descricao, titulo, raca, origem, arma, reino, resistencia);
            }
            default -> {
                String condado = lerTexto("Condado de origem", 100);
                int furtividade = lerInteiro("Habilidade de furtividade (1 a 10)", 1, 10);
                int resistenciaAnel = lerInteiro("Resistência ao poder do Anel (1 a 10)", 1, 10);
                personagem = new Hobbit(0, nome, idade, descricao, titulo, raca, origem,
                        condado, furtividade, resistenciaAnel);
            }
        }

        personagemDAO.inserir(personagem);
        System.out.println("Personagem cadastrado com sucesso! (id " + personagem.getId() + ")");
    }

    // Sugere a raça que tem o mesmo nome do tipo escolhido (ex.: Elfo -> raça Elfo).
    // Se o usuário recusar (ex.: um Elfo que é Meio-elfo), mostra a lista completa.
    private static Raca escolherRaca(List<Raca> racas, String nomeSugerido) {
        for (Raca raca : racas) {
            if (raca.getNome().equals(nomeSugerido) && lerSimNao("Raça: usar '" + nomeSugerido + "'?")) {
                return raca;
            }
        }
        return escolherDaLista("Raça:", racas);
    }

    private static void listarPersonagens() throws SQLException {
        System.out.println("\n--- Personagens cadastrados ---");
        exibirLista(personagemDAO.listarTodos(), "Nenhum personagem cadastrado.");
    }

    private static void pesquisarPersonagem() throws SQLException {
        System.out.println("\n--- Pesquisar personagem ---");
        String nome = lerTexto("Digite o nome (ou parte dele)", 100);
        exibirLista(personagemDAO.pesquisarPorNome(nome), "Nenhum personagem encontrado com esse nome.");
    }

    // ------------------------------------------------------------------
    // Localidades
    // ------------------------------------------------------------------

    private static void cadastrarLocalidade() throws SQLException {
        System.out.println("\n--- Cadastrar localidade ---");

        List<TipoLocalidade> tipos = localidadeDAO.listarTipos();
        if (tipos.isEmpty()) {
            System.out.println("Nenhum tipo de localidade cadastrado no banco.");
            return;
        }

        String nome = lerTexto("Nome", 100);
        String descricao = lerTexto("Descrição", 500);
        TipoLocalidade tipo = escolherDaLista("Tipo de localidade:", tipos);

        Localidade localidade = new Localidade(0, nome, descricao, tipo);
        localidadeDAO.inserir(localidade);
        System.out.println("Localidade cadastrada com sucesso! (id " + localidade.getId() + ")");
    }

    private static void listarLocalidades() throws SQLException {
        System.out.println("\n--- Localidades cadastradas ---");
        List<Localidade> localidades = localidadeDAO.listarTodos();

        if (localidades.isEmpty()) {
            System.out.println("Nenhuma localidade cadastrada.");
            return;
        }
        for (Localidade l : localidades) {
            System.out.println("[" + l.getId() + "] " + l.getNome() + " (" + l.getTipoLocalidade() + ")");
            System.out.println("    " + l.getDescricao());
        }
    }

    // ------------------------------------------------------------------
    // Criaturas
    // ------------------------------------------------------------------

    private static void cadastrarCriatura() throws SQLException {
        System.out.println("\n--- Cadastrar criatura ---");

        List<TipoCriatura> tipos = criaturaDAO.listarTipos();
        List<Localidade> localidades = localidadeDAO.listarTodos();
        if (tipos.isEmpty() || localidades.isEmpty()) {
            System.out.println("É necessário ter ao menos um tipo de criatura e uma localidade cadastrados.");
            return;
        }

        String nome = lerTexto("Nome", 100);
        String descricao = lerTexto("Descrição", 500);
        int perigo = lerInteiro("Nível de perigo (1 a 10)", 1, 10);
        TipoCriatura tipo = escolherDaLista("Tipo de criatura:", tipos);
        Localidade localidade = escolherDaLista("Localidade onde vive:", localidades);

        Criatura criatura = new Criatura(0, nome, descricao, perigo, tipo, localidade);
        criaturaDAO.inserir(criatura);
        System.out.println("Criatura cadastrada com sucesso! (id " + criatura.getId() + ")");
    }

    private static void listarCriaturas() throws SQLException {
        System.out.println("\n--- Criaturas cadastradas ---");
        exibirLista(criaturaDAO.listarTodos(), "Nenhuma criatura cadastrada.");
    }

    // ------------------------------------------------------------------
    // Artefatos
    // ------------------------------------------------------------------

    private static void cadastrarArtefato() throws SQLException {
        System.out.println("\n--- Cadastrar artefato ---");

        List<TipoArtefato> tipos = artefatoDAO.listarTipos();
        if (tipos.isEmpty()) {
            System.out.println("Nenhum tipo de artefato cadastrado no banco.");
            return;
        }

        String nome = lerTexto("Nome", 100);
        String descricao = lerTexto("Descrição", 500);
        String poder = lerTexto("Poder", 500);
        TipoArtefato tipo = escolherDaLista("Tipo de artefato:", tipos);
        Personagem portador = escolherPortador();

        Artefato artefato = new Artefato(0, nome, descricao, poder, tipo, portador);
        artefatoDAO.inserir(artefato);
        System.out.println("Artefato cadastrado com sucesso! (id " + artefato.getId() + ")");
    }

    // O portador é opcional: o usuário digita 0 para não associar nenhum personagem.
    private static Personagem escolherPortador() throws SQLException {
        List<Personagem> personagens = personagemDAO.listarTodos();
        if (personagens.isEmpty()) {
            return null;
        }

        System.out.println("Personagem associado:");
        System.out.println("  0 - Nenhum");
        for (int i = 0; i < personagens.size(); i++) {
            Personagem p = personagens.get(i);
            System.out.println("  " + (i + 1) + " - " + p.getNome() + " (" + p.getTipo() + ")");
        }
        int escolha = lerInteiro("Escolha", 0, personagens.size());
        return (escolha == 0) ? null : personagens.get(escolha - 1);
    }

    private static void listarArtefatos() throws SQLException {
        System.out.println("\n--- Artefatos cadastrados ---");
        exibirLista(artefatoDAO.listarTodos(), "Nenhum artefato cadastrado.");
    }

    // ------------------------------------------------------------------
    // Métodos auxiliares de entrada e saída
    // ------------------------------------------------------------------

    private static <T> void exibirLista(List<T> itens, String mensagemVazia) {
        if (itens.isEmpty()) {
            System.out.println(mensagemVazia);
            return;
        }
        for (T item : itens) {
            System.out.println(item);
            System.out.println();
        }
        System.out.println("Total: " + itens.size());
    }

    private static <T> T escolherDaLista(String titulo, List<T> itens) {
        System.out.println(titulo);
        for (int i = 0; i < itens.size(); i++) {
            System.out.println("  " + (i + 1) + " - " + itens.get(i));
        }
        int escolha = lerInteiro("Escolha", 1, itens.size());
        return itens.get(escolha - 1);
    }

    private static String lerTexto(String mensagem, int tamanhoMaximo) {
        while (true) {
            System.out.print(mensagem + ": ");
            String texto = teclado.nextLine().trim();

            if (texto.isEmpty()) {
                System.out.println("Este campo não pode ficar vazio.");
            } else if (texto.length() > tamanhoMaximo) {
                System.out.println("Texto muito longo (máximo de " + tamanhoMaximo + " caracteres).");
            } else {
                return texto;
            }
        }
    }

    private static int lerInteiro(String mensagem, int minimo, int maximo) {
        while (true) {
            System.out.print(mensagem + ": ");
            String texto = teclado.nextLine().trim();

            try {
                int numero = Integer.parseInt(texto);
                if (numero >= minimo && numero <= maximo) {
                    return numero;
                }
                System.out.println("Digite um número entre " + minimo + " e " + maximo + ".");
            } catch (NumberFormatException e) {
                System.out.println("Valor inválido. Digite apenas números.");
            }
        }
    }

    private static boolean lerSimNao(String mensagem) {
        while (true) {
            System.out.print(mensagem + " (s/n): ");
            String resposta = teclado.nextLine().trim().toLowerCase();

            if (resposta.equals("s") || resposta.equals("sim")) {
                return true;
            }
            if (resposta.equals("n") || resposta.equals("nao") || resposta.equals("não")) {
                return false;
            }
            System.out.println("Responda com 's' ou 'n'.");
        }
    }
}
