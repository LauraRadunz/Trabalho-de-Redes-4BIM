import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Scanner;

// Pede o Ip e a máscara, chama a calculadora e mostra o resultado. Fica repetindo até o usuário digitar sair ou Ctrl+D.
public class Main {

    public static void main(String[] args) {
        // Garante que os acentos saiam certos no terminal 
        PrintStream out = new PrintStream(System.out, true, StandardCharsets.UTF_8);
        Scanner entrada = new Scanner(System.in, StandardCharsets.UTF_8);

        out.println("=== Calculadora de sub-redes IPv4 ===");
        out.println("(digite 'sair' para encerrar)");

        while (true) {
            out.println();
            out.print("Endereço IPv4 (ex.: 172.16.45.200): ");
            if (!entrada.hasNextLine()) break;        // Ctrl+D / fim da entrada
            String ip = entrada.nextLine().trim();
            if (ip.equalsIgnoreCase("sair")) break;

            out.print("Máscara (ex.: /20 ou 255.255.240.0): ");
            if (!entrada.hasNextLine()) break;
            String mascara = entrada.nextLine().trim();
            if (mascara.equalsIgnoreCase("sair")) break;

            try {
                Map<String, String> r = Calculadora.calcular(ip, mascara);
                out.println();
                // %-27s = alinha o nome à esquerda num espaço de 27 caracteres
                for (Map.Entry<String, String> linha : r.entrySet()) {
                    out.printf("%-27s: %s%n", linha.getKey(), linha.getValue());
                }
            } catch (IllegalArgumentException erro) {
                // entrada inválida: mostra o erro e volta a pedir, sem encerrar o programa
                out.println("Erro: " + erro.getMessage());
            }
        }

        out.println("Encerrado.");
    }
}