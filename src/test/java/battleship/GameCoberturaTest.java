package battleship;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Testes adicionais de {@link Game} para cobrir os ramos que faltavam:
 * a rajada aleatória com menos candidatos do que NUMBER_SHOTS, o assert de
 * fireSingleShot e todos os resultados possíveis de um tiro.
 * (Os "assert" contam como ramos; o caso em que falham é coberto porque o
 * Maven corre os testes com as asserções ligadas.)
 */
class GameCoberturaTest {

	@Test
	@DisplayName("randomEnemyFire: com uma só posição livre, repete esse tiro até completar a rajada")
	void rajadaAleatoriaComUmaSoPosicaoLivre() {
		Game jogo = new Game(new Fleet());

		IPosition livre = new Position(Game.BOARD_SIZE - 1, Game.BOARD_SIZE - 1);
		List<IPosition> ocupadas = new ArrayList<>();
		for (int r = 0; r < Game.BOARD_SIZE; r++)
			for (int c = 0; c < Game.BOARD_SIZE; c++) {
				IPosition p = new Position(r, c);
				if (!p.equals(livre))
					ocupadas.add(p);
			}
		jogo.getAlienMoves().add(new Move(1, ocupadas, List.of()));

		String json = jogo.randomEnemyFire();

		assertNotNull(json);
		List<IPosition> tiros = jogo.getAlienMoves().get(1).getShots();
		assertEquals(Game.NUMBER_SHOTS, tiros.size());
		for (IPosition tiro : tiros)
			assertEquals(livre, tiro);
	}

	@Test
	@DisplayName("fireSingleShot: rejeita uma posição null")
	void tiroNull() {
		Game jogo = new Game(new Fleet());
		assertThrows(AssertionError.class, () -> jogo.fireSingleShot(null, false));
	}

	@Test
	@DisplayName("fireSingleShot: tiro fora do tabuleiro é inválido")
	void tiroExterior() {
		Game jogo = new Game(new Fleet());
		IGame.ShotResult r = jogo.fireSingleShot(new Position(Game.BOARD_SIZE, 0), false);
		assertFalse(r.valid());
		assertEquals(1, jogo.getInvalidShots());
	}

	@Test
	@DisplayName("fireSingleShot: tiro repetido na mesma rajada")
	void tiroRepetidoNaMesmaRajada() {
		Game jogo = new Game(new Fleet());
		IGame.ShotResult r = jogo.fireSingleShot(new Position(0, 0), true);
		assertTrue(r.repeated());
		assertEquals(1, jogo.getRepeatedShots());
	}

	@Test
	@DisplayName("fireSingleShot: tiro repetido de uma jogada anterior")
	void tiroRepetidoDeJogadaAnterior() {
		Game jogo = new Game(new Fleet());
		IPosition p = new Position(5, 5);
		jogo.fireShots(List.of(p, new Position(6, 6), new Position(7, 7)));

		IGame.ShotResult r = jogo.fireSingleShot(p, false);
		assertTrue(r.repeated());
	}

	@Test
	@DisplayName("fireSingleShot: tiro na água")
	void tiroNaAgua() {
		Game jogo = new Game(new Fleet());
		IGame.ShotResult r = jogo.fireSingleShot(new Position(0, 0), false);
		assertTrue(r.valid());
		assertFalse(r.repeated());
		assertNull(r.ship());
		assertEquals(0, jogo.getHits());
	}

	@Test
	@DisplayName("fireSingleShot: acerto que não afunda e acerto que afunda")
	void acertos() {
		Fleet frota = new Fleet();
		IShip fragata = new Frigate(Compass.EAST, new Position(0, 0));
		IShip barca = new Barge(Compass.NORTH, new Position(5, 5));
		assertTrue(frota.addShip(fragata));
		assertTrue(frota.addShip(barca));
		Game jogo = new Game(frota);

		IGame.ShotResult naFragata = jogo.fireSingleShot(fragata.getPositions().get(0), false);
		assertEquals(fragata, naFragata.ship());
		assertTrue(fragata.stillFloating());

		IGame.ShotResult naBarca = jogo.fireSingleShot(new Position(5, 5), false);
		assertEquals(barca, naBarca.ship());
		assertFalse(barca.stillFloating());

		assertEquals(2, jogo.getHits());
		assertEquals(1, jogo.getSunkShips());
		assertEquals(1, jogo.getRemainingShips());
	}

	@Test
	@DisplayName("fireShots: rejeita uma rajada com um número de tiros diferente de NUMBER_SHOTS")
	void rajadaComTirosAMenos() {
		Game jogo = new Game(new Fleet());
		assertThrows(IllegalArgumentException.class,
				() -> jogo.fireShots(List.of(new Position(0, 0))));
	}
}
