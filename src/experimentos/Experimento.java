package experimentos;

import algoritmos.ContagemInversoes;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Locale;
import java.util.Random;

/**
 * Mede o tempo mediano das versoes V0 a V6 em dois cenarios:
 * vetor estritamente decrescente e vetor aleatorio reproduzivel.
 * A geracao das entradas e a copia-base para cada chamada ficam fora do cronometro.
 */
public final class Experimento {
    private static final int REPETICOES = 5;
    private static final int AQUECIMENTOS = 10;
    private static final int[] TAMANHOS = {100, 250, 500, 1000, 2000, 4000, 8000, 12000};
    private static final long SEMENTE_ALEATORIA = 20261201L;
    private static final int VALOR_MINIMO = -1_000_000;
    private static final int VALOR_MAXIMO = 1_000_000;

    private Experimento() { }

    public static void main(String[] args) throws IOException {
        Path arquivo = Path.of("resultados", "tempos.csv");
        Files.createDirectories(arquivo.getParent());

        try (BufferedWriter writer = Files.newBufferedWriter(arquivo)) {
            writer.write("cenario,versao,n,repeticao,tempo_ns,inversoes\n");

            for (int n : TAMANHOS) {
                int[] decrescente = gerarVetorDecrescente(n);
                executarCenario(writer, "decrescente", n, decrescente);

                int[] aleatorio = gerarVetorAleatorio(n, SEMENTE_ALEATORIA + n);
                executarCenario(writer, "aleatorio", n, aleatorio);
            }
        }

        System.out.println("Experimento concluido. Arquivo: " + arquivo.toAbsolutePath());
        System.out.println("Cenarios: decrescente e aleatorio.");
        System.out.printf(Locale.US, "Configuracao: %d aquecimentos, %d repeticoes, semente %d.%n",
                AQUECIMENTOS, REPETICOES, SEMENTE_ALEATORIA);
        System.out.println("A V0 pode levar mais tempo nos maiores tamanhos.");
    }

    @FunctionalInterface
    private interface Algoritmo {
        long executar(int[] vetor);
    }

    private static void executarCenario(BufferedWriter writer, String cenario,
                                        int n, int[] entrada) throws IOException {
        executarTamanho(writer, cenario, "V0", entrada, ContagemInversoes::inversoesV0);
        executarTamanho(writer, cenario, "V1", entrada, ContagemInversoes::inversoesV1);
        executarTamanho(writer, cenario, "V2", entrada, ContagemInversoes::inversoesV2);
        executarTamanho(writer, cenario, "V3", entrada, ContagemInversoes::inversoesV3);
        executarTamanho(writer, cenario, "V4", entrada, ContagemInversoes::inversoesV4);
        executarTamanho(writer, cenario, "V5", entrada, ContagemInversoes::inversoesV5);
        executarTamanho(writer, cenario, "V6", entrada, ContagemInversoes::inversoesV6);
    }

    private static void executarTamanho(BufferedWriter writer, String cenario,
                                        String versao, int[] entrada,
                                        Algoritmo algoritmo) throws IOException {
        // Aquecimento da JVM; os resultados destas chamadas sao descartados.
        for (int i = 0; i < AQUECIMENTOS; i++) {
            algoritmo.executar(entrada.clone());
        }

        long[] tempos = new long[REPETICOES];
        long resultado = -1;

        for (int repeticao = 0; repeticao < REPETICOES; repeticao++) {
            int[] copia = entrada.clone(); // Preparacao fora da regiao cronometrada.
            long inicio = System.nanoTime();
            resultado = algoritmo.executar(copia);
            long fim = System.nanoTime();
            tempos[repeticao] = fim - inicio;
        }

        long mediana = mediana(tempos);
        for (int repeticao = 0; repeticao < REPETICOES; repeticao++) {
            writer.write(String.format(Locale.US, "%s,%s,%d,%d,%d,%d%n",
                    cenario, versao, entrada.length, repeticao + 1,
                    tempos[repeticao], resultado));
        }

        System.out.printf(Locale.US, "%s | %s | n=%d | mediana=%d ns%n",
                cenario, versao, entrada.length, mediana);
    }

    private static long mediana(long[] valores) {
        long[] copia = valores.clone();
        Arrays.sort(copia);
        return copia[copia.length / 2];
    }

    private static int[] gerarVetorDecrescente(int n) {
        int[] vetor = new int[n];
        for (int i = 0; i < n; i++) {
            vetor[i] = n - i;
        }
        return vetor;
    }

    private static int[] gerarVetorAleatorio(int n, long semente) {
        int[] vetor = new int[n];
        Random random = new Random(semente);
        int amplitude = VALOR_MAXIMO - VALOR_MINIMO + 1;
        for (int i = 0; i < n; i++) {
            vetor[i] = random.nextInt(amplitude) + VALOR_MINIMO;
        }
        return vetor;
    }
}
