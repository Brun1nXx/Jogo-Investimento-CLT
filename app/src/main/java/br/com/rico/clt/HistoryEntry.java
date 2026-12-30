package br.com.rico.clt;

/** Fotografia mensal do patrimônio, usada no histórico e nos backups. */
public class HistoryEntry {
    public int month;
    public double netWorth;
    public double cash;

    public HistoryEntry(int month, double netWorth, double cash) {
        this.month = month;
        this.netWorth = netWorth;
        this.cash = cash;
    }
}
