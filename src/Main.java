import algoritmos.ContagemInversoes;
import java.util.Arrays;

public class Main {
    public static void main(String[] args) {
        int[] vetor = {5, 3, 4, 1};
        System.out.println("Vetor: " + Arrays.toString(vetor));
        System.out.println("V0: " + ContagemInversoes.inversoesV0(vetor));
        System.out.println("V1: " + ContagemInversoes.inversoesV1(vetor));
        System.out.println("V2: " + ContagemInversoes.inversoesV2(vetor));
        System.out.println("V3: " + ContagemInversoes.inversoesV3(vetor));
        System.out.println("V4: " + ContagemInversoes.inversoesV4(vetor));
        System.out.println("V5: " + ContagemInversoes.inversoesV5(vetor));
        System.out.println("V6: " + ContagemInversoes.inversoesV6(vetor));
    }
}
