package testes;

import algoritmos.ContagemInversoes;
import algoritmos.ContadorPrimitivas;
import java.util.Arrays;
import java.util.Random;

/** Testes de equivalencia das versoes V1-V6 em relacao a V0. */
public final class TestesInversoes {
    private TestesInversoes() { }

    public static void main(String[] args) {
        testarCasosDeBorda();
        testarContadorEmCasosPequenos();
        testarEntradasAleatorias(10_000, 123456789L);
        System.out.println("Todos os testes foram aprovados.");
    }


    private static void testarContadorEmCasosPequenos() {
        Random random = new Random(987654321L);
        for (int teste = 0; teste < 200; teste++) {
            int tamanho = random.nextInt(31);
            int[] vetor = new int[tamanho];
            for (int i = 0; i < tamanho; i++) {
                vetor[i] = random.nextInt(101) - 50;
            }
            long esperado = ContagemInversoes.inversoesV0(vetor);
            long[] resultadosInstrumentados = {
                ContadorPrimitivas.executarV0(vetor).getInversoes(),
                ContadorPrimitivas.executarV1(vetor).getInversoes(),
                ContadorPrimitivas.executarV2(vetor).getInversoes(),
                ContadorPrimitivas.executarV3(vetor).getInversoes(),
                ContadorPrimitivas.executarV4(vetor).getInversoes(),
                ContadorPrimitivas.executarV5(vetor).getInversoes(),
                ContadorPrimitivas.executarV6(vetor).getInversoes()
            };
            for (int i = 0; i < resultadosInstrumentados.length; i++) {
                if (resultadosInstrumentados[i] != esperado) {
                    throw new AssertionError("Contador instrumentado V" + i
                            + " retornou resultado divergente para vetor " + Arrays.toString(vetor));
                }
            }
        }
        System.out.println("200 entradas aleatorias pequenas verificadas tambem no contador instrumentado.");
    }

    private static void testarCasosDeBorda() {
        int[][] casos = {
            {},
            {1},
            {5, 3, 4, 1},
            {1, 2, 3, 4},
            {4, 3, 2, 1},
            {5, 5, 5, 5},
            {-3, -1, -5},
            {Integer.MIN_VALUE, 0, Integer.MAX_VALUE},
            {2, 1, 2, 1, 2}
        };

        for (int[] vetor : casos) {
            compararTodas(vetor);
        }
    }

    private static void testarEntradasAleatorias(int quantidade, long semente) {
        Random random = new Random(semente);
        for (int teste = 0; teste < quantidade; teste++) {
            int tamanho = random.nextInt(101); // 0 a 100 elementos
            int[] vetor = new int[tamanho];
            for (int i = 0; i < tamanho; i++) {
                vetor[i] = random.nextInt(201) - 100;
            }
            compararTodas(vetor);
        }
        System.out.println(quantidade + " entradas aleatorias verificadas (semente " + semente + ").");
    }

    private static void compararTodas(int[] vetor) {
        long esperado = ContagemInversoes.inversoesV0(vetor);
        long[] resultados = {
            ContagemInversoes.inversoesV1(vetor),
            ContagemInversoes.inversoesV2(vetor),
            ContagemInversoes.inversoesV3(vetor),
            ContagemInversoes.inversoesV4(vetor),
            ContagemInversoes.inversoesV5(vetor),
            ContagemInversoes.inversoesV6(vetor)
        };

        for (int i = 0; i < resultados.length; i++) {
            if (resultados[i] != esperado) {
                throw new AssertionError(
                    "Divergencia na V" + (i + 1)
                    + " para vetor " + Arrays.toString(vetor)
                    + ": esperado=" + esperado + ", obtido=" + resultados[i]
                );
            }
        }
    }
}
