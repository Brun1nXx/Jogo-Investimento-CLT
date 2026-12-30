package br.com.rico.clt;

/** Testes simples sem dependências externas; execute com test_game.sh. */
public final class GameStateTest {
    public static void main(String[] args) {
        testAssetsAndTrades();
        testCltRoutine();
        testBackupRoundTrip();
        testMarketAndGoals();
        testMissionsAndProjects();
        testAdvancedFinance();
        testCltEvents();
        testCustomizationAndChallenges();
        System.out.println("ALL GAME STATE TESTS PASSED");
    }

    private static void testAssetsAndTrades() {
        GameState state = new GameState();
        check(state.assets.size() == 6, "A versão 3 deve ter seis ativos");
        double initialCash = state.cash;
        state.buyAsset("cdb", 5);
        check(state.findAsset("cdb").quantity == 5, "Compra não atualizou a quantidade");
        check(state.cash < initialCash, "Compra não debitou o saldo");
        state.sellAsset("cdb", 2);
        check(state.findAsset("cdb").quantity == 3, "Venda não atualizou a quantidade");
        check(state.hasSold, "Venda não foi registrada");
        check(state.hasAchievement("first_investment"), "Conquista de primeiro investimento faltou");
        check(state.hasAchievement("first_sale"), "Conquista de primeira venda faltou");
        String insufficient = state.buyAsset("cripto", 100000);
        check(insufficient.contains("Saldo"), "Compra sem saldo deveria ser recusada");

        GameState goals = new GameState();
        goals.cash = 5000;
        goals.buyAsset("cdb", 20);
        goals.buyAsset("cdb", 1);
        check(goals.completedGoals.contains("emergency"),
                "Meta concluída não deve ser desfeita após novas compras");
    }

    private static void testCltRoutine() {
        GameState state = new GameState();
        state.takeVacation();
        check(state.vacationDays == 1 && state.daysWorked == 0, "Férias não foram registradas");
        state.workFromHome();
        check(state.homeOfficeDays == 1 && state.daysWorked == 1, "Home office não foi registrado");
        state.addOvertime();
        check(state.overtimeHours == 2, "Horas extras não foram registradas");
        state.xp = 40;
        String promotion = state.requestPromotion();
        check(state.promotionLevel == 1, "Promoção não foi concedida: " + promotion);
        check(state.getSalary() > GameState.BASE_SALARY, "Promoção não aumentou o salário");
        while (state.elapsedDays < GameState.WORK_DAYS_PER_MONTH) {
            state.work();
        }
        check(state.elapsedDays == 20, "O mês deveria ter 20 dias");
        state.closeMonth();
        check(state.month == 2, "Fechamento não avançou o mês");
        check(state.elapsedDays == 0 && state.overtimeHours == 0 && state.homeOfficeDays == 0,
                "Rotina não foi reiniciada");
        check(state.history.size() >= 2, "Histórico mensal não foi salvo");
    }

    private static void testBackupRoundTrip() {
        GameState state = new GameState();
        state.buyAsset("tesouro", 2);
        state.buyAsset("ouro", 1);
        state.workFromHome();
        state.difficulty = GameState.DIFFICULTY_HARD;
        state.largeText = true;
        state.notificationsEnabled = true;
        state.tutorialSeen = true;
        state.markBackupCreated();
        state.closeMonth();
        String backup = state.toBackup();
        GameState loaded = GameState.fromBackup(backup);
        check(loaded.month == state.month, "Backup não restaurou o mês");
        closeTo(loaded.cash, state.cash, "Backup não restaurou o saldo");
        check(loaded.findAsset("tesouro").quantity == 2, "Backup não restaurou Tesouro");
        check(loaded.findAsset("ouro").quantity == 1, "Backup não restaurou Ouro");
        check(loaded.difficulty == GameState.DIFFICULTY_HARD, "Backup não restaurou dificuldade");
        check(loaded.largeText && loaded.notificationsEnabled, "Backup não restaurou configurações");
        check(loaded.history.size() == state.history.size(), "Backup não restaurou o histórico");
        check(loaded.homeOfficeDays == state.homeOfficeDays, "Backup não restaurou home office");
        check(loaded.completedGoals.size() == state.completedGoals.size(),
                "Backup não restaurou as metas concluídas");
        check(loaded.hasAchievement("backup"), "Backup não restaurou conquistas");
        String legacyBackup = state.toBackup().replace("format=3", "format=2");
        GameState legacyLoaded = GameState.fromBackup(legacyBackup);
        check(legacyLoaded.month == state.month, "Backup da versão 2 não foi importado");
        boolean rejected = false;
        try {
            GameState.fromBackup("format=1\n");
        } catch (IllegalArgumentException expected) {
            rejected = true;
        }
        check(rejected, "Backup de formato inválido deveria ser recusado");
    }

    private static void testMarketAndGoals() {
        GameState state = new GameState();
        for (int i = 0; i < 100; i++) {
            state.marketTick();
        }
        for (Asset asset : state.assets) {
            check(asset.price >= 1, "Preço inválido para " + asset.id);
            check(asset.history.size() <= 24, "Histórico de preços cresceu sem limite");
        }
        check(state.getGoalsText().contains("Reserva de emergência"), "Metas não foram gerada");
        check(state.getAchievementsText().contains("Primeiro dia"), "Conquistas não foram geradas");
        check(state.getAgenda().contains("Segunda"), "Agenda semanal não foi gerada");
    }

    private static void testMissionsAndProjects() {
        GameState state = new GameState();
        state.work();
        String claim = state.claimMission("daily_work");
        check(claim.contains("Missão"), "Missão diária não foi resgatada: " + claim);
        check(state.dailyClaimedMissions.contains("daily_work"), "Missão não foi marcada como resgatada");
        state.selectProject("travel");
        double cashBefore = state.cash;
        state.saveForProject(500);
        closeTo(state.travelSaved, 500, "Projeto não recebeu o valor guardado");
        closeTo(state.cash, cashBefore - 500, "Projeto não debitou o saldo");
        GameState loaded = GameState.fromBackup(state.toBackup());
        check("travel".equals(loaded.activeProject), "Backup não restaurou o projeto ativo");
        closeTo(loaded.travelSaved, 500, "Backup não restaurou os valores do projeto");
    }

    private static void testAdvancedFinance() {
        GameState state = new GameState();
        state.cash = 10000;
        double salaryBefore = state.getSalary();
        state.takeCourse();
        check(state.skillLevel == 1 && state.coursesCompleted == 1, "Curso não foi concluído");
        check(state.getSalary() > salaryBefore, "Curso não melhorou o salário");
        state.buyAsset("cdb", 1);
        check(state.totalFeesPaid > 0, "Taxa de compra não foi registrada");
        Asset cdb = state.findAsset("cdb");
        cdb.price = cdb.avgCost * 2;
        state.sellAsset("cdb", 1);
        check(state.totalTaxesPaid > 0, "Imposto sobre ganho não foi registrado");
        check(state.getPortfolioReport().contains("Taxas"), "Relatório não mostra taxas");
        double inflationBefore = state.inflationIndex;
        state.closeMonth();
        check(state.inflationIndex > inflationBefore, "Inflação não avançou no fechamento do mês");
        int profile = state.investorProfile;
        state.cycleInvestorProfile();
        check(state.investorProfile != profile, "Perfil de investidor não foi alterado");
    }

    private static void testCltEvents() {
        GameState state = new GameState();
        state.pendingCltEvent = "car";
        double cashBefore = state.cash;
        state.resolveCltEvent(1);
        check(!state.hasPendingCltEvent(), "Imprevisto não foi resolvido");
        closeTo(state.deferredExpenses, 300, "Despesa adiada não foi registrada");
        closeTo(state.cash, cashBefore - 100, "Escolha do imprevisto não aplicou o custo");
        state.pendingCltEvent = "health";
        cashBefore = state.cash;
        state.resolveCltEvent(0);
        closeTo(state.cash, cashBefore - 300, "Despesa médica não foi aplicada");
    }

    private static void testCustomizationAndChallenges() {
        GameState state = new GameState();
        state.darkMode = false;
        state.soundEnabled = true;
        state.vibrationEnabled = true;
        state.language = "en";
        state.investorProfile = 2;
        GameState loaded = GameState.fromBackup(state.toBackup());
        check(!loaded.darkMode && loaded.soundEnabled && loaded.vibrationEnabled,
                "Backup não restaurou personalização");
        check("en".equals(loaded.language) && loaded.investorProfile == 2,
                "Backup não restaurou idioma ou perfil");
        state.cash = 4000;
        state.buyAsset("cdb", 1);
        check(state.completedChallenges.contains("double_6"), "Desafio de dobrar patrimônio não foi concluído");
        state.restartChallenges();
        check(state.completedChallenges.isEmpty() && state.failedChallenges.isEmpty(),
                "Desafios não foram reiniciados");
    }

    private static void closeTo(double actual, double expected, String message) {
        check(Math.abs(actual - expected) < 0.001, message);
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
