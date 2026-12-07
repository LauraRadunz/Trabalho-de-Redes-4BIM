# Calculadora de sub-redes IPv4

Trabalho T4 – Redes de Computadores.

**Alunas:** Laura Radünz Pedro, Emanuella Bedim Zaniolo e Julia Miranda Lima

Aplicação de terminal em Java que recebe um endereço IPv4 e a máscara de rede
(em prefixo, como `/20`, ou em decimal pontuado, como `255.255.240.0`) e mostra
as informações da rede. Todos os cálculos são feitos com operações sobre bits,
sem bibliotecas prontas de rede.

## Executar a partir do Docker Hub

```bash
docker pull laurocas/calculadora-subredes:latest
docker run -it laurocas/calculadora-subredes:latest
```

O `-it` é necessário para poder digitar no terminal. Digite `sair` para encerrar.

## Gerar a imagem a partir do código-fonte

```bash
docker build -t laurocas/calculadora-subredes:latest .
docker run -it laurocas/calculadora-subredes:latest
```

Para publicar no Docker Hub:

```bash
docker login
docker push laurocas/calculadora-subredes:latest
```

## Executar sem Docker (JDK 17 ou superior)

```bash
javac -encoding UTF-8 -d out src/*.java
java -cp out Main
```

## Exemplo de uso

```
Endereço IPv4 (ex.: 172.16.45.200): 172.16.45.200
Máscara (ex.: /20 ou 255.255.240.0): /20

Endereço IP (binário)      : 10101100.00010000.00101101.11001000
Máscara (prefixo)          : /20
Máscara (decimal)          : 255.255.240.0
Máscara (binário)          : 11111111.11111111.11110000.00000000
Endereço da rede           : 172.16.32.0
Endereço de broadcast      : 172.16.47.255
Quantidade de hosts        : 4094
Faixa de hosts             : 172.16.32.1 a 172.16.47.254
```

## Organização

```
src/
  Calculadora.java   cálculos (conversões, máscara, rede, broadcast, hosts)
  Main.java          leitura das entradas no terminal e exibição do resultado
Dockerfile           compila (JDK) e executa (JRE) a aplicação
```

## Como os cálculos funcionam

- **IP e máscara viram um inteiro de 32 bits:** cada octeto é encaixado com `(numero << 8) | octeto`.
- **Prefixo para máscara:** `-1 << (32 - prefixo)` gera `prefixo` bits 1 seguidos de zeros. O `/0` é tratado à parte, porque em Java um deslocamento de 32 posições não zera o número.
- **Máscara para prefixo:** conta quantos bits 1 a máscara tem.
- **Validação da máscara:** invertendo a máscara, sobra `000…0111…1`; somando 1, vira uma potência de 2. Se `invertida & (invertida + 1)` der 0, os bits 1 são contíguos.
- **Endereço de rede:** `ip & mascara` (zera os bits de host).
- **Broadcast:** `rede | ~mascara` (liga todos os bits de host).
- **Hosts:** `2^(32 - prefixo) - 2`, calculado como `(1L << bits) - 2`.
- **Exceções (RFC 3021):** `/31` tem 2 hosts e `/32` tem 1 host, sem endereço de rede nem de broadcast.

## Entradas inválidas

A aplicação mostra uma mensagem de erro e continua pedindo dados, sem encerrar. Por exemplo:
`300.10.0.1` (octeto acima de 255), `192.168.1` (faltando octeto), `/33` (prefixo fora de 0 a 32)
e `255.0.255.0` (bits 1 não contíguos).

## Casos de teste

| Endereço | Máscara | Prefixo | Rede | Broadcast | Hosts | Faixa |
|---|---|---|---|---|---|---|
| 192.168.1.10 | 255.255.255.0 | /24 | 192.168.1.0 | 192.168.1.255 | 254 | 192.168.1.1 a 192.168.1.254 |
| 10.20.30.40 | 255.0.0.0 | /8 | 10.0.0.0 | 10.255.255.255 | 16777214 | 10.0.0.1 a 10.255.255.254 |
| 200.135.80.130 | 255.255.255.224 | /27 | 200.135.80.128 | 200.135.80.159 | 30 | 200.135.80.129 a 200.135.80.158 |
| 172.31.5.9 | 255.255.254.0 | /23 | 172.31.4.0 | 172.31.5.255 | 510 | 172.31.4.1 a 172.31.5.254 |
| 192.168.100.5 | 255.255.255.254 | /31 | não há | não há | 2 | 192.168.100.4 a 192.168.100.5 |
| 8.8.8.8 | 255.255.255.255 | /32 | não há | não há | 1 | 8.8.8.8 |