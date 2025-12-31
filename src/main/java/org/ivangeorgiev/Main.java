package org.ivangeorgiev;

import org.ivangeorgiev.exception.NegativeNumberException;
import org.ivangeorgiev.exception.ProductQuantityDeductionException;
import org.ivangeorgiev.models.Buyer;
import org.ivangeorgiev.models.Product;
import org.ivangeorgiev.models.Shop;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.concurrent.CompletableFuture;

public class Main {

    private static Scanner input = new Scanner(System.in);
    private static final int MAX_THREADS = 4;

    public static void main(String[] args) {

        try {
            enterShopProducts();
            List<Buyer> buyers = enterBuyers();

            List<CompletableFuture<Void>> tasks = new ArrayList<>(4);

            int totalBuyers = buyers.size();
            int baseSize = totalBuyers / MAX_THREADS;
            int remainder = totalBuyers % MAX_THREADS;

            int startIndex = 0;
            for (int i = 0; i < MAX_THREADS; i++) {
                int chunkSize = baseSize + (i < remainder ? 1 : 0);

                if (chunkSize > 0) {
                    int finalStartIndex = startIndex;
                    int finalEndIndex = startIndex + chunkSize;

                    tasks.add(CompletableFuture.runAsync(() -> {
                        List<Buyer> threadBuyers = buyers.subList(finalStartIndex, finalEndIndex);
                        processBuyers(threadBuyers);
                    }));

                    startIndex += chunkSize;
                }
            }

            CompletableFuture<Void> allFutures = CompletableFuture.allOf(
                    tasks.toArray(new CompletableFuture[0])
            );

            allFutures.join();

            printShopQuantity();

        } catch (RuntimeException ex) {
            System.out.println(ex.getMessage());
            return;
        }
    }

    private static void enterShopProducts() {

        System.out.println("Enter shop product quantities: ");
        Product[] productEnums = Product.values();

        for (Product product : productEnums) {

            System.out.println(product + ": ");
            int quantity = Integer.parseInt(input.nextLine());

            if (quantity < 0)
                throw new NegativeNumberException("Quantity cannot be less than 0");

            Shop.getProducts().put(product, quantity);
        }
    }

    private static List<Buyer> enterBuyers() {

        System.out.println("Enter number of buyers: ");
        int buyersCount = Integer.parseInt(input.nextLine());

        if (buyersCount < 10)
            throw new NegativeNumberException("Number of buyers cannot be less than 10");

        List<Buyer> buyers = new ArrayList<>();

        Product[] productEnums = Product.values();
        for (int i = 0; i < buyersCount; i++) {

            System.out.println("Enter products for buyer number " + (i + 1) + ": ");

            Buyer buyer = new Buyer();
            for (Product product : productEnums) {

                System.out.println(product + ": ");
                int quantity = Integer.parseInt(input.nextLine());

                if (quantity < 0)
                    throw new NegativeNumberException("Quantity cannot be less than 0");

                buyer.getProducts().put(product, quantity);
            }

            buyers.add(buyer);

        }

        return buyers;
    }

    private static void processBuyers(List<Buyer> buyers) {
        for (Buyer buyer : buyers) {

            for (Map.Entry<Product, Integer> entry : buyer.getProducts().entrySet()) {

                Product currentProduct = entry.getKey();
                int currentQuantity = entry.getValue();

                if (Shop.getProducts().get(currentProduct) < currentQuantity)
                    throw new ProductQuantityDeductionException("Cannot deduce product quantity");

                Shop.getProducts().compute(currentProduct, (k, shopQuantity) -> shopQuantity - currentQuantity);
            }
        }
    }

    private static void printShopQuantity() {

        System.out.println("Shop quantities: ");

        for (Map.Entry<Product, Integer> entry : Shop.getProducts().entrySet()) {
            System.out.println(entry.getKey() + ": " + entry.getValue());
        }
    }
}