package battleship;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Testes de {@link Main} e de {@link CheckstyleTest129373}, as duas classes
 * do package battleship que ainda não eram executadas por nenhum teste.
 */
class MainTest {

	private static String capturar(Runnable acao, String entrada) {
		InputStream inOriginal = System.in;
		PrintStream outOriginal = System.out;
		ByteArrayOutputStream saida = new ByteArrayOutputStream();
		try {
			System.setIn(new ByteArrayInputStream(entrada.getBytes(StandardCharsets.UTF_8)));
			System.setOut(new PrintStream(saida, true, StandardCharsets.UTF_8));
			acao.run();
		} finally {
			System.setIn(inOriginal);
			System.setOut(outOriginal);
		}
		return saida.toString(StandardCharsets.UTF_8);
	}

	@Test
	@DisplayName("main: mostra o título, abre o menu e termina com 'desisto'")
	void mainTerminaComDesisto() {
		String out = capturar(() -> Main.main(new String[0]), "desisto\n");
		assertTrue(out.contains("***  Battleship  ***"));
		assertTrue(out.contains("Bons ventos!"));
	}

	@Test
	@DisplayName("CheckstyleTest129373: o método escreve a mensagem de teste")
	void checkstyleTest() {
		String out = capturar(() -> new CheckstyleTest129373().metodoComNomeErrado(), "");
		assertTrue(out.contains("Teste Checkstyle"));
	}
}
