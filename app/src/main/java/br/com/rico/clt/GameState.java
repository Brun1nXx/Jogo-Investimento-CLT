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

    private static final String FORMAT_VERSION = "4";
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
    public ArrayList<String> storyLog = new ArrayList<>();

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
        return BASE_SALARY + (getLevel() - 1) * 200 + promotionLevel * 300 + skillLevel * 100
                + equipmentLevel * 50;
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

    public double getMonthlyIncome() {
        double result = 0;
        for (Asset asset : assets) {
            result += asset.quantity * asset.price * getEffectiveIncomeRate(asset);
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

    public String getInvestorProfileName() {
        if (investorProfile == 0) {
            return "Conservador";
        }
        if (investorProfile == 2) {
            return "Arrojado";
        }
        return "Moderado";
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
            return "Español";
        }
        return "Português";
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
            return "Escritório inteligente";
        }
        if (equipmentLevel == 2) {
            return "Home office completo";
        }
        if (equipmentLevel == 1) {
            return "Notebook profissional";
        }
        return "Notebook básico";
    }

    public int getEquipmentCost() {
        return 500 * (equipmentLevel + 1);
    }

    public String buyEquipment() {
        if (equipmentLevel >= 3) {
            return "Você já possui o melhor equipamento do jogo.";
        }
        int cost = getEquipmentCost();
        if (cash < cost) {
            return "Saldo insuficiente. Equipamento custa " + money(cost) + ".";
        }
        cash -= cost;
        equipmentLevel++;
        changeLife(0, 10);
        String result = "Equipamento melhorado: " + getEquipmentName()
                + ". Salário e XP de trabalho aumentaram.";
        lastEvent = result;
        addStory(result);
        checkProgress();
        return result;
    }

    public String getLifeSummary() {
        return playerName + "  •  Nível " + getLevel() + "  •  Energia " + energy
                + "%  •  Humor " + mood + "% (" + getMoodName() + ")"
                + "  •  Sequência " + streak + " dias";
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
            return "animado";
        }
        if (mood < 30) {
            return "desanimado";
        }
        return "estável";
    }

    public String getEnergyAdvice() {
        if (energy < 30) {
            return "Você está cansado: o trabalho rende menos XP. Descanse ou use as férias.";
        }
        if (energy < 60) {
            return "Sua energia está intermediária. Um momento de lazer pode ajudar.";
        }
        return "Você está com energia suficiente para produzir mais XP.";
    }

    /** Lazer não consome um dia de trabalho, mas usa dinheiro e recupera energia e humor. */
    public String takeLeisure() {
        if (cash < 100) {
            return "Saldo insuficiente para um momento de lazer. Custo: R$ 100,00.";
        }
        if (energy >= 95 && mood >= 95) {
            return "Você já está descansado e animado. Guarde seu dinheiro para outros planos.";
        }
        cash -= 100;
        changeLife(20, 25);
        lastEvent = "Tarde de lazer e descanso: +20 de energia e +25 de humor.";
        addStory(lastEvent);
        return lastEvent;
    }

    public String getStoryLogText() {
        if (storyLog.isEmpty()) {
            return "Seu diário está vazio. Trabalhe, estude e viva novas histórias.";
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

    private void addStory(String text) {
        if (text == null || text.trim().isEmpty()) {
            return;
        }
        storyLog.add("Mês " + month + ": " + text);
        if (storyLog.size() > 40) {
            storyLog.remove(0);
        }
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
        return "Inflação mensal: " + percent(inflationRate) + "  •  Taxa básica: "
                + percent(benchmarkRate) + "  •  Índice de preços: "
                + String.format(Locale.getDefault(), "%.2f", inflationIndex);
    }

    public int getCourseCost() {
        return 300 + skillLevel * 150;
    }

    public String takeCourse() {
        if (elapsedDays >= WORK_DAYS_PER_MONTH) {
            return "O mês já foi completo. Feche o mês para começar outro.";
        }
        int cost = getCourseCost();
        if (cash < cost) {
            return "Saldo insuficiente para fazer o curso. Custo: " + money(cost) + ".";
        }
        cash -= cost;
        elapsedDays++;
        daysWorked++;
        skillLevel++;
        coursesCompleted++;
        streak++;
        changeLife(-10, 5);
        int oldLevel = getLevel();
        xp += 5 + skillLevel + equipmentLevel;
        marketTick();
        maybeTriggerCltEvent();
        if (getLevel() > oldLevel) {
            lastEvent = currentEvent + " Você concluiu um curso e subiu de nível!";
        } else {
            lastEvent = currentEvent + " Curso concluído! Habilidade nível " + skillLevel + ".";
        }
        addStory("Concluíram um curso e melhoraram as habilidades.");
        checkProgress();
        return "Curso concluído! Custo: " + money(cost) + "  •  Habilidade: " + skillLevel;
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
            return "Carro";
        }
        if ("travel".equals(id)) {
            return "Viagem";
        }
        if ("home".equals(id)) {
            return "Reforma da casa";
        }
        if ("dream_trip".equals(id)) {
            return "Viagem dos sonhos";
        }
        return "Projeto";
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
            return "Projeto não encontrado.";
        }
        activeProject = id;
        lastEvent = "Projeto selecionado: " + getProjectName(id) + ".";
        return lastEvent;
    }

    public String saveForProject(double amount) {
        if (amount <= 0) {
            return "Informe um valor maior que zero.";
        }
        if (amount > cash) {
            return "Saldo insuficiente para guardar esse valor.";
        }
        if (completedProjects.contains(activeProject)) {
            return "Este projeto já foi concluído. Selecione outro projeto.";
        }
        double saved = getProjectSaved(activeProject) + amount;
        setProjectSaved(activeProject, saved);
        cash -= amount;
        if (saved >= getProjectTarget(activeProject)
                && !completedProjects.contains(activeProject)) {
            completedProjects.add(activeProject);
            lastEvent = "Projeto realizado: " + getProjectName(activeProject) + "!";
        } else {
            lastEvent = "Guardado para " + getProjectName(activeProject) + ": "
                    + money(saved) + " de " + money(getProjectTarget(activeProject)) + ".";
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
            result.append(completed ? "[OK] " : (id.equals(activeProject) ? "*> " : "[  ] "))
                    .append(getProjectName(id)).append(": ").append(money(saved))
                    .append(" de ").append(money(target)).append('\n');
        }
        return result.toString();
    }

    public String work() {
        if (elapsedDays >= WORK_DAYS_PER_MONTH) {
            return "O mês já foi completo. Feche o mês para começar outro.";
        }
        elapsedDays++;
        daysWorked++;
        int earnedXp = getWorkXp();
        streak++;
        changeLife(-8, 2);
        int oldLevel = getLevel();
        xp += earnedXp;
        String bonus = "";
        if (random.nextDouble() < 0.12) {
            cash += 150;
            bonus = " Bônus de R$ 150!";
        }
        marketTick();
        maybeTriggerCltEvent();
        lastEvent = currentEvent + bonus;
        if (getLevel() > oldLevel) {
            lastEvent += " Nível " + getLevel() + " alcançado! Salário agora é "
                    + money(getSalary()) + ".";
        }
        addStory("Trabalhou e avançou na rotina. Energia: " + energy + "%.");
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
        int earnedXp = getWorkXp();
        streak++;
        changeLife(-5, 4);
        int oldLevel = getLevel();
        xp += earnedXp;
        marketTick();
        maybeTriggerCltEvent();
        lastEvent = currentEvent + " Dia concluído em home office.";
        if (getLevel() > oldLevel) {
            lastEvent += " Nível " + getLevel() + " alcançado!";
        }
        addStory("Trabalhou em home office e ganhou novas possibilidades.");
        checkProgress();
        return "Dia de home office registrado!";
    }

    public String takeVacation() {
        if (elapsedDays >= WORK_DAYS_PER_MONTH) {
            return "O mês já foi completo. Feche o mês para começar outro.";
        }
        elapsedDays++;
        vacationDays++;
        streak = 0;
        changeLife(35, 15);
        marketTick();
        lastEvent = currentEvent + " Você tirou um dia de férias.";
        addStory("Dia de férias para descansar e recarregar a energia.");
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
        changeLife(-5, -3);
        lastEvent = "Foram registradas 2 horas extras. Elas serão pagas ao fechar o mês.";
        addStory("Registraram horas extras e cansaram um pouco mais.");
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
        changeLife(0, 10);
        lastEvent = "Promoção concedida! Novo salário: " + money(getSalary()) + " por mês.";
        addStory(lastEvent);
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

    private static final String[] MISSION_IDS = {
            "daily_work", "daily_invest", "daily_save", "daily_diversify",
            "weekly_work", "weekly_invest", "weekly_diversify", "weekly_overtime"
    };

    private void refreshMissions() {
        int week = (month - 1) * 3 + elapsedDays / 7;
        int dayKey = month * 100 + elapsedDays;
        if (dailyMissionDay != dayKey) {
            dailyMissionDay = dayKey;
            dailyClaimedMissions.clear();
        }
        if (weeklyMissionWeek != week) {
            weeklyMissionWeek = week;
            weeklyClaimedMissions.clear();
        }
    }

    private boolean isWeeklyMission(String id) {
        return id != null && id.startsWith("weekly_");
    }

    public String getMissionTitle(String id) {
        if ("daily_work".equals(id)) {
            return "Dia produtor";
        }
        if ("daily_invest".equals(id)) {
            return "Primeiro aporte";
        }
        if ("daily_save".equals(id)) {
            return "Guarda dinheiro";
        }
        if ("daily_diversify".equals(id)) {
            return "Dois ativos";
        }
        if ("weekly_work".equals(id)) {
            return "Semana de trabalho";
        }
        if ("weekly_invest".equals(id)) {
            return "Carteira crescendo";
        }
        if ("weekly_diversify".equals(id)) {
            return "Diversificação";
        }
        if ("weekly_overtime".equals(id)) {
            return "Horas extras";
        }
        return "Missão";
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
        if (id.endsWith("work")) {
            return daysWorked;
        }
        if (id.endsWith("invest")) {
            return investedValue();
        }
        if (id.endsWith("save")) {
            return cash;
        }
        if (id.endsWith("diversify")) {
            return diversifiedCount();
        }
        if (id.endsWith("overtime")) {
            return overtimeHours;
        }
        return 0;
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
        result.append("Missões do dia\n");
        for (String id : MISSION_IDS) {
            if (!isWeeklyMission(id)) {
                result.append(missionLine(id));
            }
        }
        result.append("\nMissões da semana\n");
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
        return (claimed ? "[OK] " : "[  ] ") + getMissionTitle(id) + " — " + currentText
                + " de " + targetText + "  •  Recompensa: " + money(getMissionReward(id)) + "\n";
    }

    public String claimMission(String id) {
        refreshMissions();
        if (!java.util.Arrays.asList(MISSION_IDS).contains(id)) {
            return "Missão não encontrada.";
        }
        if (isMissionClaimed(id)) {
            return "Esta missão já foi resgatada.";
        }
        if (getMissionProgress(id) < getMissionTarget(id)) {
            return "A meta desta missão ainda não foi atingida.";
        }
        double reward = getMissionReward(id);
        cash += reward;
        if (isWeeklyMission(id)) {
            weeklyClaimedMissions.add(id);
        } else {
            dailyClaimedMissions.add(id);
        }
        lastEvent = "Missão concluída: " + getMissionTitle(id) + "  •  Recompensa: "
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
        String[] ids = {"layoff", "health", "car", "equipment"};
        pendingCltEvent = ids[random.nextInt(ids.length)];
        currentEvent = getPendingCltEventTitle();
        lastEvent = currentEvent + "\n" + getPendingCltEventDescription();
    }

    public String getPendingCltEventTitle() {
        if ("layoff".equals(pendingCltEvent)) {
            return "Imprevisto no emprego";
        }
        if ("health".equals(pendingCltEvent)) {
            return "Despesa de saúde";
        }
        if ("car".equals(pendingCltEvent)) {
            return "Carro precisando de conserto";
        }
        if ("equipment".equals(pendingCltEvent)) {
            return "Equipamento quebrou";
        }
        return "Imprevisto de CLT";
    }

    public String getPendingCltEventDescription() {
        if ("layoff".equals(pendingCltEvent)) {
            return "Sua empresa cortou vagas. Como você quer agir?";
        }
        if ("health".equals(pendingCltEvent)) {
            return "Há uma despesa médica no seu orçamento. Como você vai pagar?";
        }
        if ("car".equals(pendingCltEvent)) {
            return "O carro precisa de um conserto. Qual será a sua escolha?";
        }
        if ("equipment".equals(pendingCltEvent)) {
            return "Seu equipamento de trabalho quebrou. O que você fará?";
        }
        return "Um imprevisto aconteceu na sua rotina.";
    }

    public String[] getPendingCltEventOptions() {
        if ("layoff".equals(pendingCltEvent)) {
            return new String[]{"Procurar novo emprego (-R$ 200 e -5 XP)", "Usar a reserva (-R$ 600)"};
        }
        if ("health".equals(pendingCltEvent)) {
            return new String[]{"Pagar do bolso (-R$ 300)", "Usar o seguro (-R$ 100)"};
        }
        if ("car".equals(pendingCltEvent)) {
            return new String[]{"Consertar agora (-R$ 400)",
                    "Atrasar o conserto (-R$ 100 agora + R$ 300 no próximo mês)"};
        }
        if ("equipment".equals(pendingCltEvent)) {
            return new String[]{"Comprar um novo (-R$ 250 e +1 habilidade)", "Continuar com o antigo (-2 XP)"};
        }
        return new String[]{"Continuar"};
    }

    public String resolveCltEvent(int option) {
        if (!hasPendingCltEvent()) {
            return "Não há nenhum imprevisto pendente.";
        }
        String[] options = getPendingCltEventOptions();
        if (option < 0 || option >= options.length) {
            return "Opção inválida.";
        }
        String id = pendingCltEvent;
        pendingCltEvent = "";
        String result;
        if ("layoff".equals(id)) {
            if (option == 0) {
                cash -= 200;
                xp = Math.max(0, xp - 5);
                result = "Você iniciou a busca por um novo emprego.";
            } else {
                cash -= 600;
                result = "Você usou parte da reserva para atravessar o período.";
            }
        } else if ("health".equals(id)) {
            cash -= option == 0 ? 300 : 100;
            result = option == 0 ? "Despesa médica paga do bolso." : "Seguro cobriu parte da despesa.";
        } else if ("car".equals(id)) {
            if (option == 0) {
                cash -= 400;
                result = "Carro consertado agora.";
            } else {
                cash -= 100;
                deferredExpenses += 300;
                result = "Conserto adiado. Há R$ 300 adicionais no próximo mês.";
            }
        } else if ("equipment".equals(id)) {
            if (option == 0) {
                cash -= 250;
                skillLevel++;
                result = "Novo equipamento comprado. Habilidade nível " + skillLevel + ".";
            } else {
                xp = Math.max(0, xp - 2);
                result = "Você continuou com o equipamento antigo e perdeu produtividade.";
            }
        } else {
            result = "Imprevisto resolvido.";
        }
        if ("layoff".equals(id)) {
            streak = 0;
            changeLife(-10, -20);
        } else if ("health".equals(id)) {
            changeLife(-5, -10);
        } else if ("car".equals(id)) {
            changeLife(0, -5);
        } else if ("equipment".equals(id)) {
            changeLife(0, 5);
        }
        addStory(result);
        lastEvent = result;
        checkProgress();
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
            return "Ativo não encontrado.";
        }
        if (quantity <= 0) {
            return "A quantidade deve ser maior que zero.";
        }
        double gross = asset.price * quantity;
        double fee = gross * BUY_FEE_RATE;
        double total = gross + fee;
        if (total > cash) {
            return "Saldo insuficiente para esta compra, incluindo a taxa de " + money(fee) + ".";
        }
        double oldQuantity = asset.quantity;
        asset.avgCost = (asset.avgCost * oldQuantity + total) / (oldQuantity + quantity);
        asset.quantity += quantity;
        cash -= total;
        totalFeesPaid += fee;
        lastEvent = "Compra concluída: " + quantity + " " + asset.name + " por "
                + money(gross) + "  •  Taxa: " + money(fee) + ".";
        addStory(lastEvent);
        checkProgress();
        return "Compra realizada com sucesso! Taxa: " + money(fee) + ".";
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
        lastEvent = "Venda concluída: " + quantity + " " + asset.name + "  •  Líquido: "
                + money(net) + "  •  Taxa: " + money(fee) + "  •  Imposto: " + money(tax) + ".";
        addStory(lastEvent);
        checkProgress();
        return "Venda realizada com sucesso! Líquido: " + money(net) + ".";
    }

    public String closeMonth() {
        double salary = getMonthSalary();
        double expenses = getMonthlyExpenses();
        double income = getMonthlyIncome();
        cash += salary - expenses + income;
        deferredExpenses = 0;
        inflationIndex *= 1 + inflationRate;
        inflationRate = 0.005 + random.nextDouble() * 0.015;
        benchmarkRate = 0.004 + random.nextDouble() * 0.012;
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
        changeLife(25, 5);
        addStory("Mês " + (month - 1) + " encerrado. Balanço financeiro e uma nova rotina começaram.");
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
                : String.format(Locale.getDefault(), "%.0f", current);
        String targetText = currency ? money(target)
                : String.format(Locale.getDefault(), "%.0f", target);
        return (completed ? "[OK] " : "[  ] ") + name + " — " + currentText
                + " de " + targetText + " ("
                + String.format(Locale.getDefault(), "%.0f", progress) + "%)\n";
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
            return "Sem posições — perfil " + getInvestorProfileName();
        }
        double weightedVolatility = 0;
        for (Asset asset : assets) {
            weightedVolatility += asset.quantity * asset.price * asset.volatility;
        }
        double risk = weightedVolatility / total;
        String level = risk < 0.05 ? "Baixo" : (risk < 0.12 ? "Médio" : "Alto");
        return level + "  •  perfil " + getInvestorProfileName();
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
            best = "Nenhum ativo na carteira";
            worst = "Nenhum ativo na carteira";
        }
        return "Patrimônio: " + money(netWorth()) + "  •  valor real: " + money(getRealNetWorth()) + "\n"
                + "Investido: " + money(investedValue()) + "  •  retorno: "
                + String.format(Locale.getDefault(), "%.1f", getReturnPercent()) + "%\n"
                + "Melhor ativo: " + best + "\nPior ativo: " + worst + "\n"
                + "Risco: " + getPortfolioRisk() + "\n"
                + "Taxas pagas: " + money(totalFeesPaid) + "  •  Impostos: " + money(totalTaxesPaid)
                + "\nResultado realizado: " + money(realizedGain) + "\n"
                + getEconomyText();
    }

    private static final String[] CHALLENGE_IDS = {"double_6", "million_12", "diversified_6"};

    private String getChallengeTitle(String id) {
        if ("double_6".equals(id)) {
            return "Dobrar o patrimônio em 6 meses";
        }
        if ("million_12".equals(id)) {
            return "Um milhão em 12 meses";
        }
        return "Carteira diversificada em 6 meses";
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
            if (completedChallenges.contains(id) || failedChallenges.contains(id)) {
                continue;
            }
            if (isChallengeDone(id)) {
                completedChallenges.add(id);
                double reward = "double_6".equals(id) ? 500 : ("million_12".equals(id) ? 1000 : 300);
                cash += reward;
                lastEvent = "Desafio concluído: " + getChallengeTitle(id) + "  •  Recompensa: "
                        + money(reward) + ".";
            } else if (month > getChallengeDeadline(id)) {
                failedChallenges.add(id);
            }
        }
    }

    public String getChallengesText() {
        StringBuilder result = new StringBuilder();
        for (String id : CHALLENGE_IDS) {
            boolean completed = completedChallenges.contains(id);
            boolean failed = failedChallenges.contains(id) || month > getChallengeDeadline(id);
            String status = completed ? "Concluído" : (failed ? "Falhou" : "Em andamento");
            double target = getChallengeTarget(id);
            double progress = getChallengeProgress(id);
            boolean currency = !"diversified_6".equals(id);
            String currentText = currency ? money(progress)
                    : String.format(Locale.getDefault(), "%.0f", progress);
            String targetText = currency ? money(target)
                    : String.format(Locale.getDefault(), "%.0f", target);
            result.append(completed ? "[OK] " : "[  ] ").append(getChallengeTitle(id))
                    .append(" — ").append(currentText).append(" de ").append(targetText)
                    .append("  •  prazo: mês ").append(getChallengeDeadline(id))
                    .append("  •  ").append(status).append('\n');
        }
        return result.toString();
    }

    public String restartChallenges() {
        completedChallenges.clear();
        failedChallenges.clear();
        challengeStartMonth = month;
        challengeBaseline = netWorth();
        lastEvent = "Desafios reiniciados a partir do mês " + month + ".";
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
        String format = properties.getProperty("format", "");
        // O formato 4 adiciona personagem, humor, sequência, equipamentos e diário.
        if (!"2".equals(format) && !"3".equals(format) && !FORMAT_VERSION.equals(format)) {
            throw new IllegalArgumentException("Este backup não é compatível com as versões 2, 3 ou 4.");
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
        state.challengeStartMonth = Math.max(1, intValue(properties, "challengeStartMonth", 1));
        state.challengeBaseline = Math.max(1, doubleValue(properties, "challengeBaseline", 1500));
        state.completedChallenges.addAll(split(properties.getProperty("completedChallenges", "")));
        state.failedChallenges.addAll(split(properties.getProperty("failedChallenges", "")));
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
        return String.format(Locale.getDefault(), "R$ %.2f", value);
    }
}
