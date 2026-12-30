package br.com.rico.clt;

import java.util.ArrayList;

/** Modelo simples de um ativo do jogo. */
public class Asset {
    public final String id;
    public final String name;
    public final String description;
    public final double basePrice;
    public final double volatility;

    public double price;
    public double avgCost;
    public int quantity;
    public final ArrayList<Float> history = new ArrayList<>();

    public Asset(String id, String name, String description, double basePrice, double volatility) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.basePrice = basePrice;
        this.volatility = volatility;
        this.price = basePrice;
    }
}
