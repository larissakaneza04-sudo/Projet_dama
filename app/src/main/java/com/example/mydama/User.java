package com.example.mydama;

import java.io.Serializable;

public class User implements Serializable {
    private String _id;
    private String name;
    private int price;
    private int quantite;

    public User() {}

    public User(String _id, String name, int price, int quantite) {
        this._id = _id;
        this.name = name;
        this.price = price;
        this.quantite = quantite;
    }

    // Getters et Setters
    public String get_id() {
        return _id;
    }

    public void set_id(String _id) {
        this._id = _id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getPrice() {
        return price;
    }

    public void setPrice(int price) {
        this.price = price;
    }

    public int getQuantite() {
        return quantite;
    }

    public void setQuantite(int quantite) {
        this.quantite = quantite;
    }
}
