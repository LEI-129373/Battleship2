package battleship;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.Driver;
import java.sql.DriverManager;
import java.sql.DriverPropertyInfo;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLFeatureNotSupportedException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Properties;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Testes de {@link HistoricoSqlite} para os casos que o SQLite real nunca produz:
 * o driver devolver um conjunto de chaves geradas vazio, ou nenhum conjunto (null).
 *
 * Durante cada teste, os drivers JDBC registados são retirados e substituídos por um
 * driver falso (feito com {@link Proxy}, sem Mockito) que responde aos endereços
 * "jdbc:sqlite:". No fim, os drivers originais são repostos.
 */
class HistoricoSqliteDriverFalsoTest {

	/** O que o PreparedStatement falso devolve em getGeneratedKeys(). */
	private enum Chaves { VAZIAS, NULL }

	private final List<Driver> driversOriginais = new ArrayList<>();
	private DriverFalso driverFalso;

	@BeforeEach
	void trocarDrivers() throws SQLException {
		driversOriginais.addAll(Collections.list(DriverManager.getDrivers()));
		for (Driver d : driversOriginais)
			DriverManager.deregisterDriver(d);
		driverFalso = new DriverFalso();
		DriverManager.registerDriver(driverFalso);
	}

	@AfterEach
	void reporDrivers() throws SQLException {
		DriverManager.deregisterDriver(driverFalso);
		for (Driver d : driversOriginais)
			DriverManager.registerDriver(d);
	}

	@Test
	@DisplayName("guardar: sem chave gerada lança 'Sem identificador' e faz rollback")
	void semChaveGerada() throws SQLException {
		driverFalso.chaves = Chaves.VAZIAS;
		HistoricoSqlite historico = new HistoricoSqlite(Path.of("falso.db"));

		SQLException e = assertThrows(SQLException.class, () -> historico.guardar(
				new Game(new Fleet()),
				new HistoricoSqlite.Participantes("Jogador", "Adversario", null)));

		assertEquals("Sem identificador", e.getMessage());
		assertTrue(driverFalso.rollbackFeito, "deve ser feito rollback");
	}

	@Test
	@DisplayName("guardar: driver que não devolve conjunto de chaves (null)")
	void conjuntoDeChavesNull() throws SQLException {
		driverFalso.chaves = Chaves.NULL;
		HistoricoSqlite historico = new HistoricoSqlite(Path.of("falso.db"));

		assertThrows(NullPointerException.class, () -> historico.guardar(
				new Game(new Fleet()),
				new HistoricoSqlite.Participantes("Jogador", "Adversario", null)));
	}

	// ------------------------------------------------------------------
	// Driver JDBC falso

	private static final class DriverFalso implements Driver {
		Chaves chaves = Chaves.VAZIAS;
		boolean rollbackFeito;

		@Override
		public Connection connect(String url, Properties info) {
			return acceptsURL(url) ? ligacao() : null;
		}

		@Override
		public boolean acceptsURL(String url) {
			return url != null && url.startsWith("jdbc:sqlite:");
		}

		@Override
		public DriverPropertyInfo[] getPropertyInfo(String url, Properties info) {
			return new DriverPropertyInfo[0];
		}

		@Override
		public int getMajorVersion() {
			return 1;
		}

		@Override
		public int getMinorVersion() {
			return 0;
		}

		@Override
		public boolean jdbcCompliant() {
			return false;
		}

		@Override
		public Logger getParentLogger() throws SQLFeatureNotSupportedException {
			throw new SQLFeatureNotSupportedException();
		}

		private Connection ligacao() {
			return proxy(Connection.class, (p, m, a) -> switch (m.getName()) {
				case "createStatement" -> proxy(Statement.class, (p2, m2, a2) -> valorPorOmissao(m2.getReturnType()));
				case "prepareStatement" -> instrucaoPreparada();
				case "rollback" -> {
					rollbackFeito = true;
					yield null;
				}
				default -> valorPorOmissao(m.getReturnType());
			});
		}

		private PreparedStatement instrucaoPreparada() {
			return proxy(PreparedStatement.class, (p, m, a) -> {
				if (m.getName().equals("getGeneratedKeys"))
					return chaves == Chaves.NULL ? null : resultadoVazio();
				return valorPorOmissao(m.getReturnType());
			});
		}

		private static ResultSet resultadoVazio() {
			return proxy(ResultSet.class, (p, m, a) -> valorPorOmissao(m.getReturnType()));
		}
	}

	@SuppressWarnings("unchecked")
	private static <T> T proxy(Class<T> tipo, InvocationHandler h) {
		return (T) Proxy.newProxyInstance(tipo.getClassLoader(), new Class<?>[]{tipo}, h);
	}

	/** Valor devolvido pelos métodos que o teste não precisa de simular (false, 0 ou null). */
	private static Object valorPorOmissao(Class<?> tipo) {
		if (tipo == boolean.class) return false;
		if (tipo == int.class) return 0;
		if (tipo == long.class) return 0L;
		if (tipo == double.class) return 0.0;
		if (tipo == float.class) return 0f;
		if (tipo == short.class) return (short) 0;
		if (tipo == byte.class) return (byte) 0;
		if (tipo == char.class) return '\0';
		return null;
	}
}
