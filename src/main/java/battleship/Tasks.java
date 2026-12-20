package battleship;

import java.util.Scanner;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.nio.file.Path;
import java.io.IOException;

/**
 * The type Tasks.
 */
public class Tasks {

	/**
	 * The constant GOODBYE_MESSAGE.
	 */
	private static final String GOODBYE_MESSAGE = "Bons ventos!";

	/**
	 * Strings to be used by the user
	 */
	private static final String AJUDA = "ajuda";
	private static final String GERAFROTA = "gerafrota";
	private static final String LEFROTA = "lefrota";
	private static final String DESISTIR = "desisto";
	private static final String RAJADA = "rajada";
	private static final String TIROS = "tiros";
	private static final String MAPA = "mapa";
	private static final String STATUS = "estado";
	private static final String SIMULA = "simula";
	private static final String PDF = "pdf";
	private static final String GUARDAR = "guardar";
	private static final String GRAFICO = "grafico";
	private static final String CLASSIFICACAO = "classificacao";
	private static final String MSG_SEM_PARTIDA = "Primeiro tens de criar uma partida!";

	/**
	 * Estado da partida em curso: a frota do jogador e o jogo.
	 */
	private static final class Sessao {
		private IFleet fleet;
		private IGame game;
	}

	/**
	 * This task also tests the fighting element of a round of three shots
	 */
	public static void menu() {
		Sessao sessao = new Sessao();
		menuHelp();

		System.out.print("> ");
		Scanner in = new Scanner(System.in);
		ClassificacaoJogos classificacao = new ClassificacaoJogos();
		String command = in.next();
		while (!command.equals(DESISTIR)) {
			executarComando(command, in, sessao, classificacao);
			System.out.print("> ");
			command = in.next();
		}
		System.out.println(GOODBYE_MESSAGE);
	}

	/**
	 * Executa um comando do menu.
	 */
	private static void executarComando(String command, Scanner in, Sessao sessao,
										ClassificacaoJogos classificacao) {
		switch (command) {
			case GERAFROTA -> novaPartida(sessao, Fleet.createRandom());
			case LEFROTA -> novaPartida(sessao, LeitorFrota.buildFleet(in));
			case STATUS -> mostrarEstado(sessao);
			case MAPA -> mostrarMapa(sessao);
			case RAJADA -> rajada(sessao, in, classificacao);
			case SIMULA -> simular(sessao, classificacao);
			case TIROS -> mostrarTiros(sessao);
			case AJUDA -> menuHelp();
			case PDF -> exportarPdf(sessao.game);
			case GUARDAR -> guardarPartida(sessao.game);
			case GRAFICO -> mostrarGrafico(sessao.game);
			case CLASSIFICACAO -> System.out.println(classificacao.apresentar());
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
			System.out.println(MSG_SEM_PARTIDA);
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
			System.out.println(MSG_SEM_PARTIDA);
		}
	}

	/**
	 * This function provides help information about the menu commands.
	 */
	public static void menuHelp() {
		System.out.println("======================= AJUDA DO MENU =========================");
		System.out.println("Digite um dos comandos abaixo para interagir com o jogo:");
		System.out.println("- " + GERAFROTA + ": Gera uma frota aleatória de navios.");
		System.out.println("- " + LEFROTA + ": Permite criar e carregar uma frota personalizada.");
		System.out.println("- " + STATUS + ": Mostra o status atual da frota.)");
		System.out.println("- " + MAPA + ": Exibe o mapa da frota.");
		System.out.println("- " + RAJADA + ": Realiza uma rajada de disparos.");
		System.out.println("- " + SIMULA + ": Simula um jogo completo.");
		System.out.println("- " + TIROS + ": Lista os tiros válidos realizados (* = tiro em navio, o = tiro na água)");
		System.out.println("- " + DESISTIR + ": Encerra o jogo.");
		System.out.println("- " + PDF + ": Exporta o histórico das jogadas para PDF.");
		System.out.println("- " + GUARDAR + ": Guardar na Base de Dados.");
		System.out.println("- " + GRAFICO + ": Fazer a GUI.");
		System.out.println("- " + CLASSIFICACAO + ": Mostrar a classificação dos jogadores.");
		System.out.println("===============================================================");
	}

	/**
	 * This operation allows reading a position in the map
	 *
	 * @param in The scanner to read from
	 * @return The classic position that has been read
	 */
	public static IPosition readClassicPosition(@NotNull Scanner in) {
		// Verifica se ainda há tokens disponíveis
		if (!in.hasNext()) {
			throw new IllegalArgumentException("Nenhuma posição válida encontrada!");
		}

		String part1 = in.next(); // Primeiro token
		String part2 = null;

		if (in.hasNextInt()) {
			part2 = in.next(); // Segundo token, se disponível
		}

		String input = (part2 != null) ? part1 + part2 : part1;

		// Normalizar o input para tratar letras maiúsculas e minúsculas
		input = input.toUpperCase();

		// Verificar os dois formatos possíveis: compactos e com espaço
		if (input.matches("[A-Z]\\d+")) {
			char column = input.charAt(0); // Extrair a coluna
			int row = Integer.parseInt(input.substring(1)); // Extrair a linha
			return Position.createPosition(column, row);
		} else if (part2 != null && part1.matches("[A-Z]") && part2.matches("\\d+")) {
			char column = part1.charAt(0); // Extrair a coluna
			int row = Integer.parseInt(part2); // Extrair a linha
			return Position.createPosition(column, row);
		} else {
			throw new IllegalArgumentException("Formato inválido. Use 'A3', 'A 3' ou similar.");
		}
	}

}