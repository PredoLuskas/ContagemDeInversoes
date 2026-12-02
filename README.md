# Projeto de Computabilidade e Complexidade de Algoritmos
## Tema 11 — Contagem de Inversões

**Linguagem:** Java  
**Pacote principal:** `algoritmos`  
**Objetivo:** contar os pares `(i, j)` tais que `i < j` e `v[i] > v[j]`.

---

## 1. Estrutura do projeto

```text
ContagemInversoes/
├── src/
│   ├── Main.java
│   ├── algoritmos/
│   │   ├── ContagemInversoes.java
│   │   └── ContadorPrimitivas.java
│   ├── testes/
│   │   ├── TestesInversoes.java
│   │   └── ValidacaoContadorPrimitivas.java
│   └── experimentos/
│       └── Experimento.java
├── resultados/
│   ├── tempos(5).csv
│   ├── validacao_primitivas.csv
│   ├── medianas_tempos_ms.csv
│   ├── medianas_e_tempo_normalizado.csv
│   ├── resumo_maior_tamanho.csv
│   ├── speedup_v0_v6.csv
│   ├── ambiente_execucao.txt
│   ├── validacao_dados.txt
│   ├── testes_execucao.txt
│   ├── LEIA-ME.txt
│   └── graficos/
│       ├── grafico_tempo_n_decrescente.png
│       ├── grafico_tempo_n_aleatorio.png
│       ├── grafico_tempo_sobre_fn_decrescente.png
│       └── grafico_tempo_sobre_fn_aleatorio.png
├── .gitignore
└── README.md
```

As sete implementações (V0 a V6) estão reunidas na classe `algoritmos.ContagemInversoes`.

## 2. O que é uma inversão?

Uma inversão é um par de posições `(i, j)` em que:

- `i < j`;
- `v[i] > v[j]`.

Exemplo: no vetor `[3, 1, 2]`, existem duas inversões: `(3, 1)` e `(3, 2)`. Portanto, o resultado é `2`.

A implementação retorna `long`, pois a quantidade de inversões pode ultrapassar o limite de um `int`.

## 3. Versões implementadas

| Versão | Estratégia | Ideia da refatoração | Complexidade |
|---|---|---|---|
| V0 | Dois laços completos | Código original do enunciado | Θ(n²) |
| V1 | Laço triangular | Começa `j` em `i + 1`, evitando pares com `i >= j` | Θ(n²) |
| V2 | Variável local | Armazena `v[i]` uma vez por iteração externa | Θ(n²) |
| V3 | Limite pré-calculado | Calcula `n - 1` uma vez e elimina a última iteração externa vazia | Θ(n²) |
| V4 | Laço interno em ordem inversa | Percorre `j` de `n - 1` até `i + 1`, evitando recalcular `i + 1` | Θ(n²) |
| V5 | Merge Sort | Conta inversões durante a intercalação das metades ordenadas | Θ(n log n) |
| V6 | Merge Sort otimizado | Copia somente a metade esquerda para o vetor auxiliar | Θ(n log n) |

As versões V0–V4 preservam a estratégia de comparação direta. A V4 substitui a tentativa de desenrolamento do laço por uma varredura inversa que realmente reduz a contagem de primitivas segundo as regras adotadas. V5 e V6 mudam para a estratégia de divisão e conquista, contando as inversões entre as metades durante o merge.

## 4. Regras adotadas para a contagem de primitivas

A contagem segue as regras do enunciado da disciplina:

| Operação | Custo |
|---|---:|
| Atribuição | 1 |
| Operação aritmética | 1 |
| Comparação | 1 |
| Operador lógico `&&` ou `||` | 1 |
| Incremento/decremento | 1 |
| Acesso a elemento de vetor (`v[i]`) | 1 |
| Teste de laço | 1 por avaliação, incluindo a avaliação final que encerra o laço |
| Chamada de função | 1 + custo das expressões dos argumentos + custo da função chamada |
| `return` | 1 + custo da expressão retornada |

### 4.1 Escopo e convenções da análise

As funções públicas também validam a entrada, obtêm o tamanho do vetor e, nas versões V5/V6, criam uma cópia e um vetor auxiliar. A validação `validarEntrada(v)` fica **fora** da contagem, conforme a decisão adotada para o projeto. Já as leituras de `v.length`/`copia.length`, a clonagem, a alocação do vetor auxiliar e a chamada inicial do método recursivo **entram** na contagem.

Nas versões V0–V4, a instrução `int n = v.length` é decomposta em uma leitura de `length` (1) e uma atribuição a `n` (1), acrescentando 2 primitivas a cada função. Nas versões V5/V6, o método público não cria `n`: ele usa `copia.length` na alocação do vetor auxiliar e novamente no argumento `copia.length - 1` da chamada recursiva.

Convenções explícitas para V5/V6:

- Cada elemento copiado por `clone()` custa 3 primitivas: leitura do elemento de origem, escrita no vetor clonado e atribuição da cópia. Para o vetor de tamanho `n`, a cópia dos elementos custa `3n`.
- Além da cópia dos elementos, `clone()` custa 1 pela chamada e 1 pela criação do novo vetor; a atribuição do resultado a `copia` custa mais 1. Assim, a linha `int[] copia = v.clone()` custa `3n + 3`.
- `int[] auxiliar = new int[copia.length]` custa 3: leitura de `copia.length`, criação/alocação do vetor e atribuição à variável `auxiliar`. A inicialização automática dos elementos com zero é considerada parte da alocação e não recebe custo adicional.
- Na expressão `copia.length - 1` passada à chamada recursiva, são contadas uma leitura de `length` e uma subtração. A chamada custa 1 e o `return` custa 1. Portanto, a chamada inicial com retorno custa 4, além do custo da função recursiva chamada.
- O custo fixo da chamada externa feita pelo programa de testes/experimento e `validarEntrada(v)` ficam fora da contagem, de forma consistente em todas as versões.

Nas versões recursivas, as chamadas internas de `ordenarEContarV5`, `ordenarEContarV6` e `intercalar` seguem a regra do professor: chamada = 1 + custo das expressões dos argumentos + custo da função chamada. Portanto, a recorrência inclui os custos das chamadas recursivas, das chamadas de intercalação e das operações de soma/atribuição que recebem seus resultados.

Outras convenções usadas para decompor as instruções:

- Uma avaliação de `if` ou `while` conta uma comparação por operador relacional e uma unidade para `&&` quando o operador aparece na condição. A segunda expressão de uma condição com `&&` só é contada quando o curto-circuito permite avaliá-la.
- Um acesso de leitura ou escrita a uma posição de vetor custa 1. Em uma atribuição como `aux[i] = v[i]`, são contados o acesso de leitura, o acesso de escrita e a atribuição.
- Uma expressão como `meio + 1` custa 1 operação aritmética. Uma atribuição como `j = meio + 1` custa mais 1 pela atribuição.
- Uma atribuição composta como `j += 2` ou `total += valor` é contada como uma operação aritmética e uma atribuição, totalizando 2 primitivas.
- Para V5/V6, o pior caso de intercalação considerado mantém os dois lados ativos por `m - 1` iterações do laço principal e termina com um elemento restante na metade esquerda. Nesse cenário, os `R` elementos da metade direita são escolhidos pelo ramo `else`, maximizando as atualizações da contagem de inversões.

---

## 5. Contagem detalhada — V0

Código-base: os dois laços percorrem todos os pares de índices. O teste `i < j` descarta os pares que não podem formar inversões.

No pior caso, considere um vetor estritamente decrescente. Todos os pares com `i < j` também satisfazem `v[i] > v[j]`, então o incremento de `total` acontece em todos eles.

| ID | Instrução considerada | Custo unitário | Quantidade de execuções |
|---|---|---:|---:|
| C1 | leitura de `v.length` | 1 | 1 |
| C2 | atribuição `n = v.length` | 1 | 1 |
| C3 | `total = 0` | 1 | 1 |
| C4 | `i = 0` | 1 | 1 |
| C5 | `i < n` | 1 | `n + 1` |
| C6 | `i++` | 1 | `n` |
| C7 | `j = 0` | 1 | `n` |
| C8 | `j < n` | 1 | `n(n + 1)` |
| C9 | `j++` | 1 | `n²` |
| C10 | `i < j` | 1 | `n²` |
| C11 | operador `&&` | 1 | `n²` |
| C12 | comparação `v[i] > v[j]` | 1 | `n(n - 1)/2` |
| C13 | acesso de leitura `v[i]` | 1 | `n(n - 1)/2` |
| C14 | acesso de leitura `v[j]` | 1 | `n(n - 1)/2` |
| C15 | `total++` (pior caso) | 1 | `n(n - 1)/2` |
| C16 | `return total` | 1 | 1 |

**Por que aparece `n(n - 1)/2`?**

O teste `i < j` só é verdadeiro quando `j` está depois de `i`. Para cada valor de `i`, a quantidade de posições possíveis para `j` diminui:

| Valor de `i` | Valores possíveis de `j` | Quantidade |
|---:|---|---:|
| `0` | `1, 2, ..., n-1` | `n-1` |
| `1` | `2, 3, ..., n-1` | `n-2` |
| `2` | `3, 4, ..., n-1` | `n-3` |
| `...` | `...` | `...` |
| `n-2` | `n-1` | `1` |
| `n-1` | nenhum | `0` |

Somando essas quantidades, temos:

\[
(n-1)+(n-2)+\cdots+2+1
\]

É a soma dos inteiros de `1` até `n-1`. A fórmula da soma é:

\[
\frac{(n-1)\cdot((n-1)+1)}{2}=\frac{n(n-1)}{2}
\]

Por exemplo, para `n = 4`, os pares são `(0,1)`, `(0,2)`, `(0,3)`, `(1,2)`, `(1,3)` e `(2,3)`: seis pares, exatamente `4(4-1)/2 = 6`.

**Atenção ao curto-circuito:** o operador `&&` é contado em cada avaliação da condição completa. Já a comparação `v[i] > v[j]` e os dois acessos aos elementos só acontecem quando `i < j`; por isso, essas três operações aparecem `n(n-1)/2` vezes, e não `n²`.

Somando todas as linhas:

A leitura de `v.length` e a atribuição `n = v.length` acrescentam 2 primitivas à contagem.

\[
f_0(n)=6n^2+2n+6
\]

Logo, `f₀(n) ∈ Θ(n²)`.

No melhor caso (vetor em ordem não decrescente), `total++` não é executado. As demais avaliações permanecem iguais:

\[
f_{0,melhor}(n)=6n^2+2n+6-\frac{n(n-1)}{2}
=\frac{11n^2+5n+12}{2}
\]

O melhor e o pior caso pertencem à mesma classe `Θ(n²)`.

## 6. Contagem detalhada — V1

A V1 começa o laço interno em `j = i + 1`. Dessa forma, os pares com `i >= j` deixam de ser percorridos e o teste `i < j` não é mais necessário.

| ID | Instrução considerada | Custo unitário | Quantidade de execuções |
|---|---|---:|---:|
| C1 | leitura de `v.length` | 1 | 1 |
| C2 | atribuição `n = v.length` | 1 | 1 |
| C3 | `total = 0` | 1 | 1 |
| C4 | `i = 0` | 1 | 1 |
| C5 | `i < n` | 1 | `n + 1` |
| C6 | `i++` | 1 | `n` |
| C7 | atribuição `j = i + 1` | 1 | `n` |
| C8 | operação `i + 1` | 1 | `n` |
| C9 | teste `j < n` | 1 | `n(n + 1)/2` |
| C10 | `j++` | 1 | `n(n - 1)/2` |
| C11 | comparação `v[i] > v[j]` | 1 | `n(n - 1)/2` |
| C12 | acesso de leitura `v[i]` | 1 | `n(n - 1)/2` |
| C13 | acesso de leitura `v[j]` | 1 | `n(n - 1)/2` |
| C14 | `total++` (pior caso) | 1 | `n(n - 1)/2` |
| C15 | `return total` | 1 | 1 |

A condição do laço interno é testada uma vez a mais em cada iteração externa para encerrar o laço. Por isso, a soma é `n + (n-1) + ... + 1 = n(n+1)/2`. O corpo executa `n(n-1)/2` vezes.

Somando:

A leitura de `v.length` e a atribuição `n = v.length` acrescentam 2 primitivas à contagem.

\[
f_1(n)=3n^2+2n+6
\]

Logo, `f₁(n) ∈ Θ(n²)`. Em relação à V0, são eliminadas as visitas aos pares inválidos e o teste `i < j`.

## 7. Contagem detalhada — V2

A V2 armazena `v[i]` em `valorAtual` uma única vez por iteração externa. Assim, o acesso a `v[i]` deixa de se repetir em cada comparação do laço interno.

| ID | Instrução considerada | Custo unitário | Quantidade de execuções |
|---|---|---:|---:|
| C1 | leitura de `v.length` | 1 | 1 |
| C2 | atribuição `n = v.length` | 1 | 1 |
| C3 | `total = 0` | 1 | 1 |
| C4 | `i = 0` | 1 | 1 |
| C5 | `i < n` | 1 | `n + 1` |
| C6 | `i++` | 1 | `n` |
| C7 | atribuição `valorAtual = v[i]` | 1 | `n` |
| C8 | acesso de leitura `v[i]` | 1 | `n` |
| C9 | atribuição `j = i + 1` | 1 | `n` |
| C10 | operação `i + 1` | 1 | `n` |
| C11 | teste `j < n` | 1 | `n(n + 1)/2` |
| C12 | `j++` | 1 | `n(n - 1)/2` |
| C13 | comparação `valorAtual > v[j]` | 1 | `n(n - 1)/2` |
| C14 | acesso de leitura `v[j]` | 1 | `n(n - 1)/2` |
| C15 | `total++` (pior caso) | 1 | `n(n - 1)/2` |
| C16 | `return total` | 1 | 1 |

A V2 remove `n(n-1)/2` acessos repetidos a `v[i]` e acrescenta `n` acessos a `v[i]` e `n` atribuições a `valorAtual`.

Somando diretamente as linhas:

A leitura de `v.length` e a atribuição `n = v.length` acrescentam 2 primitivas à contagem.

\[
f_2(n)=\frac{5n^2+9n+12}{2}
\]

Logo, `f₂(n) ∈ Θ(n²)`. A diferença em relação à V1 é:

\[
f_1(n)-f_2(n)=\frac{n(n-1)}{2}-2n
=\frac{n(n-5)}{2}
\]

A V2 reduz a contagem para `n > 5`.

## 8. Contagem detalhada — V3

A V3 calcula `limite = n - 1` uma única vez e utiliza esse valor na condição do laço externo. Assim, evita recalcular `n - 1` em todas as avaliações da condição e não executa a última iteração externa, que não teria nenhum elemento posterior para comparar.

Código da versão:

```java
int limite = n - 1;
for (int i = 0; i < limite; i++) {
    int valorAtual = v[i];
    for (int j = i + 1; j < n; j++) {
        if (valorAtual > v[j]) {
            total++;
        }
    }
}
```

A tabela considera `n >= 1`. O limite é calculado uma vez: uma operação aritmética (`n - 1`) e uma atribuição (`limite = ...`).

| ID | Instrução considerada | Custo unitário | Quantidade de execuções |
|---|---|---:|---:|
| C1 | leitura de `v.length` | 1 | 1 |
| C2 | atribuição `n = v.length` | 1 | 1 |
| C3 | `total = 0` | 1 | 1 |
| C4 | operação aritmética `n - 1` | 1 | 1 |
| C5 | atribuição `limite = n - 1` | 1 | 1 |
| C6 | `i = 0` | 1 | 1 |
| C7 | teste `i < limite` | 1 | `n` |
| C8 | `i++` | 1 | `n - 1` |
| C9 | acesso de leitura `v[i]` | 1 | `n - 1` |
| C10 | atribuição `valorAtual = v[i]` | 1 | `n - 1` |
| C11 | atribuição `j = i + 1` | 1 | `n - 1` |
| C12 | operação aritmética `i + 1` | 1 | `n - 1` |
| C13 | teste interno `j < n` | 1 | `(n² + n - 2)/2` |
| C14 | `j++` | 1 | `n(n - 1)/2` |
| C15 | comparação `valorAtual > v[j]` | 1 | `n(n - 1)/2` |
| C16 | acesso de leitura `v[j]` | 1 | `n(n - 1)/2` |
| C17 | `total++` (pior caso) | 1 | `n(n - 1)/2` |
| C18 | `return total` | 1 | 1 |

O teste do laço externo ocorre `n` vezes: `n - 1` avaliações verdadeiras e uma avaliação final falsa. O laço interno é executado para `i = 0` até `i = n - 2`. Para cada `i`, seu teste acontece uma vez a mais que o número de elementos percorridos. Portanto, a quantidade total de testes internos é:

\[
n+(n-1)+\cdots+2=\frac{n(n+1)}{2}-1=\frac{n^2+n-2}{2}
\]

O corpo interno continua percorrendo todos os pares com `i < j`, isto é, `n(n - 1)/2` elementos. No pior caso, cada um gera o incremento de `total`.

Somando as linhas:

A leitura de `v.length` e a atribuição `n = v.length` acrescentam 2 primitivas à contagem.

\[
f_3(n)=\frac{5n^2+9n+2}{2}
\]

A redução em relação à V2 é constante e pode ser conferida observando as operações eliminadas: uma avaliação do laço externo, um incremento de `i`, a leitura e a atribuição de `valorAtual`, a atribuição e a soma usadas para iniciar `j`, e um teste final do laço interno. Isso remove sete primitivas. O pré-cálculo de `limite` acrescenta duas primitivas; portanto:

\[
f_2(n)-f_3(n)=5
\]

A V3 reduz a contagem em cinco primitivas para todo `n >= 1`, embora mantenha a classe `Θ(n²)`.

## 9. Contagem detalhada — V4

A V4 mantém o limite pré-calculado da V3, mas percorre o laço interno em ordem inversa. Em vez de iniciar `j` em `i + 1`, inicia `j` em `limite` (que vale `n - 1`) e decrementa até `j > i` deixar de ser verdadeiro.

Código da versão:

```java
int limite = n - 1;
for (int i = 0; i < limite; i++) {
    int valorAtual = v[i];
    for (int j = limite; j > i; j--) {
        if (valorAtual > v[j]) {
            total++;
        }
    }
}
```

Para cada `i`, a V3 percorre `j = i + 1, i + 2, ..., n - 1`. A V4 percorre o mesmo conjunto de índices na ordem contrária: `j = n - 1, n - 2, ..., i + 1`. Como todos os mesmos pares são comparados, apenas a ordem das comparações muda; o total de inversões permanece igual.

| ID | Instrução considerada | Custo unitário | Quantidade de execuções |
|---|---|---:|---:|
| C1 | leitura de `v.length` | 1 | 1 |
| C2 | atribuição `n = v.length` | 1 | 1 |
| C3 | `total = 0` | 1 | 1 |
| C4 | operação aritmética `n - 1` | 1 | 1 |
| C5 | atribuição `limite = n - 1` | 1 | 1 |
| C6 | `i = 0` | 1 | 1 |
| C7 | teste externo `i < limite` | 1 | `n` |
| C8 | `i++` | 1 | `n - 1` |
| C9 | acesso de leitura `v[i]` | 1 | `n - 1` |
| C10 | atribuição `valorAtual = v[i]` | 1 | `n - 1` |
| C11 | atribuição `j = limite` | 1 | `n - 1` |
| C12 | teste interno `j > i` | 1 | `(n² + n - 2)/2` |
| C13 | `j--` | 1 | `n(n - 1)/2` |
| C14 | comparação `valorAtual > v[j]` | 1 | `n(n - 1)/2` |
| C15 | acesso de leitura `v[j]` | 1 | `n(n - 1)/2` |
| C16 | `total++` (pior caso) | 1 | `n(n - 1)/2` |
| C17 | `return total` | 1 | 1 |

O número de testes do laço interno não muda em relação à V3: para cada `i`, há um teste final que encerra o laço. A quantidade total é `(n² + n - 2)/2`. O número de decrementos e de comparações do corpo continua sendo `n(n - 1)/2`.

A diferença é a inicialização de `j`. Na V3, `j = i + 1` exige uma atribuição e uma operação aritmética por iteração externa. Na V4, `j = limite` exige somente a atribuição, pois o limite já foi calculado uma vez antes dos laços. Portanto, economiza uma primitiva em cada uma das `n - 1` iterações externas:

\[
f_4(n)=\frac{5n^2+7n+4}{2}
\]

\[
f_3(n)-f_4(n)=n-1
\]

Logo, para `n > 1`, a V4 reduz a contagem em relação à V3 e mantém a complexidade `Θ(n²)`.

**Por que o desenrolamento anterior foi descartado?** A tentativa de processar dois elementos por iteração usava `j + 1` (uma operação aritmética), `j += 2` (duas primitivas: aritmética e atribuição) e um tratamento adicional para o elemento restante. Como o professor considera cada uma dessas operações, a diminuição no número de testes do laço não compensava o custo adicional. Por isso, a V4 atual usa a varredura inversa, que apresenta uma redução direta e demonstrável de `n - 1` primitivas.

## 10. Contagem detalhada — V5 e V6

As versões V5 e V6 usam divisão e conquista. O vetor é dividido em duas metades; cada metade é ordenada e contada recursivamente; depois, o merge conta as inversões cruzadas.

Para uma chamada que processa `m` elementos, a implementação calcula `meio = inicio + (fim - inicio) / 2`. Por isso, quando `m` é ímpar, a metade esquerda recebe um elemento a mais: `L = ceil(m/2)` e `R = floor(m/2)` para a metade direita. Essas letras representam apenas os tamanhos dos dois intervalos.

### 10.1 Custo da preparação pública de V5 e V6

Antes de entrar na recursão, os dois métodos públicos executam as mesmas operações: clonam o vetor, alocam o vetor auxiliar e chamam a função recursiva. A tabela vale para V5 e V6.

| ID | Instrução considerada | Custo unitário | Quantidade de execuções |
|---|---|---:|---:|
| C1 | leitura de cada elemento de `v` durante `clone()` | 1 | `n` |
| C2 | escrita de cada elemento no vetor clonado | 1 | `n` |
| C3 | atribuição de cada elemento copiado | 1 | `n` |
| C4 | criação/alocação do vetor produzido por `clone()` | 1 | 1 |
| C5 | chamada de `v.clone()` | 1 | 1 |
| C6 | atribuição `copia = v.clone()` | 1 | 1 |
| C7 | leitura de `copia.length` em `new int[copia.length]` | 1 | 1 |
| C8 | criação/alocação de `new int[...]` | 1 | 1 |
| C9 | atribuição `auxiliar = new int[...]` | 1 | 1 |
| C10 | leitura de `copia.length` no argumento final | 1 | 1 |
| C11 | subtração `copia.length - 1` | 1 | 1 |
| C12 | chamada inicial de `ordenarEContarV5/V6` | 1 | 1 |
| C13 | `return` do método público | 1 | 1 |

A cópia dos elementos custa `3n`. Somando as operações fixas da tabela, a preparação e a chamada inicial acrescentam:

\[
C_{preparacao}(n)=3n+10
\]

A criação do vetor auxiliar é contada como uma alocação unitária. A inicialização automática de suas posições com zero é considerada parte da operação de alocação e não é contada novamente por elemento. A criação do vetor clonado também é contada separadamente, além das `3n` operações de cópia, da chamada e da atribuição.

A partir da seção seguinte, `F₅(m)` e `F₆(m)` representam somente o custo das funções recursivas internas. Para obter as funções completas dos métodos públicos, somamos `3n + 10`:

\[
f_5(n)=F_5(n)+3n+10
\]

\[
f_6(n)=F_6(n)+3n+10
\]

### 10.2 V5 — Merge Sort tradicional

A V5 copia o intervalo inteiro para o vetor auxiliar e intercala usando `aux[i]` e `aux[j]`. O custo da chamada a `intercalarV5` é contabilizado na tabela da função recursiva; a tabela a seguir detalha apenas o corpo da intercalação.

**Contagem da função `intercalarV5`**

| ID | Instrução considerada | Custo | Quantidade no pior caso |
|---|---|---:|---:|
| C1 | inicialização `i = inicio` do laço de cópia | 1 | 1 |
| C2 | teste `i <= fim` | 1 | `m + 1` |
| C3 | `i++` no laço de cópia | 1 | `m` |
| C4 | leitura `v[i]` | 1 | `m` |
| C5 | escrita `aux[i]` | 1 | `m` |
| C6 | atribuição `aux[i] = v[i]` | 1 | `m` |
| C7 | inicialização `i = inicio` | 1 | 1 |
| C8 | atribuição `j = meio + 1` | 1 | 1 |
| C9 | operação `meio + 1` | 1 | 1 |
| C10 | inicialização `k = inicio` | 1 | 1 |
| C11 | inicialização `inversoes = 0` | 1 | 1 |
| C12 | comparação `i <= meio` do `while` principal | 1 | `m` |
| C13 | comparação `j <= fim` do `while` principal | 1 | `m` |
| C14 | operador `&&` do `while` principal | 1 | `m` |
| C15 | comparação `aux[i] <= aux[j]` | 1 | `m - 1` |
| C16 | leituras `aux[i]` e `aux[j]` | 1 cada | `2(m - 1)` |
| C17 | escrita `v[k]`, leitura `aux[...]`, atribuição e incrementos `k++` e `i++/j++` | 1 cada | `5(m - 1)` |
| C18 | operações em `meio - i + 1` no ramo `else` | 1 cada | `2R` |
| C19 | soma e atribuição de `inversoes += ...` | 1 cada | `2R` |
| C20 | testes do `while (i <= meio)` final | 1 | 2 |
| C21 | cópia do único elemento restante à esquerda | 1 por primitiva | 5 |
| C22 | teste do `while (j <= fim)` final | 1 | 1 |
| C23 | `return inversoes` | 1 | 1 |

No pior caso adotado, o `while` principal executa `m - 1` vezes e a metade direita tem `R` elementos selecionados pelo ramo `else`. Ao final, resta um elemento da metade esquerda: o primeiro laço de sobra faz uma cópia e o segundo apenas realiza seu teste final.

Somando as linhas da intercalação:

\[
M_5(m)=16m+4R+8
\]

**Contagem da função recursiva `ordenarEContarV5`**

Em toda chamada, a condição `inicio >= fim` custa 1. Nas chamadas-base, `return 0` custa mais 1; assim, cada caso-base custa 2 primitivas.

Em uma chamada não-base, as operações locais somam 17 primitivas, incluindo as chamadas recursivas, a chamada de intercalação e as atualizações de `total`:

| Operação local em uma chamada não-base | Quantidade |
|---|---:|
| comparação `inicio >= fim` | 1 |
| atribuição de `meio` + subtração + divisão + adição | 4 |
| atribuição `total = 0` | 1 |
| chamada recursiva esquerda + soma e atribuição em `total += ...` | 3 |
| cálculo `meio + 1` + chamada recursiva direita + soma e atribuição | 4 |
| chamada de `intercalarV5` | 1 |
| soma e atribuição em `total += resultado da intercalação` | 2 |
| `return total` | 1 |
| **Total local** | **17** |

Portanto, a função de custo recursiva é:

\[
F_5(0)=F_5(1)=2
\]

\[
F_5(m)=F_5(\lceil m/2\rceil)+F_5(\lfloor m/2\rfloor)+16m+4\lfloor m/2\rfloor+25
\]

Para `m` potência de 2, a recorrência da função recursiva resulta em:

\[
F_5(m)=18m\log_2m+27m-25
\]

Incluindo a preparação pública, a função completa nessa condição é:

\[
f_5(m)=18m\log_2m+30m-15
\]

Logo, `f₅(n) ∈ Θ(n log n)`.

### 10.3 V6 — Merge Sort com cópia apenas da metade esquerda

A V6 copia somente a metade esquerda para o vetor auxiliar. A metade direita permanece no vetor principal, reduzindo o volume de cópias. O custo da chamada a `intercalarV6` é contabilizado na tabela da função recursiva; a tabela a seguir detalha apenas o corpo da intercalação.

**Contagem da função `intercalarV6`**

| ID | Instrução considerada | Custo | Quantidade no pior caso |
|---|---|---:|---:|
| C1 | atribuição de `tamanhoEsquerda` | 1 | 1 |
| C2 | subtração e adição em `meio - inicio + 1` | 1 cada | 2 |
| C3 | inicialização `i = 0` do laço de cópia | 1 | 1 |
| C4 | teste `i < tamanhoEsquerda` | 1 | `L + 1` |
| C5 | `i++` no laço de cópia | 1 | `L` |
| C6 | operação `inicio + i` | 1 | `L` |
| C7 | leitura `v[inicio + i]` | 1 | `L` |
| C8 | escrita `aux[i]` | 1 | `L` |
| C9 | atribuição `aux[i] = v[inicio + i]` | 1 | `L` |
| C10 | inicialização `i = 0` | 1 | 1 |
| C11 | atribuição `j = meio + 1` | 1 | 1 |
| C12 | operação `meio + 1` | 1 | 1 |
| C13 | inicialização `k = inicio` | 1 | 1 |
| C14 | inicialização `inversoes = 0` | 1 | 1 |
| C15 | comparação `i < tamanhoEsquerda` do `while` principal | 1 | `m` |
| C16 | comparação `j <= fim` do `while` principal | 1 | `m` |
| C17 | operador `&&` do `while` principal | 1 | `m` |
| C18 | comparação `aux[i] <= v[j]` | 1 | `m - 1` |
| C19 | leituras `aux[i]` e `v[j]` | 1 cada | `2(m - 1)` |
| C20 | escrita `v[k]`, leitura do lado escolhido, atribuição e incrementos `k++` e `i++/j++` | 1 cada | `5(m - 1)` |
| C21 | subtração `tamanhoEsquerda - i` no ramo `else` | 1 | `R` |
| C22 | soma e atribuição de `inversoes += ...` | 1 cada | `2R` |
| C23 | testes do `while (i < tamanhoEsquerda)` final | 1 | 2 |
| C24 | cópia do único elemento restante à esquerda | 1 por primitiva | 5 |
| C25 | `return inversoes` | 1 | 1 |

Somando as linhas da intercalação:

\[
M_6(m)=6L+11m+3R+10
\]

A atribuição `aux[i] = v[inicio + i]` custa quatro primitivas por elemento: uma soma para calcular o índice, uma leitura no vetor original, uma escrita no auxiliar e uma atribuição. O incremento `i++` é contado separadamente. O laço de cópia, portanto, acrescenta `6L + 2` primitivas quando incluímos a inicialização e o teste final.

A contagem da função recursiva `ordenarEContarV6` tem o mesmo custo local de 17 primitivas por chamada não-base da V5: a condição, o cálculo de `meio`, as duas chamadas recursivas, a chamada de intercalação, as atualizações de `total` e o retorno são estruturados da mesma forma. A chamada de `intercalarV6` está incluída nesse total local, e não na tabela do corpo da intercalação.

Assim:

\[
F_6(0)=F_6(1)=2
\]

\[
F_6(m)=F_6(\lceil m/2\rceil)+F_6(\lfloor m/2\rfloor)+6\lceil m/2\rceil+11m+3\lfloor m/2\rfloor+27
\]

Para `m` potência de 2, a recorrência da função recursiva resulta em:

\[
F_6(m)=\frac{31}{2}m\log_2m+29m-27
\]

Incluindo a preparação pública, a função completa nessa condição é:

\[
f_6(m)=\frac{31}{2}m\log_2m+32m-17
\]

Logo, `f₆(n) ∈ Θ(n log n)`. A V6 mantém a classe assintótica da V5, mas reduz a constante associada ao trabalho de intercalação.

### 10.4 Comparação das sete versões em n = 1.000

As funções de V5 e V6 foram avaliadas pela recorrência exata da implementação: a metade esquerda tem `ceil(m/2)` elementos e a direita `floor(m/2)`. Os valores da tabela não arredondam `n` para uma potência de 2.

| Versão | O que mudou | f(n) no pior caso | Classe | f(1.000) | Diferença em relação à anterior |
|---|---|---|---|---:|---:|
| V0 | Dois laços completos; código-base | `6n² + 2n + 6` | `Θ(n²)` | 6.002.006 | — |
| V1 | Laço interno começa em `i + 1` | `3n² + 2n + 6` | `Θ(n²)` | 3.002.006 | 3.000.000 a menos |
| V2 | Armazena `v[i]` em `valorAtual` | `(5n² + 9n + 12)/2` | `Θ(n²)` | 2.504.506 | 497.500 a menos |
| V3 | Pré-calcula o limite e elimina a última iteração externa vazia | `(5n² + 9n + 2)/2` | `Θ(n²)` | 2.504.501 | 5 a menos |
| V4 | Percorre o laço interno em ordem inversa | `(5n² + 7n + 4)/2` | `Θ(n²)` | 2.503.502 | 999 a menos |
| V5 | Merge Sort; copia as duas metades | `F₅(n) + 3n + 10` | `Θ(n log n)` | 209.329 | 2.294.173 a menos |
| V6 | Merge Sort; copia somente a metade esquerda | `F₆(n) + 3n + 10` | `Θ(n log n)` | 186.779 | 22.550 a menos |

**Conclusão da contagem estática:** as sete versões apresentam reduções sucessivas para `n = 1.000`, considerando também `v.length` em V0–V4 e a preparação pública em V5/V6. A V3 economiza cinco primitivas em relação à V2; a V4 economiza outras `n - 1` primitivas em relação à V3. A V5 muda a classe de `Θ(n²)` para `Θ(n log n)`, e a V6 reduz ainda mais o trabalho de intercalação ao copiar somente a metade esquerda.

---

## 11. Correção das versões

O teste de equivalência deve comparar o resultado de cada versão com o resultado de V0 para a mesma entrada.

Casos importantes:
- vetor vazio;
- vetor com um elemento;
- todos os elementos iguais;
- vetor já ordenado em ordem crescente;
- vetor em ordem decrescente;
- valores negativos;
- valores repetidos;
- vetores aleatórios.

O enunciado solicita pelo menos 1.000 entradas aleatórias, além dos casos de borda. O teste já executado na etapa anterior registrou **10.000 entradas aleatórias verificadas**, com semente `123456789`, e aprovação dos testes. Ao repetir o teste, registrar a saída real do programa e não alterar esse número manualmente.

### 11.1 Contador instrumentado de primitivas

O contador foi implementado em `src/algoritmos/ContadorPrimitivas.java`. Ele mantém versões instrumentadas V0 a V6 e retorna dois valores: a quantidade de inversões e o total de primitivas executadas. A instrumentação fica separada dos métodos usados para medir tempo, evitando que as operações de atualização do contador contaminem as medições de desempenho.

A contagem aplica as convenções deste README: `validarEntrada(v)` fica fora; `v.length` explícito é contado; as leituras e escritas em vetores são contadas; atribuições compostas custam 2; e, em V5/V6, `clone()` custa `3n` pela cópia dos elementos, mais chamada, alocação e atribuição. A alocação do vetor auxiliar conta a leitura de `copia.length`, a alocação e a atribuição.

Para conferir as funções de pior caso, foi criado `src/testes/ValidacaoContadorPrimitivas.java`:

- V0 a V4 usam vetores estritamente decrescentes, que fazem `total++` ocorrer em todos os pares válidos.
- V5 e V6 usam uma entrada construída recursivamente para maximizar as iterações do laço principal de cada merge e as atualizações do ramo `else`. Esse perfil é necessário porque o vetor estritamente decrescente, embora maximize o número de inversões, não necessariamente maximiza o número de iterações do laço principal do Merge Sort.
- O programa compara o contador executado com as funções teóricas para `n = 0, 1, 2, 3, 4, 5, 8, 16, 31, 32, 100 e 1.000`.
- O resultado é salvo em `resultados/validacao_primitivas.csv`.

Além disso, `TestesInversoes` compara os resultados das sete versões instrumentadas com V0 em 200 entradas aleatórias pequenas, além dos 10.000 testes funcionais das versões principais.

## 12. Experimentos de tempo

O enunciado exige:
- pelo menos 8 tamanhos de entrada;
- pelo menos 5 repetições por tamanho;
- uso da mediana;
- mesma entrada para comparar as versões;
- aquecimento da JVM antes das medições;
- geração da entrada e impressão fora da região cronometrada;
- cópia do vetor antes de cada repetição para V5 e V6, pois essas versões ordenam a cópia internamente.

A medição em Java usa `System.nanoTime()`. O programa `Experimento.java` executa os dois cenários (`decrescente` e `aleatorio`), com dez aquecimentos e cinco repetições para cada combinação de cenário, versão e tamanho. A semente do vetor aleatório é `20261201`, e os valores são gerados no intervalo de −1.000.000 a 1.000.000. Ao ser executado, o programa grava uma nova medição em `resultados/tempos.csv`; o arquivo `resultados/tempos(5).csv` incluído neste pacote é a execução oficial usada nas tabelas e gráficos do relatório, e não é sobrescrito pelo programa.

### 12.1 Cuidados para uma medição justa

1. Gere uma entrada-base para cada tamanho `n` e cenário.
2. Use a mesma entrada-base em todas as versões daquele cenário.
3. Faça dez aquecimentos da JVM por versão, cenário e tamanho, descartando esses tempos.
4. Para cada uma das cinco repetições, prepare uma cópia da entrada fora do cronômetro.
5. Cronometre somente a chamada do método que conta inversões.
6. Armazene cada medição em nanossegundos e calcule a mediana das cinco repetições.
7. Registre processador, memória, sistema operacional e versão do Java.

### 12.2 Gráficos obrigatórios

- **Tempo × n:** todas as versões no mesmo gráfico.
- **Tempo / f(n) × n:** um gráfico para observar se a razão tende a se estabilizar.
- **Speedup:** tempo de V0 dividido pelo tempo de V6 no maior `n` que ambas executaram.

O speedup é:

\[
\text{Speedup}=\frac{\text{tempo mediano de V0}}{\text{tempo mediano de V6}}
\]

Não compare tempos de execuções realizadas com entradas, configurações ou condições diferentes.

## 13. Como executar

Os comandos abaixo consideram que o diretório atual é a raiz do projeto e que os arquivos Java estão em `src/`.

Compilar:

```bash
javac -d out src/algoritmos/*.java src/testes/*.java src/experimentos/*.java src/Main.java
```

Executar os testes:

```bash
java -cp out testes.TestesInversoes
```

Validar o contador de primitivas e gerar `resultados/validacao_primitivas.csv`:

```bash
java -cp out testes.ValidacaoContadorPrimitivas
```

Executar os experimentos de tempo:

```bash
java -cp out experimentos.Experimento
```

Executar a aplicação principal:

```bash
java -cp out Main
```

Para enviar as alterações ao repositório GitHub depois de revisar os arquivos:

```bash
git add .
git commit -m "Finaliza projeto de contagem de inversoes"
git push
```

Se algum arquivo ou pacote tiver nome diferente na versão entregue, ajustar o comando para refletir a estrutura real do diretório.

## 14. Resultados da execução validada

A versão entregue foi compilada e testada. Os resultados desta execução foram:

- Compilação: concluída sem erros.
- Equivalência: nove casos de borda e 10.000 entradas aleatórias aprovados, com semente `123456789`.
- Contador instrumentado: 200 entradas aleatórias pequenas comparadas com V0.
- Validação matemática: contador e função teórica coincidiram para as sete versões nos 12 tamanhos `0, 1, 2, 3, 4, 5, 8, 16, 31, 32, 100 e 1.000` (84 combinações).
- Contagem em `n = 1.000`: V5 = 209.329 primitivas; V6 = 186.779 primitivas.
- Experimento de tempo: `tempos(5).csv` contém 560 registros, cobrindo dois cenários, sete versões, oito tamanhos e cinco repetições por combinação.
- Speedup em `n = 12.000`: 157,67× no cenário decrescente e 155,59× no cenário aleatório.

### Ambiente das medições

- Sistema operacional: Windows 11.
- Java: JDK 27.0.1.1.
- Processador: AMD Ryzen 5 5600 (6 núcleos).
- Memória RAM: 16 GB.
- GPU informada: AMD Radeon RX 6750 XT (não utilizada pelo algoritmo, que executa na CPU).

Os gráficos e as tabelas de medianas foram gerados exclusivamente a partir de `resultados/tempos(5).csv`. O tempo dividido por `f(n)` no cenário aleatório deve ser interpretado como comparação indicativa, pois uma entrada aleatória não necessariamente atinge o pior caso teórico. Os gráficos finais estão em `resultados/graficos/`; as medianas, o speedup e a validação dos dados estão nos arquivos CSV e TXT da pasta `resultados/`.
