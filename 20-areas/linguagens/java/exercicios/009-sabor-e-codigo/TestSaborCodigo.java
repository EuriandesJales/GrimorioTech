import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class TestSaborCodigo {

    private final InputStream systemInOriginal = System.in;
    private final PrintStream systemOutOriginal = System.out;

    private ByteArrayOutputStream outputStreamCaptor;

    @BeforeEach
    void setUp() {
        // Redireciona System.out para um buffer em memória antes de cada teste
        outputStreamCaptor = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outputStreamCaptor));
    }

    @AfterEach
    void tearDown() {
        // Restaura as streams originais do sistema após a execução de cada teste
        System.setIn(systemInOriginal);
        System.setOut(systemOutOriginal);
    }

    private void fornecerEntradaSimulada(String dados) {
        System.setIn(new ByteArrayInputStream(dados.getBytes()));
    }

    @Test
    @DisplayName("Deve aplicar 12% de desconto para pizza de calabresa se idade < 12")
    void deveCalcularDescontoPizzaInfantil() throws Exception {
        // Fluxo de entrada simulado:
        // 1 (Menu Pizzas) -> 1 (Calabresa R$ 35) -> 10 (Idade < 12)
        String entradasSimuladas = "1\n1\n10\n";
        fornecerEntradaSimulada(entradasSimuladas);

        // Executa o método principal da aplicação
        SaborCodigo.main(new String[]{});

        // 35 * 0.88 = 30.8
        String saidaDoPrograma = outputStreamCaptor.toString();
        assertTrue(saidaDoPrograma.contains("Valor total a ser pago é 30.8"),
                "O cálculo do desconto de 12% na pizza para < 12 anos falhou.");
    }

    @Test
    @DisplayName("Deve aplicar 15% de desconto no prato executivo para idosos (>= 60)")
    void deveCalcularDescontoPratoExecutivoIdoso() throws Exception {
        // Fluxo: 3 (Pratos Executivos) -> 3 (Peixe R$ 35) -> 65 (Idade >= 60)
        String entradasSimuladas = "3\n3\n65\n";
        fornecerEntradaSimulada(entradasSimuladas);

        SaborCodigo.main(new String[]{});

        // 35 * 0.85 = 29.75
        String saidaDoPrograma = outputStreamCaptor.toString();
        assertTrue(saidaDoPrograma.contains("Valor total a ser pago é 29.75"),
                "O cálculo do desconto de 15% para idosos falhou.");
    }
}