import java.util.LinkedHashMap;
import java.util.Map;

// Cálculos da sub-rede, todos feitos com operações sobre os bits
// Em Java o int já tem exatamente 32 bits, o mesmo tamanho de um endereço IPv4
// Como o int tem sinal (pode ser negativo), usamos >>> (deslocamento sem sinal) em vez de >>
public class Calculadora {

    // ---------------------------------------------------------------
    // Conversões
    // ---------------------------------------------------------------

    // Converte "192.168.1.10" em um int de 32 bits
    // Lança erro se o formato for inválido
    static int ipParaInteiro(String texto) {
        // o -1 faz o split manter partes vazias (ex.: "192.168.1." vira 4 partes, a última vazia)
        String[] partes = texto.trim().split("\\.", -1);
        if (partes.length != 4) {
            throw new IllegalArgumentException("Endereço inválido '" + texto
                    + "': precisa ter 4 octetos (ex.: 192.168.1.10).");
        }

        int numero = 0;
        for (String parte : partes) {
            // só aceita de 1 a 3 dígitos (evita "", "abc", "-5" e números enormes)
            if (!parte.matches("\\d{1,3}")) {
                throw new IllegalArgumentException("Endereço inválido '" + texto
                        + "': '" + parte + "' não é um octeto válido.");
            }
            int octeto = Integer.parseInt(parte);
            if (octeto > 255) {
                throw new IllegalArgumentException("Endereço inválido '" + texto
                        + "': octeto " + octeto + " fora do intervalo de 0 a 255.");
            }
            numero = (numero << 8) | octeto; // empurra 8 bits pra esquerda e encaixa o octeto
        }
        return numero;
    }

    // Converte um int de 32 bits de volta para "192.168.1.10"
    // Desloca cada octeto para o final e pega só os 8 bits de baixo com & 0xFF
    static String inteiroParaIp(int numero) {
        return ((numero >>> 24) & 0xFF) + "."
                + ((numero >>> 16) & 0xFF) + "."
                + ((numero >>> 8) & 0xFF) + "."
                + (numero & 0xFF);
    }

    // Converte para binário separado por pontos: 11000000.10101000.00000001.00001010
    static String inteiroParaBinario(int numero) {
        StringBuilder sb = new StringBuilder();
        for (int deslocamento = 24; deslocamento >= 0; deslocamento -= 8) {
            int octeto = (numero >>> deslocamento) & 0xFF;
            // toBinaryString não coloca zeros à esquerda, então completa até 8 dígitos
            String bits = String.format("%8s", Integer.toBinaryString(octeto)).replace(' ', '0');
            sb.append(bits);
            if (deslocamento > 0) sb.append('.');
        }
        return sb.toString();
    }

    // ---------------------------------------------------------------
    // Máscara
    // ---------------------------------------------------------------

    // Prefixo /20 vira 20 bits 1 seguidos de 12 bits 0
    // -1 em binário são 32 bits 1; deslocar para a esquerda empurra zeros pela direita
    static int prefixoParaMascara(int prefixo) {
        // Em Java, deslocar um int por 32 não dá zero (o deslocamento é feito módulo 32,
        // então "<< 32" vira "<< 0"), por isso o /0 é tratado à parte
        if (prefixo == 0) return 0;
        return -1 << (32 - prefixo);
    }

    // Conta quantos bits 1 a máscara tem (isso é o prefixo)
    // O Java tem Integer.bitCount, mas a contagem foi feita na mão
    static int mascaraParaPrefixo(int mascara) {
        int prefixo = 0;
        for (int posicao = 0; posicao < 32; posicao++) {
            if (((mascara >>> posicao) & 1) == 1) prefixo++;
        }
        return prefixo;
    }

    // Uma máscara válida é 1s seguidos de 0s (111...1000...0)
    // Invertendo, sobra 000...0111...1; somando 1, vira uma potência de 2 (000...1000...0)
    // Esses dois não têm bit 1 em comum, então o AND dá zero
    // Se tivesse um 1 "sozinho" no meio da máscara, o AND não daria zero
    static boolean mascaraEValida(int mascara) {
        int invertida = ~mascara;
        return (invertida & (invertida + 1)) == 0;
    }

    // Aceita "/20", "20" ou "255.255.240.0"
    // Devolve {mascara, prefixo}, porque o Java não devolve dois valores de uma vez
    static int[] lerMascara(String texto) {
        texto = texto.trim();

        // Notação de prefixo
        if (texto.startsWith("/") || texto.matches("\\d+")) {
            String numero = texto.startsWith("/") ? texto.substring(1) : texto;
            if (!numero.matches("\\d{1,2}")) {
                throw new IllegalArgumentException("Prefixo inválido '" + texto + "'.");
            }
            int prefixo = Integer.parseInt(numero);
            if (prefixo > 32) {
                throw new IllegalArgumentException("Prefixo /" + prefixo + " fora do intervalo de 0 a 32.");
            }
            return new int[]{prefixoParaMascara(prefixo), prefixo};
        }

        // Notação decimal pontuada
        int mascara = ipParaInteiro(texto);
        if (!mascaraEValida(mascara)) {
            throw new IllegalArgumentException("Máscara inválida '" + texto
                    + "': os bits 1 precisam ser contíguos.");
        }
        return new int[]{mascara, mascaraParaPrefixo(mascara)};
    }

    // ---------------------------------------------------------------
    // Cálculo principal
    // ---------------------------------------------------------------

    // Faz o cálculo e devolve os 8 itens pedidos, na ordem em que aparecem na tela
    static Map<String, String> calcular(String ipTexto, String mascaraTexto) {
        int ip = ipParaInteiro(ipTexto);
        int[] m = lerMascara(mascaraTexto);
        int mascara = m[0];
        int prefixo = m[1];

        int rede = ip & mascara;          // zera os bits de host
        int broadcast = rede | ~mascara;  // liga todos os bits de host
        int bitsDeHost = 32 - prefixo;

        // LinkedHashMap mantém a ordem de inserção dos resultados
        Map<String, String> r = new LinkedHashMap<>();
        r.put("Endereço IP (binário)", inteiroParaBinario(ip));
        r.put("Máscara (prefixo)", "/" + prefixo);
        r.put("Máscara (decimal)", inteiroParaIp(mascara));
        r.put("Máscara (binário)", inteiroParaBinario(mascara));

        if (prefixo == 32) {
            // Host único: não existe rede nem broadcast
            r.put("Endereço da rede", "não há");
            r.put("Endereço de broadcast", "não há");
            r.put("Quantidade de hosts", "1");
            r.put("Faixa de hosts", inteiroParaIp(ip));
        } else if (prefixo == 31) {
            // Ponto a ponto (RFC 3021): os 2 endereços são hosts, sem rede nem broadcast
            r.put("Endereço da rede", "não há");
            r.put("Endereço de broadcast", "não há");
            r.put("Quantidade de hosts", "2");
            r.put("Faixa de hosts", inteiroParaIp(rede) + " a " + inteiroParaIp(broadcast));
        } else {
            // 2^bitsDeHost endereços, menos rede e broadcast
            // Usa long porque no /0 dá 4294967294, que não cabe num int
            long hosts = (1L << bitsDeHost) - 2;
            r.put("Endereço da rede", inteiroParaIp(rede));
            r.put("Endereço de broadcast", inteiroParaIp(broadcast));
            r.put("Quantidade de hosts", String.valueOf(hosts));
            r.put("Faixa de hosts", inteiroParaIp(rede + 1) + " a " + inteiroParaIp(broadcast - 1));
        }
        return r;
    }
}