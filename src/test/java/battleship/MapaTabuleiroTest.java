package battleship;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Testes de {@link MapaTabuleiro} (e do método {@link Game#construir(IGame, boolean)},
 * que lhe delega o trabalho).
 */
class MapaTabuleiroTest {

	@Test
	@DisplayName("tabuleiro próprio: mostra os navios e os tiros do adversário")
	void tabuleiroProprio() {
		IFleet frota = Fleet.createRandom();
		Game jogo = new Game(frota);

		IShip navio = frota.getShips().get(0);
		IPosition posNavio = navio.getPositions().get(0);
		IPosition agua = primeiraPosicaoSemNavio(frota);

		List<IPosition> tiros = List.of(posNavio, agua, agua);
		List<IGame.ShotResult> resultados = List.of(
				IGame.ShotResult.hit(navio),
				IGame.ShotResult.miss(),
				IGame.ShotResult.repeatedShot());
		jogo.getAlienMoves().add(new Move(1, tiros, resultados));

		char[][] mapa = Game.construir(jogo, true);

		assertEquals(Game.BOARD_SIZE, mapa.length);
		assertEquals('X', mapa[posNavio.getRow()][posNavio.getColumn()]);
		assertEquals('o', mapa[agua.getRow()][agua.getColumn()]);

		// as restantes posições do navio aparecem como '#'
		for (IPosition p : navio.getPositions()) {
			if (!p.equals(posNavio)) {
				assertEquals('#', mapa[p.getRow()][p.getColumn()]);
			}
		}
	}

	@Test
	@DisplayName("tabuleiro do adversário: ignora tiros exteriores, inválidos, repetidos e sem resultado")
	void tabuleiroAdversario() {
		IFleet frota = Fleet.createRandom();
		Game jogo = new Game(frota);
		IShip navio = frota.getShips().get(0);

		IPosition exterior = new Position(Game.BOARD_SIZE, 0);
		IPosition a = new Position(0, 0);
		IPosition b = new Position(1, 1);
		IPosition c = new Position(2, 2);
		IPosition d = new Position(3, 3);
		IPosition e = new Position(4, 4);

		// jogada 1: tiro exterior, tiro na água e um tiro sem resultado registado
		jogo.getMyMoves().add(new Move(1,
				List.of(exterior, a, b),
				List.of(IGame.ShotResult.invalidShot(), IGame.ShotResult.miss())));

		// jogada 2: tiro inválido, tiro repetido e tiro num navio
		jogo.getMyMoves().add(new Move(2,
				List.of(c, d, e),
				List.of(IGame.ShotResult.invalidShot(),
						IGame.ShotResult.repeatedShot(),
						IGame.ShotResult.hit(navio))));

		char[][] mapa = MapaTabuleiro.construir(jogo, false);

		assertEquals('o', mapa[0][0]);
		assertEquals('.', mapa[1][1]);
		assertEquals('.', mapa[2][2]);
		assertEquals('.', mapa[3][3]);
		assertEquals('X', mapa[4][4]);
	}

	private static IPosition primeiraPosicaoSemNavio(IFleet frota) {
		for (int r = 0; r < Game.BOARD_SIZE; r++) {
			for (int c = 0; c < Game.BOARD_SIZE; c++) {
				IPosition p = new Position(r, c);
				if (frota.shipAt(p) == null) {
					return p;
				}
			}
		}
		throw new IllegalStateException("Tabuleiro sem posições livres");
	}
}
