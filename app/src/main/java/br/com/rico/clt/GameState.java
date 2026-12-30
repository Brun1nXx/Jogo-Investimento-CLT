package br.com.rico.clt;

import java.io.IOException;
import java.io.StringReader;
import java.io.StringWriter;
import java.util.ArrayList;
import java.util.Locale;
import java.util.Properties;
import java.util.Random;

/**
 * Regras do Rico CLT, sem dependências do Android. Assim o mesmo estado pode
 * ser salvo, exportado, importado e testado fora da interface.
 */
public class GameState {
    public static final int WORK_DAYS_PER_MONTH = 20;
    public static final double BASE_SALARY = 2500;
    public static final double RENT = 900;
    public static final double BILLS = 450;
    public static final double HEALTH = 180;
    public static final double INSURANCE = 120;

    public static final int DIFFICULTY_EASY = 0;
    public static final int DIFFICULTY_NORMAL = 1;
    public static final int DIFFICULTY_HARD = 2;

    private static final String FORMAT_VERSION = "2";
    private static final String[] ACHIEVEMENT_IDS = {
            "first_work", "first_investment", "first_sale", "level5",
            "millionaire", "diversified", "six_months", "backup"
    };
    private static final String[] ACHIEVEMENT_NAMES = {
            "Primeiro dia trabalhado", "Primeiro investimento", "Primeira venda",
            "Nível 5", "Patrimônio de um milhão", "Carteira diversificada",
            "Seis meses de jogo", "Backup criado"
    };

    public int month = 1;
    public int elapsedDays = 0;
    public int daysWorked = 0;
    public int vacationDays = 0;
    public int homeOfficeDays = 0;
    public int overtimeHours = 0;
    public int xp = 0;
    public int promotionLevel = 0;
    public int lastPromotionMonth = 0;
    public int difficulty = DIFFICULTY_NORMAL;
    public double cash = 1500;
    public String lastEvent = "Seu primeiro mês começa agora. Bom trabalho!";
    public String currentEvent = "";
    public boolean tutorialSeen = false;
    public boolean notificationsEnabled = false;
    public boolean largeText = false;
    public boolean hasSold = false;

    public ArrayList<Asset> assets = new ArrayList<>();
    public ArrayList<HistoryEntry> history = new ArrayList<>();
    public ArrayList<String> achievements = new ArrayList<>();
    public ArrayList<String> completedGoals = new ArrayList<>();

    private final Random random = new Random();
    private String newUnlocks = "";

    public GameState() {
        createAssets();
        addHistoryEntry();
    }

    private void createAssets() {
        assets.clear();
        assets.add(new Asset("cdb", "CDB", "Renda fixa • oscilação baixa • juros mensais",
                100, 0.035, 0.002));
        assets.add(new Asset("acoes", "Ações", "Renda variável • potencial de alta",
                80, 0.12, 0));
        assets.add(new Asset("fii", "FII", "Imóveis • dividendos mensais",
                120, 0.07, 0.005));
        assets.add(new Asset("tesouro", "Tesouro", "Títulos públicos • renda fixa",
                150, 0.025, 0.003));
        assets.add(new Asset("ouro", "Ouro", "Proteção contra inflação • oscilação média",
                200, 0.06, 0));
        assets.add(new Asset("cripto", "Cripto", "Ativo fictício • risco e volatilidade altos",
                50, 0.25, 0));
    }

    private static Asset newAsset(String id) {
        if ("cdb".equals(id)) {
            return new Asset("cdb", "CDB", "Renda fixa • oscilação baixa • juros mensais",
                    100, 0.035, 0.002);
        }
        if ("acoes".equals(id)) {
            return new Asset("acoes", "Ações", "Renda variável • potencial de alta",
                    80, 0.12, 0);
        }
        if ("fii".equals(id)) {
            return new Asset("fii", "FII", "Imóveis • dividendos mensais",
                    120, 0.07, 0.005);
        }
        if ("tesouro".equals(id)) {
            return new Asset("tesouro", "Tesouro", "Títulos públicos • renda fixa",
                    150, 0.025, 0.003);
        }
        if ("ouro".equals(id)) {
            return new Asset("ouro", "Ouro", "Proteção contra inflação • oscilação média",
                    200, 0.06, 0);
        }
        if ("cripto".equals(id)) {
            return new Asset("cripto", "Cripto", "Ativo fictício • risco e volatilidade altos",
                    50, 0.25, 0);
        }
        return null;
    }

    public Asset findAsset(String id) {
        for (Asset asset : assets) {
            if (asset.id.equals(id)) {
                return asset;
            }
        }
        return null;
    }

    public int getLevel() {
        return 1 + xp / 20;
    }

    public double getSalary() {
        return BASE_SALARY + (getLevel() - 1) * 200 + promotionLevel * 300;
    }

    public int getPaidDays() {
        return Math.min(WORK_DAYS_PER_MONTH, daysWorked + vacationDays);
    }

    public double getMonthSalary() {
        return getSalary() * getPaidDays() / WORK_DAYS_PER_MONTH + overtimeHours * 25;
    }

    private double difficultyExpenseMultiplier() {
        if (difficulty == DIFFICULTY_EASY) {
            return 0.85;
        }
        if (difficulty == DIFFICULTY_HARD) {
            return 1.20;
        }
        return 1.0;
    }

    private double difficultyVolatilityMultiplier() {
        if (difficulty == DIFFICULTY_EASY) {
            return 0.80;
        }
        if (difficulty == DIFFICULTY_HARD) {
            return 1.25;
        }
        return 1.0;
    }

    public double getMonthlyExpenses() {
        double fixed = (RENT + BILLS + HEALTH + INSURANCE) * difficultyExpenseMultiplier();
        return fixed + getSalary() * 0.10;
    }

    public double getMonthlyIncome() {
        double result = 0;
        for (Asset asset : assets) {
            result += asset.quantity * asset.price * asset.incomeRate;
        }
        return result;
    }

    public String getDifficultyName() {
        if (difficulty == DIFFICULTY_EASY) {
            return "Iniciante";
        }
        if (difficulty == DIFFICULTY_HARD) {
            return "Avançado";
        }
        return "Intermediário";
    }

    public void cycleDifficulty() {
        difficulty = (difficulty + 1) % 3;
    }

    public double netWorth() {
        double result = cash;
        for (Asset asset : assets) {
            result += asset.quantity * asset.price;
        }
        return result;
    }

    public double investedValue() {
        double result = 0;
        for (Asset asset : assets) {
            result += asset.quantity * asset.price;
        }
        return result;
    }

    public int diversifiedCount() {
        int result = 0;
        for (Asset asset : assets) {
            if (asset.quantity > 0) {
                result++;
            }
        }
        return result;
    }

    public String work() {
        if (elapsedDays >= WORK_DAYS_PER_MONTH) {
            return "O mês já foi completo. Feche o mês para começar outro.";
        }
        elapsedDays++;
        daysWorked++;
        xp++;
        String bonus = "";
        if (random.nextDouble() < 0.12) {
            cash += 150;
            bonus = " Bônus de R$ 150!";
        }
        marketTick();
        lastEvent = currentEvent + bonus;
        if (xp % 20 == 0) {
            lastEvent += " Nível " + getLevel() + " alcançado! Salário agora é "
                    + money(getSalary()) + ".";
        }
        checkProgress();
        return "Dia concluído!" + bonus;
    }

    public String workFromHome() {
        if (elapsedDays >= WORK_DAYS_PER_MONTH) {
            return "O mês já foi completo. Feche o mês para começar outro.";
        }
        elapsedDays++;
        daysWorked++;
        homeOfficeDays++;
        xp++;
        marketTick();
        lastEvent = currentEvent + " Dia concluído em home office.";
        checkProgress();
        return "Dia de home office registrado!";
    }

    public String takeVacation() {
        if (elapsedDays >= WORK_DAYS_PER_MONTH) {
            return "O mês já foi completo. Feche o mês para começar outro.";
        }
        elapsedDays++;
        vacationDays++;
        marketTick();
        lastEvent = currentEvent + " Você tirou um dia de férias.";
        checkProgress();
        return "Dia de férias registrado.";
    }

    public String addOvertime() {
        if (elapsedDays >= WORK_DAYS_PER_MONTH) {
            return "Feche o mês antes de registrar novas horas extras.";
        }
        if (overtimeHours >= 20) {
            return "Você já atingiu o limite de 20 horas extras no mês.";
        }
        overtimeHours = Math.min(20, overtimeHours + 2);
        lastEvent = "Foram registradas 2 horas extras. Elas serão pagas ao fechar o mês.";
        return "Horas extras registradas: " + overtimeHours + "h no mês.";
    }

    public String requestPromotion() {
        if (promotionLevel >= 3) {
            return "Você já alcançou o cargo máximo no simulador.";
        }
        if (getLevel() < 3) {
            return "Alcance o nível 3 para pedir a primeira promoção.";
        }
        if (lastPromotionMonth == month) {
            return "Você já pediu uma promoção neste mês.";
        }
        promotionLevel++;
        lastPromotionMonth = month;
        lastEvent = "Promoção concedida! Novo salário: " + money(getSalary()) + " por mês.";
        checkProgress();
        return lastEvent;
    }

    public String getAgenda() {
        String[] days = {"Segunda", "Terça", "Quarta", "Quinta", "Sexta", "Sábado", "Domingo"};
        String[] tasks = {
                "Planejar gastos e metas", "Trabalhar e registrar resultados",
                "Revisar a carteira", "Registrar horas extras", "Conferir contas",
                "Descansar e revisar metas", "Preparar o próximo mês"
        };
        StringBuilder result = new StringBuilder();
        int start = (month - 1) % 7;
        for (int i = 0; i < 7; i++) {
            int index = (start + i) % 7;
            result.append(days[index]).append(": ").append(tasks[index]);
            if (i < 6) {
                result.append('\n');
            }
        }
        return result.toString();
    }

    public void marketTick() {
        for (Asset asset : assets) {
            double change = (random.nextDouble() - 0.5) * asset.volatility * 2
                    * difficultyVolatilityMultiplier();
            asset.price = Math.max(1, asset.price * (1 + change));
            addPriceHistory(asset);
        }

        if (random.nextDouble() < 0.28) {
            applyMarketEvent();
        } else {
            String[] headlines = {
                    "O mercado abriu em alta. Bom momento para revisar a carteira.",
                    "Investidores comemoram um dia de oscilações animadas.",
                    "Notícias favoráveis movimentam os ativos hoje.",
                    "O mercado recuou um pouco; calma é parte do jogo.",
                    "Analistas discutem a direção da economia.",
                    "Um novo dia de cotações começou!"
            };
            currentEvent = headlines[random.nextInt(headlines.length)];
            lastEvent = currentEvent;
        }
    }

    private void addPriceHistory(Asset asset) {
        asset.history.add((float) asset.price);
        if (asset.history.size() > 24) {
            asset.history.remove(0);
        }
    }

    private void applyMarketEvent() {
        String[] ids = {"acoes", "acoes", "cdb", "fii", "ouro", "cripto", "tesouro", "mercado"};
        String[] titles = {
                "Alta nas ações", "Crise nas ações", "Juros atrativos",
                "Imóveis valorizados", "Ouro em alta", "Cripto em euforia",
                "Tesouro em destaque", "Crise geral do mercado"
        };
        String[] descriptions = {
                "As ações subiram 25% neste evento.", "As ações caíram 22% neste evento.",
                "O CDB subiu 12% com novos juros.", "Os FII subiram 18%.",
                "O ouro subiu 20% entre os investidores.", "A cripto fictícia subiu 35%.",
                "Os títulos do tesouro subiram 15%.", "Todos os ativos caíram 15%."
        };
        double[] multipliers = {1.25, 0.78, 1.12, 1.18, 1.20, 1.35, 1.15, 0.85};
        int index = random.nextInt(ids.length);
        String id = ids[index];
        double multiplier = multipliers[index];
        if ("mercado".equals(id)) {
            for (Asset asset : assets) {
                asset.price = Math.max(1, asset.price * multiplier);
                addPriceHistory(asset);
            }
        } else {
            Asset asset = findAsset(id);
            if (asset != null) {
                asset.price = Math.max(1, asset.price * multiplier);
                addPriceHistory(asset);
            }
        }
        currentEvent = titles[index] + "\n" + descriptions[index];
        lastEvent = currentEvent;
    }

    public String buyAsset(String id, int quantity) {
        Asset asset = findAsset(id);
        if (asset == null) {
            return "Ativo não encontrado.";
        }
        if (quantity <= 0) {
            return "A quantidade deve ser maior que zero.";
        }
        double total = asset.price * quantity;
        if (total > cash) {
            return "Saldo insuficiente para esta compra.";
        }
        double oldQuantity = asset.quantity;
        asset.avgCost = (asset.avgCost * oldQuantity + asset.price * quantity)
                / (oldQuantity + quantity);
        asset.quantity += quantity;
        cash -= total;
        lastEvent = "Compra concluída: " + quantity + " " + asset.name + " por "
                + money(total) + ".";
        checkProgress();
        return "Compra realizada com sucesso!";
    }

    public String sellAsset(String id, int quantity) {
        Asset asset = findAsset(id);
        if (asset == null) {
            return "Ativo não encontrado.";
        }
        if (quantity <= 0) {
            return "A quantidade deve ser maior que zero.";
        }
        if (asset.quantity < quantity) {
            return "Você não possui essa quantidade.";
        }
        double proceeds = asset.price * quantity;
        asset.quantity -= quantity;
        if (asset.quantity == 0) {
            asset.avgCost = 0;
        }
        cash += proceeds;
        hasSold = true;
        lastEvent = "Venda concluída: " + quantity + " " + asset.name + " por "
                + money(proceeds) + ".";
        checkProgress();
        return "Venda realizada com sucesso!";
    }

    public String closeMonth() {
        double salary = getMonthSalary();
        double expenses = getMonthlyExpenses();
        double income = getMonthlyIncome();
        cash += salary - expenses + income;
        recordHistory();

        String summary = "Mês " + month + " encerrado\n"
                + "Salário e extras: +" + money(salary) + "\n"
                + "Despesas: -" + money(expenses) + "\n"
                + "Rendimentos: +" + money(income);
        month++;
        elapsedDays = 0;
        daysWorked = 0;
        vacationDays = 0;
        homeOfficeDays = 0;
        overtimeHours = 0;
        marketTick();
        addHistoryEntry();
        lastEvent = summary + "\n" + currentEvent;
        checkProgress();
        return summary;
    }

    private void addHistoryEntry() {
        for (HistoryEntry entry : history) {
            if (entry.month == month) {
                entry.netWorth = netWorth();
                entry.cash = cash;
                return;
            }
        }
        history.add(new HistoryEntry(month, netWorth(), cash));
    }

    private void recordHistory() {
        addHistoryEntry();
    }

    private void checkProgress() {
        if (daysWorked > 0 || xp > 0) {
            unlock("first_work");
        }
        if (investedValue() > 0) {
            unlock("first_investment");
            completeGoal("first_investment");
        }
        if (hasSold) {
            unlock("first_sale");
        }
        if (getLevel() >= 5) {
            unlock("level5");
            completeGoal("level5");
        }
        if (netWorth() >= 1000000) {
            unlock("millionaire");
            completeGoal("millionaire");
        }
        if (cash >= 3000) {
            completeGoal("emergency");
        }
        if (cash >= 50000) {
            completeGoal("home");
        }
        if (netWorth() >= 500000) {
            completeGoal("retirement");
        }
        if (diversifiedCount() >= 3) {
            unlock("diversified");
            completeGoal("diversified");
        }
        if (month > 6) {
            unlock("six_months");
            completeGoal("six_months");
        }
    }

    private void completeGoal(String id) {
        if (!completedGoals.contains(id)) {
            completedGoals.add(id);
        }
    }

    private void unlock(String id) {
        if (achievements.contains(id)) {
            return;
        }
        achievements.add(id);
        for (int i = 0; i < ACHIEVEMENT_IDS.length; i++) {
            if (ACHIEVEMENT_IDS[i].equals(id)) {
                newUnlocks += "Conquista: " + ACHIEVEMENT_NAMES[i] + "\n";
                return;
            }
        }
    }

    public String consumeNewUnlocks() {
        String result = newUnlocks;
        newUnlocks = "";
        return result;
    }

    public void markBackupCreated() {
        unlock("backup");
    }

    public boolean hasAchievement(String id) {
        return achievements.contains(id);
    }

    public String getGoalsText() {
        StringBuilder result = new StringBuilder();
        result.append(goalLine("Reserva de emergência", cash, 3000,
                completedGoals.contains("emergency"), true));
        result.append(goalLine("Primeiro investimento", investedValue() > 0 ? 1 : 0, 1,
                completedGoals.contains("first_investment"), false));
        result.append(goalLine("Patrimônio de um milhão", netWorth(), 1000000,
                completedGoals.contains("millionaire"), true));
        result.append(goalLine("Entrada de imóvel", cash, 50000,
                completedGoals.contains("home"), true));
        result.append(goalLine("Aposentadoria", netWorth(), 500000,
                completedGoals.contains("retirement"), true));
        result.append(goalLine("Carteira com 3 ativos", diversifiedCount(), 3,
                completedGoals.contains("diversified"), false));
        result.append(goalLine("Alcançar o nível 5", getLevel(), 5,
                completedGoals.contains("level5"), false));
        result.append(goalLine("Jogar por 6 meses", month - 1, 6,
                completedGoals.contains("six_months"), false));
        return result.toString();
    }

    private String goalLine(String name, double current, double target, boolean completed,
                            boolean currency) {
        double progress = target == 0 ? 0 : Math.min(100, current / target * 100);
        String currentText = currency ? money(current)
                : String.format(new Locale("pt", "BR"), "%.0f", current);
        String targetText = currency ? money(target)
                : String.format(new Locale("pt", "BR"), "%.0f", target);
        return (completed ? "[OK] " : "[  ] ") + name + " — " + currentText
                + " de " + targetText + " ("
                + String.format(new Locale("pt", "BR"), "%.0f", progress) + "%)\n";
    }

    public String getAchievementsText() {
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < ACHIEVEMENT_IDS.length; i++) {
            result.append(hasAchievement(ACHIEVEMENT_IDS[i]) ? "[OK] " : "[  ] ")
                    .append(ACHIEVEMENT_NAMES[i]).append('\n');
        }
        return result.toString();
    }

    public String getHistoryText() {
        if (history.isEmpty()) {
            return "Nenhum histórico salvo ainda.";
        }
        StringBuilder result = new StringBuilder();
        int start = Math.max(0, history.size() - 12);
        for (int i = start; i < history.size(); i++) {
            HistoryEntry entry = history.get(i);
            result.append("Mês ").append(entry.month).append(": patrimônio ")
                    .append(money(entry.netWorth)).append(" • dinheiro ")
                    .append(money(entry.cash)).append('\n');
        }
        return result.toString();
    }

    public ArrayList<Float> getHistoryValues() {
        ArrayList<Float> result = new ArrayList<>();
        for (HistoryEntry entry : history) {
            result.add((float) entry.netWorth);
        }
        return result;
    }

    public ArrayList<Float> getAssetHistory(String id) {
        Asset asset = findAsset(id);
        return asset == null ? new ArrayList<Float>() : new ArrayList<>(asset.history);
    }

    public String toBackup() {
        Properties properties = new Properties();
        properties.setProperty("format", FORMAT_VERSION);
        properties.setProperty("month", String.valueOf(month));
        properties.setProperty("elapsedDays", String.valueOf(elapsedDays));
        properties.setProperty("daysWorked", String.valueOf(daysWorked));
        properties.setProperty("vacationDays", String.valueOf(vacationDays));
        properties.setProperty("homeOfficeDays", String.valueOf(homeOfficeDays));
        properties.setProperty("overtimeHours", String.valueOf(overtimeHours));
        properties.setProperty("xp", String.valueOf(xp));
        properties.setProperty("promotionLevel", String.valueOf(promotionLevel));
        properties.setProperty("lastPromotionMonth", String.valueOf(lastPromotionMonth));
        properties.setProperty("difficulty", String.valueOf(difficulty));
        properties.setProperty("cash", String.valueOf(cash));
        properties.setProperty("lastEvent", lastEvent == null ? "" : lastEvent);
        properties.setProperty("currentEvent", currentEvent == null ? "" : currentEvent);
        properties.setProperty("tutorialSeen", String.valueOf(tutorialSeen));
        properties.setProperty("notificationsEnabled", String.valueOf(notificationsEnabled));
        properties.setProperty("largeText", String.valueOf(largeText));
        properties.setProperty("hasSold", String.valueOf(hasSold));
        properties.setProperty("achievements", join(achievements));
        properties.setProperty("completedGoals", join(completedGoals));

        StringBuilder ids = new StringBuilder();
        for (Asset asset : assets) {
            if (ids.length() > 0) {
                ids.append(',');
            }
            ids.append(asset.id);
            properties.setProperty("asset." + asset.id + ".price", String.valueOf(asset.price));
            properties.setProperty("asset." + asset.id + ".quantity", String.valueOf(asset.quantity));
            properties.setProperty("asset." + asset.id + ".avgCost", String.valueOf(asset.avgCost));
            properties.setProperty("asset." + asset.id + ".history", joinFloats(asset.history));
        }
        properties.setProperty("asset.ids", ids.toString());

        StringBuilder historyData = new StringBuilder();
        for (HistoryEntry entry : history) {
            if (historyData.length() > 0) {
                historyData.append(';');
            }
            historyData.append(entry.month).append(':').append(entry.netWorth).append(':')
                    .append(entry.cash);
        }
        properties.setProperty("history", historyData.toString());

        try {
            StringWriter writer = new StringWriter();
            properties.store(writer, "Rico CLT - backup");
            return writer.toString();
        } catch (IOException exception) {
            throw new IllegalStateException("Não foi possível criar o backup.", exception);
        }
    }

    public static GameState fromBackup(String data) {
        if (data == null || data.trim().isEmpty()) {
            throw new IllegalArgumentException("O arquivo de backup está vazio.");
        }
        Properties properties = new Properties();
        try {
            properties.load(new StringReader(data));
        } catch (IOException exception) {
            throw new IllegalArgumentException("Não foi possível ler o backup.", exception);
        }
        if (!FORMAT_VERSION.equals(properties.getProperty("format"))) {
            throw new IllegalArgumentException("Este backup não é compatível com a versão 2.");
        }

        GameState state = new GameState();
        state.assets.clear();
        state.history.clear();
        state.achievements.clear();
        state.completedGoals.clear();
        state.month = Math.max(1, intValue(properties, "month", 1));
        state.elapsedDays = clamp(intValue(properties, "elapsedDays", 0), 0, WORK_DAYS_PER_MONTH);
        state.daysWorked = Math.max(0, intValue(properties, "daysWorked", 0));
        state.vacationDays = Math.max(0, intValue(properties, "vacationDays", 0));
        state.homeOfficeDays = Math.max(0, intValue(properties, "homeOfficeDays", 0));
        state.overtimeHours = clamp(intValue(properties, "overtimeHours", 0), 0, 20);
        state.xp = Math.max(0, intValue(properties, "xp", 0));
        state.promotionLevel = clamp(intValue(properties, "promotionLevel", 0), 0, 3);
        state.lastPromotionMonth = intValue(properties, "lastPromotionMonth", 0);
        state.difficulty = clamp(intValue(properties, "difficulty", DIFFICULTY_NORMAL), 0, 2);
        state.cash = doubleValue(properties, "cash", 1500);
        state.lastEvent = properties.getProperty("lastEvent", "Backup restaurado.");
        state.currentEvent = properties.getProperty("currentEvent", "");
        state.tutorialSeen = booleanValue(properties, "tutorialSeen", false);
        state.notificationsEnabled = booleanValue(properties, "notificationsEnabled", false);
        state.largeText = booleanValue(properties, "largeText", false);
        state.hasSold = booleanValue(properties, "hasSold", false);
        state.achievements.addAll(split(properties.getProperty("achievements", "")));
        state.completedGoals.addAll(split(properties.getProperty("completedGoals", "")));

        String ids = properties.getProperty("asset.ids", "");
        for (String id : split(ids)) {
            Asset asset = newAsset(id);
            if (asset == null) {
                continue;
            }
            asset.price = doubleValue(properties, "asset." + id + ".price", asset.basePrice);
            asset.quantity = Math.max(0, intValue(properties, "asset." + id + ".quantity", 0));
            asset.avgCost = doubleValue(properties, "asset." + id + ".avgCost", 0);
            String savedHistory = properties.getProperty("asset." + id + ".history", "");
            for (String value : split(savedHistory)) {
                try {
                    asset.history.add(Float.parseFloat(value));
                } catch (NumberFormatException ignored) {
                    // Ignora somente o valor inválido.
                }
            }
            if (asset.history.isEmpty()) {
                for (int i = 0; i < 12; i++) {
                    asset.history.add((float) asset.price);
                }
            }
            state.assets.add(asset);
        }
        if (state.assets.isEmpty()) {
            state.createAssets();
        }

        String savedHistory = properties.getProperty("history", "");
        for (String item : split(savedHistory)) {
            String[] parts = item.split(":");
            if (parts.length != 3) {
                continue;
            }
            try {
                state.history.add(new HistoryEntry(Integer.parseInt(parts[0]),
                        Double.parseDouble(parts[1]), Double.parseDouble(parts[2])));
            } catch (NumberFormatException ignored) {
                // Ignora somente a entrada inválida.
            }
        }
        if (state.history.isEmpty()) {
            state.addHistoryEntry();
        }
        state.checkProgress();
        state.newUnlocks = "";
        return state;
    }

    private static int intValue(Properties properties, String key, int fallback) {
        try {
            return Integer.parseInt(properties.getProperty(key, String.valueOf(fallback)));
        } catch (NumberFormatException exception) {
            return fallback;
        }
    }

    private static double doubleValue(Properties properties, String key, double fallback) {
        try {
            return Double.parseDouble(properties.getProperty(key, String.valueOf(fallback)));
        } catch (NumberFormatException exception) {
            return fallback;
        }
    }

    private static boolean booleanValue(Properties properties, String key, boolean fallback) {
        String value = properties.getProperty(key);
        return value == null ? fallback : Boolean.parseBoolean(value);
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    private static ArrayList<String> split(String value) {
        ArrayList<String> result = new ArrayList<>();
        if (value == null || value.trim().isEmpty()) {
            return result;
        }
        for (String item : value.split("[,;]")) {
            if (!item.trim().isEmpty()) {
                result.add(item.trim());
            }
        }
        return result;
    }

    private static String join(ArrayList<String> values) {
        StringBuilder result = new StringBuilder();
        for (String value : values) {
            if (result.length() > 0) {
                result.append(',');
            }
            result.append(value);
        }
        return result.toString();
    }

    private static String joinFloats(ArrayList<Float> values) {
        StringBuilder result = new StringBuilder();
        for (Float value : values) {
            if (result.length() > 0) {
                result.append(',');
            }
            result.append(value);
        }
        return result.toString();
    }

    private static String money(double value) {
        return String.format(new Locale("pt", "BR"), "R$ %.2f", value);
    }
}
