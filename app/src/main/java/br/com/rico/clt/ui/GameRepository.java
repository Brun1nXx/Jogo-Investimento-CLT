package br.com.rico.clt.ui;

import android.content.Context;
import android.content.SharedPreferences;

import br.com.rico.clt.GameState;
import br.com.rico.clt.GameText;
import br.com.rico.clt.HistoryEntry;

/** Responsibility única de carregar, migrar e salvar a partida local. */
public final class GameRepository {
    private static final String PREFS_NAME = "rico_clt_state";
    private static final String BACKUP_KEY = "game_backup";
    private static final String LANGUAGE_KEY = "language";

    private final SharedPreferences preferences;
    private String loadError;

    public GameRepository(Context context) {
        preferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public String getLoadError() {
        return loadError;
    }

    private String language() {
        String language = preferences.getString(LANGUAGE_KEY, "pt");
        return java.util.Arrays.asList("pt", "en", "es").contains(language) ? language : "pt";
    }

    public GameState load() {
        loadError = null;
        String backup = preferences.getString(BACKUP_KEY, null);
        if (backup != null) {
            try {
                return GameState.fromBackup(backup);
            } catch (IllegalArgumentException exception) {
                loadError = GameText.t(language(), "Não foi possível ler o salvamento local; uma partida nova foi criada.");
            }
        }
        if (preferences.contains("month")) {
            return migrateLegacyGame();
        }
        return new GameState();
    }

    public void save(GameState game) {
        preferences.edit()
                .putString(BACKUP_KEY, game.toBackup())
                .putString(LANGUAGE_KEY, game.language)
                .apply();
    }

    private GameState migrateLegacyGame() {
        GameState state = new GameState();
        state.language = language();
        state.month = Math.max(1, preferences.getInt("month", 1));
        state.elapsedDays = Math.max(0, Math.min(GameState.WORK_DAYS_PER_MONTH,
                preferences.getInt("workDays", 0)));
        state.daysWorked = state.elapsedDays;
        state.xp = Math.max(0, preferences.getInt("xp", 0));
        state.cash = preferences.getFloat("cash", 1500);
        state.lastEvent = preferences.getString("lastEvent", state.lastEvent);
        String[] oldIds = {"cdb", "acoes", "fii"};
        for (String id : oldIds) {
            br.com.rico.clt.Asset asset = state.findAsset(id);
            if (asset == null) {
                continue;
            }
            asset.price = preferences.getFloat("price_" + id, (float) asset.basePrice);
            asset.quantity = Math.max(0, preferences.getInt("quantity_" + id, 0));
            asset.avgCost = preferences.getFloat("avgCost_" + id, 0);
            String savedHistory = preferences.getString("history_" + id, "");
            if (savedHistory != null && !savedHistory.isEmpty()) {
                for (String part : savedHistory.split(",")) {
                    try {
                        asset.history.add(Float.parseFloat(part));
                    } catch (NumberFormatException ignored) {
                        // Ignora somente o valor corrompido.
                    }
                }
            }
        }
        if (!state.history.isEmpty()) {
            HistoryEntry entry = state.history.get(0);
            entry.month = state.month;
            entry.netWorth = state.netWorth();
            entry.cash = state.cash;
        }
        return state;
    }
}
