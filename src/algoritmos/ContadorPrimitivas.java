package algoritmos;

/**
 * Executa as sete versoes com instrumentacao de primitivas.
 *
 * A instrumentacao reproduz as operacoes do algoritmo e incrementa um contador
 * explicito. As operacoes auxiliares usadas apenas para atualizar o contador
 * nao sao contabilizadas.
 *
 * Convencoes do projeto:
 * - validarEntrada(v) fica fora da contagem;
 * - v.length custa 1 quando aparece explicitamente no algoritmo;
 * - cada acesso de leitura/escrita a vetor custa 1;
 * - atribuicao composta custa 2 (aritmetica + atribuicao);
 * - clone custa 3n pela copia dos elementos, mais chamada, alocacao e atribuicao;
 * - new int[copia.length] custa leitura de length + alocacao + atribuicao;
 * - chamadas e returns seguem a regra do enunciado.
 */
public final class ContadorPrimitivas {
    private ContadorPrimitivas() { }

    public static final class Resultado {
        private final long inversoes;
        private final long primitivas;

        private Resultado(long inversoes, long primitivas) {
            this.inversoes = inversoes;
            this.primitivas = primitivas;
        }

        public long getInversoes() {
            return inversoes;
        }

        public long getPrimitivas() {
            return primitivas;
        }
    }

    private static final class Contador {
        private long valor;

        void somar(long quantidade) {
            valor += quantidade;
        }
    }

    private static void validarEntrada(int[] v) {
        if (v == null) {
            throw new IllegalArgumentException("O vetor nao pode ser nulo.");
        }
    }

    // V0: dois lacos completos, incluindo os pares com i >= j.
    public static Resultado executarV0(int[] v) {
        validarEntrada(v);
        Contador c = new Contador();

        c.somar(1); // leitura v.length
        int n = v.length;
        c.somar(1); // atribuicao n = v.length

        long total = 0;
        c.somar(1); // total = 0
        int i = 0;
        c.somar(1); // i = 0
        while (true) {
            c.somar(1); // teste i < n
            if (i >= n) {
                break;
            }

            int j = 0;
            c.somar(1); // j = 0
            while (true) {
                c.somar(1); // teste j < n
                if (j >= n) {
                    break;
                }

                c.somar(1); // comparacao i < j
                boolean primeiroTeste = i < j;
                c.somar(1); // operador &&
                if (primeiroTeste) {
                    c.somar(3); // duas leituras do vetor + comparacao v[i] > v[j]
                    if (v[i] > v[j]) {
                        total++;
                        c.somar(1); // total++
                    }
                }

                j++;
                c.somar(1); // j++
            }
            i++;
            c.somar(1); // i++
        }

        c.somar(1); // return total
        return new Resultado(total, c.valor);
    }

    // V1: laço triangular iniciado em i + 1.
    public static Resultado executarV1(int[] v) {
        validarEntrada(v);
        Contador c = new Contador();

        c.somar(1); // leitura v.length
        int n = v.length;
        c.somar(1); // atribuicao n = v.length
        long total = 0;
        c.somar(1); // total = 0
        int i = 0;
        c.somar(1); // i = 0

        while (true) {
            c.somar(1); // teste i < n
            if (i >= n) {
                break;
            }

            int j = i + 1;
            c.somar(2); // atribuicao j = i + 1 e operacao aritmetica
            while (true) {
                c.somar(1); // teste j < n
                if (j >= n) {
                    break;
                }

                c.somar(3); // leituras v[i], v[j] e comparacao
                if (v[i] > v[j]) {
                    total++;
                    c.somar(1); // total++
                }
                j++;
                c.somar(1); // j++
            }
            i++;
            c.somar(1); // i++
        }

        c.somar(1); // return total
        return new Resultado(total, c.valor);
    }

    // V2: armazena v[i] uma vez por iteracao externa.
    public static Resultado executarV2(int[] v) {
        validarEntrada(v);
        Contador c = new Contador();

        c.somar(1); // leitura v.length
        int n = v.length;
        c.somar(1); // atribuicao n = v.length
        long total = 0;
        c.somar(1); // total = 0
        int i = 0;
        c.somar(1); // i = 0

        while (true) {
            c.somar(1); // teste i < n
            if (i >= n) {
                break;
            }

            int valorAtual = v[i];
            c.somar(2); // leitura v[i] e atribuicao valorAtual
            int j = i + 1;
            c.somar(2); // atribuicao j = i + 1 e operacao aritmetica
            while (true) {
                c.somar(1); // teste j < n
                if (j >= n) {
                    break;
                }

                c.somar(2); // leitura v[j] e comparacao
                if (valorAtual > v[j]) {
                    total++;
                    c.somar(1); // total++
                }
                j++;
                c.somar(1); // j++
            }
            i++;
            c.somar(1); // i++
        }

        c.somar(1); // return total
        return new Resultado(total, c.valor);
    }

    // V3: calcula limite = n - 1 uma unica vez.
    public static Resultado executarV3(int[] v) {
        validarEntrada(v);
        Contador c = new Contador();

        c.somar(1); // leitura v.length
        int n = v.length;
        c.somar(1); // atribuicao n = v.length
        int limite = n - 1;
        c.somar(2); // subtracao n - 1 e atribuicao limite
        long total = 0;
        c.somar(1); // total = 0
        int i = 0;
        c.somar(1); // i = 0

        while (true) {
            c.somar(1); // teste i < limite
            if (i >= limite) {
                break;
            }

            int valorAtual = v[i];
            c.somar(2); // leitura v[i] e atribuicao valorAtual
            int j = i + 1;
            c.somar(2); // operacao i + 1 e atribuicao j
            while (true) {
                c.somar(1); // teste j < n
                if (j >= n) {
                    break;
                }

                c.somar(2); // leitura v[j] e comparacao
                if (valorAtual > v[j]) {
                    total++;
                    c.somar(1); // total++
                }
                j++;
                c.somar(1); // j++
            }
            i++;
            c.somar(1); // i++
        }

        c.somar(1); // return total
        return new Resultado(total, c.valor);
    }

    // V4: percorre o laço interno de tras para frente e reutiliza limite.
    public static Resultado executarV4(int[] v) {
        validarEntrada(v);
        Contador c = new Contador();

        c.somar(1); // leitura v.length
        int n = v.length;
        c.somar(1); // atribuicao n = v.length
        int limite = n - 1;
        c.somar(2); // subtracao n - 1 e atribuicao limite
        long total = 0;
        c.somar(1); // total = 0
        int i = 0;
        c.somar(1); // i = 0

        while (true) {
            c.somar(1); // teste i < limite
            if (i >= limite) {
                break;
            }

            int valorAtual = v[i];
            c.somar(2); // leitura v[i] e atribuicao valorAtual
            int j = limite;
            c.somar(1); // atribuicao j = limite
            while (true) {
                c.somar(1); // teste j > i
                if (j <= i) {
                    break;
                }

                c.somar(2); // leitura v[j] e comparacao
                if (valorAtual > v[j]) {
                    total++;
                    c.somar(1); // total++
                }
                j--;
                c.somar(1); // j--
            }
            i++;
            c.somar(1); // i++
        }

        c.somar(1); // return total
        return new Resultado(total, c.valor);
    }

    // V5: inclui clone, alocacao do auxiliar, chamada inicial e recursao.
    public static Resultado executarV5(int[] v) {
        validarEntrada(v);
        Contador c = new Contador();
        int n = v.length; // usado para modelar o custo do clone; nao e uma leitura explicita no algoritmo V5

        int[] copia = v.clone();
        c.somar(3L * n + 3); // 3n pela copia, 1 chamada, 1 alocacao, 1 atribuicao

        int tamanhoAuxiliar = copia.length;
        c.somar(3); // leitura copia.length, alocacao do vetor e atribuicao auxiliar
        int[] auxiliar = new int[tamanhoAuxiliar];

        c.somar(4); // length + subtracao no argumento, chamada recursiva e return
        long total = ordenarEContarV5(copia, auxiliar, 0, copia.length - 1, c);
        return new Resultado(total, c.valor);
    }

    private static long ordenarEContarV5(int[] v, int[] aux, int inicio, int fim, Contador c) {
        c.somar(1); // comparacao inicio >= fim
        if (inicio >= fim) {
            c.somar(1); // return 0
            return 0;
        }

        int meio = inicio + (fim - inicio) / 2;
        c.somar(4); // atribuicao de meio + subtracao, divisao e adicao
        long total = 0;
        c.somar(1); // total = 0

        c.somar(1); // chamada recursiva esquerda
        long esquerda = ordenarEContarV5(v, aux, inicio, meio, c);
        c.somar(2); // total += resultado: aritmetica e atribuicao
        total += esquerda;

        c.somar(2); // meio + 1 no argumento e chamada recursiva direita
        long direita = ordenarEContarV5(v, aux, meio + 1, fim, c);
        c.somar(2); // total += resultado: aritmetica e atribuicao
        total += direita;

        c.somar(1); // chamada de intercalarV5
        long cruzadas = intercalarV5(v, aux, inicio, meio, fim, c);
        c.somar(2); // total += resultado: aritmetica e atribuicao
        total += cruzadas;

        c.somar(1); // return total
        return total;
    }

    private static long intercalarV5(int[] v, int[] aux, int inicio, int meio, int fim, Contador c) {
        int i = inicio;
        c.somar(1); // inicializacao i = inicio
        while (true) {
            c.somar(1); // teste i <= fim
            if (i > fim) {
                break;
            }
            aux[i] = v[i];
            c.somar(3); // leitura v[i], escrita aux[i] e atribuicao
            i++;
            c.somar(1); // i++
        }

        i = inicio;
        c.somar(1); // i = inicio
        int j = meio + 1;
        c.somar(2); // j = meio + 1: aritmetica e atribuicao
        int k = inicio;
        c.somar(1); // k = inicio
        long inversoes = 0;
        c.somar(1); // inversoes = 0

        while (true) {
            c.somar(1); // comparacao i <= meio
            boolean esquerdaDisponivel = i <= meio;
            c.somar(1); // operador &&
            if (!esquerdaDisponivel) {
                break;
            }
            c.somar(1); // comparacao j <= fim (avaliada por curto-circuito)
            if (j > fim) {
                break;
            }

            c.somar(3); // leituras aux[i], aux[j] e comparacao
            if (aux[i] <= aux[j]) {
                v[k] = aux[i];
                c.somar(3); // leitura aux[i], escrita v[k], atribuicao
                i++;
                c.somar(1); // i++
                k++;
                c.somar(1); // k++
            } else {
                v[k] = aux[j];
                c.somar(3); // leitura aux[j], escrita v[k], atribuicao
                j++;
                c.somar(1); // j++
                k++;
                c.somar(1); // k++
                inversoes += (meio - i + 1);
                c.somar(4); // duas operacoes aritmeticas + aritmetica e atribuicao de +=
            }
        }

        while (true) {
            c.somar(1); // teste i <= meio
            if (i > meio) {
                break;
            }
            v[k] = aux[i];
            c.somar(3); // leitura aux[i], escrita v[k], atribuicao
            i++;
            c.somar(1); // i++
            k++;
            c.somar(1); // k++
        }

        while (true) {
            c.somar(1); // teste j <= fim
            if (j > fim) {
                break;
            }
            v[k] = aux[j];
            c.somar(3); // leitura aux[j], escrita v[k], atribuicao
            j++;
            c.somar(1); // j++
            k++;
            c.somar(1); // k++
        }

        c.somar(1); // return inversoes
        return inversoes;
    }

    // V6: mesma preparacao publica da V5; o merge copia somente a metade esquerda.
    public static Resultado executarV6(int[] v) {
        validarEntrada(v);
        Contador c = new Contador();
        int n = v.length; // usado para modelar o custo do clone; nao e uma leitura explicita no algoritmo V6

        int[] copia = v.clone();
        c.somar(3L * n + 3); // 3n pela copia, 1 chamada, 1 alocacao, 1 atribuicao

        int tamanhoAuxiliar = copia.length;
        c.somar(3); // leitura copia.length, alocacao do vetor e atribuicao auxiliar
        int[] auxiliar = new int[tamanhoAuxiliar];

        c.somar(4); // length + subtracao no argumento, chamada recursiva e return
        long total = ordenarEContarV6(copia, auxiliar, 0, copia.length - 1, c);
        return new Resultado(total, c.valor);
    }

    private static long ordenarEContarV6(int[] v, int[] aux, int inicio, int fim, Contador c) {
        c.somar(1); // comparacao inicio >= fim
        if (inicio >= fim) {
            c.somar(1); // return 0
            return 0;
        }

        int meio = inicio + (fim - inicio) / 2;
        c.somar(4); // atribuicao de meio + subtracao, divisao e adicao
        long total = 0;
        c.somar(1); // total = 0

        c.somar(1); // chamada recursiva esquerda
        long esquerda = ordenarEContarV6(v, aux, inicio, meio, c);
        c.somar(2); // total += resultado: aritmetica e atribuicao
        total += esquerda;

        c.somar(2); // meio + 1 no argumento e chamada recursiva direita
        long direita = ordenarEContarV6(v, aux, meio + 1, fim, c);
        c.somar(2); // total += resultado: aritmetica e atribuicao
        total += direita;

        c.somar(1); // chamada de intercalarV6
        long cruzadas = intercalarV6(v, aux, inicio, meio, fim, c);
        c.somar(2); // total += resultado: aritmetica e atribuicao
        total += cruzadas;

        c.somar(1); // return total
        return total;
    }

    private static long intercalarV6(int[] v, int[] aux, int inicio, int meio, int fim, Contador c) {
        int tamanhoEsquerda = meio - inicio + 1;
        c.somar(3); // atribuicao, subtracao e adicao

        int i = 0;
        c.somar(1); // i = 0
        while (true) {
            c.somar(1); // teste i < tamanhoEsquerda
            if (i >= tamanhoEsquerda) {
                break;
            }
            int indice = inicio + i;
            c.somar(1); // operacao inicio + i
            int valor = v[indice];
            c.somar(1); // leitura v[inicio + i]
            aux[i] = valor;
            c.somar(2); // escrita aux[i] e atribuicao
            i++;
            c.somar(1); // i++
        }

        i = 0;
        c.somar(1); // i = 0
        int j = meio + 1;
        c.somar(2); // j = meio + 1: aritmetica e atribuicao
        int k = inicio;
        c.somar(1); // k = inicio
        long inversoes = 0;
        c.somar(1); // inversoes = 0

        while (true) {
            c.somar(1); // comparacao i < tamanhoEsquerda
            boolean esquerdaDisponivel = i < tamanhoEsquerda;
            c.somar(1); // operador &&
            if (!esquerdaDisponivel) {
                break;
            }
            c.somar(1); // comparacao j <= fim
            if (j > fim) {
                break;
            }

            c.somar(3); // leituras aux[i], v[j] e comparacao
            if (aux[i] <= v[j]) {
                v[k] = aux[i];
                c.somar(3); // leitura aux[i], escrita v[k], atribuicao
                i++;
                c.somar(1); // i++
                k++;
                c.somar(1); // k++
            } else {
                v[k] = v[j];
                c.somar(3); // leitura v[j], escrita v[k], atribuicao
                j++;
                c.somar(1); // j++
                k++;
                c.somar(1); // k++
                inversoes += (tamanhoEsquerda - i);
                c.somar(3); // subtracao + aritmetica e atribuicao de +=
            }
        }

        while (true) {
            c.somar(1); // teste i < tamanhoEsquerda
            if (i >= tamanhoEsquerda) {
                break;
            }
            v[k] = aux[i];
            c.somar(3); // leitura aux[i], escrita v[k], atribuicao
            i++;
            c.somar(1); // i++
            k++;
            c.somar(1); // k++
        }

        c.somar(1); // return inversoes
        return inversoes;
    }

    // Funcoes teoricas independentes usadas para conferir o contador.
    public static long teoricoV0(int n) {
        return 6L * n * n + 2L * n + 6;
    }

    public static long teoricoV1(int n) {
        return 3L * n * n + 2L * n + 6;
    }

    public static long teoricoV2(int n) {
        return (5L * n * n + 9L * n + 12) / 2;
    }

    public static long teoricoV3(int n) {
        return n == 0 ? 8 : (5L * n * n + 9L * n + 2) / 2;
    }

    public static long teoricoV4(int n) {
        return n == 0 ? 8 : (5L * n * n + 7L * n + 4) / 2;
    }

    public static long teoricoV5(int n) {
        return custoRecursivoV5(n) + 3L * n + 10;
    }

    private static long custoRecursivoV5(int m) {
        if (m <= 1) {
            return 2;
        }
        int esquerda = (m + 1) / 2;
        int direita = m / 2;
        return custoRecursivoV5(esquerda) + custoRecursivoV5(direita)
                + 16L * m + 4L * direita + 25;
    }

    public static long teoricoV6(int n) {
        return custoRecursivoV6(n) + 3L * n + 10;
    }

    private static long custoRecursivoV6(int m) {
        if (m <= 1) {
            return 2;
        }
        int esquerda = (m + 1) / 2;
        int direita = m / 2;
        return custoRecursivoV6(esquerda) + custoRecursivoV6(direita)
                + 6L * esquerda + 11L * m + 3L * direita + 27;
    }
}
