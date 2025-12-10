package ticket;

import java.io.*;
import java.util.*;

class Event {
    protected String name;
    protected double price;
    private int seats;

    Event() { name = "None"; price = 0; seats = 0; }
    Event(String n, double p) { name = n.toUpperCase(); price = p; seats = 50; }
    Event(String n, int s, double p) { name = n; seats = s; price = p; }

    public double getPrice() { return price; }
}

class Ticket extends Event {
    private int qty;
    private StringBuffer status = new StringBuffer("Booked");

    Ticket(String n, int s, double p, int q) {
        super(n, s, p);
        qty = q;
    }

    public double total() { return qty * getPrice(); }
    public void confirm() { status.append(" -> Confirmed"); }
    public String getStatus() { return status.toString(); }
}

class BookingThread implements Runnable {
    Ticket t;
    BookingThread(Ticket t) { this.t = t; }

    public void run() {
        try {
            Thread.sleep(400);
            t.confirm();
        } catch(Exception e){}
    }
}

public class TicketSystem {
    public static void main(String[] args) {
        ArrayList<Ticket> bookings = new ArrayList<>();
        bookings.add(new Ticket("Music Fest", 100, 2000, 2));
        bookings.add(new Ticket("StandUp Show", 80, 1500, 1));
        bookings.add(new Ticket("Gaming Expo", 50, 1800, 3));

        // Lambda: show expensive bookings
        bookings.stream()
                .filter(t -> t.total() > 3000)
                .forEach(t -> System.out.println("VIP: " + t.name));

        try {
            FileWriter fw = new FileWriter("ticketreport.txt");
            for (Ticket t : bookings) {
                Thread th = new Thread(new BookingThread(t));
                th.start();
                th.join();
                fw.write(t.name + " : " + t.getStatus() + "\n");
            }
            fw.close();
            System.out.println("Ticket Report Ready!");
        }
        catch(Exception e){ System.out.println("File Error"); }
    }
}
