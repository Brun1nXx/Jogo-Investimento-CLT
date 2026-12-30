package br.com.rico.clt;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Locale;
import java.util.Random;

/**
 * Rico CLT: um simulador leve de rotina de CLT e investimentos.
 * Todo o estado é salvo localmente no SharedPreferences.
 */
public class MainActivity extends Activity {
    private static final String PREFS_NAME = "rico_clt_state";
    private static final int WORK_DAYS_PER_MONTH = 20;
    private static final double BASE_SALARY = 2500;
    private static final double RENT = 900;
    private static final double BILLS = 450;

    private final Random random = new Random();
    private final java.util.ArrayList<Asset> assets = new java.util.ArrayList<>();

    private SharedPreferences prefs;
    private int month = 1;
    private int workDays = 0;
    private int xp = 0;
    private double cash = 1500;
    private String lastEvent = "Seu primeiro mês começa agora. Bom trabalho!";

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
        setContentView(R.layout.activity_main);

        prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        createAssets();
        bindViews();
        loadState();
        render();
    }

    private void createAssets() {
        assets.add(new Asset("cdb", "CDB", "Renda fixa • oscilação baixa", 100, 0.035));
        assets.add(new Asset("acoes", "Ações", "Renda variável • potencial de alta", 80, 0.12));
        assets.add(new Asset("fii", "FII", "Imóveis • dividendos mensais", 120, 0.07));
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
                work();
            }
        });
        findViewById(R.id.closeMonthButton).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showCloseMonthDialog();
            }
        });
        findViewById(R.id.resetButton).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showResetDialog();
            }
        });
    }

    private void loadState() {
        month = Math.max(1, prefs.getInt("month", 1));
        workDays = Math.max(0, Math.min(WORK_DAYS_PER_MONTH, prefs.getInt("workDays", 0)));
        xp = Math.max(0, prefs.getInt("xp", 0));
        cash = prefs.getFloat("cash", (float) cash);
        lastEvent = prefs.getString("lastEvent", lastEvent);

        for (Asset asset : assets) {
            asset.price = prefs.getFloat("price_" + asset.id, (float) asset.basePrice);
            asset.quantity = Math.max(0, prefs.getInt("quantity_" + asset.id, 0));
            asset.avgCost = prefs.getFloat("avgCost_" + asset.id, 0);
            loadHistory(asset);
        }
    }

    private void saveState() {
        SharedPreferences.Editor editor = prefs.edit();
        editor.putInt("month", month);
        editor.putInt("workDays", workDays);
        editor.putInt("xp", xp);
        editor.putFloat("cash", (float) cash);
        editor.putString("lastEvent", lastEvent);
        for (Asset asset : assets) {
            editor.putFloat("price_" + asset.id, (float) asset.price);
            editor.putInt("quantity_" + asset.id, asset.quantity);
            editor.putFloat("avgCost_" + asset.id, (float) asset.avgCost);
            editor.putString("history_" + asset.id, historyToString(asset));
        }
        editor.apply();
    }

    private void loadHistory(Asset asset) {
        asset.history.clear();
        String saved = prefs.getString("history_" + asset.id, "");
        if (saved != null && !saved.isEmpty()) {
            for (String part : saved.split(",")) {
                try {
                    asset.history.add(Float.parseFloat(part));
                } catch (NumberFormatException ignored) {
                    // Ignora um valor corrompido e mantém o restante do histórico.
                }
            }
        }
        if (asset.history.isEmpty()) {
            for (int i = 0; i < 12; i++) {
                asset.history.add((float) asset.price);
            }
        }
    }

    private String historyToString(Asset asset) {
        StringBuilder result = new StringBuilder();
        for (Float value : asset.history) {
            if (result.length() > 0) {
                result.append(',');
            }
            result.append(value);
        }
        return result.toString();
    }

    private void render() {
        monthText.setText("Mês " + month + "  •  Dia " + Math.min(workDays + 1, WORK_DAYS_PER_MONTH) + "/20");
        cashText.setText(money(cash));
        netWorthText.setText(money(netWorth()));
        salaryText.setText("Salário: " + money(getSalary()) + " / mês");
        levelText.setText("Nível " + getLevel() + "  •  " + (xp % 20) + "/20 XP para o próximo");
        routineText.setText(workDays + "/20 dias trabalhados\n"
                + "Aluguel: " + money(RENT) + "  •  Contas: " + money(BILLS)
                + "\nO salário é pago proporcionalmente ao fechar o mês.");
        eventText.setText(lastEvent);

        workButton.setEnabled(workDays < WORK_DAYS_PER_MONTH);
        workButton.setText(workDays >= WORK_DAYS_PER_MONTH ? "Mês completo" : "Trabalhar hoje");
        chart.setValues(assets.get(1).history);

        assetsContainer.removeAllViews();
        for (Asset asset : assets) {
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
        info.setText(asset.description + "\n"
                + money(asset.price) + " por unidade  •  " + asset.quantity + " un. na carteira\n"
                + (asset.quantity > 0 ? "Preço médio: " + money(asset.avgCost) : "Você ainda não possui este ativo"));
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
        assetsContainer.addView(row);
    }

    private void work() {
        if (workDays >= WORK_DAYS_PER_MONTH) {
            toast("Feche o mês para começar uma nova rotina.");
            return;
        }

        workDays++;
        xp++;
        String bonus = "";
        if (random.nextDouble() < 0.12) {
            cash += 150;
            bonus = " Bônus de R$ 150!";
        }

        marketTick();
        lastEvent += bonus;
        if (xp % 20 == 0) {
            lastEvent += " Nível " + getLevel() + " alcançado! Salário agora é " + money(getSalary()) + ".";
        }

        saveState();
        render();
        toast("Dia concluído!" + bonus);
    }

    private void marketTick() {
        String[] headlines = {
                "O mercado abriu em alta. Bom momento para revisar a carteira.",
                "Investidores comemoram um dia de oscilações animadas.",
                "Notícias favoráveis movimentam os ativos hoje.",
                "O mercado recuou um pouco; calma é parte do jogo.",
                "Analistas discutem a direção da economia.",
                "Um novo dia de cotações começou!"
        };
        for (Asset asset : assets) {
            double change = (random.nextDouble() - 0.5) * asset.volatility * 2;
            asset.price = Math.max(1, asset.price * (1 + change));
            asset.history.add((float) asset.price);
            if (asset.history.size() > 24) {
                asset.history.remove(0);
            }
        }
        lastEvent = headlines[random.nextInt(headlines.length)];
    }

    private void showCloseMonthDialog() {
        final double salary = getSalary() * workDays / WORK_DAYS_PER_MONTH;
        final double expenses = RENT + BILLS;
        new AlertDialog.Builder(this)
                .setTitle("Fechar o mês " + month + "?")
                .setMessage("Você trabalhou " + workDays + "/20 dias.\n"
                        + "Salário proporcional: " + money(salary) + "\n"
                        + "Aluguel + contas: " + money(expenses) + "\n\n"
                        + "Os dividendos dos FII também serão creditados.")
                .setNegativeButton("Continuar jogando", null)
                .setPositiveButton("Fechar mês", (dialog, which) -> closeMonth())
                .show();
    }

    private void closeMonth() {
        double salary = getSalary() * workDays / WORK_DAYS_PER_MONTH;
        double expenses = RENT + BILLS;
        double dividends = 0;
        for (Asset asset : assets) {
            if ("fii".equals(asset.id)) {
                dividends += asset.quantity * asset.price * 0.005;
            }
        }

        cash += salary - expenses + dividends;
        String summary = "Mês " + month + " encerrado\n"
                + "Salário: +" + money(salary) + "  •  Despesas: -" + money(expenses)
                + "\nDividendos FII: +" + money(dividends);

        month++;
        workDays = 0;
        marketTick();
        lastEvent = summary + "\n" + lastEvent;
        saveState();
        render();
        toast("Novo mês começado!");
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
                        + (buying ? "Saldo disponível: " + money(cash)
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
                    if (quantity <= 0) {
                        toast("A quantidade deve ser maior que zero.");
                        return;
                    }
                    if (buying) {
                        buyAsset(asset, quantity);
                    } else {
                        sellAsset(asset, quantity);
                    }
                })
                .show();
    }

    private void buyAsset(Asset asset, int quantity) {
        double total = asset.price * quantity;
        if (total > cash) {
            toast("Saldo insuficiente para esta compra.");
            return;
        }
        double oldQuantity = asset.quantity;
        asset.avgCost = (asset.avgCost * oldQuantity + asset.price * quantity) / (oldQuantity + quantity);
        asset.quantity += quantity;
        cash -= total;
        lastEvent = "Compra concluída: " + quantity + " " + asset.name + " por " + money(total) + ".";
        saveState();
        render();
        toast("Compra realizada com sucesso!");
    }

    private void sellAsset(Asset asset, int quantity) {
        if (asset.quantity < quantity) {
            toast("Você não possui essa quantidade.");
            return;
        }
        double proceeds = asset.price * quantity;
        asset.quantity -= quantity;
        if (asset.quantity == 0) {
            asset.avgCost = 0;
        }
        cash += proceeds;
        lastEvent = "Venda concluída: " + quantity + " " + asset.name + " por " + money(proceeds) + ".";
        saveState();
        render();
        toast("Venda realizada com sucesso!");
    }

    private void showResetDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Recomeçar do zero?")
                .setMessage("Seu salário, patrimônio e carteira serão apagados.")
                .setNegativeButton("Cancelar", null)
                .setPositiveButton("Recomeçar", (dialog, which) -> resetGame())
                .show();
    }

    private void resetGame() {
        prefs.edit().clear().apply();
        month = 1;
        workDays = 0;
        xp = 0;
        cash = 1500;
        lastEvent = "Seu primeiro mês começa agora. Bom trabalho!";
        for (Asset asset : assets) {
            asset.price = asset.basePrice;
            asset.quantity = 0;
            asset.avgCost = 0;
            asset.history.clear();
            for (int i = 0; i < 12; i++) {
                asset.history.add((float) asset.price);
            }
        }
        saveState();
        render();
        toast("Uma nova história começou!");
    }

    private int getLevel() {
        return 1 + xp / 20;
    }

    private double getSalary() {
        return BASE_SALARY + (getLevel() - 1) * 200;
    }

    private double netWorth() {
        double result = cash;
        for (Asset asset : assets) {
            result += asset.quantity * asset.price;
        }
        return result;
    }

    private String money(double value) {
        return String.format(new Locale("pt", "BR"), "R$ %.2f", value);
    }

    private void toast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}
