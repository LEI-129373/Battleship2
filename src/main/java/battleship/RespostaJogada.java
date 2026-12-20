package battleship;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Constrói a resposta (mapa de dados) com o resultado de uma jogada inimiga,
 * que {@link Move} depois converte em JSON.
 * Separado de {@link Move} para reduzir a complexidade dessa classe.
 */
final class RespostaJogada {

	private RespostaJogada() {
	}

	/**
	 * Constrói o mapa com o resumo de uma jogada (tiros válidos, exteriores,
	 * repetidos, na água, barcos afundados e atingidos).
	 */
	static Map<String, Object> construir(
			Move.FireSummary summary,
			int outsideShots) {

		Map<String, Object> response = new HashMap<>();

		response.put("validShots", summary.getValidShots());
		response.put("outsideShots", outsideShots);
		response.put("repeatedShots", summary.getRepeatedShots());
		response.put("missedShots", summary.getMissedShots());

		response.put("sunkBoats", buildSunkBoats(summary.getSunkBoatsCount()));

		response.put(
				"hitsOnBoats",
				buildBoatHits(summary.getHitsPerBoat(), summary.getSunkBoatsCount())
		);

		return response;
	}

	private static List<Map<String, Object>> buildSunkBoats(
			Map<String, Integer> sunkBoatsCount) {

		List<Map<String, Object>> sunkBoats = new ArrayList<>();

		for (Map.Entry<String, Integer> entry : sunkBoatsCount.entrySet()) {
			Map<String, Object> boat = new HashMap<>();

			boat.put("type", entry.getKey());
			boat.put("count", entry.getValue());

			sunkBoats.add(boat);
		}

		return sunkBoats;
	}

	private static List<Map<String, Object>> buildBoatHits(
			Map<String, Integer> hitsPerBoat,
			Map<String, Integer> sunkBoatsCount) {

		List<Map<String, Object>> boatHits = new ArrayList<>();

		for (Map.Entry<String, Integer> entry : hitsPerBoat.entrySet()) {
			if (!sunkBoatsCount.containsKey(entry.getKey())) {
				Map<String, Object> boat = new HashMap<>();

				boat.put("type", entry.getKey());
				boat.put("hits", entry.getValue());

				boatHits.add(boat);
			}
		}

		return boatHits;
	}
}
