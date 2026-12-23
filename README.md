# Calculadora Científica

Aplicação de desktop desenvolvida em Java 21 com interface gráfica da biblioteca AWT. O projeto é dividido em camadas para separar a interface, os casos de uso e as regras de avaliação das expressões.

## Requisitos

- JDK 21 instalado e configurado no `PATH`.
- Ambiente com suporte a interface gráfica (AWT).

## Organização

```text
src/main/java/br/com/calculadora/
├── Main.java
├── application/
│   └── CalculatorService.java
├── domain/
│   ├── AngleUnit.java
│   └── ExpressionEvaluator.java
└── presentation/
    └── CalculatorWindow.java
```

- **Apresentação (`presentation`)**: janela, visor, botões e interação com o usuário usando AWT.
- **Aplicação (`application`)**: serviço que coordena a solicitação de cálculo.
- **Domínio (`domain`)**: unidades angulares e parser que aplica as regras matemáticas.
- **Inicialização**: `Main` abre a janela na fila de eventos do AWT.

## Compilar e executar

No PowerShell, na pasta raiz do projeto:

```powershell
$sources = Get-ChildItem -Recurse src/main/java -Filter *.java | ForEach-Object { $_.FullName }
javac --release 21 -d out $sources
java -cp out br.com.calculadora.Main
```

O comando `javac` compila os fontes para a pasta `out`; o comando seguinte inicia a aplicação.

## Operações disponíveis

- Operações aritméticas: `+`, `-`, `*`, `/` e `%`.
- Potência (`^`), fatorial (`!`) e agrupamento com parênteses.
- Funções: seno, cosseno, tangente, raiz quadrada, logaritmo natural (`ln`), logaritmo base 10 (`log`) e valor absoluto (`abs`).
- Constantes `pi` e `e`.
- Alternância entre graus (`DEG`) e radianos (`RAD`) para as funções trigonométricas.
- Botões `AC` para limpar e `DEL` para apagar o último caractere. Também é possível digitar a expressão no visor e pressionar Enter.

As funções são digitadas no formato `sin(30)` ou `sqrt(9)`. A multiplicação deve ser informada explicitamente, por exemplo `2*pi`. Erros de sintaxe e operações inválidas são exibidos no visor.
