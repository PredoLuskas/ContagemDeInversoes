package testes;

import algoritmos.ContadorPrimitivas;
import algoritmos.ContadorPrimitivas.Resultado;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Confere o contador instrumentado com as funcoes teoricas de pior caso. */
public final class ValidacaoContadorPrimitivas {
    private ValidacaoContadorPrimitivas() { }

    public static void main(String[] args) throws IOException {
        int[] tamanhos = {0, 1, 2, 3, 4, 5, 8, 16, 31, 32, 100, 1000};
        Path arquivo = Path.of("resultados", "validacao_primitivas.csv");
        Files.createDirectories(arquivo.getParent());

        try (BufferedWriter writer = Files.newBufferedWriter(arquivo)) {
            writer.write("versao,n,perfil_entrada,inversoes,contador_primitivas,f(n),validacao\n");
            System.out.println("versao,n,inversoes,contador,teorico,status");

            for (int n : tamanhos) {
                int[] decrescente = vetorDecrescente(n);
                validar(writer, "V0", n, "decrescente", ContadorPrimitivas.executarV0(decrescente),
                        ContadorPrimitivas.teoricoV0(n), true);
                validar(writer, "V1", n, "decrescente", ContadorPrimitivas.executarV1(decrescente),
                        ContadorPrimitivas.teoricoV1(n), true);
                validar(writer, "V2", n, "decrescente", ContadorPrimitivas.executarV2(decrescente),
                        ContadorPrimitivas.teoricoV2(n), true);
                validar(writer, "V3", n, "decrescente", ContadorPrimitivas.executarV3(decrescente),
                        ContadorPrimitivas.teoricoV3(n), true);
                validar(writer, "V4", n, "decrescente", ContadorPrimitivas.executarV4(decrescente),
                        ContadorPrimitivas.teoricoV4(n), true);

                int[] piorMerge = vetorPiorCasoMerge(n);
                long esperado = ContadorPrimitivas.executarV0(piorMerge).getInversoes();
                Resultado v5 = ContadorPrimitivas.executarV5(piorMerge);
                Resultado v6 = ContadorPrimitivas.executarV6(piorMerge);
                if (v5.getInversoes() != esperado || v6.getInversoes() != esperado) {
                    throw new AssertionError("Resultado incorreto de V5/V6 para n=" + n);
                }
                validar(writer, "V5", n, "pior_merge", v5,
                        ContadorPrimitivas.teoricoV5(n), false);
                validar(writer, "V6", n, "pior_merge", v6,
                        ContadorPrimitivas.teoricoV6(n), false);
            }
        }
        System.out.println("Todas as contagens instrumentadas coincidiram com as funcoes teoricas.");
        System.out.println("Arquivo gerado: " + arquivo.toAbsolutePath());
    }

    private static void validar(BufferedWriter writer, String versao, int n, String perfil,
                                Resultado resultado, long teorico, boolean exigirVetorDecrescente) throws IOException {
        if (resultado.getPrimitivas() != teorico) {
            throw new AssertionError(versao + " n=" + n + ": contador="
                    + resultado.getPrimitivas() + ", teorico=" + teorico);
        }
        if (exigirVetorDecrescente) {
            long inversoesEsperadas = (long) n * (n - 1) / 2;
            if (resultado.getInversoes() != inversoesEsperadas) {
                throw new AssertionError(versao + " retornou quantidade incorreta para n=" + n);
            }
        }
        System.out.printf("%s,%d,%d,%d,%d,OK%n", versao, n,
                resultado.getInversoes(), resultado.getPrimitivas(), teorico);
        writer.write(String.format(java.util.Locale.ROOT, "%s,%d,%s,%d,%d,%d,OK%n",
                versao, n, perfil, resultado.getInversoes(), resultado.getPrimitivas(), teorico));
    }

    private static int[] vetorDecrescente(int n) {
        int[] vetor = new int[n];
        for (int i = 0; i < n; i++) {
            vetor[i] = n - i;
        }
        return vetor;
    }

    /**
     * Monta recursivamente uma entrada que faz cada merge intercalar m-1 itens
     * antes de deixar um elemento da metade esquerda para a copia final.
     */
    private static int[] vetorPiorCasoMerge(int n) {
        int[] valores = new int[n];
        for (int i = 0; i < n; i++) {
            valores[i] = i;
        }
        return construirPiorCaso(valores);
    }

    private static int[] construirPiorCaso(int[] valoresOrdenados) {
        int m = valoresOrdenados.length;
        if (m <= 1) {
            return valoresOrdenados.clone();
        }

        int tamanhoEsquerda = (m + 1) / 2;
        boolean[] pertenceEsquerda = new boolean[m];
        for (int posicao = 0; posicao <= 2 * tamanhoEsquerda - 4; posicao += 2) {
            pertenceEsquerda[posicao] = true;
        }
        pertenceEsquerda[m - 1] = true;

        List<Integer> esquerda = new ArrayList<>();
        List<Integer> direita = new ArrayList<>();
        for (int i = 0; i < m; i++) {
            if (pertenceEsquerda[i]) {
                esquerda.add(valoresOrdenados[i]);
            } else {
                direita.add(valoresOrdenados[i]);
            }
        }

        int[] entradaEsquerda = construirPiorCaso(toArray(esquerda));
        int[] entradaDireita = construirPiorCaso(toArray(direita));
        int[] resultado = new int[m];
        System.arraycopy(entradaEsquerda, 0, resultado, 0, entradaEsquerda.length);
        System.arraycopy(entradaDireita, 0, resultado, entradaEsquerda.length, entradaDireita.length);
        return resultado;
    }

    private static int[] toArray(List<Integer> valores) {
        int[] resultado = new int[valores.size()];
        for (int i = 0; i < valores.size(); i++) {
            resultado[i] = valores.get(i);
        }
        return resultado;
    }
}
