# Desafio de Engenharia - Nave Espacial

Aplicação interativa de console desenvolvida em **Java** para demonstrar o uso de Design Patterns na resolução de restrições arquiteturais.

**Nota sobre a estrutura:** Todo o código fonte (MVP) foi mantido em um único arquivo (`SistemaNave.java`) com escopo *package-private* para agilizar a compilação e avaliação direta, dispensando a configuração de pacotes ou ferramentas de build (Maven/Gradle).

---

## Arquitetura e Padrões Aplicados

### Ticket 1: Contingência do Núcleo
* **Padrão:** `Observer`
* **Justificativa:** Desacopla o Núcleo dos sistemas dependentes. O Núcleo notifica a interface abstrata quando a energia atinge um limite crítico, sem conhecer as implementações (zero acoplamento). Adicionei a classe `SuporteVida` no teste para comprovar a adição de novos reagentes sem alterar o código do Núcleo.
* **Papéis:**
    * `NucleoNave` (Subject)
    * `ObservadorNucleo` (Observer Interface)
    * `SistemaEscudos`, `SistemaLuzes`, `PainelNavegacao`, `SuporteVida` (Concrete Observers)

### Ticket 2: Comportamento da Tripulação
* **Padrão:** `State`
* **Justificativa:** Elimina a necessidade de estruturas condicionais longas (`switch/if`) no comportamento do tripulante e evita a destruição/recriação do objeto. O comportamento muda trocando a instância da função (estado) em tempo de execução.
* **Papéis:**
    * `Tripulante` (Context)
    * `FuncaoTripulante` (State Interface)
    * `OperadorCanhoes`, `MecanicoMotor` (Concrete States)

### Ticket 3: Armamento Modular Cumulativo
* **Padrões:** `Strategy` + `Decorator`
* **Justificativa:** O **Strategy** permite que a Nave atire sem conhecer o tipo de armamento base. O **Decorator** permite empilhar modificadores (fogo, perfuração) dinamicamente sobre a arma no momento do tiro, evitando a explosão combinatória de subclasses (ex: `LaserDeFogoEPerfuracao`).
* **Papéis:**
    * `Arma` (Component / Strategy)
    * `LaserContinuo`, `EnxameMisseis` (Concrete Components)
    * `ModificadorArma` (Decorator Base)
    * `DanoDeFogo`, `PerfuracaoDeBlindagem` (Concrete Decorators)

---

## Como Executar

O projeto foi desenvolvido usando o Java 17 (LTS).

1. Clone o repositório e navegue até a pasta do arquivo fonte.
2. Compile o código:
   ```bash
   javac SistemaNave.java