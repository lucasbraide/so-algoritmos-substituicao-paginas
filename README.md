# Simulador de Algoritmos de Substituição de Páginas

Trabalho da disciplina de **Sistemas Operacionais** — Unifor.

- **Aluno:** Lucas Braide
- **Matrícula:** 2526367
- **Linguagem:** Java (Swing para a interface gráfica)

## Descrição

Simulador que recebe uma sequência de referências a páginas e a quantidade de quadros (frames) de memória, e calcula o número de **faltas de página** para 4 algoritmos clássicos de substituição:

1. **FIFO** — First In, First Out
2. **LRU** — Least Recently Used
3. **Relógio** — Segunda chance (Clock)
4. **Ótimo** — Belady (referência teórica)

A interface gráfica também mostra um **gráfico de barras comparativo** entre os algoritmos.

## Estrutura do projeto

```
so-algotitmos-substituicao-paginas/
├── src/
│   ├── Algoritmos.java      // implementação dos 4 algoritmos
│   ├── GraficoBarras.java   // painel custom do gráfico (Graphics2D)
│   └── Simulador.java       // janela principal Swing + main
├── out/                     // .class gerados pelo javac
└── README.md
```

> Não usei nenhuma biblioteca externa (sem Maven/Gradle, sem JFreeChart). Só o JDK puro, pra simplificar a execução na hora da correção.

## Pré-requisitos

- JDK 11 ou superior (testado com OpenJDK 24)

Confira:

```bash
javac -version
java -version
```

## Como compilar

A partir da raiz do projeto:

```bash
mkdir -p out
javac -d out src/*.java
```

## Como executar

### Modo gráfico (Swing)

```bash
java -cp out Simulador
```

A janela já abre com um exemplo pré-preenchido (sequência clássica do Tanenbaum, 3 quadros). Basta clicar em **Simular**.

Você pode editar:
- A **sequência de páginas** (números separados por espaço ou vírgula)
- O **número de quadros**

### Modo terminal (sem GUI)

Útil pra testar rápido:

```bash
java -cp out Simulador <qtdQuadros> <p1> <p2> ... <pn>
```

Exemplo:

```bash
java -cp out Simulador 3 7 0 1 2 0 3 0 4 2 3 0 3 2 1 2 0 1 7 0 1
```

Saída:

```
Sequencia: 7 0 1 2 0 3 0 4 2 3 0 3 2 1 2 0 1 7 0 1
Quadros: 3

- Metodo 1 (FIFO)    - 15 faltas de pagina
- Metodo 2 (LRU)     - 12 faltas de pagina
- Metodo 3 (Relogio) - 14 faltas de pagina
- Metodo 4 (Otimo)   - 9 faltas de pagina
```

## Exemplos de teste

### Exemplo 1 — Sequência clássica (Tanenbaum)

Entrada: `7 0 1 2 0 3 0 4 2 3 0 3 2 1 2 0 1 7 0 1` com 3 quadros.

| Algoritmo | Faltas |
|-----------|:------:|
| FIFO      | 15     |
| LRU       | 12     |
| Relógio   | 14     |
| Ótimo     | 9      |

Como esperado, o algoritmo Ótimo tem o menor número de faltas (é o limite teórico) e o FIFO tem o pior desempenho.

### Exemplo 2 — Anomalia de Belady

Entrada: `1 2 3 4 1 2 5 1 2 3 4 5`

| Quadros | FIFO | LRU | Relógio | Ótimo |
|:-------:|:----:|:---:|:-------:|:-----:|
| 3       | 9    | 10  | 9       | 7     |
| 4       | 10   | 8   | 10      | 6     |

Aqui aparece a famosa **anomalia de Belady**: o FIFO teve **mais** faltas com 4 quadros do que com 3, mostrando que aumentar a memória nem sempre melhora o desempenho.

## Detalhes da implementação

### FIFO
Uso uma `LinkedList<Integer>` como fila. Quando dá falta de página e a memória está cheia, removo o primeiro elemento (`removeFirst()`) e adiciono o novo no final.

### LRU
Uso um `ArrayList<Integer>` mantendo as páginas ordenadas por uso. Toda vez que uma página é referenciada, ela é movida para o final da lista. O início da lista é sempre a página menos recentemente usada.

### Relógio (Segunda Chance)
Uso dois arrays: um pros quadros e outro pros bits de referência. Há um ponteiro circular. Quando dá falta:
- Se o bit do quadro apontado é 0 → substitui.
- Se é 1 → zera o bit e avança o ponteiro (segunda chance).

### Ótimo
Pra cada falta, olho o futuro da sequência e escolho como vítima a página que vai ser usada mais tarde (ou que nunca mais será usada). Não é prático na vida real, mas serve como referência (lower bound de faltas).

## Observações finais

- O programa aceita qualquer número inteiro como ID de página (0, 1, 2, etc.).
- A sequência pode ser separada por espaços, vírgulas ou ambos.
- O gráfico é redesenhado automaticamente a cada simulação.
