package battleship;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.lang.reflect.Proxy;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Teste de {@link HistoricoPdf} para o caso em que a escrita de uma linha falha
 * depois de a página já ter sido aberta: o bloco finally tem de fechar o
 * PDPageContentStream (ramo "escrita != null" verdadeiro numa saída por exceção).
 */
class HistoricoPdfErroTest {

	@TempDir
	Path pasta;

	@Test
	@DisplayName("exportar: um caráter que a fonte Helvetica não suporta interrompe a escrita e fecha a página")
	void caraterNaoSuportadoPelaFonte() {
		Game jogo = new Game(new Fleet());
		jogo.getMyMoves().add(new Move(1, List.of(posicaoComCaraterChines()), List.of()));
		Path destino = pasta.resolve("erro.pdf");

		assertThrows(Exception.class, () -> HistoricoPdf.exportar(jogo, destino));
		assertFalse(Files.exists(destino), "o PDF não deve ser gravado quando a escrita falha");
	}

	/**
	 * Posição cuja linha clássica é um caráter chinês ('中'), que não existe na
	 * codificação da fonte Helvetica usada pelo PDF.
	 */
	private static IPosition posicaoComCaraterChines() {
		return (IPosition) Proxy.newProxyInstance(
				IPosition.class.getClassLoader(),
				new Class<?>[]{IPosition.class},
				(proxy, metodo, args) -> switch (metodo.getName()) {
					case "getClassicRow" -> '中';
					case "getClassicColumn" -> 1;
					case "equals" -> proxy == args[0];
					case "hashCode" -> System.identityHashCode(proxy);
					case "toString" -> "posicao-chinesa";
					default -> metodo.getReturnType() == boolean.class ? false
							: metodo.getReturnType() == int.class ? 0 : null;
				});
	}
}
