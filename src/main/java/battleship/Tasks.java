package battleship;

import java.util.Scanner;

import org.jetbrains.annotations.NotNull;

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
	static final String AJUDA = "ajuda";
	static final String GERAFROTA = "gerafrota";
	static final String LEFROTA = "lefrota";
	static final String DESISTIR = "desisto";
	static final String RAJADA = "rajada";
	static final String TIROS = "tiros";
	static final String MAPA = "mapa";
	static final String STATUS = "estado";
	static final String SIMULA = "simula";
	static final String PDF = "pdf";
	static final String GUARDAR = "guardar";
	static final String GRAFICO = "grafico";
	static final String CLASSIFICACAO = "classificacao";
	static final String MSG_SEM_PARTIDA = "Primeiro tens de criar uma partida!";

	/**
	 * This task also tests the fighting element of a round of three shots
	 */
	public static void menu() {
		ComandosMenu.Sessao sessao = new ComandosMenu.Sessao();
		menuHelp();

		System.out.print("> ");
		Scanner in = new Scanner(System.in);
		ClassificacaoJogos classificacao = new ClassificacaoJogos();
		String command = in.next();
		while (!command.equals(DESISTIR)) {
			ComandosMenu.executarComando(command, in, sessao, classificacao);
			System.out.print("> ");
			command = in.next();
		}
		System.out.println(GOODBYE_MESSAGE);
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