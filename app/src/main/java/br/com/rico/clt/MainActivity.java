package br.com.rico.clt;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Intent;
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
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Locale;

import br.com.rico.clt.ui.GameRepository;
import br.com.rico.clt.ui.GameTabs;

/** Tela principal e integração entre as regras do jogo e o Android. */
public class MainActivity extends Activity {
    private static final int REQUEST_EXPORT = 41;
    private static final int REQUEST_IMPORT = 42;
    private static final int REQUEST_NOTIFICATION_PERMISSION = 43;

    private GameRepository repository;
    private GameState game;
    private GameTabs tabs;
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
    private Spinner assetSelector;
    private TextView selectedAssetText;
    private int selectedAssetIndex = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        repository = new GameRepository(this);
        game = repository.load();
        loadError = repository.getLoadError();
        applyConfiguration();
        setContentView(R.layout.activity_main);
        tabs = new GameTabs(this);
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

    private void saveGame() {
        repository.save(game);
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
        assetSelector = findViewById(R.id.assetSelector);
        selectedAssetText = findViewById(R.id.selectedAssetText);
        String[] assetNames = new String[game.assets.size()];
        for (int i = 0; i < game.assets.size(); i++) {
            assetNames[i] = game.assets.get(i).name;
        }
        ArrayAdapter<String> assetAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, assetNames);
        assetAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        assetSelector.setAdapter(assetAdapter);
        assetSelector.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedAssetIndex = position;
                renderSelectedAsset();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                // Mantém o ativo anterior.
            }
        });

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
        findViewById(R.id.quickRoutineButton).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                tabs.show(1);
            }
        });
        findViewById(R.id.quickMarketButton).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                tabs.show(2);
            }
        });
        findViewById(R.id.quickGoalsButton).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                tabs.show(3);
            }
        });
        findViewById(R.id.summaryButton).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showMonthlySummary();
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
                showScrollableResult(T("Relatório da carteira"), game.getPortfolioReport());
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
        monthText.setText(T("Mês ") + game.month + T("  •  Dia ")
                + Math.min(game.elapsedDays + 1, GameState.WORK_DAYS_PER_MONTH) + "/20");
        cashText.setText(money(game.cash));
        netWorthText.setText(money(game.netWorth()));
        salaryText.setText(T("Salário: ") + money(game.getSalary()) + T(" / mês")
                + (game.promotionLevel > 0 ? T("  •  Cargo ") + (game.promotionLevel + 1) : ""));
        levelText.setText(T("Nível ") + game.getLevel() + "  •  " + (game.xp % 20)
                + T("/20 XP  •  ") + game.getDifficultyName() + T("  •  Habilidade ") + game.skillLevel);
        routineText.setText(game.daysWorked + T(" dias trabalhados  •  ") + game.vacationDays
                + T(" de férias  •  ") + game.homeOfficeDays + T(" em home office  •  ")
                + game.overtimeHours + T("h extras\n")
                + T("Férias não pagas: ") + game.getUnpaidVacationDays() + "\n"
                + T("Cargo: ") + game.getCareerPositionName() + T("  •  Desempenho: ") + game.performance + "%\n"
                + T("Despesas mensais estimadas: ") + money(game.getMonthlyExpenses())
                + T("\nEquipamento: ") + game.getEquipmentName()
                + T("\nToque em Ações da rotina para férias, extras, cursos e promoção."));
        eventText.setText(T(game.lastEvent));
        lifeText.setText(game.getLifeSummary());
        profileLifeText.setText(game.getCharacterReport() + "\n" + game.getEnergyAdvice()
                + T("\nPróximo dia de trabalho: ") + game.getWorkXp() + T(" XP"));

        workButton.setEnabled(game.elapsedDays < GameState.WORK_DAYS_PER_MONTH);
        workButton.setText(game.elapsedDays >= GameState.WORK_DAYS_PER_MONTH
                ? T("Mês completo") : T("Trabalhar hoje"));
        if (assetSelector.getCount() > 0 && assetSelector.getSelectedItemPosition() != selectedAssetIndex) {
            assetSelector.setSelection(selectedAssetIndex);
        }
        renderSelectedAsset();

        assetsContainer.removeAllViews();
        for (Asset asset : game.assets) {
            addAssetRow(asset);
        }
    }

    private void renderSelectedAsset() {
        if (game.assets.isEmpty()) {
            chart.setValues(new java.util.ArrayList<Float>());
            selectedAssetText.setText("");
            return;
        }
        selectedAssetIndex = Math.max(0, Math.min(selectedAssetIndex, game.assets.size() - 1));
        Asset selected = game.assets.get(selectedAssetIndex);
        chart.setValues(game.getAssetHistory(selected.id));
        selectedAssetText.setText(game.getAssetReport(selected));
    }

    private void addAssetRow(final Asset asset) {
        View row = getLayoutInflater().inflate(R.layout.asset_row, assetsContainer, false);
        TextView name = row.findViewById(R.id.assetName);
        TextView info = row.findViewById(R.id.assetInfo);
        Button buy = row.findViewById(R.id.buyButton);
        Button sell = row.findViewById(R.id.sellButton);

        name.setText(asset.name);
        String income = asset.incomeRate > 0
                ? T("\nRendimento mensal estimado: ") + money(asset.quantity * asset.price * asset.incomeRate)
                : "";
        info.setText(asset.description + "\n"
                + money(asset.price) + T(" por unidade  •  ") + asset.quantity + T(" un. na carteira")
                + income + "\n"
                + (asset.quantity > 0 ? T("Preço médio: ") + money(asset.avgCost)
                : T("Você ainda não possui este ativo")));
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
        setTheme(R.style.AppTheme);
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

    private void showMonthlySummary() {
        double salary = game.getMonthSalary();
        double expenses = game.getMonthlyExpenses();
        double income = game.getMonthlyIncome();
        double projectedBalance = Math.max(0, game.cash) + salary + income - expenses;
        String message = T("Mês ") + game.month + "\n"
                + T("Salário e horas extras: ") + money(salary) + "\n"
                + T("Despesas: ") + money(expenses) + "\n"
                + T("Rendimentos dos ativos: ") + money(income) + "\n"
                + T("Saldo após contas: ") + money(projectedBalance) + "\n"
                + T("Despesa adiada: ") + money(game.deferredExpenses);
        showScrollableResult(getString(R.string.monthly_summary), message);
    }

    private void showCloseMonthDialog() {
        if (!game.canCloseMonth()) {
            showResult(T("Mês em andamento"), T("Complete os 20 dias antes de fechar as contas."));
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle(T("Fechar o mês ") + game.month + "?")
                .setMessage(T("Dias pagos: ") + game.getPaidDays() + "/20\n"
                        + T("Férias não pagas: ") + game.getUnpaidVacationDays() + "\n"
                        + T("Salário e horas extras: ") + money(game.getMonthSalary()) + "\n"
                        + T("Aluguel, contas, saúde, seguro e impostos: ")
                        + money(game.getMonthlyExpenses()) + "\n"
                        + T("Rendimentos dos ativos: ") + money(game.getMonthlyIncome()) + "\n\n"
                        + T("O histórico e as metas serão atualizados."))
                .setNegativeButton(T("Continuar jogando"), null)
                .setPositiveButton(T("Fechar mês"), (dialog, which) -> {
                    String summary = game.closeMonth();
                    saveGame();
                    render();
                    notifyMonthClosed();
                    showResult(T("Novo mês começou!"), summary);
                    String unlocks = game.consumeNewUnlocks();
                    if (unlocks != null && !unlocks.trim().isEmpty()) {
                        toast(unlocks.trim());
                    }
                    showPendingCltEventIfNeeded();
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

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(padding, 0, padding, 0);
        content.addView(quantityInput);
        LinearLayout presets = new LinearLayout(this);
        presets.setOrientation(LinearLayout.HORIZONTAL);
        final String[] values = {"1", "5", "10", null};
        final String[] labels = {"1", "5", "10", getString(R.string.maximum)};
        for (int i = 0; i < values.length; i++) {
            final int index = i;
            Button preset = new Button(this);
            preset.setText(labels[i]);
            preset.setTextSize(12);
            preset.setAllCaps(false);
            preset.setMinWidth(0);
            preset.setPadding(4, 4, 4, 4);
            preset.setBackgroundResource(R.drawable.bg_secondary);
            preset.setTextColor(getResources().getColor(R.color.text));
            preset.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    if (values[index] != null) {
                        quantityInput.setText(values[index]);
                    } else if (buying) {
                        double affordable = game.cash / Math.max(0.01, asset.price * 1.01);
                        int maximum = (int) Math.min(Integer.MAX_VALUE, Math.max(1, affordable));
                        quantityInput.setText(String.valueOf(maximum));
                    } else {
                        quantityInput.setText(String.valueOf(Math.max(0, asset.quantity)));
                    }
                    quantityInput.setSelection(quantityInput.getText().length());
                }
            });
            presets.addView(preset, new LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        }
        content.addView(presets);

        String action = buying ? getString(R.string.buy) : getString(R.string.sell);
        new AlertDialog.Builder(this)
                .setTitle(action + " " + asset.name)
                .setMessage(T("Preço unitário: ") + money(asset.price) + "\n"
                        + (buying ? T("Saldo disponível: ") + money(game.cash)
                        : T("Você possui: ") + asset.quantity + T(" unidade(s)")) + "\n"
                        + (buying ? T("Taxa de compra: 1%")
                        : T("Taxa de venda: 1%  •  Imposto sobre ganho: 15%")))
                .setView(content)
                .setNegativeButton(T("Cancelar"), null)
                .setPositiveButton(action, (dialog, which) -> {
                    final int quantity;
                    try {
                        quantity = Integer.parseInt(quantityInput.getText().toString().trim());
                    } catch (NumberFormatException exception) {
                        toast(T("Digite uma quantidade válida."));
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
                R.string.tutorial_title_3, R.string.tutorial_title_4,
                R.string.tutorial_title_5
        };
        final int[] messages = {
                R.string.tutorial_message_1, R.string.tutorial_message_2,
                R.string.tutorial_message_3, R.string.tutorial_message_4,
                R.string.tutorial_message_5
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
        String next = game.equipmentLevel >= 3 ? T("Nível máximo alcançado")
                : T("Próxima melhoria: ") + money(game.getEquipmentCost());
        new AlertDialog.Builder(this)
                .setTitle(getString(R.string.equipment))
                .setMessage(T("Equipamento atual: ") + game.getEquipmentName() + "\n" + next
                        + T("\nCada nível aumenta o salário em R$ 50 e o XP ganho no trabalho."))
                .setNegativeButton(T("Fechar"), null)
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
                .setNegativeButton(T("Cancelar"), null)
                .setPositiveButton(getString(R.string.finish), (dialog, which) -> {
                    game.setPlayerName(input.getText().toString());
                    afterAction(T("Nome alterado para ") + game.playerName + ".");
                })
                .show();
    }

    private void showMissionsDialog() {
        final String[] ids = game.getMissionIds();
        final CharSequence[] options = new CharSequence[ids.length + 1];
        options[0] = T("Ver progresso das missões");
        for (int i = 0; i < ids.length; i++) {
            options[i + 1] = game.getMissionTitle(ids[i]);
        }
        new AlertDialog.Builder(this)
                .setTitle(getString(R.string.missions))
                .setMessage(T("As missões diárias são renovadas a cada dia e as semanais a cada sete dias."))
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        showScrollableResult(T("Progresso das missões"), game.getMissionsText());
                    } else {
                        afterAction(game.claimMission(ids[which - 1]));
                    }
                })
                .setNegativeButton(T("Fechar"), null)
                .show();
    }

    private void showProjectsDialog() {
        final String[] ids = {"car", "travel", "home", "dream_trip"};
        final CharSequence[] options = {
                T("Ver progresso dos projetos"), T("Selecionar carro"), T("Selecionar viagem"),
                T("Selecionar reforma da casa"), T("Selecionar viagem dos sonhos"),
                T("Guardar R$ 500 no projeto ativo"), T("Guardar R$ 1000 no projeto ativo")
        };
        new AlertDialog.Builder(this)
                .setTitle(getString(R.string.projects))
                .setMessage(T("Projeto ativo: ") + game.getProjectName(game.activeProject))
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        showScrollableResult(T("Progresso dos projetos"), game.getProjectsText());
                    } else if (which <= 4) {
                        afterAction(game.selectProject(ids[which - 1]));
                    } else {
                        afterAction(game.saveForProject(which == 5 ? 500 : 1000));
                    }
                })
                .setNegativeButton(T("Fechar"), null)
                .show();
    }

    private void showChallengesDialog() {
        new AlertDialog.Builder(this)
                .setTitle(getString(R.string.challenges))
                .setView(createScrollableText(game.getChallengesText()))
                .setPositiveButton(T("Reiniciar desafios"), (dialog, which) ->
                        afterAction(game.restartChallenges()))
                .setNegativeButton(T("Fechar"), null)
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
                .setPositiveButton(T("Fechar"), null)
                .show();
    }

    private void showPendingCltEventIfNeeded() {
        if (eventDialogShowing || !game.hasPendingCltEvent()) {
            return;
        }
        eventDialogShowing = true;
        final String[] options = game.getPendingCltEventOptions();
        final AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(game.getPendingCltEventTitle())
                .setCancelable(false)
                .create();

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        int padding = (int) (16 * getResources().getDisplayMetrics().density);
        content.setPadding(padding, padding, padding, padding);
        TextView message = new TextView(this);
        message.setText(game.getPendingCltEventDescription());
        message.setTextColor(getResources().getColor(R.color.text));
        message.setTextSize(16);
        content.addView(message);

        for (int i = 0; i < options.length; i++) {
            final int option = i;
            Button optionButton = new Button(this);
            optionButton.setText(options[i]);
            optionButton.setTextSize(14);
            optionButton.setAllCaps(false);
            optionButton.setMinHeight(48);
            optionButton.setPadding(padding, padding, padding, padding);
            optionButton.setBackgroundResource(R.drawable.bg_secondary);
            optionButton.setTextColor(getResources().getColor(R.color.text));
            optionButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    dialog.dismiss();
                    eventDialogShowing = false;
                    afterAction(game.resolveCltEvent(option));
                }
            });
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            params.topMargin = padding / 2;
            content.addView(optionButton, params);
        }

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.addView(content);
        dialog.setView(scroll);
        dialog.show();
    }

    private void showGoalsDialog() {
        TextView goals = new TextView(this);
        goals.setText(game.getGoalsText() + T("\nConquistas\n") + game.getAchievementsText());
        goals.setTextSize(16);
        int padding = (int) (16 * getResources().getDisplayMetrics().density);
        goals.setPadding(padding, padding, padding, padding);
        ScrollView scroll = new ScrollView(this);
        scroll.addView(goals);
        new AlertDialog.Builder(this)
                .setTitle(getString(R.string.goals))
                .setView(scroll)
                .setPositiveButton(T("Fechar"), null)
                .show();
    }

    private void showRoutineDialog() {
        final CharSequence[] actions = {
                T("Tirar férias (1 dia)"), T("Registrar 2h extras"), T("Pedir promoção"),
                T("Trabalhar em home office"), T("Fazer um curso"),
                T("Descansar e lazer (R$ 100)"), T("Passar tempo com a família (R$ 50)"),
                T("Ver agenda semanal")
        };
        new AlertDialog.Builder(this)
                .setTitle(getString(R.string.routine_clt))
                .setMessage(T("Trabalhados: ") + game.daysWorked + T("  •  Férias: ") + game.vacationDays
                        + T("  •  Home office: ") + game.homeOfficeDays
                        + T("  •  Extras: ") + game.overtimeHours + T("h\n")
                        + T("Salário atual: ") + money(game.getSalary()) + "\n"
                        + T("Habilidade: ") + game.skillLevel + T("  •  Curso: ")
                        + money(game.getCourseCost()) + "\n"
                        + T("Energia: ") + game.energy + T("%  •  Humor: ") + game.mood + "%\n"
                        + T("Saúde: ") + game.health + T("%  •  Família: ") + game.familyScore
                        + T("%  •  Relacionamentos: ") + game.relationshipScore + "%\n"
                        + game.getCareerReport() + "\n"
                        + T("Próximo dia de trabalho: ") + game.getWorkXp() + T(" XP\n")
                        + T("Despesas: ") + money(game.getMonthlyExpenses()))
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
                    } else if (which == 6) {
                        result = game.spendTimeWithFamily();
                    } else {
                        showAgenda();
                        return;
                    }
                    afterAction(result);
                })
                .setNegativeButton(T("Fechar"), null)
                .show();
    }

    private void showAgenda() {
        showResult(T("Agenda semanal"), game.getAgenda());
    }

    private void showHistoryMenu() {
        final CharSequence[] options = {T("Ver histórico"), T("Exportar backup"), T("Importar backup")};
        new AlertDialog.Builder(this)
                .setTitle(getString(R.string.history_backup))
                .setMessage(T("Sua partida é salva automaticamente. Exporte um arquivo para guardar uma cópia."))
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        showHistoryChart();
                    } else if (which == 1) {
                        exportBackup();
                    } else {
                        importBackup();
                    }
                })
                .setNegativeButton(T("Fechar"), null)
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
        historyChart.setContentDescription(T("Gráfico do histórico do patrimônio"));
        historyChart.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, (int) (180 * getResources().getDisplayMetrics().density)));
        historyChart.setValues(game.getHistoryValues());
        content.addView(historyChart);

        ScrollView scroll = new ScrollView(this);
        scroll.addView(content);
        new AlertDialog.Builder(this)
                .setTitle(T("Histórico do patrimônio"))
                .setView(scroll)
                .setPositiveButton(T("Fechar"), null)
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
                throw new IllegalStateException(T("Não foi possível abrir o arquivo."));
            }
            output.write(game.toBackup().getBytes("UTF-8"));
            output.close();
            game.markBackupCreated();
            afterAction(T("Backup exportado com sucesso!"));
        } catch (Exception exception) {
            showResult(T("Erro no backup"), T("Não foi possível exportar: ")
                    + GameText.t(game.language, exception.getMessage()));
        }
    }

    private void readBackup(Uri uri) {
        try {
            InputStream input = getContentResolver().openInputStream(uri);
            if (input == null) {
                throw new IllegalStateException(T("Não foi possível abrir o arquivo."));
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
            toast(T("Backup importado com sucesso!"));
            applyConfiguration();
            recreate();
        } catch (Exception exception) {
            showResult(T("Erro na importação"), T("Arquivo inválido: ")
                    + GameText.t(game.language, exception.getMessage()));
        }
    }

    private void showSettingsDialog() {
        final CharSequence[] options = {
                T("Dificuldade: ") + game.getDifficultyName(),
                T("Perfil de investidor: ") + game.getInvestorProfileName(),
                T("Notificações: ") + (game.notificationsEnabled ? T("ativadas") : T("desativadas")),
                T("Texto maior: ") + (game.largeText ? T("ativado") : T("desativado")),
                T("Tema: ") + (game.darkMode ? T("escuro") : T("claro")),
                T("Som: ") + (game.soundEnabled ? T("ativado") : T("desativado")),
                T("Vibração: ") + (game.vibrationEnabled ? T("ativada") : T("desativada")),
                T("Idioma: ") + game.getLanguageName()
        };
        new AlertDialog.Builder(this)
                .setTitle(getString(R.string.settings))
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        game.cycleDifficulty();
                        afterAction(T("Dificuldade alterada para ") + game.getDifficultyName() + ".");
                    } else if (which == 1) {
                        game.cycleInvestorProfile();
                        afterAction(T("Perfil alterado para ") + game.getInvestorProfileName() + ".");
                    } else if (which == 2) {
                        game.notificationsEnabled = !game.notificationsEnabled;
                        if (game.notificationsEnabled) {
                            requestNotificationPermission();
                        }
                        afterAction(T("Notificações ") + (game.notificationsEnabled ? T("ativadas") : T("desativadas")) + ".");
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
                        afterAction(T("Som ") + (game.soundEnabled ? T("ativado") : T("desativado")) + ".");
                    } else if (which == 6) {
                        game.vibrationEnabled = !game.vibrationEnabled;
                        afterAction(T("Vibração ") + (game.vibrationEnabled ? T("ativada") : T("desativada")) + ".");
                    } else {
                        game.cycleLanguage();
                        saveGame();
                        recreate();
                    }
                })
                .setNegativeButton(T("Fechar"), null)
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
            NotificationChannel channel = new NotificationChannel(channelId, T("Meses do jogo"),
                    NotificationManager.IMPORTANCE_DEFAULT);
            manager.createNotificationChannel(channel);
        }
        Notification.Builder builder = Build.VERSION.SDK_INT >= 26
                ? new Notification.Builder(this, channelId) : new Notification.Builder(this);
        builder.setContentTitle(T("Rico CLT"))
                .setContentText(T("Mês ") + Math.max(1, game.month - 1) + T(" fechado. Toque para revisar."))
                .setStyle(new Notification.BigTextStyle().bigText(T(game.lastEvent)))
                .setSmallIcon(R.drawable.ic_notification)
                .setAutoCancel(true);
        manager.notify(1001, builder.build());
    }

    private void showResetDialog() {
        new AlertDialog.Builder(this)
                .setTitle(T("Recomeçar do zero?"))
                .setMessage(T("Seu salário, patrimônio, metas e histórico serão apagados."))
                .setNegativeButton(T("Cancelar"), null)
                .setPositiveButton(T("Recomeçar"), (dialog, which) -> {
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
                .setPositiveButton(T("OK"), null)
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
        return String.format(Locale.getDefault(), T("R$ %.2f"), value);
    }

    private void toast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }
    private String T(String value) {
        return GameText.t(game.language, value);
    }

}
