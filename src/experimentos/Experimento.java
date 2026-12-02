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
 * Executa o experimento de tempo para V0 a V6 em vetores decrescentes e
 * aleatorios. A entrada e preparada fora da regiao cronometrada.
 */
public final class Experimento {
    private static final int REPETICOES = 5;
    private static final int AQUECIMENTOS = 10;
    private static final int[] TAMANHOS = {100, 250, 500, 1000, 2000, 4000, 8000, 12000};
    private static final long SEMENTE = 20261201L;

    private Experimento() { }

    public static void main(String[] args) throws IOException {
        Path arquivo = Path.of("resultados", "tempos.csv");
        Files.createDirectories(arquivo.getParent());
        Random gerador = new Random(SEMENTE);

        try (BufferedWriter writer = Files.newBufferedWriter(arquivo)) {
            writer.write("cenario,versao,n,repeticao,tempo_ns,inversoes\n");

            for (int n : TAMANHOS) {
                int[] decrescente = gerarVetorDecrescente(n);
                int[] aleatorio = gerarVetorAleatorio(n, gerador);

                executarCenario(writer, "decrescente", decrescente);
                executarCenario(writer, "aleatorio", aleatorio);
            }
        }

        System.out.println("Experimento concluido. Arquivo: " + arquivo.toAbsolutePath());
        System.out.println("Aquecimentos por versao/cenario/tamanho: " + AQUECIMENTOS);
        System.out.println("Repeticoes medidas: " + REPETICOES);
    }

    @FunctionalInterface
    private interface Algoritmo {
        long executar(int[] vetor);
    }

    private static final class Versao {
        private final String nome;
        private final Algoritmo algoritmo;

        private Versao(String nome, Algoritmo algoritmo) {
            this.nome = nome;
            this.algoritmo = algoritmo;
        }
    }

    private static Versao[] versoes() {
        return new Versao[] {
            new Versao("V0", ContagemInversoes::inversoesV0),
            new Versao("V1", ContagemInversoes::inversoesV1),
            new Versao("V2", ContagemInversoes::inversoesV2),
            new Versao("V3", ContagemInversoes::inversoesV3),
            new Versao("V4", ContagemInversoes::inversoesV4),
            new Versao("V5", ContagemInversoes::inversoesV5),
            new Versao("V6", ContagemInversoes::inversoesV6)
        };
    }

    private static void executarCenario(BufferedWriter writer, String cenario,
                                        int[] entrada) throws IOException {
        for (Versao versao : versoes()) {
            // Aquecimento da JVM. A entrada e copiada fora de qualquer cronometro.
            for (int i = 0; i < AQUECIMENTOS; i++) {
                versao.algoritmo.executar(entrada.clone());
            }

            long[] tempos = new long[REPETICOES];
            long[] resultados = new long[REPETICOES];

            for (int repeticao = 0; repeticao < REPETICOES; repeticao++) {
                int[] copia = entrada.clone();
                long inicio = System.nanoTime();
                resultados[repeticao] = versao.algoritmo.executar(copia);
                long fim = System.nanoTime();
                tempos[repeticao] = fim - inicio;
            }

            for (int repeticao = 0; repeticao < REPETICOES; repeticao++) {
                if (resultados[repeticao] != resultados[0]) {
                    throw new IllegalStateException("Resultado divergente em " + versao.nome
                            + ", cenario=" + cenario + ", n=" + entrada.length);
                }
                writer.write(String.format(Locale.US, "%s,%s,%d,%d,%d,%d%n",
                        cenario, versao.nome, entrada.length, repeticao + 1,
                        tempos[repeticao], resultados[repeticao]));
            }

            System.out.printf(Locale.US, "%s %s n=%d mediana=%d ns%n",
                    cenario, versao.nome, entrada.length, mediana(tempos));
        }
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

    private static int[] gerarVetorAleatorio(int n, Random gerador) {
        int[] vetor = new int[n];
        for (int i = 0; i < n; i++) {
            vetor[i] = gerador.nextInt(2_000_001) - 1_000_000;
        }
        return vetor;
    }
}
