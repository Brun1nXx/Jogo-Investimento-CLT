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
    public static final int PAID_VACATION_DAYS_PER_MONTH = 5;
    public static final int MAX_PROMOTION_LEVEL = 4;
    public static final double BASE_SALARY = 2500;
    public static final double RENT = 900;
    public static final double BILLS = 450;
    public static final double HEALTH = 180;
    public static final double INSURANCE = 120;

    public static final int DIFFICULTY_EASY = 0;
    public static final int DIFFICULTY_NORMAL = 1;
    public static final int DIFFICULTY_HARD = 2;

    private static final String FORMAT_VERSION = "5";
    private static final double BUY_FEE_RATE = 0.01;
    private static final double SELL_FEE_RATE = 0.01;
    private static final double CAPITAL_GAINS_RATE = 0.15;
    private static final String[] PROJECT_IDS = {"car", "travel", "home", "dream_trip"};
    private static final String[] ACHIEVEMENT_IDS = {
            "first_work", "first_investment", "first_sale", "level5",
            "millionaire", "diversified", "six_months", "backup"
    };
    private static final String[] ACHIEVEMENT_NAMES = {
            "Primeiro dia trabalhado", "Primeiro investimento", "Primeira venda",
            "Nível 5", "Patrimônio de um milhão", "Carteira diversificada",
            "Seis meses de jogo", "Backup criado"
    };

    private String getAchievementName(int index) {
        return index >= 0 && index < ACHIEVEMENT_NAMES.length
                ? T(ACHIEVEMENT_NAMES[index]) : "";
    }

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
    public int investorProfile = 1;
    public double inflationRate = 0.01;
    public double benchmarkRate = 0.008;
    public double inflationIndex = 1.0;
    public double totalFeesPaid = 0;
    public double totalTaxesPaid = 0;
    public double realizedGain = 0;
    public int skillLevel = 0;
    public int coursesCompleted = 0;
    public String pendingCltEvent = "";
    public double deferredExpenses = 0;
    public String activeProject = "car";
    public double carSaved = 0;
    public double travelSaved = 0;
    public double homeSaved = 0;
    public double dreamTripSaved = 0;
    public ArrayList<String> completedProjects = new ArrayList<>();
    public int dailyMissionDay = -1;
    public int weeklyMissionWeek = -1;
    public ArrayList<String> dailyClaimedMissions = new ArrayList<>();
    public ArrayList<String> weeklyClaimedMissions = new ArrayList<>();
    public int challengeStartMonth = 1;
    public double challengeBaseline = 1500;
    public ArrayList<String> completedChallenges = new ArrayList<>();
    public ArrayList<String> failedChallenges = new ArrayList<>();
    public boolean darkMode = true;
    public boolean soundEnabled = false;
    public boolean vibrationEnabled = false;
    public String language = "pt";
    public String playerName = "Alex";
    public int energy = 100;
    public int mood = 70;
    public int streak = 0;
    public int equipmentLevel = 0;
    public int performance = 50;
    public int workload = 20;
    public int health = 100;
    public int familyScore = 50;
    public int relationshipScore = 50;
    public int lastLeisureDay = -1;
    public int lastFamilyDay = -1;
    public String delayedEvent = "";
    public int delayedEventMonth = 0;
    public ArrayList<String> storyLog = new ArrayList<>();
    public ArrayList<String> rewardedChallenges = new ArrayList<>();
    public java.util.HashMap<String, Double> dailyMissionProgress = new java.util.HashMap<>();
    public java.util.HashMap<String, Double> weeklyMissionProgress = new java.util.HashMap<>();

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
        String[] ids = {"cdb", "acoes", "fii", "tesouro", "ouro", "cripto"};
        for (String id : ids) {
            Asset asset = newAsset(id);
            if (asset != null) {
                assets.add(asset);
            }
        }
    }

    private Asset newAsset(String id) {
        if ("cdb".equals(id)) {
            return new Asset("cdb", "CDB", T("Renda fixa • oscilação baixa • juros mensais"),
                    100, 0.035, 0.002);
        }
        if ("acoes".equals(id)) {
            return new Asset("acoes", T("Ações"), T("Renda variável • potencial de alta"),
                    80, 0.12, 0);
        }
        if ("fii".equals(id)) {
            return new Asset("fii", "FII", T("Imóveis • dividendos mensais"),
                    120, 0.07, 0.005);
        }
        if ("tesouro".equals(id)) {
            return new Asset("tesouro", T("Tesouro"), T("Títulos públicos • renda fixa"),
                    150, 0.025, 0.003);
        }
        if ("ouro".equals(id)) {
            return new Asset("ouro", T("Ouro"), T("Proteção contra inflação • oscilação média"),
                    200, 0.06, 0);
        }
        if ("cripto".equals(id)) {
            return new Asset("cripto", T("Cripto"), T("Ativo fictício • risco e volatilidade altos"),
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
        return BASE_SALARY + (getLevel() - 1) * 200 + promotionLevel * 300 + skillLevel * 100
                + equipmentLevel * 50;
    }

    public int getPaidDays() {
        int paidVacation = Math.min(vacationDays, PAID_VACATION_DAYS_PER_MONTH);
        return Math.min(WORK_DAYS_PER_MONTH, daysWorked + paidVacation);
    }

    public int getUnpaidVacationDays() {
        return Math.max(0, vacationDays - PAID_VACATION_DAYS_PER_MONTH);
    }

    public boolean canCloseMonth() {
        return elapsedDays >= WORK_DAYS_PER_MONTH;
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
        double fixed = (RENT + BILLS + HEALTH + INSURANCE) * difficultyExpenseMultiplier()
                * Math.max(1.0, inflationIndex);
        return fixed + getSalary() * 0.10 + deferredExpenses;
    }

    private double getEffectiveIncomeRate(Asset asset) {
        if (!"cdb".equals(asset.id) && !"tesouro".equals(asset.id) && !"fii".equals(asset.id)) {
            return asset.incomeRate;
        }
        return Math.max(0, asset.incomeRate + (benchmarkRate - 0.008));
    }

    public double getAssetMonthlyIncome(Asset asset) {
        if (asset == null) {
            return 0;
        }
        return asset.quantity * asset.price * getEffectiveIncomeRate(asset);
    }

    public double getMonthlyIncome() {
        double result = 0;
        for (Asset asset : assets) {
            result += getAssetMonthlyIncome(asset);
        }
        return result;
    }

    public double getMonthlyDividends() {
        double result = 0;
        for (Asset asset : assets) {
            if ("fii".equals(asset.id)) {
                result += getAssetMonthlyIncome(asset);
            }
        }
        return result;
    }

    public double getAssetReturn(Asset asset) {
        if (asset == null || asset.avgCost <= 0 || asset.quantity <= 0) {
            return 0;
        }
        return (asset.price - asset.avgCost) / asset.avgCost * 100;
    }

    public String getAssetReport(Asset asset) {
        if (asset == null) {
            return T("Ativo não encontrado.");
        }
        return asset.name + T("\nPreço: ") + money(asset.price) + T("  •  Quantidade: ") + asset.quantity
                + T("\nPreço médio: ") + money(asset.avgCost)
                + T("\nRetorno: ") + String.format(Locale.getDefault(), "%.2f", getAssetReturn(asset)) + "%"
                + T("\nRendimento mensal da posição: ") + money(getAssetMonthlyIncome(asset))
                + T("\nVolatilidade: ") + percent(asset.volatility);
    }

    public String getDifficultyName() {
        if (difficulty == DIFFICULTY_EASY) {
            return T("Iniciante");
        }
        if (difficulty == DIFFICULTY_HARD) {
            return T("Avançado");
        }
        return T("Intermediário");
    }

    public void cycleDifficulty() {
        difficulty = (difficulty + 1) % 3;
    }

    public String getInvestorProfileName() {
        if (investorProfile == 0) {
            return T("Conservador");
        }
        if (investorProfile == 2) {
            return T("Arrojado");
        }
        return T("Moderado");
    }

    public void cycleInvestorProfile() {
        investorProfile = (investorProfile + 1) % 3;
    }

    public void cycleLanguage() {
        if ("pt".equals(language)) {
            language = "en";
        } else if ("en".equals(language)) {
            language = "es";
        } else {
            language = "pt";
        }
    }

    public String getLanguageName() {
        if ("en".equals(language)) {
            return "English";
        }
        if ("es".equals(language)) {
            return T("Español");
        }
        return T("Português");
    }

    public void setPlayerName(String name) {
        if (name == null || name.trim().isEmpty()) {
            playerName = "Alex";
        } else {
            playerName = name.trim();
            if (playerName.length() > 24) {
                playerName = playerName.substring(0, 24);
            }
        }
    }

    public String getEquipmentName() {
        if (equipmentLevel >= 3) {
            return T("Escritório inteligente");
        }
        if (equipmentLevel == 2) {
            return T("Home office completo");
        }
        if (equipmentLevel == 1) {
            return T("Notebook profissional");
        }
        return T("Notebook básico");
    }

    public int getEquipmentCost() {
        return 500 * (equipmentLevel + 1);
    }

    public String buyEquipment() {
        if (equipmentLevel >= 3) {
            return T("Você já possui o melhor equipamento do jogo.");
        }
        int cost = getEquipmentCost();
        if (cash < cost) {
            return T("Saldo insuficiente. Equipamento custa ") + money(cost) + ".";
        }
        cash -= cost;
        equipmentLevel++;
        changeLife(0, 10);
        String result = T("Equipamento melhorado: ") + getEquipmentName()
                + T(". Salário e XP de trabalho aumentaram.");
        lastEvent = result;
        addStory(result);
        checkProgress();
        return result;
    }

    public String getLifeSummary() {
        return playerName + T("  •  Nível ") + getLevel() + T("  •  Energia ") + energy
                + T("%  •  Humor ") + mood + "% (" + getMoodName() + ")"
                + T("  •  Sequência ") + streak + T(" dias");
    }

    /** XP do próximo dia de trabalho: descanso, humor e constância mudam a recompensa. */
    public int getWorkXp() {
        int result = 1 + skillLevel / 2 + equipmentLevel;
        if (energy >= 80) {
            result++;
        } else if (energy < 30) {
            result--;
        }
        if (mood >= 80) {
            result++;
        } else if (mood < 30) {
            result--;
        }
        if (streak >= 3) {
            result++;
        }
        return Math.max(0, result);
    }

    public String getMoodName() {
        if (mood >= 80) {
            return T("animado");
        }
        if (mood < 30) {
            return T("desanimado");
        }
        return T("estável");
    }

    public String getEnergyAdvice() {
        if (energy < 30) {
            return T("Você está cansado: o trabalho rende menos XP. Descanse ou use as férias.");
        }
        if (energy < 60) {
            return T("Sua energia está intermediária. Um momento de lazer pode ajudar.");
        }
        return T("Você está com energia suficiente para produzir mais XP.");
    }

    public String getCareerPositionName() {
        if (promotionLevel >= 4) {
            return T("Gerente");
        }
        if (promotionLevel == 3) {
            return T("Líder de equipe");
        }
        if (promotionLevel == 2) {
            return T("Analista");
        }
        if (promotionLevel == 1) {
            return T("Assistente");
        }
        return T("Estagiário");
    }

    public int getPromotionRequiredLevel() {
        return 3 + promotionLevel;
    }

    public int getPromotionRequiredSkill() {
        return promotionLevel + 1;
    }

    public int getPromotionRequiredPerformance() {
        return 50 + promotionLevel * 10;
    }

    public String getPromotionRequirementText() {
        if (promotionLevel >= MAX_PROMOTION_LEVEL) {
            return T("Cargo máximo alcançado.");
        }
        return T("Requisitos: nível ") + getPromotionRequiredLevel() + T(", habilidade ")
                + getPromotionRequiredSkill() + T(" e desempenho ") + getPromotionRequiredPerformance() + "%.";
    }

    public String getCareerReport() {
        return T("Cargo: ") + getCareerPositionName() + T("\nDesempenho: ") + performance
                + T("%  •  Carga de trabalho: ") + workload + "%\n"
                + getPromotionRequirementText();
    }

    public String getCharacterReport() {
        return getLifeSummary() + T("\nSaúde: ") + health + T("%  •  Família: ") + familyScore
                + T("%  •  Relacionamentos: ") + relationshipScore + "%\n" + getCareerReport();
    }

    /** Lazer não consome um dia de trabalho, mas usa dinheiro e recupera energia e humor. */
    public String takeLeisure() {
        if (lastLeisureDay == currentDayKey()) {
            return T("Você já teve um momento de lazer hoje. Amanhã será uma nova oportunidade.");
        }
        if (cash < 100) {
            return T("Saldo insuficiente para um momento de lazer. Custo: R$ 100,00.");
        }
        if (energy >= 95 && mood >= 95) {
            return T("Você já está descansado e animado. Guarde seu dinheiro para outros planos.");
        }
        cash -= 100;
        lastLeisureDay = currentDayKey();
        changeLife(20, 25);
        changeWellbeing(8, 3, 5);
        lastEvent = T("Tarde de lazer e descanso: +20 de energia e +25 de humor.");
        addStory(lastEvent);
        return lastEvent;
    }

    public String spendTimeWithFamily() {
        if (lastFamilyDay == currentDayKey()) {
            return T("Você já passou tempo com sua família hoje.");
        }
        if (cash < 50) {
            return T("Saldo insuficiente para uma saída em família. Custo: R$ 50,00.");
        }
        cash -= 50;
        lastFamilyDay = currentDayKey();
        changeLife(5, 12);
        changeWellbeing(3, 15, 10);
        lastEvent = T("Tempo em família fortaleceu os vínculos e melhorou seu humor.");
        addStory(lastEvent);
        return lastEvent;
    }

    public String getStoryLogText() {
        if (storyLog.isEmpty()) {
            return T("Seu diário está vazio. Trabalhe, estude e viva novas histórias.");
        }
        StringBuilder result = new StringBuilder();
        int start = Math.max(0, storyLog.size() - 15);
        for (int i = start; i < storyLog.size(); i++) {
            result.append(storyLog.get(i)).append('\n');
        }
        return result.toString();
    }

    private void changeLife(int energyDelta, int moodDelta) {
        energy = clamp(energy + energyDelta, 0, 100);
        mood = clamp(mood + moodDelta, 0, 100);
    }

    private void changeWellbeing(int healthDelta, int familyDelta, int relationshipDelta) {
        health = clamp(health + healthDelta, 0, 100);
        familyScore = clamp(familyScore + familyDelta, 0, 100);
        relationshipScore = clamp(relationshipScore + relationshipDelta, 0, 100);
    }

    private int currentDayKey() {
        return month * 100 + elapsedDays;
    }

    private void addStory(String text) {
        if (text == null || text.trim().isEmpty()) {
            return;
        }
        storyLog.add(T("Mês ") + month + ": " + text);
        if (storyLog.size() > 40) {
            storyLog.remove(0);
        }
    }

    private String appendEventDetail(String base, String detail) {
        if (base == null || base.trim().isEmpty()) {
            return detail == null ? "" : detail;
        }
        if (detail == null || detail.trim().isEmpty()) {
            return base;
        }
        return base + (base.endsWith("\n") ? "" : "\n") + detail.trim();
    }

    private double getProfileRiskMultiplier() {
        if (investorProfile == 0) {
            return 0.75;
        }
        if (investorProfile == 2) {
            return 1.30;
        }
        return 1.0;
    }

    public double getRealCash() {
        return cash / Math.max(1.0, inflationIndex);
    }

    public double getRealNetWorth() {
        return netWorth() / Math.max(1.0, inflationIndex);
    }

    public String getEconomyText() {
        return T("Inflação mensal: ") + percent(inflationRate) + T("  •  Taxa básica: ")
                + percent(benchmarkRate) + T("  •  Índice de preços: ")
                + String.format(Locale.getDefault(), "%.2f", inflationIndex);
    }

    public int getCourseCost() {
        return 300 + skillLevel * 150;
    }

    public String takeCourse() {
        if (elapsedDays >= WORK_DAYS_PER_MONTH) {
            return T("O mês já foi completo. Feche o mês para começar outro.");
        }
        int cost = getCourseCost();
        if (cash < cost) {
            return T("Saldo insuficiente para fazer o curso. Custo: ") + money(cost) + ".";
        }
        cash -= cost;
        elapsedDays++;
        daysWorked++;
        recordWorkMissions();
        skillLevel++;
        coursesCompleted++;
        streak++;
        performance = clamp(performance + 8, 0, 100);
        workload = clamp(workload + 3, 0, 100);
        changeLife(-10, 5);
        changeWellbeing(-3, -1, -1);
        int oldLevel = getLevel();
        xp += 5 + skillLevel + equipmentLevel;
        marketTick();
        maybeTriggerCltEvent();
        if (getLevel() > oldLevel) {
            lastEvent = appendEventDetail(currentEvent, T(" Você concluiu um curso e subiu de nível!"));
        } else {
            lastEvent = appendEventDetail(currentEvent, T(" Curso concluído! Habilidade nível ") + skillLevel + ".");
        }
        addStory(T("Concluíram um curso e melhoraram as habilidades."));
        checkProgress();
        return T("Curso concluído! Custo: ") + money(cost) + T("  •  Habilidade: ") + skillLevel;
    }

    private static String percent(double value) {
        return String.format(Locale.getDefault(), "%.1f%%", value * 100);
    }

    public double netWorth() {
        double result = cash + getProjectSavings();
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

    public String getProjectName(String id) {
        if ("car".equals(id)) {
            return T("Carro");
        }
        if ("travel".equals(id)) {
            return T("Viagem");
        }
        if ("home".equals(id)) {
            return T("Reforma da casa");
        }
        if ("dream_trip".equals(id)) {
            return T("Viagem dos sonhos");
        }
        return T("Projeto");
    }

    public double getProjectTarget(String id) {
        if ("car".equals(id)) {
            return 30000;
        }
        if ("travel".equals(id)) {
            return 10000;
        }
        if ("home".equals(id)) {
            return 50000;
        }
        if ("dream_trip".equals(id)) {
            return 15000;
        }
        return 10000;
    }

    public double getProjectSaved(String id) {
        if ("car".equals(id)) {
            return carSaved;
        }
        if ("travel".equals(id)) {
            return travelSaved;
        }
        if ("home".equals(id)) {
            return homeSaved;
        }
        if ("dream_trip".equals(id)) {
            return dreamTripSaved;
        }
        return 0;
    }

    private void setProjectSaved(String id, double value) {
        if ("car".equals(id)) {
            carSaved = value;
        } else if ("travel".equals(id)) {
            travelSaved = value;
        } else if ("home".equals(id)) {
            homeSaved = value;
        } else if ("dream_trip".equals(id)) {
            dreamTripSaved = value;
        }
    }

    public double getProjectSavings() {
        return carSaved + travelSaved + homeSaved + dreamTripSaved;
    }

    public String selectProject(String id) {
        if (!java.util.Arrays.asList(PROJECT_IDS).contains(id)) {
            return T("Projeto não encontrado.");
        }
        activeProject = id;
        lastEvent = T("Projeto selecionado: ") + getProjectName(id) + ".";
        return lastEvent;
    }

    public String saveForProject(double amount) {
        if (Double.isNaN(amount) || Double.isInfinite(amount) || amount <= 0) {
            return T("Informe um valor maior que zero.");
        }
        if (amount > cash) {
            return T("Saldo insuficiente para guardar esse valor.");
        }
        if (completedProjects.contains(activeProject)) {
            return T("Este projeto já foi concluído. Selecione outro projeto.");
        }
        double saved = getProjectSaved(activeProject) + amount;
        setProjectSaved(activeProject, saved);
        cash -= amount;
        recordMission("daily_save", amount);
        if (saved >= getProjectTarget(activeProject)
                && !completedProjects.contains(activeProject)) {
            completedProjects.add(activeProject);
            lastEvent = T("Projeto realizado: ") + getProjectName(activeProject) + "!";
        } else {
            lastEvent = T("Guardado para ") + getProjectName(activeProject) + ": "
                    + money(saved) + T(" de ") + money(getProjectTarget(activeProject)) + ".";
        }
        addStory(lastEvent);
        checkProgress();
        return lastEvent;
    }

    public String getProjectsText() {
        StringBuilder result = new StringBuilder();
        for (String id : PROJECT_IDS) {
            double saved = getProjectSaved(id);
            double target = getProjectTarget(id);
            boolean completed = completedProjects.contains(id);
            result.append(completed ? T("[OK] ") : (id.equals(activeProject) ? "*> " : "[  ] "))
                    .append(getProjectName(id)).append(": ").append(money(saved))
                    .append(T(" de ")).append(money(target)).append('\n');
        }
        return result.toString();
    }

    public String work() {
        if (elapsedDays >= WORK_DAYS_PER_MONTH) {
            return T("O mês já foi completo. Feche o mês para começar outro.");
        }
        elapsedDays++;
        daysWorked++;
        recordWorkMissions();
        int earnedXp = getWorkXp();
        streak++;
        performance = clamp(performance + 2, 0, 100);
        workload = clamp(workload + 2, 0, 100);
        changeLife(-8, 2);
        changeWellbeing(-2, -1, -1);
        int oldLevel = getLevel();
        xp += earnedXp;
        String bonus = "";
        if (random.nextDouble() < 0.12) {
            cash += 150;
            bonus = T(" Bônus de R$ 150!");
        }
        marketTick();
        maybeTriggerCltEvent();
        lastEvent = appendEventDetail(currentEvent, bonus);
        if (getLevel() > oldLevel) {
            lastEvent = appendEventDetail(lastEvent, T(" Nível ") + getLevel() + T(" alcançado! Salário agora é ")
                    + money(getSalary()) + ".");
        }
        addStory(T("Trabalhou e avançou na rotina. Energia: ") + energy + "%.");
        checkProgress();
        return appendEventDetail(T("Dia concluído!"), bonus);
    }

    public String workFromHome() {
        if (elapsedDays >= WORK_DAYS_PER_MONTH) {
            return T("O mês já foi completo. Feche o mês para começar outro.");
        }
        elapsedDays++;
        daysWorked++;
        homeOfficeDays++;
        recordWorkMissions();
        int earnedXp = getWorkXp();
        streak++;
        performance = clamp(performance + 1, 0, 100);
        workload = clamp(workload + 1, 0, 100);
        changeLife(-5, 4);
        changeWellbeing(-1, 0, 0);
        int oldLevel = getLevel();
        xp += earnedXp;
        marketTick();
        maybeTriggerCltEvent();
        lastEvent = appendEventDetail(currentEvent, T(" Dia concluído em home office."));
        if (getLevel() > oldLevel) {
            lastEvent = appendEventDetail(lastEvent, T(" Nível ") + getLevel() + T(" alcançado!"));
        }
        addStory(T("Trabalhou em home office e ganhou novas possibilidades."));
        checkProgress();
        return T("Dia de home office registrado!");
    }

    public String takeVacation() {
        if (elapsedDays >= WORK_DAYS_PER_MONTH) {
            return T("O mês já foi completo. Feche o mês para começar outro.");
        }
        elapsedDays++;
        vacationDays++;
        streak = 0;
        workload = clamp(workload - 20, 0, 100);
        changeLife(35, 15);
        changeWellbeing(20, 8, 8);
        marketTick();
        lastEvent = appendEventDetail(currentEvent, T(" Você tirou um dia de férias."));
        addStory(T("Dia de férias para descansar e recarregar a energia."));
        checkProgress();
        return T("Dia de férias registrado.");
    }

    public String addOvertime() {
        if (elapsedDays >= WORK_DAYS_PER_MONTH) {
            return T("O mês já foi completo. Feche o mês para começar outro.");
        }
        if (overtimeHours >= 20) {
            return T("Você já atingiu o limite de 20 horas extras no mês.");
        }
        elapsedDays++;
        daysWorked++;
        recordWorkMissions();
        recordMission("weekly_overtime", 2);
        overtimeHours = Math.min(20, overtimeHours + 2);
        streak++;
        int earnedXp = Math.max(1, getWorkXp() / 2);
        xp += earnedXp;
        performance = clamp(performance - 2, 0, 100);
        workload = clamp(workload + 8, 0, 100);
        changeLife(-5, -3);
        changeWellbeing(-5, -3, -3);
        marketTick();
        maybeTriggerCltEvent();
        lastEvent = T("Foi registrado um dia de trabalho com 2 horas extras.");
        addStory(lastEvent);
        checkProgress();
        return T("Horas extras registradas: ") + overtimeHours + T("h no mês.");
    }

    public String requestPromotion() {
        if (promotionLevel >= MAX_PROMOTION_LEVEL) {
            return T("Você já alcançou o cargo máximo no simulador.");
        }
        if (lastPromotionMonth == month) {
            return T("Você já pediu uma promoção neste mês.");
        }
        if (getLevel() < getPromotionRequiredLevel()) {
            return T("Nível insuficiente. ") + getPromotionRequirementText();
        }
        if (skillLevel < getPromotionRequiredSkill()) {
            return T("Habilidade insuficiente. ") + getPromotionRequirementText();
        }
        if (performance < getPromotionRequiredPerformance()) {
            return T("Desempenho insuficiente. ") + getPromotionRequirementText();
        }
        promotionLevel++;
        lastPromotionMonth = month;
        performance = clamp(performance - 10, 0, 100);
        workload = clamp(workload + 10, 0, 100);
        changeLife(0, 10);
        lastEvent = T("Promoção para ") + getCareerPositionName() + T("! Novo salário: ")
                + money(getSalary()) + T(" por mês.");
        addStory(lastEvent);
        checkProgress();
        return lastEvent;
    }

    public String getAgenda() {
        String[] days = {T("Segunda"), T("Terça"), T("Quarta"), T("Quinta"), T("Sexta"), T("Sábado"), T("Domingo")};
        String[] tasks = {
                T("Planejar gastos e metas"), T("Trabalhar e registrar resultados"),
                T("Revisar a carteira"), T("Registrar horas extras"), T("Conferir contas"),
                T("Descansar e revisar metas"), T("Preparar o próximo mês")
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

    private static final String[] MISSION_IDS = {
            "daily_work", "daily_invest", "daily_save", "daily_diversify",
            "weekly_work", "weekly_invest", "weekly_diversify", "weekly_overtime"
    };

    private void refreshMissions() {
        int week = (month - 1) * 3 + elapsedDays / 7;
        int dayKey = currentDayKey();
        if (dailyMissionDay != dayKey) {
            dailyMissionDay = dayKey;
            dailyClaimedMissions.clear();
            dailyMissionProgress.clear();
        }
        if (weeklyMissionWeek != week) {
            weeklyMissionWeek = week;
            weeklyClaimedMissions.clear();
            weeklyMissionProgress.clear();
        }
    }

    private void recordMission(String id, double amount) {
        if (amount <= 0) {
            return;
        }
        refreshMissions();
        java.util.HashMap<String, Double> progress = isWeeklyMission(id)
                ? weeklyMissionProgress : dailyMissionProgress;
        double current = progress.containsKey(id) ? progress.get(id) : 0;
        progress.put(id, current + amount);
    }

    private void recordWorkMissions() {
        recordMission("daily_work", 1);
        recordMission("weekly_work", 1);
    }

    private boolean isWeeklyMission(String id) {
        return id != null && id.startsWith("weekly_");
    }

    public String getMissionTitle(String id) {
        if ("daily_work".equals(id)) {
            return T("Dia produtor");
        }
        if ("daily_invest".equals(id)) {
            return T("Primeiro aporte");
        }
        if ("daily_save".equals(id)) {
            return T("Guarda dinheiro");
        }
        if ("daily_diversify".equals(id)) {
            return T("Dois ativos");
        }
        if ("weekly_work".equals(id)) {
            return T("Semana de trabalho");
        }
        if ("weekly_invest".equals(id)) {
            return T("Carteira crescendo");
        }
        if ("weekly_diversify".equals(id)) {
            return T("Diversificação");
        }
        if ("weekly_overtime".equals(id)) {
            return T("Horas extras");
        }
        return T("Missão");
    }

    private double getMissionTarget(String id) {
        if ("daily_work".equals(id)) {
            return 1;
        }
        if ("daily_invest".equals(id)) {
            return 100;
        }
        if ("daily_save".equals(id)) {
            return 1000;
        }
        if ("daily_diversify".equals(id)) {
            return 2;
        }
        if ("weekly_work".equals(id)) {
            return 5;
        }
        if ("weekly_invest".equals(id)) {
            return 1000;
        }
        if ("weekly_diversify".equals(id)) {
            return 3;
        }
        if ("weekly_overtime".equals(id)) {
            return 4;
        }
        return 1;
    }

    private double getMissionProgress(String id) {
        refreshMissions();
        java.util.HashMap<String, Double> progress = isWeeklyMission(id)
                ? weeklyMissionProgress : dailyMissionProgress;
        Double value = progress.get(id);
        return value == null ? 0 : value;
    }

    private double getMissionReward(String id) {
        return isWeeklyMission(id) ? 300 : 100;
    }

    private boolean isMissionClaimed(String id) {
        return isWeeklyMission(id) ? weeklyClaimedMissions.contains(id)
                : dailyClaimedMissions.contains(id);
    }

    public String[] getMissionIds() {
        return MISSION_IDS.clone();
    }

    public String getMissionsText() {
        refreshMissions();
        StringBuilder result = new StringBuilder();
        result.append(T("Missões do dia\n"));
        for (String id : MISSION_IDS) {
            if (!isWeeklyMission(id)) {
                result.append(missionLine(id));
            }
        }
        result.append(T("\nMissões da semana\n"));
        for (String id : MISSION_IDS) {
            if (isWeeklyMission(id)) {
                result.append(missionLine(id));
            }
        }
        return result.toString();
    }

    private String missionLine(String id) {
        double target = getMissionTarget(id);
        double progress = Math.min(target, getMissionProgress(id));
        boolean claimed = isMissionClaimed(id);
        boolean currency = id.endsWith("invest") || id.endsWith("save");
        String currentText = currency ? money(progress) : String.format(Locale.getDefault(), "%.0f", progress);
        String targetText = currency ? money(target) : String.format(Locale.getDefault(), "%.0f", target);
        return (claimed ? T("[OK] ") : "[  ] ") + getMissionTitle(id) + " — " + currentText
                + T(" de ") + targetText + T("  •  Recompensa: ") + money(getMissionReward(id)) + "\n";
    }

    public String claimMission(String id) {
        refreshMissions();
        if (!java.util.Arrays.asList(MISSION_IDS).contains(id)) {
            return T("Missão não encontrada.");
        }
        if (isMissionClaimed(id)) {
            return T("Esta missão já foi resgatada.");
        }
        if (getMissionProgress(id) < getMissionTarget(id)) {
            return T("A meta desta missão ainda não foi atingida.");
        }
        double reward = getMissionReward(id);
        cash += reward;
        if (isWeeklyMission(id)) {
            weeklyClaimedMissions.add(id);
        } else {
            dailyClaimedMissions.add(id);
        }
        lastEvent = T("Missão concluída: ") + getMissionTitle(id) + T("  •  Recompensa: ")
                + money(reward) + ".";
        addStory(lastEvent);
        checkProgress();
        return lastEvent;
    }

    public boolean hasPendingCltEvent() {
        return pendingCltEvent != null && !pendingCltEvent.isEmpty();
    }

    private void maybeTriggerCltEvent() {
        if (hasPendingCltEvent() || random.nextDouble() >= 0.08) {
            return;
        }
        String[] ids = {"layoff", "health", "car", "equipment", "family"};
        pendingCltEvent = ids[random.nextInt(ids.length)];
        currentEvent = getPendingCltEventTitle();
        lastEvent = appendEventDetail(currentEvent, getPendingCltEventDescription());
    }

    public String getPendingCltEventTitle() {
        if ("layoff".equals(pendingCltEvent)) {
            return T("Imprevisto no emprego");
        }
        if ("health".equals(pendingCltEvent)) {
            return T("Despesa de saúde");
        }
        if ("car".equals(pendingCltEvent)) {
            return T("Carro precisando de conserto");
        }
        if ("equipment".equals(pendingCltEvent)) {
            return T("Equipamento quebrou");
        }
        if ("family".equals(pendingCltEvent)) {
            return T("Conflito familiar");
        }
        if ("family_conflict".equals(pendingCltEvent)) {
            return T("Conflito familiar adiado");
        }
        return T("Imprevisto de CLT");
    }

    public String getPendingCltEventDescription() {
        if ("layoff".equals(pendingCltEvent)) {
            return T("Sua empresa cortou vagas. Como você quer agir?");
        }
        if ("health".equals(pendingCltEvent)) {
            return T("Há uma despesa médica no seu orçamento. Como você vai pagar?");
        }
        if ("car".equals(pendingCltEvent)) {
            return T("O carro precisa de um conserto. Qual será a sua escolha?");
        }
        if ("equipment".equals(pendingCltEvent)) {
            return T("Seu equipamento de trabalho quebrou. O que você fará?");
        }
        if ("family".equals(pendingCltEvent)) {
            return T("Sua família precisa de você. Como você vai dividir sua atenção?");
        }
        if ("family_conflict".equals(pendingCltEvent)) {
            return T("O conflito adiado voltou. Como você vai resolver?");
        }
        return T("Um imprevisto aconteceu na sua rotina.");
    }

    public String[] getPendingCltEventOptions() {
        if ("layoff".equals(pendingCltEvent)) {
            return new String[]{T("Procurar novo emprego (-R$ 200 e -5 XP)"), T("Usar a reserva (-R$ 600)")};
        }
        if ("health".equals(pendingCltEvent)) {
            return new String[]{T("Pagar do bolso (-R$ 300)"), T("Usar o seguro (-R$ 100)")};
        }
        if ("car".equals(pendingCltEvent)) {
            return new String[]{T("Consertar agora (-R$ 400)"),
                    T("Atrasar o conserto (-R$ 100 agora + R$ 300 no próximo mês)")};
        }
        if ("equipment".equals(pendingCltEvent)) {
            return new String[]{T("Comprar um novo (-R$ 250 e +1 habilidade)"), T("Continuar com o antigo (-2 XP)")};
        }
        if ("family".equals(pendingCltEvent)) {
            return new String[]{T("Priorizar a família (-R$ 150)"), T("Priorizar o trabalho (evento adiado)")};
        }
        if ("family_conflict".equals(pendingCltEvent)) {
            return new String[]{T("Resolver o conflito (-R$ 200)"), T("Ignorar as consequências")};
        }
        return new String[]{T("Continuar")};
    }

    private double chargeExpense(double amount) {
        double safeAmount = Math.max(0, amount);
        cash = Math.max(0, cash);
        double paid = Math.min(cash, safeAmount);
        cash -= paid;
        double remaining = safeAmount - paid;
        if (remaining > 0) {
            deferredExpenses += remaining;
        }
        return remaining;
    }

    private String withDeferredNotice(String result, double remaining) {
        if (remaining <= 0) {
            return result;
        }
        return result + T(" Saldo insuficiente: ") + money(remaining) + T(" adiados para o próximo mês.");
    }

    private void triggerDelayedEventIfNeeded() {
        if (delayedEvent == null || delayedEvent.isEmpty() || delayedEventMonth > month
                || hasPendingCltEvent()) {
            return;
        }
        pendingCltEvent = delayedEvent;
        delayedEvent = "";
        delayedEventMonth = 0;
        currentEvent = getPendingCltEventTitle();
        addStory(T("Um acontecimento adiado voltou: ") + currentEvent);
    }

    public String resolveCltEvent(int option) {
        if (!hasPendingCltEvent()) {
            return T("Não há nenhum imprevisto pendente.");
        }
        String[] options = getPendingCltEventOptions();
        if (option < 0 || option >= options.length) {
            return T("Opção inválida.");
        }
        String id = pendingCltEvent;
        pendingCltEvent = "";
        String result;
        double remaining = 0;
        if ("layoff".equals(id)) {
            if (option == 0) {
                remaining = chargeExpense(200);
                xp = Math.max(0, xp - 5);
                result = T("Você iniciou a busca por um novo emprego.");
            } else {
                remaining = chargeExpense(600);
                result = T("Você usou parte da reserva para atravessar o período.");
            }
        } else if ("health".equals(id)) {
            remaining = chargeExpense(option == 0 ? 300 : 100);
            result = option == 0 ? T("Despesa médica paga do bolso.") : T("Seguro cobriu parte da despesa.");
        } else if ("car".equals(id)) {
            if (option == 0) {
                remaining = chargeExpense(400);
                result = T("Carro consertado agora.");
            } else {
                remaining = chargeExpense(100);
                deferredExpenses += 300;
                result = T("Conserto adiado. Há R$ 300 adicionais no próximo mês.");
            }
        } else if ("equipment".equals(id)) {
            if (option == 0) {
                remaining = chargeExpense(250);
                if (remaining <= 0) {
                    skillLevel++;
                    result = T("Novo equipamento comprado. Habilidade nível ") + skillLevel + ".";
                } else {
                    result = T("A compra do equipamento foi adiada por falta de saldo.");
                }
            } else {
                xp = Math.max(0, xp - 2);
                result = T("Você continuou com o equipamento antigo e perdeu produtividade.");
            }
        } else if ("family".equals(id)) {
            if (option == 0) {
                remaining = chargeExpense(150);
                changeWellbeing(0, 15, 10);
                changeLife(0, 10);
                result = T("Você priorizou a família e fortaleceu os vínculos.");
            } else {
                changeWellbeing(0, -15, -10);
                changeLife(0, -10);
                delayedEvent = "family_conflict";
                delayedEventMonth = month + 1;
                result = T("Você priorizou o trabalho. O conflito familiar será retomado no próximo mês.");
            }
        } else if ("family_conflict".equals(id)) {
            if (option == 0) {
                remaining = chargeExpense(200);
                changeWellbeing(0, 20, 15);
                changeLife(0, 15);
                result = T("Você resolveu o conflito familiar e restaurou a tranquilidade.");
            } else {
                changeWellbeing(0, -10, -20);
                changeLife(0, -20);
                result = T("Você ignorou o conflito. Os vínculos sofreram.");
            }
        } else {
            result = T("Imprevisto resolvido.");
        }
        if ("layoff".equals(id)) {
            streak = 0;
            performance = clamp(performance - 15, 0, 100);
            workload = clamp(workload + 10, 0, 100);
            changeLife(-10, -20);
            changeWellbeing(-5, -10, -10);
        } else if ("health".equals(id)) {
            changeLife(-5, -10);
            changeWellbeing(-15, 0, 0);
        } else if ("car".equals(id)) {
            changeLife(0, -5);
            changeWellbeing(0, -2, -2);
        } else if ("equipment".equals(id)) {
            changeLife(0, option == 0 ? 5 : -5);
        }
        result = withDeferredNotice(result, remaining);
        addStory(result);
        lastEvent = result;
        checkProgress();
        triggerDelayedEventIfNeeded();
        return result;
    }

    public void marketTick() {
        for (Asset asset : assets) {
            double change = (random.nextDouble() - 0.5) * asset.volatility * 2
                    * difficultyVolatilityMultiplier() * getProfileRiskMultiplier();
            asset.price = Math.max(1, asset.price * (1 + change));
            addPriceHistory(asset);
        }

        if (random.nextDouble() < 0.28) {
            applyMarketEvent();
        } else {
            String[] headlines = {
                    T("O mercado abriu em alta. Bom momento para revisar a carteira."),
                    T("Investidores comemoram um dia de oscilações animadas."),
                    T("Notícias favoráveis movimentam os ativos hoje."),
                    T("O mercado recuou um pouco; calma é parte do jogo."),
                    T("Analistas discutem a direção da economia."),
                    T("Um novo dia de cotações começou!")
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
                T("Alta nas ações"), T("Crise nas ações"), T("Juros atrativos"),
                T("Imóveis valorizados"), T("Ouro em alta"), T("Cripto em euforia"),
                T("Tesouro em destaque"), T("Crise geral do mercado")
        };
        String[] descriptions = {
                T("As ações subiram 25% neste evento."), T("As ações caíram 22% neste evento."),
                T("O CDB subiu 12% com novos juros."), T("Os FII subiram 18%."),
                T("O ouro subiu 20% entre os investidores."), T("A cripto fictícia subiu 35%."),
                T("Os títulos do tesouro subiram 15%."), T("Todos os ativos caíram 15%.")
        };
        double[] multipliers = {1.25, 0.78, 1.12, 1.18, 1.20, 1.35, 1.15, 0.85};
        int index = random.nextInt(ids.length);
        String id = ids[index];
        double multiplier = 1 + (multipliers[index] - 1) * getProfileRiskMultiplier();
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
            return T("Ativo não encontrado.");
        }
        if (quantity <= 0) {
            return T("A quantidade deve ser maior que zero.");
        }
        double gross = asset.price * quantity;
        double fee = gross * BUY_FEE_RATE;
        double total = gross + fee;
        if (total > cash) {
            return T("Saldo insuficiente para esta compra, incluindo a taxa de ") + money(fee) + ".";
        }
        double oldQuantity = asset.quantity;
        asset.avgCost = (asset.avgCost * oldQuantity + total) / (oldQuantity + quantity);
        asset.quantity += quantity;
        recordMission("daily_invest", gross);
        recordMission("weekly_invest", gross);
        if (oldQuantity == 0) {
            recordMission("daily_diversify", 1);
            recordMission("weekly_diversify", 1);
        }
        cash -= total;
        totalFeesPaid += fee;
        lastEvent = T("Compra concluída: ") + quantity + " " + asset.name + T(" por ")
                + money(gross) + T("  •  Taxa: ") + money(fee) + ".";
        addStory(lastEvent);
        checkProgress();
        return T("Compra realizada com sucesso! Taxa: ") + money(fee) + ".";
    }

    public String sellAsset(String id, int quantity) {
        Asset asset = findAsset(id);
        if (asset == null) {
            return T("Ativo não encontrado.");
        }
        if (quantity <= 0) {
            return T("A quantidade deve ser maior que zero.");
        }
        if (asset.quantity < quantity) {
            return T("Você não possui essa quantidade.");
        }
        double gross = asset.price * quantity;
        double fee = gross * SELL_FEE_RATE;
        double gain = Math.max(0, (asset.price - asset.avgCost) * quantity);
        double tax = gain * CAPITAL_GAINS_RATE;
        double net = gross - fee - tax;
        realizedGain += (asset.price - asset.avgCost) * quantity - fee - tax;
        totalFeesPaid += fee;
        totalTaxesPaid += tax;
        asset.quantity -= quantity;
        if (asset.quantity == 0) {
            asset.avgCost = 0;
        }
        cash += net;
        hasSold = true;
        lastEvent = T("Venda concluída: ") + quantity + " " + asset.name + T("  •  Líquido: ")
                + money(net) + T("  •  Taxa: ") + money(fee) + T("  •  Imposto: ") + money(tax) + ".";
        addStory(lastEvent);
        checkProgress();
        return T("Venda realizada com sucesso! Líquido: ") + money(net) + ".";
    }

    public String closeMonth() {
        if (!canCloseMonth()) {
            return T("Complete os 20 dias do mês antes de fechar as contas.");
        }
        double salary = getMonthSalary();
        double expenses = getMonthlyExpenses();
        double income = getMonthlyIncome();
        int unpaidVacation = getUnpaidVacationDays();
        deferredExpenses = 0;
        cash = Math.max(0, cash) + salary + income;
        double remaining = chargeExpense(expenses);
        inflationIndex *= 1 + inflationRate;
        inflationRate = 0.005 + random.nextDouble() * 0.015;
        benchmarkRate = 0.004 + random.nextDouble() * 0.012;
        recordHistory();

        String summary = T("Mês ") + month + T(" encerrado\n")
                + T("Salário e extras: +") + money(salary) + "\n"
                + T("Despesas: -") + money(expenses) + "\n"
                + T("Rendimentos: +") + money(income);
        if (unpaidVacation > 0) {
            summary += T("\nFérias não pagas: ") + unpaidVacation + T(" dia(s)");
        }
        if (remaining > 0) {
            summary += T("\nDespesa adiada: ") + money(remaining);
        }
        month++;
        elapsedDays = 0;
        daysWorked = 0;
        vacationDays = 0;
        homeOfficeDays = 0;
        overtimeHours = 0;
        workload = clamp(workload - 15, 0, 100);
        performance = clamp(performance + 1, 0, 100);
        marketTick();
        addHistoryEntry();
        triggerDelayedEventIfNeeded();
        lastEvent = summary + "\n" + currentEvent;
        changeLife(25, 5);
        changeWellbeing(10, 5, 5);
        addStory(T("Mês ") + (month - 1) + T(" encerrado. Balanço financeiro e uma nova rotina começaram."));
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
        checkChallenges();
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
                newUnlocks += T("Conquista: ") + getAchievementName(i) + "\n";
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
        result.append(goalLine(T("Reserva de emergência"), cash, 3000,
                completedGoals.contains("emergency"), true));
        result.append(goalLine(T("Primeiro investimento"), investedValue() > 0 ? 1 : 0, 1,
                completedGoals.contains("first_investment"), false));
        result.append(goalLine(T("Patrimônio de um milhão"), netWorth(), 1000000,
                completedGoals.contains("millionaire"), true));
        result.append(goalLine(T("Entrada de imóvel"), cash, 50000,
                completedGoals.contains("home"), true));
        result.append(goalLine(T("Aposentadoria"), netWorth(), 500000,
                completedGoals.contains("retirement"), true));
        result.append(goalLine(T("Carteira com 3 ativos"), diversifiedCount(), 3,
                completedGoals.contains("diversified"), false));
        result.append(goalLine(T("Alcançar o nível 5"), getLevel(), 5,
                completedGoals.contains("level5"), false));
        result.append(goalLine(T("Jogar por 6 meses"), month - 1, 6,
                completedGoals.contains("six_months"), false));
        return result.toString();
    }

    private String goalLine(String name, double current, double target, boolean completed,
                            boolean currency) {
        double progress = target == 0 ? 0 : Math.min(100, current / target * 100);
        String currentText = currency ? money(current)
                : String.format(Locale.getDefault(), "%.0f", current);
        String targetText = currency ? money(target)
                : String.format(Locale.getDefault(), "%.0f", target);
        return (completed ? T("[OK] ") : "[  ] ") + name + " — " + currentText
                + T(" de ") + targetText + " ("
                + String.format(Locale.getDefault(), "%.0f", progress) + "%)\n";
    }

    public String getAchievementsText() {
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < ACHIEVEMENT_IDS.length; i++) {
            result.append(hasAchievement(ACHIEVEMENT_IDS[i]) ? T("[OK] ") : "[  ] ")
                    .append(getAchievementName(i)).append('\n');
        }
        return result.toString();
    }

    public String getHistoryText() {
        if (history.isEmpty()) {
            return T("Nenhum histórico salvo ainda.");
        }
        StringBuilder result = new StringBuilder();
        int start = Math.max(0, history.size() - 12);
        for (int i = start; i < history.size(); i++) {
            HistoryEntry entry = history.get(i);
            result.append(T("Mês ")).append(entry.month).append(T(": patrimônio "))
                    .append(money(entry.netWorth)).append(T(" • dinheiro "))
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

    public double getReturnPercent() {
        double costBasis = 0;
        for (Asset asset : assets) {
            costBasis += asset.avgCost * asset.quantity;
        }
        if (costBasis <= 0) {
            return 0;
        }
        return (investedValue() - costBasis) / costBasis * 100;
    }

    public String getPortfolioRisk() {
        double total = investedValue();
        if (total <= 0) {
            return T("Sem posições — perfil ") + getInvestorProfileName();
        }
        double weightedVolatility = 0;
        for (Asset asset : assets) {
            weightedVolatility += asset.quantity * asset.price * asset.volatility;
        }
        double risk = weightedVolatility / total;
        String level = risk < 0.05 ? T("Baixo") : (risk < 0.12 ? T("Médio") : T("Alto"));
        return level + T("  •  perfil ") + getInvestorProfileName();
    }

    private double correlation(ArrayList<Float> first, ArrayList<Float> second) {
        int count = Math.min(first.size(), second.size());
        if (count < 3) {
            return 0;
        }
        int firstStart = first.size() - count;
        int secondStart = second.size() - count;
        double firstMean = 0;
        double secondMean = 0;
        for (int i = 0; i < count; i++) {
            firstMean += first.get(firstStart + i);
            secondMean += second.get(secondStart + i);
        }
        firstMean /= count;
        secondMean /= count;
        double covariance = 0;
        double firstVariance = 0;
        double secondVariance = 0;
        for (int i = 0; i < count; i++) {
            double a = first.get(firstStart + i) - firstMean;
            double b = second.get(secondStart + i) - secondMean;
            covariance += a * b;
            firstVariance += a * a;
            secondVariance += b * b;
        }
        double denominator = Math.sqrt(firstVariance * secondVariance);
        return denominator == 0 ? 0 : covariance / denominator;
    }

    public double getAverageCorrelation() {
        double total = 0;
        int pairs = 0;
        for (int i = 0; i < assets.size(); i++) {
            for (int j = i + 1; j < assets.size(); j++) {
                total += correlation(assets.get(i).history, assets.get(j).history);
                pairs++;
            }
        }
        return pairs == 0 ? 0 : total / pairs;
    }

    public String getPortfolioReport() {
        double costBasis = 0;
        String best = "—";
        String worst = "—";
        double bestReturn = -Double.MAX_VALUE;
        double worstReturn = Double.MAX_VALUE;
        for (Asset asset : assets) {
            if (asset.quantity <= 0) {
                continue;
            }
            costBasis += asset.avgCost * asset.quantity;
            double assetReturn = asset.avgCost > 0
                    ? (asset.price - asset.avgCost) / asset.avgCost * 100 : 0;
            if (assetReturn > bestReturn) {
                bestReturn = assetReturn;
                best = asset.name + " (" + String.format(Locale.getDefault(), "%.1f", assetReturn) + "%)";
            }
            if (assetReturn < worstReturn) {
                worstReturn = assetReturn;
                worst = asset.name + " (" + String.format(Locale.getDefault(), "%.1f", assetReturn) + "%)";
            }
        }
        if (best.equals("—")) {
            best = T("Nenhum ativo na carteira");
            worst = T("Nenhum ativo na carteira");
        }
        return T("Patrimônio: ") + money(netWorth()) + T("  •  valor real: ") + money(getRealNetWorth()) + "\n"
                + T("Investido: ") + money(investedValue()) + T("  •  retorno: ")
                + String.format(Locale.getDefault(), "%.1f", getReturnPercent()) + "%\n"
                + T("Melhor ativo: ") + best + T("\nPior ativo: ") + worst + "\n"
                + T("Risco: ") + getPortfolioRisk() + "\n"
                + T("Taxas pagas: ") + money(totalFeesPaid) + T("  •  Impostos: ") + money(totalTaxesPaid)
                + T("\nResultado realizado: ") + money(realizedGain) + "\n"
                + T("Rendimentos mensais: ") + money(getMonthlyIncome())
                + T("  •  Dividendos de FII: ") + money(getMonthlyDividends()) + "\n"
                + T("Correlação média da carteira: ")
                + String.format(Locale.getDefault(), "%.2f", getAverageCorrelation()) + "\n"
                + getEconomyText();
    }

    private static final String[] CHALLENGE_IDS = {"double_6", "million_12", "diversified_6"};

    private String getChallengeTitle(String id) {
        if ("double_6".equals(id)) {
            return T("Dobrar o patrimônio em 6 meses");
        }
        if ("million_12".equals(id)) {
            return T("Um milhão em 12 meses");
        }
        return T("Carteira diversificada em 6 meses");
    }

    private double getChallengeTarget(String id) {
        if ("double_6".equals(id)) {
            return challengeBaseline * 2;
        }
        if ("million_12".equals(id)) {
            return 1000000;
        }
        return 3;
    }

    private int getChallengeDeadline(String id) {
        return challengeStartMonth + ("million_12".equals(id) ? 12 : 6);
    }

    private double getChallengeProgress(String id) {
        return "diversified_6".equals(id) ? diversifiedCount() : netWorth();
    }

    private boolean isChallengeDone(String id) {
        return getChallengeProgress(id) >= getChallengeTarget(id);
    }

    private void checkChallenges() {
        for (String id : CHALLENGE_IDS) {
            if (failedChallenges.contains(id)) {
                continue;
            }
            if (isChallengeDone(id)) {
                boolean alreadyCompleted = completedChallenges.contains(id);
                if (!alreadyCompleted) {
                    completedChallenges.add(id);
                }
                if (!rewardedChallenges.contains(id)) {
                    rewardedChallenges.add(id);
                    double reward = "double_6".equals(id) ? 500 : ("million_12".equals(id) ? 1000 : 300);
                    cash += reward;
                    lastEvent = T("Desafio concluído: ") + getChallengeTitle(id) + T("  •  Recompensa: ")
                            + money(reward) + ".";
                }
            } else if (month > getChallengeDeadline(id)) {
                failedChallenges.add(id);
            }
        }
    }

    public String getChallengesText() {
        StringBuilder result = new StringBuilder();
        for (String id : CHALLENGE_IDS) {
            boolean completed = completedChallenges.contains(id);
            boolean rewarded = rewardedChallenges.contains(id);
            boolean failed = failedChallenges.contains(id) || month > getChallengeDeadline(id);
            String status = rewarded ? T("Recompensado") : (completed ? T("Concluído") : (failed ? T("Falhou") : T("Em andamento")));
            double target = getChallengeTarget(id);
            double progress = getChallengeProgress(id);
            boolean currency = !"diversified_6".equals(id);
            String currentText = currency ? money(progress)
                    : String.format(Locale.getDefault(), "%.0f", progress);
            String targetText = currency ? money(target)
                    : String.format(Locale.getDefault(), "%.0f", target);
            result.append((completed || rewarded) ? T("[OK] ") : "[  ] ").append(getChallengeTitle(id))
                    .append(" — ").append(currentText).append(T(" de ")).append(targetText)
                    .append(T("  •  prazo: mês ")).append(getChallengeDeadline(id))
                    .append("  •  ").append(status).append('\n');
        }
        return result.toString();
    }

    public String restartChallenges() {
        completedChallenges.clear();
        failedChallenges.clear();
        challengeStartMonth = month;
        challengeBaseline = netWorth();
        lastEvent = T("Desafios reiniciados a partir do mês ") + month + ".";
        return lastEvent;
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
        properties.setProperty("investorProfile", String.valueOf(investorProfile));
        properties.setProperty("inflationRate", String.valueOf(inflationRate));
        properties.setProperty("benchmarkRate", String.valueOf(benchmarkRate));
        properties.setProperty("inflationIndex", String.valueOf(inflationIndex));
        properties.setProperty("totalFeesPaid", String.valueOf(totalFeesPaid));
        properties.setProperty("totalTaxesPaid", String.valueOf(totalTaxesPaid));
        properties.setProperty("realizedGain", String.valueOf(realizedGain));
        properties.setProperty("skillLevel", String.valueOf(skillLevel));
        properties.setProperty("coursesCompleted", String.valueOf(coursesCompleted));
        properties.setProperty("pendingCltEvent", pendingCltEvent == null ? "" : pendingCltEvent);
        properties.setProperty("deferredExpenses", String.valueOf(deferredExpenses));
        properties.setProperty("project.active", activeProject);
        for (String id : PROJECT_IDS) {
            properties.setProperty("project." + id + ".saved", String.valueOf(getProjectSaved(id)));
        }
        properties.setProperty("completedProjects", join(completedProjects));
        properties.setProperty("dailyMissionDay", String.valueOf(dailyMissionDay));
        properties.setProperty("weeklyMissionWeek", String.valueOf(weeklyMissionWeek));
        properties.setProperty("dailyClaimedMissions", join(dailyClaimedMissions));
        properties.setProperty("weeklyClaimedMissions", join(weeklyClaimedMissions));
        properties.setProperty("challengeStartMonth", String.valueOf(challengeStartMonth));
        properties.setProperty("challengeBaseline", String.valueOf(challengeBaseline));
        properties.setProperty("completedChallenges", join(completedChallenges));
        properties.setProperty("failedChallenges", join(failedChallenges));
        properties.setProperty("darkMode", String.valueOf(darkMode));
        properties.setProperty("soundEnabled", String.valueOf(soundEnabled));
        properties.setProperty("vibrationEnabled", String.valueOf(vibrationEnabled));
        properties.setProperty("language", language == null ? "pt" : language);
        properties.setProperty("playerName", playerName == null ? "Alex" : playerName);
        properties.setProperty("energy", String.valueOf(energy));
        properties.setProperty("mood", String.valueOf(mood));
        properties.setProperty("streak", String.valueOf(streak));
        properties.setProperty("equipmentLevel", String.valueOf(equipmentLevel));
        properties.setProperty("performance", String.valueOf(performance));
        properties.setProperty("workload", String.valueOf(workload));
        properties.setProperty("health", String.valueOf(health));
        properties.setProperty("familyScore", String.valueOf(familyScore));
        properties.setProperty("relationshipScore", String.valueOf(relationshipScore));
        properties.setProperty("lastLeisureDay", String.valueOf(lastLeisureDay));
        properties.setProperty("lastFamilyDay", String.valueOf(lastFamilyDay));
        properties.setProperty("delayedEvent", delayedEvent == null ? "" : delayedEvent);
        properties.setProperty("delayedEventMonth", String.valueOf(delayedEventMonth));
        properties.setProperty("rewardedChallenges", join(rewardedChallenges));
        for (String id : MISSION_IDS) {
            properties.setProperty("dailyProgress." + id, String.valueOf(
                    dailyMissionProgress.containsKey(id) ? dailyMissionProgress.get(id) : 0));
            properties.setProperty("weeklyProgress." + id, String.valueOf(
                    weeklyMissionProgress.containsKey(id) ? weeklyMissionProgress.get(id) : 0));
        }
        properties.setProperty("story.count", String.valueOf(storyLog.size()));
        for (int i = 0; i < storyLog.size(); i++) {
            properties.setProperty("story." + i, storyLog.get(i));
        }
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
            properties.store(writer, T("Rico CLT - backup"));
            return writer.toString();
        } catch (IOException exception) {
            throw new IllegalStateException(T("Não foi possível criar o backup."), exception);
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
        String format = properties.getProperty("format", "");
        // Formatos 2 a 5 são aceitos; campos novos usam valores seguros quando ausentes.
        if (!"2".equals(format) && !"3".equals(format) && !"4".equals(format)
                && !FORMAT_VERSION.equals(format)) {
            throw new IllegalArgumentException("Este backup não é compatível com as versões 2, 3, 4 ou 5.");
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
        state.promotionLevel = clamp(intValue(properties, "promotionLevel", 0), 0, MAX_PROMOTION_LEVEL);
        state.lastPromotionMonth = intValue(properties, "lastPromotionMonth", 0);
        state.difficulty = clamp(intValue(properties, "difficulty", DIFFICULTY_NORMAL), 0, 2);
        state.cash = doubleValue(properties, "cash", 1500);
        state.lastEvent = properties.getProperty("lastEvent", "Backup restaurado.");
        state.currentEvent = properties.getProperty("currentEvent", "");
        state.tutorialSeen = booleanValue(properties, "tutorialSeen", false);
        state.notificationsEnabled = booleanValue(properties, "notificationsEnabled", false);
        state.largeText = booleanValue(properties, "largeText", false);
        state.hasSold = booleanValue(properties, "hasSold", false);
        state.investorProfile = clamp(intValue(properties, "investorProfile", 1), 0, 2);
        state.inflationRate = Math.max(0.001, Math.min(0.05,
                doubleValue(properties, "inflationRate", 0.01)));
        state.benchmarkRate = Math.max(0.001, Math.min(0.05,
                doubleValue(properties, "benchmarkRate", 0.008)));
        state.inflationIndex = Math.max(1, doubleValue(properties, "inflationIndex", 1));
        state.totalFeesPaid = Math.max(0, doubleValue(properties, "totalFeesPaid", 0));
        state.totalTaxesPaid = Math.max(0, doubleValue(properties, "totalTaxesPaid", 0));
        state.realizedGain = doubleValue(properties, "realizedGain", 0);
        state.skillLevel = Math.max(0, intValue(properties, "skillLevel", 0));
        state.coursesCompleted = Math.max(0, intValue(properties, "coursesCompleted", 0));
        state.pendingCltEvent = properties.getProperty("pendingCltEvent", "");
        state.deferredExpenses = Math.max(0, doubleValue(properties, "deferredExpenses", 0));
        if (state.cash < 0 || Double.isNaN(state.cash) || Double.isInfinite(state.cash)) {
            if (!Double.isNaN(state.cash) && !Double.isInfinite(state.cash)) {
                state.deferredExpenses += -state.cash;
            }
            state.cash = 0;
        }
        state.activeProject = properties.getProperty("project.active", "car");
        if (!java.util.Arrays.asList(PROJECT_IDS).contains(state.activeProject)) {
            state.activeProject = "car";
        }
        for (String id : PROJECT_IDS) {
            state.setProjectSaved(id, Math.max(0,
                    doubleValue(properties, "project." + id + ".saved", 0)));
        }
        state.completedProjects.addAll(split(properties.getProperty("completedProjects", "")));
        state.dailyMissionDay = intValue(properties, "dailyMissionDay", -1);
        state.weeklyMissionWeek = intValue(properties, "weeklyMissionWeek", -1);
        state.dailyClaimedMissions.addAll(split(properties.getProperty("dailyClaimedMissions", "")));
        state.weeklyClaimedMissions.addAll(split(properties.getProperty("weeklyClaimedMissions", "")));
        for (String id : MISSION_IDS) {
            String dailyKey = "dailyProgress." + id;
            String weeklyKey = "weeklyProgress." + id;
            if (properties.getProperty(dailyKey) != null) {
                state.dailyMissionProgress.put(id, Math.max(0, doubleValue(properties, dailyKey, 0)));
            }
            if (properties.getProperty(weeklyKey) != null) {
                state.weeklyMissionProgress.put(id, Math.max(0, doubleValue(properties, weeklyKey, 0)));
            }
        }
        state.challengeStartMonth = Math.max(1, intValue(properties, "challengeStartMonth", 1));
        state.challengeBaseline = Math.max(1, doubleValue(properties, "challengeBaseline", 1500));
        state.completedChallenges.addAll(split(properties.getProperty("completedChallenges", "")));
        state.failedChallenges.addAll(split(properties.getProperty("failedChallenges", "")));
        state.rewardedChallenges.addAll(split(properties.getProperty("rewardedChallenges",
                properties.getProperty("completedChallenges", ""))));
        state.darkMode = booleanValue(properties, "darkMode", true);
        state.soundEnabled = booleanValue(properties, "soundEnabled", false);
        state.vibrationEnabled = booleanValue(properties, "vibrationEnabled", false);
        state.language = properties.getProperty("language", "pt");
        if (!java.util.Arrays.asList("pt", "en", "es").contains(state.language)) {
            state.language = "pt";
        }
        state.setPlayerName(properties.getProperty("playerName", "Alex"));
        state.energy = clamp(intValue(properties, "energy", 100), 0, 100);
        state.mood = clamp(intValue(properties, "mood", 70), 0, 100);
        state.streak = Math.max(0, intValue(properties, "streak", 0));
        state.equipmentLevel = clamp(intValue(properties, "equipmentLevel", 0), 0, 3);
        state.performance = clamp(intValue(properties, "performance", 50), 0, 100);
        state.workload = clamp(intValue(properties, "workload", 20), 0, 100);
        state.health = clamp(intValue(properties, "health", 100), 0, 100);
        state.familyScore = clamp(intValue(properties, "familyScore", 50), 0, 100);
        state.relationshipScore = clamp(intValue(properties, "relationshipScore", 50), 0, 100);
        state.lastLeisureDay = intValue(properties, "lastLeisureDay", -1);
        state.lastFamilyDay = intValue(properties, "lastFamilyDay", -1);
        state.delayedEvent = properties.getProperty("delayedEvent", "");
        state.delayedEventMonth = Math.max(0, intValue(properties, "delayedEventMonth", 0));
        state.storyLog.clear();
        int storyCount = clamp(intValue(properties, "story.count", 0), 0, 40);
        for (int i = 0; i < storyCount; i++) {
            String story = properties.getProperty("story." + i, "");
            if (!story.isEmpty()) {
                state.storyLog.add(story);
            }
        }
        state.achievements.addAll(split(properties.getProperty("achievements", "")));
        state.completedGoals.addAll(split(properties.getProperty("completedGoals", "")));

        String ids = properties.getProperty("asset.ids", "");
        for (String id : split(ids)) {
            Asset asset = state.newAsset(id);
            if (asset == null) {
                continue;
            }
            asset.price = doubleValue(properties, "asset." + id + ".price", asset.basePrice);
            asset.quantity = Math.max(0, intValue(properties, "asset." + id + ".quantity", 0));
            asset.avgCost = doubleValue(properties, "asset." + id + ".avgCost", 0);
            asset.history.clear();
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
            double value = Double.parseDouble(properties.getProperty(key, String.valueOf(fallback)));
            return Double.isNaN(value) || Double.isInfinite(value) ? fallback : value;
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
        return String.format(Locale.getDefault(), "R$ %.2f", value);
    }
    private String T(String value) {
        return GameText.t(language, value);
    }

}
