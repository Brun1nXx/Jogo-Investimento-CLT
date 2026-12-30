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
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.text.InputType;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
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
    private String loadError;

    private TextView monthText;
    private TextView cashText;
    private TextView netWorthText;
    private TextView salaryText;
    private TextView levelText;
    private TextView routineText;
    private TextView eventText;
    private Button workButton;
    private LinearLayout assetsContainer;
    private MarketChartView chart;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        game = loadGame();
        setContentView(R.layout.activity_main);
        bindViews();
        applyTextScale(findViewById(android.R.id.content));
        render();
        if (loadError != null) {
            toast(loadError);
        }
        if (!game.tutorialSeen) {
            showTutorial(0);
        }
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
                + "/20 XP  •  Dificuldade: " + game.getDifficultyName());
        routineText.setText(game.daysWorked + " dias trabalhados  •  " + game.vacationDays
                + " de férias  •  " + game.homeOfficeDays + " em home office  •  "
                + game.overtimeHours + "h extras\n"
                + "Despesas mensuales estimadas: " + money(game.getMonthlyExpenses())
                + "\nToque em Ações da rotina para férias, extras e promoção.");
        eventText.setText(game.lastEvent);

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
        toast(message);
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
        quantityInput.setHint("Quantidade");
        int padding = (int) (16 * getResources().getDisplayMetrics().density);
        quantityInput.setPadding(padding, padding, padding, padding);

        String action = buying ? "Comprar" : "Vender";
        new AlertDialog.Builder(this)
                .setTitle(action + " " + asset.name)
                .setMessage("Preço unitário: " + money(asset.price) + "\n"
                        + (buying ? "Saldo disponível: " + money(game.cash)
                        : "Você possui: " + asset.quantity + " unidade(s)"))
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
        final String[] titles = {"Boas-vindas!", "Sua rotina de CLT", "Seu mercado", "Metas e backup"};
        final String[] messages = {
                "Bem-vindo ao Rico CLT! Neste simulador você trabalha, paga despesas e investe para aumentar o patrimônio.\n\nToque em Próximo para começar.",
                "Toque em Trabalhar hoje para avançar os dias e ganhar XP. Na rotina você pode registrar férias, horas extras e pedir promoção. Ao fechar o mês, salário, despesas e rendimentos são calculados.",
                "Compra e venda CDB, ações, FII, Tesouro, Ouro e Cripto fictícia. As cotações mudam a cada dia e eventos de mercado podem alterar os preços.",
                "Acompanhe metas e conquistas, veja o histórico mensal e use Histórico e backup para exportar ou importar sua partida. Bom jogo!"
        };
        AlertDialog.Builder builder = new AlertDialog.Builder(this)
                .setTitle(titles[step])
                .setMessage(messages[step])
                .setNeutralButton("Pular", (dialog, which) -> {
                    game.tutorialSeen = true;
                    saveGame();
                })
                .setPositiveButton(step == messages.length - 1 ? "Concluir" : "Próximo",
                        (dialog, which) -> {
                            if (step == messages.length - 1) {
                                game.tutorialSeen = true;
                                saveGame();
                            } else {
                                showTutorial(step + 1);
                            }
                        });
        if (step > 0) {
            builder.setNegativeButton("Voltar", (dialog, which) -> showTutorial(step - 1));
        }
        builder.show();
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
                .setTitle("Metas e conquistas")
                .setView(scroll)
                .setPositiveButton("Fechar", null)
                .show();
    }

    private void showRoutineDialog() {
        final CharSequence[] actions = {
                "Tirar férias (1 dia)", "Registrar 2h extras", "Pedir promoção",
                "Trabalhar em home office", "Ver agenda semanal"
        };
        new AlertDialog.Builder(this)
                .setTitle("Rotina CLT")
                .setMessage("Trabalhados: " + game.daysWorked + "  •  Férias: " + game.vacationDays
                        + "  •  Home office: " + game.homeOfficeDays
                        + "  •  Extras: " + game.overtimeHours + "h\n"
                        + "Salário atual: " + money(game.getSalary()) + "\n"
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
                .setTitle("Histórico e backup")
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
            render();
            toast("Backup importado com sucesso!");
        } catch (Exception exception) {
            showResult("Erro na importação", "Arquivo inválido: " + exception.getMessage());
        }
    }

    private void showSettingsDialog() {
        final CharSequence[] options = {
                "Dificuldade: " + game.getDifficultyName(),
                "Notificações: " + (game.notificationsEnabled ? "ativadas" : "desativadas"),
                "Texto maior: " + (game.largeText ? "ativado" : "desativado")
        };
        new AlertDialog.Builder(this)
                .setTitle("Configurações")
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        game.cycleDifficulty();
                        afterAction("Dificuldade alterada para " + game.getDifficultyName() + ".");
                    } else if (which == 1) {
                        game.notificationsEnabled = !game.notificationsEnabled;
                        if (game.notificationsEnabled) {
                            requestNotificationPermission();
                        }
                        afterAction("Notificações " + (game.notificationsEnabled ? "ativadas" : "desativadas") + ".");
                    } else {
                        game.largeText = !game.largeText;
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
                    render();
                    showTutorial(0);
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
        return String.format(new Locale("pt", "BR"), "R$ %.2f", value);
    }

    private void toast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }
}
