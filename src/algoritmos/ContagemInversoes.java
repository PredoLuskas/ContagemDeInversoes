package algoritmos;

/**
 * Implementacoes do projeto de Contagem de Inversoes.
 * Todas as versoes recebem o mesmo vetor e devolvem a quantidade de pares
 * (i, j) tais que i < j e v[i] > v[j].
 *
 * Observacao: os metodos nao alteram o vetor nas versoes V0-V4.
 * V5 e V6 tambem preservam o vetor original, pois trabalham sobre uma copia.
 */
public final class ContagemInversoes {
    private ContagemInversoes() { }

    private static void validarEntrada(int[] v) {
        if (v == null) {
            throw new IllegalArgumentException("O vetor nao pode ser nulo.");
        }
    }

    // V0 - Codigo original fornecido pelo professor.
    public static long inversoesV0(int[] v) {
        validarEntrada(v);
        int n = v.length;
        long total = 0;

        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                if (i < j && v[i] > v[j]) {
                    total++;
                }
            }
        }
        return total;
    }

    // V1 - O segundo laco comeca em i + 1; elimina pares invalidos.
    public static long inversoesV1(int[] v) {
        validarEntrada(v);
        int n = v.length;
        long total = 0;

        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {
                if (v[i] > v[j]) {
                    total++;
                }
            }
        }
        return total;
    }

    // V2 - Armazena v[i] uma vez por iteracao externa.
    public static long inversoesV2(int[] v) {
        validarEntrada(v);
        int n = v.length;
        long total = 0;

        for (int i = 0; i < n; i++) {
            int valorAtual = v[i];
            for (int j = i + 1; j < n; j++) {
                if (valorAtual > v[j]) {
                    total++;
                }
            }
        }
        return total;
    }

    // V3 - Precalcula o limite externo e elimina a ultima iteracao vazia.
    // A expressao n - 1 e calculada apenas uma vez, nao a cada teste do for.
    public static long inversoesV3(int[] v) {
        validarEntrada(v);
        int n = v.length;
        int limite = n - 1;
        long total = 0;

        for (int i = 0; i < limite; i++) {
            int valorAtual = v[i];
            for (int j = i + 1; j < n; j++) {
                if (valorAtual > v[j]) {
                    total++;
                }
            }
        }
        return total;
    }

    // V4 - Percorre o laco interno de tras para frente.
    // Reutiliza o limite calculado e evita a operacao i + 1 em cada linha.
    public static long inversoesV4(int[] v) {
        validarEntrada(v);
        int n = v.length;
        int limite = n - 1;
        long total = 0;

        for (int i = 0; i < limite; i++) {
            int valorAtual = v[i];
            for (int j = limite; j > i; j--) {
                if (valorAtual > v[j]) {
                    total++;
                }
            }
        }
        return total;
    }

    // V5 - Merge Sort tradicional: usa um vetor auxiliar e copia as duas metades.
    public static long inversoesV5(int[] v) {
        validarEntrada(v);
        int[] copia = v.clone();
        int[] auxiliar = new int[copia.length];
        return ordenarEContarV5(copia, auxiliar, 0, copia.length - 1);
    }

    private static long ordenarEContarV5(int[] v, int[] aux, int inicio, int fim) {
        if (inicio >= fim) {
            return 0;
        }

        int meio = inicio + (fim - inicio) / 2;
        long total = 0;
        total += ordenarEContarV5(v, aux, inicio, meio);
        total += ordenarEContarV5(v, aux, meio + 1, fim);
        total += intercalarV5(v, aux, inicio, meio, fim);
        return total;
    }

    private static long intercalarV5(int[] v, int[] aux, int inicio, int meio, int fim) {
        for (int i = inicio; i <= fim; i++) {
            aux[i] = v[i];
        }

        int i = inicio;
        int j = meio + 1;
        int k = inicio;
        long inversoes = 0;

        while (i <= meio && j <= fim) {
            if (aux[i] <= aux[j]) {
                v[k++] = aux[i++];
            } else {
                v[k++] = aux[j++];
                inversoes += (meio - i + 1);
            }
        }

        while (i <= meio) {
            v[k++] = aux[i++];
        }
        while (j <= fim) {
            v[k++] = aux[j++];
        }
        return inversoes;
    }

    // V6 - Merge Sort otimizado: copia somente a metade esquerda para o buffer.
    // A metade direita permanece no vetor; os elementos restantes dela ja estao
    // na posicao correta quando a metade esquerda se esgota.
    public static long inversoesV6(int[] v) {
        validarEntrada(v);
        int[] copia = v.clone();
        int[] auxiliar = new int[copia.length];
        return ordenarEContarV6(copia, auxiliar, 0, copia.length - 1);
    }

    private static long ordenarEContarV6(int[] v, int[] aux, int inicio, int fim) {
        if (inicio >= fim) {
            return 0;
        }

        int meio = inicio + (fim - inicio) / 2;
        long total = 0;
        total += ordenarEContarV6(v, aux, inicio, meio);
        total += ordenarEContarV6(v, aux, meio + 1, fim);
        total += intercalarV6(v, aux, inicio, meio, fim);
        return total;
    }

    private static long intercalarV6(int[] v, int[] aux, int inicio, int meio, int fim) {
        int tamanhoEsquerda = meio - inicio + 1;
        for (int i = 0; i < tamanhoEsquerda; i++) {
            aux[i] = v[inicio + i];
        }

        int i = 0;
        int j = meio + 1;
        int k = inicio;
        long inversoes = 0;

        while (i < tamanhoEsquerda && j <= fim) {
            if (aux[i] <= v[j]) {
                v[k++] = aux[i++];
            } else {
                v[k++] = v[j++];
                inversoes += (tamanhoEsquerda - i);
            }
        }

        while (i < tamanhoEsquerda) {
            v[k++] = aux[i++];
        }
        return inversoes;
    }
}
