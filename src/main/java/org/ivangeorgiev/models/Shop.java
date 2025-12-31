package org.ivangeorgiev.models;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

public class Shop {

    private static ConcurrentMap<Product, Integer> products = new ConcurrentHashMap<>();

    public static ConcurrentMap<Product, Integer> getProducts() {
        return products;
    }

    public static void setProducts(ConcurrentMap<Product, Integer> products) {
        Shop.products = products;
    }
}
