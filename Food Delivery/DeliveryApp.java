package foodapp;

import java.io.*;
import java.util.*;

// Custom Exception
class InvalidQuantityException extends Exception {
    InvalidQuantityException(String msg) { super(msg); }
}

// Parent Class
class FoodItem {
    private String name;
    protected double price;
    protected int qty;

    FoodItem() {
        name = "Unknown";
        price = 0;
        qty = 0;
    }

    FoodItem(String name, double price) {
        this.name = name.trim().toUpperCase(); 
        this.price = price;
        this.qty = 1;
    }

    FoodItem(String name, double price, int qty) {
        this.name = name.toUpperCase();
        this.price = price;
        this.qty = qty;
    }

    public String getName() { return name; }
    public double getTotal() { return price * qty; }
}

// Child Class
class Order extends FoodItem {
    private StringBuffer status = new StringBuffer("Placed");

    Order(String n, double p, int q) throws InvalidQuantityException {
        super(n, p, q);
        if (q <= 0) throw new InvalidQuantityException("Quantity must be > 0");
    }

    public void update(String s) { status.append(" -> " + s); }
    public String getStatus() { return status.toString(); }
}

// Thread
class DeliveryThread implements Runnable {
    Order o;
    DeliveryThread(Order o) { this.o = o; }

    public void run() {
        try {
            Thread.sleep(300);
            o.update("Out for Delivery");
            Thread.sleep(300);
            o.update("Delivered");
        } catch (Exception e) {}
    }
}

// Main Class
public class DeliveryApp {
    public static void main(String[] args) {
        ArrayList<Order> cart = new ArrayList<>();

        try {
            cart.add(new Order("Pizza", 250, 2));
            cart.add(new Order("Burger", 150, 1));
            cart.add(new Order("Fries", 100, 3));
        } catch (InvalidQuantityException e) {
            System.out.println(e);
        }

        // Generics + Lambda: Show costly orders
        cart.stream()
            .filter(o -> o.getTotal() > 200)
            .forEach(o -> System.out.println("Premium: " + o.getName()));

        try {
            FileWriter fw = new FileWriter("foodreport.txt");
            double bill = 0;

            for (Order o : cart) {
                Thread t = new Thread(new DeliveryThread(o));
                t.start();
                t.join();
                fw.write(o.getName() + " : " + o.getStatus() + "\n");
                bill += o.getTotal();
            }

            fw.write("Total Bill = " + bill);
            fw.close();
            System.out.println("Order Report Saved!");

        } catch (Exception e) {
            System.out.println("File Error: " + e);
        }
    }
}
