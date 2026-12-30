package br.com.rico.clt;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.media.AudioManager;
import android.media.ToneGenerator;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.text.InputType;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TabHost;
import android.widget.TextView;
import android.widget.Toast;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Locale;

/** Tela principal e integração entre as regras do jogo e o Android. */
public class MainActivity extends Activity {
    private static final String PREFS_NAME = "rico_clt_state";
    private static final String BACKUP_KEY = "game_backup";
    private static final int REQUEST_EXPORT = 41;
    private static final int REQUEST_IMPORT = 42;
    private static final int REQUEST_NOTIFICATION_PERMISSION = 43;

    private SharedPreferences prefs;
    private GameState game;
    private TabHost tabHost;
    private String loadError;
    private boolean eventDialogShowing;
    private ToneGenerator toneGenerator;

    private TextView monthText;
    private TextView cashText;
    private TextView netWorthText;
    private TextView salaryText;
    private TextView levelText;
    private TextView routineText;
    private TextView eventText;
    private TextView lifeText;
    private TextView profileLifeText;
    private Button workButton;
    private LinearLayout assetsContainer;
    private MarketChartView chart;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        game = loadGame();
        applyConfiguration();
        setContentView(R.layout.activity_main);
        setupTabs();
        bindViews();
        applyTextScale(findViewById(android.R.id.content));
        render();
        if (loadError != null) {
            toast(loadError);
        }
        if (!game.tutorialSeen) {
            showTutorial(0);
        } else {
            showPendingCltEventIfNeeded();
        }
    }

    private void setupTabs() {
        tabHost = findViewById(R.id.tabHost);
        tabHost.setup();
        tabHost.addTab(tabHost.newTabSpec("home")
                .setIndicator(getString(R.string.tab_home)).setContent(R.id.tab_home));
        tabHost.addTab(tabHost.newTabSpec("routine")
                .setIndicator(getString(R.string.tab_routine)).setContent(R.id.tab_routine));
        tabHost.addTab(tabHost.newTabSpec("market")
                .setIndicator(getString(R.string.tab_market)).setContent(R.id.tab_market));
        tabHost.addTab(tabHost.newTabSpec("goals")
                .setIndicator(getString(R.string.tab_goals)).setContent(R.id.tab_goals));
        tabHost.addTab(tabHost.newTabSpec("profile")
                .setIndicator(getString(R.string.tab_profile)).setContent(R.id.tab_profile));
        tabHost.setCurrentTab(0);
    }

    private GameState loadGame() {
        String backup = prefs.getString(BACKUP_KEY, null);
        if (backup != null) {
            try {
                return GameState.fromBackup(backup);
            } catch (IllegalArgumentException exception) {
                loadError = "Não foi possível ler o salvamento local; uma partida nova foi criada.";
            }
        }
        if (prefs.contains("month")) {
            return migrateLegacyGame();
        }
        return new GameState();
    }

    /** Mantém a partida da versão 1 ao atualizar para a versão 2. */
    private GameState migrateLegacyGame() {
        GameState state = new GameState();
        state.month = Math.max(1, prefs.getInt("month", 1));
        state.elapsedDays = Math.max(0, Math.min(GameState.WORK_DAYS_PER_MONTH,
                prefs.getInt("workDays", 0)));
        state.daysWorked = state.elapsedDays;
        state.xp = Math.max(0, prefs.getInt("xp", 0));
        state.cash = prefs.getFloat("cash", 1500);
        state.lastEvent = prefs.getString("lastEvent", state.lastEvent);
        String[] oldIds = {"cdb", "acoes", "fii"};
        for (String id : oldIds) {
            Asset asset = state.findAsset(id);
            if (asset == null) {
                continue;
            }
            asset.price = prefs.getFloat("price_" + id, (float) asset.basePrice);
            asset.quantity = Math.max(0, prefs.getInt("quantity_" + id, 0));
            asset.avgCost = prefs.getFloat("avgCost_" + id, 0);
            String savedHistory = prefs.getString("history_" + id, "");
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

    private void saveGame() {
        prefs.edit().putString(BACKUP_KEY, game.toBackup()).apply();
    }

    private void bindViews() {
        monthText = findViewById(R.id.monthText);
        cashText = findViewById(R.id.cashText);
        netWorthText = findViewById(R.id.netWorthText);
        salaryText = findViewById(R.id.salaryText);
        levelText = findViewById(R.id.levelText);
        routineText = findViewById(R.id.routineText);
        eventText = findViewById(R.id.eventText);
        lifeText = findViewById(R.id.lifeText);
        profileLifeText = findViewById(R.id.profileLifeText);
        workButton = findViewById(R.id.workButton);
        assetsContainer = findViewById(R.id.assetsContainer);
        chart = findViewById(R.id.chart);

        workButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                afterAction(game.work());
            }
        });
        findViewById(R.id.closeMonthButton).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showCloseMonthDialog();
            }
        });
        findViewById(R.id.routineButton).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showRoutineDialog();
            }
        });
        findViewById(R.id.storyButton).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showStoryDialog();
            }
        });
        findViewById(R.id.equipmentButton).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showEquipmentDialog();
            }
        });
        findViewById(R.id.profileStoryButton).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showStoryDialog();
            }
        });
        findViewById(R.id.playerNameButton).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showPlayerNameDialog();
            }
        });
        findViewById(R.id.missionsButton).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showMissionsDialog();
            }
        });
        findViewById(R.id.projectsButton).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showProjectsDialog();
            }
        });
        findViewById(R.id.portfolioButton).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showScrollableResult("Relatório da carteira", game.getPortfolioReport());
            }
        });
        findViewById(R.id.challengesButton).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showChallengesDialog();
            }
        });
        findViewById(R.id.goalsButton).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showGoalsDialog();
            }
        });
        findViewById(R.id.historyButton).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showHistoryMenu();
            }
        });
        findViewById(R.id.tutorialButton).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showTutorial(0);
            }
        });
        findViewById(R.id.settingsButton).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showSettingsDialog();
            }
        });
        findViewById(R.id.resetButton).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showResetDialog();
            }
        });
    }

    private void render() {
        monthText.setText("Mês " + game.month + "  •  Dia "
                + Math.min(game.elapsedDays + 1, GameState.WORK_DAYS_PER_MONTH) + "/20");
        cashText.setText(money(game.cash));
        netWorthText.setText(money(game.netWorth()));
        salaryText.setText("Salário: " + money(game.getSalary()) + " / mês"
                + (game.promotionLevel > 0 ? "  •  Cargo " + (game.promotionLevel + 1) : ""));
        levelText.setText("Nível " + game.getLevel() + "  •  " + (game.xp % 20)
                + "/20 XP  •  " + game.getDifficultyName() + "  •  Habilidade " + game.skillLevel);
        routineText.setText(game.daysWorked + " dias trabalhados  •  " + game.vacationDays
                + " de férias  •  " + game.homeOfficeDays + " em home office  •  "
                + game.overtimeHours + "h extras\n"
                + "Despesas mensuales estimadas: " + money(game.getMonthlyExpenses())
                + "\nEquipamento: " + game.getEquipmentName()
                + "\nToque em Ações da rotina para férias, extras, cursos e promoção.");
        eventText.setText(game.lastEvent);
        lifeText.setText(game.getLifeSummary());
        profileLifeText.setText(game.getLifeSummary() + "\n" + game.getEnergyAdvice()
                + "\nPróximo dia de trabalho: " + game.getWorkXp() + " XP");

        workButton.setEnabled(game.elapsedDays < GameState.WORK_DAYS_PER_MONTH);
        workButton.setText(game.elapsedDays >= GameState.WORK_DAYS_PER_MONTH
                ? "Mês completo" : "Trabalhar hoje");
        chart.setValues(game.getAssetHistory("acoes"));

        assetsContainer.removeAllViews();
        for (Asset asset : game.assets) {
            addAssetRow(asset);
        }
    }

    private void addAssetRow(final Asset asset) {
        View row = getLayoutInflater().inflate(R.layout.asset_row, assetsContainer, false);
        TextView name = row.findViewById(R.id.assetName);
        TextView info = row.findViewById(R.id.assetInfo);
        Button buy = row.findViewById(R.id.buyButton);
        Button sell = row.findViewById(R.id.sellButton);

        name.setText(asset.name);
        String income = asset.incomeRate > 0
                ? "\nRendimento mensal estimado: " + money(asset.quantity * asset.price * asset.incomeRate)
                : "";
        info.setText(asset.description + "\n"
                + money(asset.price) + " por unidade  •  " + asset.quantity + " un. na carteira"
                + income + "\n"
                + (asset.quantity > 0 ? "Preço médio: " + money(asset.avgCost)
                : "Você ainda não possui este ativo"));
        buy.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showTradeDialog(asset, true);
            }
        });
        sell.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showTradeDialog(asset, false);
            }
        });
        applyTextScale(row);
        assetsContainer.addView(row);
    }

    private void afterAction(String message) {
        saveGame();
        render();
        String unlocks = game.consumeNewUnlocks();
        if (unlocks != null && !unlocks.trim().isEmpty()) {
            message += "\n" + unlocks.trim();
        }
        playFeedback();
        toast(message);
        showPendingCltEventIfNeeded();
    }

    private void applyConfiguration() {
        Configuration configuration = new Configuration(getResources().getConfiguration());
        int nightMode = game.darkMode ? Configuration.UI_MODE_NIGHT_YES : Configuration.UI_MODE_NIGHT_NO;
        configuration.uiMode = (configuration.uiMode & ~Configuration.UI_MODE_NIGHT_MASK) | nightMode;
        if ("en".equals(game.language)) {
            configuration.locale = new Locale("en", "US");
        } else if ("es".equals(game.language)) {
            configuration.locale = new Locale("es", "ES");
        } else {
            configuration.locale = new Locale("pt", "BR");
        }
        Locale.setDefault(configuration.locale);
        getResources().updateConfiguration(configuration, getResources().getDisplayMetrics());
    }

    private void playFeedback() {
        if (game.soundEnabled) {
            if (toneGenerator == null) {
                toneGenerator = new ToneGenerator(AudioManager.STREAM_MUSIC, 70);
            }
            toneGenerator.startTone(ToneGenerator.TONE_PROP_ACK, 80);
        }
        if (game.vibrationEnabled) {
            Vibrator vibrator = (Vibrator) getSystemService(VIBRATOR_SERVICE);
            if (vibrator != null && vibrator.hasVibrator()) {
                if (Build.VERSION.SDK_INT >= 26) {
                    vibrator.vibrate(VibrationEffect.createOneShot(40,
                            VibrationEffect.DEFAULT_AMPLITUDE));
                } else {
                    vibrator.vibrate(40);
                }
            }
        }
    }

    @Override
    protected void onDestroy() {
        if (toneGenerator != null) {
            toneGenerator.release();
            toneGenerator = null;
        }
        super.onDestroy();
    }

    private void showCloseMonthDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Fechar o mês " + game.month + "?")
                .setMessage("Dias pagos: " + game.getPaidDays() + "/20\n"
                        + "Salário e horas extras: " + money(game.getMonthSalary()) + "\n"
                        + "Aluguel, contas, saúde, seguro e impostos: "
                        + money(game.getMonthlyExpenses()) + "\n"
                        + "Rendimentos dos ativos: " + money(game.getMonthlyIncome()) + "\n\n"
                        + "O histórico e as metas serão atualizados.")
                .setNegativeButton("Continuar jogando", null)
                .setPositiveButton("Fechar mês", (dialog, which) -> {
                    String summary = game.closeMonth();
                    saveGame();
                    render();
                    notifyMonthClosed();
                    showResult("Novo mês começou!", summary);
                    String unlocks = game.consumeNewUnlocks();
                    if (unlocks != null && !unlocks.trim().isEmpty()) {
                        toast(unlocks.trim());
                    }
                })
                .show();
    }

    private void showTradeDialog(final Asset asset, final boolean buying) {
        final EditText quantityInput = new EditText(this);
        quantityInput.setInputType(InputType.TYPE_CLASS_NUMBER);
        quantityInput.setSingleLine(true);
        quantityInput.setText("1");
        quantityInput.setSelection(quantityInput.getText().length());
        quantityInput.setHint(getString(R.string.quantity));
        int padding = (int) (16 * getResources().getDisplayMetrics().density);
        quantityInput.setPadding(padding, padding, padding, padding);

        String action = buying ? getString(R.string.buy) : getString(R.string.sell);
        new AlertDialog.Builder(this)
                .setTitle(action + " " + asset.name)
                .setMessage("Preço unitário: " + money(asset.price) + "\n"
                        + (buying ? "Saldo disponível: " + money(game.cash)
                        : "Você possui: " + asset.quantity + " unidade(s)") + "\n"
                        + (buying ? "Taxa de compra: 1%"
                        : "Taxa de venda: 1%  •  Imposto sobre ganho: 15%"))
                .setView(quantityInput)
                .setNegativeButton("Cancelar", null)
                .setPositiveButton(action, (dialog, which) -> {
                    final int quantity;
                    try {
                        quantity = Integer.parseInt(quantityInput.getText().toString().trim());
                    } catch (NumberFormatException exception) {
                        toast("Digite uma quantidade válida.");
                        return;
                    }
                    String result = buying ? game.buyAsset(asset.id, quantity)
                            : game.sellAsset(asset.id, quantity);
                    afterAction(result);
                })
                .show();
    }

    private void showTutorial(final int step) {
        final int[] titles = {
                R.string.tutorial_title_1, R.string.tutorial_title_2,
                R.string.tutorial_title_3, R.string.tutorial_title_4
        };
        final int[] messages = {
                R.string.tutorial_message_1, R.string.tutorial_message_2,
                R.string.tutorial_message_3, R.string.tutorial_message_4
        };
        AlertDialog.Builder builder = new AlertDialog.Builder(this)
                .setTitle(getString(titles[step]))
                .setMessage(getString(messages[step]))
                .setNeutralButton(getString(R.string.skip), (dialog, which) -> {
                    game.tutorialSeen = true;
                    saveGame();
                    showPendingCltEventIfNeeded();
                })
                .setPositiveButton(step == messages.length - 1
                                ? getString(R.string.finish) : getString(R.string.next),
                        (dialog, which) -> {
                            if (step == messages.length - 1) {
                                game.tutorialSeen = true;
                                saveGame();
                                showPendingCltEventIfNeeded();
                            } else {
                                showTutorial(step + 1);
                            }
                        });
        if (step > 0) {
            builder.setNegativeButton(getString(R.string.back),
                    (dialog, which) -> showTutorial(step - 1));
        }
        builder.show();
    }

    private void showStoryDialog() {
        showScrollableResult(getString(R.string.story),
                game.getLifeSummary() + "\n\n" + game.getStoryLogText());
    }

    private void showEquipmentDialog() {
        String next = game.equipmentLevel >= 3 ? "Nível máximo alcançado"
                : "Próxima melhoria: " + money(game.getEquipmentCost());
        new AlertDialog.Builder(this)
                .setTitle(getString(R.string.equipment))
                .setMessage("Equipamento atual: " + game.getEquipmentName() + "\n" + next
                        + "\nCada nível aumenta o salário em R$ 50 e o XP ganho no trabalho.")
                .setNegativeButton("Fechar", null)
                .setPositiveButton(getString(R.string.buy), (dialog, which) ->
                        afterAction(game.buyEquipment()))
                .show();
    }

    private void showPlayerNameDialog() {
        final EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        input.setSingleLine(true);
        input.setText(game.playerName);
        input.setSelection(input.getText().length());
        input.setHint(getString(R.string.edit_name));
        int padding = (int) (16 * getResources().getDisplayMetrics().density);
        input.setPadding(padding, padding, padding, padding);
        new AlertDialog.Builder(this)
                .setTitle(getString(R.string.edit_name))
                .setView(input)
                .setNegativeButton("Cancelar", null)
                .setPositiveButton(getString(R.string.finish), (dialog, which) -> {
                    game.setPlayerName(input.getText().toString());
                    afterAction("Nome alterado para " + game.playerName + ".");
                })
                .show();
    }

    private void showMissionsDialog() {
        final String[] ids = game.getMissionIds();
        final CharSequence[] options = new CharSequence[ids.length + 1];
        options[0] = "Ver progresso das missões";
        for (int i = 0; i < ids.length; i++) {
            options[i + 1] = game.getMissionTitle(ids[i]);
        }
        new AlertDialog.Builder(this)
                .setTitle(getString(R.string.missions))
                .setMessage("As missões diárias são renovadas a cada dia e as semanais a cada sete dias.")
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        showScrollableResult("Progresso das missões", game.getMissionsText());
                    } else {
                        afterAction(game.claimMission(ids[which - 1]));
                    }
                })
                .setNegativeButton("Fechar", null)
                .show();
    }

    private void showProjectsDialog() {
        final String[] ids = {"car", "travel", "home", "dream_trip"};
        final CharSequence[] options = {
                "Ver progresso dos projetos", "Selecionar carro", "Selecionar viagem",
                "Selecionar reforma da casa", "Selecionar viagem dos sonhos",
                "Guardar R$ 500 no projeto ativo", "Guardar R$ 1000 no projeto ativo"
        };
        new AlertDialog.Builder(this)
                .setTitle(getString(R.string.projects))
                .setMessage("Projeto ativo: " + game.getProjectName(game.activeProject))
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        showScrollableResult("Progresso dos projetos", game.getProjectsText());
                    } else if (which <= 4) {
                        afterAction(game.selectProject(ids[which - 1]));
                    } else {
                        afterAction(game.saveForProject(which == 5 ? 500 : 1000));
                    }
                })
                .setNegativeButton("Fechar", null)
                .show();
    }

    private void showChallengesDialog() {
        new AlertDialog.Builder(this)
                .setTitle(getString(R.string.challenges))
                .setView(createScrollableText(game.getChallengesText()))
                .setPositiveButton("Reiniciar desafios", (dialog, which) ->
                        afterAction(game.restartChallenges()))
                .setNegativeButton("Fechar", null)
                .show();
    }

    private ScrollView createScrollableText(String text) {
        TextView content = new TextView(this);
        content.setText(text);
        content.setTextSize(16);
        int padding = (int) (16 * getResources().getDisplayMetrics().density);
        content.setPadding(padding, padding, padding, padding);
        ScrollView scroll = new ScrollView(this);
        scroll.addView(content);
        return scroll;
    }

    private void showScrollableResult(String title, String message) {
        new AlertDialog.Builder(this)
                .setTitle(title)
                .setView(createScrollableText(message))
                .setPositiveButton("Fechar", null)
                .show();
    }

    private void showPendingCltEventIfNeeded() {
        if (eventDialogShowing || !game.hasPendingCltEvent()) {
            return;
        }
        eventDialogShowing = true;
        final String[] options = game.getPendingCltEventOptions();
        new AlertDialog.Builder(this)
                .setTitle(game.getPendingCltEventTitle())
                .setMessage(game.getPendingCltEventDescription())
                .setItems(options, (dialog, which) -> {
                    eventDialogShowing = false;
                    afterAction(game.resolveCltEvent(which));
                })
                .setCancelable(false)
                .show();
    }

    private void showGoalsDialog() {
        TextView goals = new TextView(this);
        goals.setText(game.getGoalsText() + "\nConquistas\n" + game.getAchievementsText());
        goals.setTextSize(16);
        int padding = (int) (16 * getResources().getDisplayMetrics().density);
        goals.setPadding(padding, padding, padding, padding);
        ScrollView scroll = new ScrollView(this);
        scroll.addView(goals);
        new AlertDialog.Builder(this)
                .setTitle(getString(R.string.goals))
                .setView(scroll)
                .setPositiveButton("Fechar", null)
                .show();
    }

    private void showRoutineDialog() {
        final CharSequence[] actions = {
                "Tirar férias (1 dia)", "Registrar 2h extras", "Pedir promoção",
                "Trabalhar em home office", "Fazer um curso",
                "Descansar e lazer (R$ 100)", "Ver agenda semanal"
        };
        new AlertDialog.Builder(this)
                .setTitle(getString(R.string.routine_clt))
                .setMessage("Trabalhados: " + game.daysWorked + "  •  Férias: " + game.vacationDays
                        + "  •  Home office: " + game.homeOfficeDays
                        + "  •  Extras: " + game.overtimeHours + "h\n"
                        + "Salário atual: " + money(game.getSalary()) + "\n"
                        + "Habilidade: " + game.skillLevel + "  •  Curso: "
                        + money(game.getCourseCost()) + "\n"
                        + "Energia: " + game.energy + "%  •  Humor: " + game.mood + "%\n"
                        + "Próximo dia de trabalho: " + game.getWorkXp() + " XP\n"
                        + "Despesas: " + money(game.getMonthlyExpenses()))
                .setItems(actions, (dialog, which) -> {
                    String result;
                    if (which == 0) {
                        result = game.takeVacation();
                    } else if (which == 1) {
                        result = game.addOvertime();
                    } else if (which == 2) {
                        result = game.requestPromotion();
                    } else if (which == 3) {
                        result = game.workFromHome();
                    } else if (which == 4) {
                        result = game.takeCourse();
                    } else if (which == 5) {
                        result = game.takeLeisure();
                    } else {
                        showAgenda();
                        return;
                    }
                    afterAction(result);
                })
                .setNegativeButton("Fechar", null)
                .show();
    }

    private void showAgenda() {
        showResult("Agenda semanal", game.getAgenda());
    }

    private void showHistoryMenu() {
        final CharSequence[] options = {"Ver histórico", "Exportar backup", "Importar backup"};
        new AlertDialog.Builder(this)
                .setTitle(getString(R.string.history_backup))
                .setMessage("Sua partida é salva automaticamente. Exporte um arquivo para guardar uma cópia.")
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        showHistoryChart();
                    } else if (which == 1) {
                        exportBackup();
                    } else {
                        importBackup();
                    }
                })
                .setNegativeButton("Fechar", null)
                .show();
    }

    private void showHistoryChart() {
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        int padding = (int) (16 * getResources().getDisplayMetrics().density);
        content.setPadding(padding, padding, padding, padding);

        TextView historyText = new TextView(this);
        historyText.setText(game.getHistoryText());
        historyText.setTextColor(getResources().getColor(R.color.text));
        historyText.setTextSize(16);
        content.addView(historyText);

        MarketChartView historyChart = new MarketChartView(this);
        historyChart.setContentDescription("Gráfico do histórico do patrimônio");
        historyChart.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, (int) (180 * getResources().getDisplayMetrics().density)));
        historyChart.setValues(game.getHistoryValues());
        content.addView(historyChart);

        ScrollView scroll = new ScrollView(this);
        scroll.addView(content);
        new AlertDialog.Builder(this)
                .setTitle("Histórico do patrimônio")
                .setView(scroll)
                .setPositiveButton("Fechar", null)
                .show();
    }

    private void exportBackup() {
        Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
        intent.setType("text/plain");
        intent.putExtra(Intent.EXTRA_TITLE, "rico-clt-backup.txt");
        startActivityForResult(intent, REQUEST_EXPORT);
    }

    private void importBackup() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.setType("text/plain");
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        startActivityForResult(intent, REQUEST_IMPORT);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode != RESULT_OK || data == null || data.getData() == null) {
            return;
        }
        if (requestCode == REQUEST_EXPORT) {
            writeBackup(data.getData());
        } else if (requestCode == REQUEST_IMPORT) {
            readBackup(data.getData());
        }
    }

    private void writeBackup(Uri uri) {
        try {
            OutputStream output = getContentResolver().openOutputStream(uri);
            if (output == null) {
                throw new IllegalStateException("Não foi possível abrir o arquivo.");
            }
            output.write(game.toBackup().getBytes("UTF-8"));
            output.close();
            game.markBackupCreated();
            afterAction("Backup exportado com sucesso!");
        } catch (Exception exception) {
            showResult("Erro no backup", "Não foi possível exportar: " + exception.getMessage());
        }
    }

    private void readBackup(Uri uri) {
        try {
            InputStream input = getContentResolver().openInputStream(uri);
            if (input == null) {
                throw new IllegalStateException("Não foi possível abrir o arquivo.");
            }
            ByteArrayOutputStream buffer = new ByteArrayOutputStream();
            byte[] bytes = new byte[4096];
            int count;
            while ((count = input.read(bytes)) != -1) {
                buffer.write(bytes, 0, count);
            }
            input.close();
            String data = new String(buffer.toByteArray(), "UTF-8");
            game = GameState.fromBackup(data);
            saveGame();
            toast("Backup importado com sucesso!");
            applyConfiguration();
            recreate();
        } catch (Exception exception) {
            showResult("Erro na importação", "Arquivo inválido: " + exception.getMessage());
        }
    }

    private void showSettingsDialog() {
        final CharSequence[] options = {
                "Dificuldade: " + game.getDifficultyName(),
                "Perfil de investidor: " + game.getInvestorProfileName(),
                "Notificações: " + (game.notificationsEnabled ? "ativadas" : "desativadas"),
                "Texto maior: " + (game.largeText ? "ativado" : "desativado"),
                "Tema: " + (game.darkMode ? "escuro" : "claro"),
                "Som: " + (game.soundEnabled ? "ativado" : "desativado"),
                "Vibração: " + (game.vibrationEnabled ? "ativada" : "desativada"),
                "Idioma: " + game.getLanguageName()
        };
        new AlertDialog.Builder(this)
                .setTitle(getString(R.string.settings))
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        game.cycleDifficulty();
                        afterAction("Dificuldade alterada para " + game.getDifficultyName() + ".");
                    } else if (which == 1) {
                        game.cycleInvestorProfile();
                        afterAction("Perfil alterado para " + game.getInvestorProfileName() + ".");
                    } else if (which == 2) {
                        game.notificationsEnabled = !game.notificationsEnabled;
                        if (game.notificationsEnabled) {
                            requestNotificationPermission();
                        }
                        afterAction("Notificações " + (game.notificationsEnabled ? "ativadas" : "desativadas") + ".");
                    } else if (which == 3) {
                        game.largeText = !game.largeText;
                        saveGame();
                        recreate();
                    } else if (which == 4) {
                        game.darkMode = !game.darkMode;
                        saveGame();
                        recreate();
                    } else if (which == 5) {
                        game.soundEnabled = !game.soundEnabled;
                        afterAction("Som " + (game.soundEnabled ? "ativado" : "desativado") + ".");
                    } else if (which == 6) {
                        game.vibrationEnabled = !game.vibrationEnabled;
                        afterAction("Vibração " + (game.vibrationEnabled ? "ativada" : "desativada") + ".");
                    } else {
                        game.cycleLanguage();
                        saveGame();
                        recreate();
                    }
                })
                .setNegativeButton("Fechar", null)
                .show();
    }

    private void requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= 33
                && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS},
                    REQUEST_NOTIFICATION_PERMISSION);
        }
    }

    private void notifyMonthClosed() {
        if (!game.notificationsEnabled) {
            return;
        }
        if (Build.VERSION.SDK_INT >= 33
                && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            return;
        }
        String channelId = "rico_clt_month";
        NotificationManager manager = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        if (manager == null) {
            return;
        }
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel channel = new NotificationChannel(channelId, "Meses do jogo",
                    NotificationManager.IMPORTANCE_DEFAULT);
            manager.createNotificationChannel(channel);
        }
        Notification.Builder builder = Build.VERSION.SDK_INT >= 26
                ? new Notification.Builder(this, channelId) : new Notification.Builder(this);
        builder.setContentTitle("Rico CLT")
                .setContentText("Mês " + Math.max(1, game.month - 1) + " fechado. Toque para revisar.")
                .setStyle(new Notification.BigTextStyle().bigText(game.lastEvent))
                .setSmallIcon(R.drawable.ic_notification)
                .setAutoCancel(true);
        manager.notify(1001, builder.build());
    }

    private void showResetDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Recomeçar do zero?")
                .setMessage("Seu salário, patrimônio, metas e histórico serão apagados.")
                .setNegativeButton("Cancelar", null)
                .setPositiveButton("Recomeçar", (dialog, which) -> {
                    game = new GameState();
                    saveGame();
                    applyConfiguration();
                    recreate();
                })
                .show();
    }

    private void showResult(String title, String message) {
        new AlertDialog.Builder(this)
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton("OK", null)
                .show();
    }

    private void applyTextScale(View view) {
        if (!game.largeText || view == null) {
            return;
        }
        if (view instanceof TextView) {
            TextView textView = (TextView) view;
            textView.setTextSize(TypedValue.COMPLEX_UNIT_PX, textView.getTextSize() * 1.15f);
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                applyTextScale(group.getChildAt(i));
            }
        }
    }

    private String money(double value) {
        return String.format(Locale.getDefault(), "R$ %.2f", value);
    }

    private void toast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }
}
