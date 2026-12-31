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
        testCharacterAndLife();
        testVersion5Rules();
        testVersion5Progression();
        testInternationalization();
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
        state.skillLevel = 1;
        state.performance = 60;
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
        completeMonth(state);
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
        String legacyBackup = state.toBackup().replace("format=5", "format=2");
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
        completeMonth(state);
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

    private static void testCharacterAndLife() {
        GameState worker = new GameState();
        worker.energy = 100;
        worker.mood = 70;
        int expectedXp = worker.getWorkXp();
        int xpBefore = worker.xp;
        worker.work();
        check(worker.xp - xpBefore == expectedXp, "Trabalho não aplicou o XP calculado");
        check(worker.energy == 92 && worker.mood == 72 && worker.streak == 1,
                "Trabalho não alterou energia, humor e sequência");
        check(worker.getStoryLogText().contains("Trabalhou"), "Diário não registrou o trabalho");

        worker.energy = 10;
        worker.mood = 20;
        int tiredXp = worker.getWorkXp();
        xpBefore = worker.xp;
        worker.work();
        check(worker.xp - xpBefore == tiredXp && tiredXp < expectedXp,
                "Cansaço não reduziu a recompensa do trabalho");

        GameState life = new GameState();
        life.energy = 20;
        life.mood = 20;
        life.cash = 1000;
        int daysBefore = life.elapsedDays;
        String leisure = life.takeLeisure();
        check(leisure.contains("lazer"), "Ação de lazer não foi descrita");
        closeTo(life.cash, 900, "Lazer não cobrou o custo");
        check(life.energy == 40 && life.mood == 45 && life.elapsedDays == daysBefore,
                "Lazer não recuperou o personagem sem consumir um dia");
        life.lastLeisureDay = -1;
        life.cash = 0;
        String noMoney = life.takeLeisure();
        check(noMoney.contains("Saldo") && life.energy == 40,
                "Lazer sem dinheiro não deveria ser aplicado");

        GameState equipment = new GameState();
        // Isola o teste de equipamentos dos prêmios aleatórios de desafios.
        equipment.challengeBaseline = 100000;
        equipment.cash = 5000;
        double salaryBefore = equipment.getSalary();
        equipment.buyEquipment();
        check(equipment.equipmentLevel == 1 && equipment.getSalary() > salaryBefore,
                "Equipamento não melhorou nível e salário");
        closeTo(equipment.cash, 4500, "Equipamento não debitou o preço");
        check(equipment.getStoryLogText().contains("Equipamento"), "Diário não registrou equipamento");
        equipment.cash = 0;
        String insufficient = equipment.buyEquipment();
        check(insufficient.contains("Saldo") && equipment.equipmentLevel == 1,
                "Equipamento sem saldo não deveria ser comprado");
        equipment.setPlayerName("  Maria Silva  ");
        check("Maria Silva".equals(equipment.playerName), "Nome do personagem não foi normalizado");
        equipment.setPlayerName("   ");
        check("Alex".equals(equipment.playerName), "Nome vazio deveria usar Alex");

        equipment.cash = 5000;
        equipment.buyEquipment();
        equipment.buyEquipment();
        equipment.energy = 66;
        equipment.mood = 77;
        equipment.streak = 8;
        String backup = equipment.toBackup();
        check(backup.contains("format=5"), "Backup não usa o formato 5");
        GameState loaded = GameState.fromBackup(backup);
        check("Alex".equals(loaded.playerName) && loaded.energy == 66 && loaded.mood == 77,
                "Backup não restaurou personagem");
        check(loaded.streak == 8 && loaded.equipmentLevel == 3,
                "Backup não restaurou sequência ou equipamentos");
        check(loaded.getStoryLogText().equals(equipment.getStoryLogText()),
                "Backup não restaurou o diário");
        GameState version3 = GameState.fromBackup(backup.replace("format=5", "format=3"));
        check(version3.month == equipment.month, "Backup da versão 3 não foi importado");
    }

    private static void testVersion5Rules() {
        GameState vacation = new GameState();
        vacation.challengeBaseline = 1000000;
        for (int i = 0; i < 20; i++) {
            vacation.takeVacation();
        }
        check(vacation.getPaidDays() == 5 && vacation.getUnpaidVacationDays() == 15,
                "Férias pagas não foram limitadas");
        GameState earlyState = new GameState();
        double beforeEarlyClose = earlyState.cash;
        String early = earlyState.closeMonth();
        check(early.contains("Complete") && earlyState.month == 1 && earlyState.cash == beforeEarlyClose,
                "Mês incompleto não deveria ser fechado");
        double vacationCashBeforeClose = vacation.cash;
        vacation.closeMonth();
        check(vacation.month == 2 && vacation.cash < vacationCashBeforeClose,
                "Férias demais não devem reduzir o resultado do mês");

        GameState mission = new GameState();
        mission.challengeBaseline = 1000000;
        mission.work();
        mission.claimMission("daily_work");
        double missionCash = mission.cash;
        mission.takeVacation();
        String repeated = mission.claimMission("daily_work");
        check(repeated.contains("meta") && mission.cash == missionCash,
                "Missão foi resgatada sem novo progresso");

        GameState challenge = new GameState();
        challenge.cash = 2000000;
        challenge.buyAsset("cdb", 1);
        check(challenge.rewardedChallenges.contains("million_12"),
                "Recompensa do desafio não foi registrada");
        challenge.restartChallenges();
        double challengeCash = challenge.cash;
        int rewardedBefore = challenge.rewardedChallenges.size();
        challenge.buyAsset("cdb", 1);
        check(challenge.cash < challengeCash && challenge.rewardedChallenges.size() == rewardedBefore,
                "Desafio paga recompensa repetida após reinício");

        GameState event = new GameState();
        event.cash = 0;
        event.pendingCltEvent = "health";
        event.resolveCltEvent(0);
        check(event.cash == 0 && event.deferredExpenses == 300,
                "Imprevisto gerou saldo negativo ou não adiou a despesa");

        GameState overtime = new GameState();
        for (int i = 0; i < 10; i++) {
            overtime.addOvertime();
        }
        check(overtime.elapsedDays == 10 && overtime.daysWorked == 10 && overtime.overtimeHours == 20,
                "Horas extras não consumiram dias de trabalho");
    }

    private static void testVersion5Progression() {
        GameState career = new GameState();
        career.xp = 40;
        career.skillLevel = 1;
        career.performance = 60;
        career.requestPromotion();
        check(career.promotionLevel == 1 && "Assistente".equals(career.getCareerPositionName()),
                "Carreira não avançou com os requisitos");
        career.pendingCltEvent = "family";
        int familyBefore = career.familyScore;
        career.resolveCltEvent(1);
        check(career.familyScore < familyBefore && "family_conflict".equals(career.delayedEvent),
                "Evento familiar não criou consequência adiada");
        career.month = 2;
        career.elapsedDays = 20;
        career.cash = 1000;
        career.closeMonth();
        check("family_conflict".equals(career.pendingCltEvent),
                "Evento adiado não foi disparado no mês seguinte");
        career.resolveCltEvent(0);
        check(career.familyScore > 0 && !career.hasPendingCltEvent(),
                "Resolução do evento familiar não foi aplicada");

        GameState market = new GameState();
        market.buyAsset("fii", 1);
        check(market.getAssetReport(market.findAsset("fii")).contains("FII"),
                "Relatório individual do ativo não foi gerado");
        check(market.getMonthlyDividends() > 0 && !Double.isNaN(market.getAverageCorrelation()),
                "Dividendos ou Correlação não foram calculados");

        GameState original = new GameState();
        original.performance = 77;
        original.workload = 66;
        original.health = 55;
        original.familyScore = 44;
        original.relationshipScore = 33;
        original.delayedEvent = "family_conflict";
        original.delayedEventMonth = 3;
        original.rewardedChallenges.add("million_12");
        original.dailyMissionProgress.put("daily_work", 1.0);
        GameState loaded = GameState.fromBackup(original.toBackup());
        check(loaded.performance == 77 && loaded.workload == 66 && loaded.health == 55
                && loaded.familyScore == 44 && loaded.relationshipScore == 33,
                "Backup não restaurou carreira e bem-estar");
        check("family_conflict".equals(loaded.delayedEvent) && loaded.delayedEventMonth == 3
                && loaded.rewardedChallenges.contains("million_12")
                && loaded.dailyMissionProgress.get("daily_work") == 1.0,
                "Backup não restaurou eventos, recompensas ou missões");
    }

    private static void testInternationalization() {
        check("Seu primeiro mês começa agora. Bom trabalho!".equals(new GameState().lastEvent),
                "A partida nova não deve iniciar com texto traduzido prematuramente");
        check("\nPrice: ".equals(GameText.t("en", "\nPreço: ")),
                "A tradução deve preservar quebras de linha e espaços");
        check("Precio:".equals(GameText.t("es", "Preço:")),
                "A tradução em espanhol não foi aplicada");
        check("R$ %.2f".equals(GameText.t("en", "R$ %.2f")),
                "O formato monetário não deve ser alterado");
        GameState state = new GameState();
        state.language = "en";
        check(state.getAssetReport(state.findAsset("acoes")).contains("Price:"),
                "O relatório do ativo não respeitou o idioma");
        check(state.getCareerPositionName().length() > 0, "Cargo não foi gerado");
    }

    private static void completeMonth(GameState state) {
        while (state.elapsedDays < GameState.WORK_DAYS_PER_MONTH) {
            state.work();
        }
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
