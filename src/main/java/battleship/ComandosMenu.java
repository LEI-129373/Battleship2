package battleship;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Scanner;

import org.jetbrains.annotations.Nullable;

/**
 * Comandos do menu de texto do jogo, chamados a partir de {@link Tasks#menu()}.
 */
final class ComandosMenu {

	private ComandosMenu() {
	}

	/**
	 * Estado da partida em curso: a frota do jogador e o jogo.
	 */
	static final class Sessao {
		private IFleet fleet;
		private IGame game;
	}

	/**
	 * Executa um comando do menu.
	 */
	static void executarComando(String command, Scanner in, Sessao sessao,
										ClassificacaoJogos classificacao) {
		switch (command) {
			case Tasks.GERAFROTA -> novaPartida(sessao, Fleet.createRandom());
			case Tasks.LEFROTA -> novaPartida(sessao, LeitorFrota.buildFleet(in));
			case Tasks.STATUS -> mostrarEstado(sessao);
			case Tasks.MAPA -> mostrarMapa(sessao);
			case Tasks.RAJADA -> rajada(sessao, in, classificacao);
			case Tasks.SIMULA -> simular(sessao, classificacao);
			case Tasks.TIROS -> mostrarTiros(sessao);
			case Tasks.AJUDA -> Tasks.menuHelp();
			case Tasks.PDF -> exportarPdf(sessao.game);
			case Tasks.GUARDAR -> guardarPartida(sessao.game);
			case Tasks.GRAFICO -> mostrarGrafico(sessao.game);
			case Tasks.CLASSIFICACAO -> System.out.println(classificacao.apresentar());
			default -> System.out.println("Que comando é esse??? Repete ...");
		}
	}

	private static void novaPartida(Sessao sessao, IFleet fleet) {
		sessao.fleet = fleet;
		sessao.game = new Game(fleet);
		sessao.game.printMyBoard(false, true);
	}

	private static void mostrarEstado(Sessao sessao) {
		if (sessao.fleet != null)
			sessao.fleet.printStatus();
	}

	private static void mostrarMapa(Sessao sessao) {
		if (sessao.fleet != null)
			sessao.game.printMyBoard(false, true);
	}

	private static void rajada(Sessao sessao, Scanner in, ClassificacaoJogos classificacao) {
		if (sessao.game != null) {
			sessao.game.readEnemyFire(in);
			sessao.fleet.printStatus();
			sessao.game.printMyBoard(true, false);

			sessao.game = terminarPartidaSeAcabou(sessao.game, classificacao);
		}
	}

	private static void simular(Sessao sessao, ClassificacaoJogos classificacao) {
		if (sessao.game != null) {
			while (sessao.game.getRemainingShips() > 0) {
				sessao.game.randomEnemyFire();
				sessao.fleet.printStatus();
				sessao.game.printMyBoard(true, false);
				esperar(3000);
			}

			sessao.game = terminarPartidaSeAcabou(sessao.game, classificacao);
		}
	}

	private static void esperar(long millis) {
		try {
			Thread.sleep(millis);
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt(); // Best practice: restore interrupt status
		}
	}

	private static void mostrarTiros(Sessao sessao) {
		if (sessao.game != null)
			sessao.game.printMyBoard(true, true);
	}

	private static void exportarPdf(IGame game) {
		if (game != null) {
			try {
				HistoricoPdf.exportar(game, Path.of("historico.pdf"));
				System.out.println("PDF criado com sucesso!");
			} catch (IOException e) {
				System.out.println("Erro ao criar PDF: " + e.getMessage());
			}
		} else {
			System.out.println("Primeiro tens de criar uma frota!");
		}
	}

	private static void mostrarGrafico(IGame game) {
		if (game != null) {
			TabuleiroGrafico.mostrar(game, true);
		} else {
			System.out.println(Tasks.MSG_SEM_PARTIDA);
		}
	}

	private static @Nullable IGame terminarPartidaSeAcabou(IGame game, ClassificacaoJogos classificacao) {
		if (game.getRemainingShips() == 0) {
			game.over();
			classificacao.registarVitoria("Adversario");
			System.out.println("Partida terminada! Vitória registada.");
			game = null;
		}
		return game;
	}

	private static void guardarPartida(IGame game) {
		if (game != null) {
			try {
				HistoricoSqlite bd = new HistoricoSqlite(
						Path.of("partidas.db")
				);

				long id = bd.guardar(
						game,
						new HistoricoSqlite.Participantes("Jogador", "Adversario", null));

				System.out.println("Partida guardada com sucesso! ID: " + id);

			} catch (java.sql.SQLException e) {
				System.out.println("Erro ao guardar: " + e.getMessage());
			}
		} else {
			System.out.println(Tasks.MSG_SEM_PARTIDA);
		}
	}

}
