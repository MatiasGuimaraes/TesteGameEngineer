import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * =====================================================================================
 * LABORATÓRIO - SISTEMA DE MECÂNICAS DA NAVE ESPACIAL
 * =====================================================================================
 * Ponto de entrada da aplicação. Responsável apenas por instanciar as dependências
 * e iniciar o controlador da interface do usuário.
 */
public class SistemaNave {
    public static void main(String[] args) {
        // 1. Configuração do Núcleo e Observers (Ticket 1)
        // Cria o núcleo, que vai ser o objeto observado pelo padrão Observer.
        NucleoNave nucleo = new NucleoNave();
        // Cada sistema se registra como observador para reagir quando o núcleo ficar crítico.
        nucleo.adicionarObservador(new SistemaEscudos());
        // O núcleo não precisa conhecer a implementação desses sistemas, só a interface.
        nucleo.adicionarObservador(new SistemaLuzes());
        // Mais um observador pode ser adicionado sem alterar a classe NucleoNave.
        nucleo.adicionarObservador(new PainelNavegacao());
        // Demonstra a restrição do ticket: um novo reagente à crise entra na jogada
        // sem que nenhuma linha de NucleoNave precise mudar.
        // Esse observador também pode ser removido durante a execução.
        SuporteVida suporteVida = new SuporteVida();
        nucleo.adicionarObservador(suporteVida);

        // 2. Configuração do Tripulante (Ticket 2)
        // O tripulante começa com uma função, que representa seu estado atual.
        Tripulante tripulante = new Tripulante("Ka'thara", new OperadorCanhoes());

        // 3. Configuração da Nave e Armamentos (Ticket 3)
        // A nave não precisa saber qual implementação concreta de arma vai usar.
        Nave nave = new Nave();
        // A arma inicial pode ser trocada depois usando a mesma interface Arma.
        nave.equiparArma(new LaserContinuo());

        // 4. Inicialização do Console (Separação de Responsabilidades)
        // O controlador recebe as dependências e fica responsável pelos comandos do terminal.
        ControladorConsole console = new ControladorConsole(nucleo, tripulante, nave, suporteVida);
        console.iniciar();
    }
}

/**
 * Classe responsável por gerenciar o loop de interação com o usuário.
 * Mantém o método main limpo e separa a interface (I/O) das regras de negócio.
 */
class ControladorConsole {
    private final NucleoNave nucleo;
    private final Tripulante tripulante;
    private final Nave nave;
    private final SuporteVida suporteVida;
    private final Scanner scanner = new Scanner(System.in);

    public ControladorConsole(NucleoNave nucleo, Tripulante tripulante, Nave nave, SuporteVida suporteVida) {
        this.nucleo = nucleo;
        this.tripulante = tripulante;
        this.nave = nave;
        this.suporteVida = suporteVida;
    }

    public void iniciar() {
        // Controla o loop principal do console até o usuário escolher sair.
        boolean rodando = true;
        while (rodando) {
            exibirMenu();
            if (!scanner.hasNextLine()) break;

            // Lê o comando como texto para depois decidir qual ação executar.
            String opcao = scanner.nextLine().trim();
            System.out.println("-------------------------------------------------");

            // O método retorna false somente quando o usuário escolhe encerrar.
            rodando = processarComando(opcao);
        }
        scanner.close();
    }

    private void exibirMenu() {
        System.out.println("\n=== PAINEL DE CONTROLE DA NAVE ===");
        System.out.println("[ NÚCLEO - Observer ]");
        System.out.println("  1. Sofrer dano no núcleo (informar valor)");
        System.out.println("  2. Reduzir energia diretamente (informar valor)");
        System.out.println("  3. Ver status do núcleo");
        System.out.println("  4. Desinscrever Suporte de Vida das notificações");
        System.out.println("[ TRIPULAÇÃO - State ]");
        System.out.println("  5. Tripulante: Trabalhar");
        System.out.println("  6. Tripulante: Assumir Canhões");
        System.out.println("  7. Tripulante: Assumir Motor");
        System.out.println("[ ARMAMENTO - Strategy + Decorator ]");
        System.out.println("  8. Nave: Atirar");
        System.out.println("  9. Nave: Equipar Laser Base");
        System.out.println(" 10. Nave: Equipar Mísseis");
        System.out.println(" 11. Nave: Acoplar Modificador [Fogo]");
        System.out.println(" 12. Nave: Acoplar Modificador [Perfuração]");
        System.out.println("  0. Sair");
        System.out.print("> Escolha uma ação: ");
    }

    private boolean processarComando(String opcao) {
        switch (opcao) {
            // O valor é informado pelo usuário para facilitar testes com diferentes danos.
            case "1" -> nucleo.tomarDano(lerValor("Informe o dano: "));
            // Mantém uma segunda forma de reduzir energia, como pedido no ticket.
            case "2" -> nucleo.reduzirEnergia(lerValor("Informe a quantidade a reduzir: "));
            case "3" -> System.out.println(nucleo.status());
            case "4" -> {
                // Depois disso, o Suporte de Vida não recebe mais os eventos do núcleo.
                nucleo.removerObservador(suporteVida);
                System.out.println("[Núcleo] Suporte de Vida desinscrito das notificações.");
            }
            case "5" -> tripulante.trabalhar();
            // Troca o estado atual do mesmo tripulante em tempo de execução.
            case "6" -> tripulante.trocarFuncao(new OperadorCanhoes());
            // Outra transição de estado, sem criar outro Tripulante.
            case "7" -> tripulante.trocarFuncao(new MecanicoMotor());
            case "8" -> nave.atirar();
            // Troca a estratégia de disparo sem alterar a classe Nave.
            case "9" -> nave.equiparArma(new LaserContinuo());
            // Outra implementação de Arma pode ser usada pela mesma nave.
            case "10" -> nave.equiparArma(new EnxameMisseis());
            // O modificador é acoplado sobre a arma atual usando Decorator.
            case "11" -> nave.adicionarModificador("fogo");
            // Os modificadores podem ser adicionados em sequência.
            case "12" -> nave.adicionarModificador("perfuracao");
            case "0" -> {
                System.out.println("Encerrando simulação...");
                return false;
            }
            default -> System.out.println("[Erro] Opção inválida. Digite um número de 0 a 12.");
        }
        return true;
    }

    private int lerValor(String mensagem) {
        System.out.print(mensagem);
        try {
            // Converte a entrada do terminal para inteiro para usar nos cálculos.
            return Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("[Erro] Valor inválido, usando 0.");
            return 0;
        }
    }
}

/* =====================================================================================
 * TICKET 1 - OBSERVER
 * O Núcleo (Subject) não conhece Escudo, Luzes, Painel ou Suporte de Vida diretamente.
 * Ele só sabe que existe uma lista de "alguém que escuta" via ObservadorNucleo.
 * ===================================================================================== */

/**
 * Interface que define o contrato para sistemas que dependem do status do núcleo.
 */
interface ObservadorNucleo {
    void aoNucleoCritico(int energiaAtual);
}

class NucleoNave {
    private static final int LIMITE_CRITICO = 30;
    private int energia = 100;
    private final List<ObservadorNucleo> observadores = new ArrayList<>();
    private boolean estadoCriticoJaNotificado = false;

    void adicionarObservador(ObservadorNucleo o) {
        // Guarda o observador para avisá-lo quando o núcleo entrar em estado crítico.
        observadores.add(o);
    }

    void removerObservador(ObservadorNucleo o) {
        // Remove o observador para ele deixar de receber notificações.
        observadores.remove(o);
    }

    void tomarDano(int dano) {
        // Evita que a energia fique abaixo de zero.
        energia = Math.max(0, energia - dano);
        System.out.println("[Núcleo] Dano recebido (" + dano + "). Energia: " + energia + "%");
        verificarCriticidade();
    }

    void reduzirEnergia(int quantidade) {
        // Usa a mesma proteção quando a energia é reduzida diretamente.
        energia = Math.max(0, energia - quantidade);
        System.out.println("[Núcleo] Energia reduzida em " + quantidade + ". Energia: " + energia + "%");
        verificarCriticidade();
    }

    private void verificarCriticidade() {
        // Só notifica na primeira entrada no estado crítico para evitar alertas repetidos.
        if (energia <= LIMITE_CRITICO && !estadoCriticoJaNotificado) {
            // Marca que a crise já foi comunicada aos observadores.
            estadoCriticoJaNotificado = true;
            // Dispara o evento para todos os observadores inscritos.
            notificarTodos();
        } else if (energia > LIMITE_CRITICO) {
            estadoCriticoJaNotificado = false; // permite notificar de novo em futura crise
        }
    }

    private void notificarTodos() {
        System.out.println("[Núcleo] *** NÍVEL CRÍTICO ATINGIDO *** Notificando sistemas dependentes...");
        // Percorre todos os observadores que estão inscritos atualmente.
        for (ObservadorNucleo o : observadores) {
            // Cada observador decide sozinho o que fazer quando recebe a notificação.
            o.aoNucleoCritico(energia);
        }
    }

    String status() {
        return "Energia do núcleo: " + energia + "%";
    }
}

class SistemaEscudos implements ObservadorNucleo {
    @Override
    public void aoNucleoCritico(int energiaAtual) {
        System.out.println("  [Escudos] Redirecionando foco de defesa para a proa (energia crítica: " + energiaAtual + "%)");
    }
}

class SistemaLuzes implements ObservadorNucleo {
    @Override
    public void aoNucleoCritico(int energiaAtual) {
        System.out.println("  [Luzes] Apagando iluminação não essencial das salas.");
    }
}

class PainelNavegacao implements ObservadorNucleo {
    @Override
    public void aoNucleoCritico(int energiaAtual) {
        System.out.println("  [Painel] Exibindo alerta vermelho: ENERGIA CRÍTICA.");
    }
}

// Extensão pedida pelo Lead como prova da restrição de acoplamento zero.
class SuporteVida implements ObservadorNucleo {
    @Override
    public void aoNucleoCritico(int energiaAtual) {
        System.out.println("  [Suporte de Vida] Entrando em modo de racionamento de oxigênio.");
    }
}

/* =====================================================================================
 * TICKET 2 - STATE
 * A "função" do tripulante é um objeto trocável em tempo de execução. O Tripulante
 * nunca decide com if/else o que fazer: ele delega para o estado (função) atual, que
 * muda dinamicamente sem que o objeto Tripulante seja destruído/recriado.
 * ===================================================================================== */

interface FuncaoTripulante {
    // Define o contrato que todas as funções possíveis do tripulante precisam seguir.
    String nome();
    void trabalhar(Tripulante contexto);
}

class OperadorCanhoes implements FuncaoTripulante {
    @Override
    public String nome() { return "Operador de Canhões"; }

    @Override
    public void trabalhar(Tripulante contexto) {
        System.out.println("[" + contexto.getNome() + "] mira e dispara os canhões contra o alvo mais próximo.");
    }
}

class MecanicoMotor implements FuncaoTripulante {
    @Override
    public String nome() { return "Mecânico do Motor"; }

    @Override
    public void trabalhar(Tripulante contexto) {
        System.out.println("[" + contexto.getNome() + "] ajusta a pressão do motor e faz reparos na sala de máquinas.");
    }
}

class Tripulante {
    private final String nome;
    // Guarda o estado/função atual do tripulante.
    private FuncaoTripulante funcaoAtual;

    Tripulante(String nome, FuncaoTripulante funcaoInicial) {
        this.nome = nome;
        this.funcaoAtual = funcaoInicial;
    }

    String getNome() { return nome; }

    // Troca de função em tempo real: o MESMO objeto continua vivo na cena.
    void trocarFuncao(FuncaoTripulante novaFuncao) {
        System.out.println("[" + nome + "] muda de função: " + funcaoAtual.nome() + " -> " + novaFuncao.nome());
        // A troca acontece no mesmo objeto Tripulante, sem recriá-lo.
        this.funcaoAtual = novaFuncao;
    }

    void trabalhar() {
        // O comportamento depende da função que estiver configurada no momento.
        funcaoAtual.trabalhar(this);
    }
}

/* =====================================================================================
 * TICKET 3 - STRATEGY + DECORATOR
 * A arma é intercambiável (Strategy) e os modificadores se empilham dinamicamente
 * sobre ela (Decorator). A Nave só enxerga a interface Arma e chama atirar().
 * ===================================================================================== */

interface Arma {
    // A Nave depende dessa interface e não das armas concretas.
    String atirar();
}

class LaserContinuo implements Arma {
    @Override
    public String atirar() { return "Disparando feixe de laser contínuo"; }
}

class EnxameMisseis implements Arma {
    @Override
    public String atirar() { return "Lançando enxame de mísseis teleguiados"; }
}

// Decorator base: também é uma Arma, então pode decorar outro Decorator (empilhar).
abstract class ModificadorArma implements Arma {
    // Guarda a arma anterior para o decorator conseguir adicionar seu comportamento.
    protected final Arma armaDecorada;

    ModificadorArma(Arma armaDecorada) {
        // Mantém a arma original ou outro decorator dentro deste decorator.
        this.armaDecorada = armaDecorada;
    }
}

class DanoDeFogo extends ModificadorArma {
    DanoDeFogo(Arma arma) { super(arma); }

    @Override
    public String atirar() { return armaDecorada.atirar() + " + efeito [Dano de Fogo]"; }
}

class PerfuracaoDeBlindagem extends ModificadorArma {
    PerfuracaoDeBlindagem(Arma arma) { super(arma); }

    @Override
    public String atirar() { return armaDecorada.atirar() + " + efeito [Perfuração de Blindagem]"; }
}

class Nave {
    private Arma armaAtual;

    void equiparArma(Arma arma) {
        // A estratégia atual de disparo pode ser substituída em tempo de execução.
        this.armaAtual = arma;
        System.out.println("[Nave] Arma equipada.");
    }

    // Empilha um novo modificador em cima da arma já equipada (Decorator dinâmico).
    void adicionarModificador(String tipo) {
        if (armaAtual == null) {
            System.out.println("[Nave] Nenhuma arma equipada para modificar.");
            return;
        }
        switch (tipo) {
            // O novo objeto envolve a arma atual e adiciona o efeito de fogo.
            case "fogo" -> armaAtual = new DanoDeFogo(armaAtual);
            // Outro decorator pode envolver o resultado anterior e acumular efeitos.
            case "perfuracao" -> armaAtual = new PerfuracaoDeBlindagem(armaAtual);
            default -> {
                System.out.println("[Nave] Modificador desconhecido: " + tipo);
                return;
            }
        }
        System.out.println("[Nave] Modificador '" + tipo + "' acoplado à arma atual.");
    }

    // Comando genérico: a Nave não sabe o que está por trás de "armaAtual".
    void atirar() {
        if (armaAtual == null) {
            System.out.println("[Nave] Não há arma equipada.");
            return;
        }
        // A Nave só chama atirar(); o comportamento real vem da cadeia de objetos.
        System.out.println("[Nave] " + armaAtual.atirar());
    }
}