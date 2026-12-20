package battleship;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Testes de {@link ShotParser} e de {@link ClassicCoordinate}.
 * Cobrem os dois formatos de posição ("A3" e "A 3"), as posições incompletas,
 * o limite de {@code Game.NUMBER_SHOTS} tiros e a validação da contagem.
 */
class ShotParserTest {

	@Test
	@DisplayName("readShots: posições compactas (A1 B2 C3)")
	void posicoesCompactas() {
		List<IPosition> tiros = ShotParser.readShots("A1 B2 C3");
		assertEquals(3, tiros.size());
	}

	@Test
	@DisplayName("readShots: coluna e linha separadas (A 1 B 2 C 3) dão as mesmas posições")
	void colunaELinhaSeparadas() {
		List<IPosition> separadas = ShotParser.readShots("A 1 B 2 C 3");
		List<IPosition> compactas = ShotParser.readShots("A1 B2 C3");
		assertEquals(compactas, separadas);
	}

	@Test
	@DisplayName("readShots: coluna em minúscula é normalizada para maiúscula")
	void colunaMinuscula() {
		assertEquals(ShotParser.readShots("A 1 B 2 C 3"), ShotParser.readShots("a 1 b 2 c 3"));
	}

	@Test
	@DisplayName("readShots: mistura dos dois formatos")
	void formatosMisturados() {
		List<IPosition> tiros = ShotParser.readShots("A 1 B2 C 3");
		assertEquals(ShotParser.readShots("A1 B2 C3"), tiros);
	}

	@Test
	@DisplayName("readShots: lê no máximo NUMBER_SHOTS posições e ignora o resto")
	void ignoraPosicoesAMais() {
		List<IPosition> tiros = ShotParser.readShots("A1 B2 C3 D4 E5");
		assertEquals(Game.NUMBER_SHOTS, tiros.size());
	}

	@Test
	@DisplayName("readShots: texto vazio não produz posições")
	void textoVazio() {
		assertTrue(ShotParser.readShots("").isEmpty());
	}

	@Test
	@DisplayName("readShots: coluna seguida de outra coluna é uma posição incompleta")
	void colunaSemLinhaSeguidaDeOutraPosicao() {
		IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
				() -> ShotParser.readShots("A B2 C3"));
		assertTrue(e.getMessage().contains("'A'"));
	}

	@Test
	@DisplayName("readShots: coluna no fim do texto é uma posição incompleta")
	void colunaSemLinhaNoFim() {
		assertThrows(IllegalArgumentException.class, () -> ShotParser.readShots("A1 B2 C"));
	}

	@Test
	@DisplayName("validateShotCount: aceita exatamente NUMBER_SHOTS posições")
	void contagemCerta() {
		List<IPosition> tiros = ShotParser.readShots("A1 B2 C3");
		assertDoesNotThrow(() -> ShotParser.validateShotCount(tiros));
	}

	@Test
	@DisplayName("validateShotCount: rejeita menos posições do que NUMBER_SHOTS")
	void contagemErrada() {
		List<IPosition> tiros = ShotParser.readShots("A1 B2");
		assertThrows(IllegalArgumentException.class, () -> ShotParser.validateShotCount(tiros));
	}

	@Test
	@DisplayName("ClassicCoordinate: normaliza a coluna e converte para posição")
	void classicCoordinate() {
		ClassicCoordinate c = new ClassicCoordinate('b', 3);
		assertEquals('B', c.column());
		assertEquals(3, c.row());
		assertEquals(ShotParser.readShots("B3").get(0), c.toPosition());
	}
}
