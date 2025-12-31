package org.ivangeorgiev.models;

import java.util.HashMap;
import java.util.Map;

public class Buyer {

    private Map<Product, Integer> products = new HashMap<>();

    public Buyer() {
    }

    public Map<Product, Integer> getProducts() {
        return products;
    }

    public void setProducts(Map<Product, Integer> products) {
        this.products = products;
    }
}
