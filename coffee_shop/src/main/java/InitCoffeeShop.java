import drink.Drink;
import drink.DrinkFactory;
import drink.ExtraShot;
import drink.Milk;
import drink.Syrup;
import menu.Menu;
import order.BaristaDisplay;
import order.CustomerNotifier;
import order.Order;
import payment.CardPayment;
import payment.CashPayment;
import payment.PaymentStrategy;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Scanner;
import java.util.function.Function;

public class InitCoffeeShop {
    private final Scanner in;
    private final List<Order> orders = new ArrayList<>();

    public InitCoffeeShop(Scanner in) {
        this.in = in;
    }

    public static void main(String[] args) {
        new InitCoffeeShop(new Scanner(System.in)).run();
    }

    public void run() {
        System.out.println("=== Coffee Shop ===");
        while (true) {
            System.out.println();
            System.out.println("1) View menu");
            System.out.println("2) Place order");
            System.out.println("3) Mark order ready / picked up");
            System.out.println("4) Cancel order");
            System.out.println("5) List orders");
            System.out.println("0) Exit");
            System.out.print("> ");
            if (!in.hasNextLine()) {
                return;
            }
            String choice = in.nextLine().trim();
            try {
                switch (choice) {
                    case "1":
                        showMenu();
                        break;
                    case "2":
                        placeOrder();
                        break;
                    case "3":
                        markNextStep();
                        break;
                    case "4":
                        cancelOrder();
                        break;
                    case "5":
                        listOrders();
                        break;
                    case "0":
                        System.out.println("Bye!");
                        return;
                    default:
                        System.out.println("Unknown option");
                }
            } catch (RuntimeException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private void placeOrder() {
        Order.Builder builder = new Order.Builder();
        ask("Customer name: ", builder::customer);

        do {
            showMenu();
            Drink drink = ask("Drink: ", DrinkFactory::create);

            while (true) {
                System.out.print("Add-on (blank when done): ");
                String addOn = in.nextLine().trim().toLowerCase();
                if (addOn.isEmpty()) {
                    break;
                }
                if (addOn.equals("milk")) {
                    drink = new Milk(drink);
                } else if (addOn.equals("extra shot")) {
                    drink = new ExtraShot(drink);
                } else if (addOn.equals("syrup")) {
                    drink = new Syrup(drink);
                } else {
                    System.out.println("Unknown add-on");
                }
            }
            builder.addItem(drink);
            System.out.printf("Added: %s ($%.2f)%n", drink.description(), drink.cost());
        } while (ask("Another drink? (y/n): ", this::yesOrNo));

        ask("Pickup time, e.g. 8am or 9:30pm (blank for ASAP): ",
                time -> time.isEmpty() ? builder : builder.pickupTime(time));
        System.out.print("Notes (blank for none): ");
        String notes = in.nextLine().trim();
        if (!notes.isEmpty()) {
            builder.notes(notes);
        }

        Order order = builder.build();
        order.addListener(new BaristaDisplay());
        order.addListener(new CustomerNotifier());
        System.out.printf("Total: $%.2f%n", order.total());
        PaymentStrategy payment = choosePayment(order.total());
        if (order.checkout(payment)) {
            System.out.println("Paid with " + payment.name());
            if (payment instanceof CashPayment) {
                System.out.printf("Change: $%.2f%n", ((CashPayment) payment).change());
            }
            orders.add(order);
            System.out.println("Order #" + order.getId() + " placed, now preparing.");
        } else {
            System.out.println("Payment failed, order discarded.");
        }
    }

    /** Asks until the answer passes the check; a failed check prints its message and asks again. */
    private <T> T ask(String prompt, Function<String, T> check) {
        while (true) {
            System.out.print(prompt);
            try {
                return check.apply(in.nextLine().trim());
            } catch (IllegalArgumentException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private boolean yesOrNo(String answer) {
        if (answer.equalsIgnoreCase("y")) {
            return true;
        }
        if (answer.equalsIgnoreCase("n")) {
            return false;
        }
        throw new IllegalArgumentException("Please type y or n");
    }

    private void markNextStep() {
        findOrder().ifPresent(order -> {
            order.next();
            System.out.println("Order #" + order.getId() + " is now " + order.getStatus());
        });
    }

    private void cancelOrder() {
        findOrder().ifPresent(order -> {
            order.cancel();
            System.out.println("Order #" + order.getId() + " is now " + order.getStatus());
            if (order.isRefunded()) {
                System.out.printf("Refunded $%.2f%n", order.total());
            }
        });
    }

    private void listOrders() {
        if (orders.isEmpty()) {
            System.out.println("No orders yet.");
            return;
        }
        for (Order order : orders) {
            System.out.printf("#%d %s [%s] $%.2f%n",
                    order.getId(), order.getCustomer(), order.getStatus(), order.total());
            for (Drink drink : order.getItems()) {
                System.out.println("   - " + drink.description());
            }
            System.out.println("   Pickup: " + order.getPickupTime().orElse("ASAP"));
            order.getNotes().ifPresent(notes -> System.out.println("   Notes: " + notes));
        }
    }

    private Optional<Order> findOrder() {
        if (orders.isEmpty()) {
            System.out.println("No orders yet.");
            return Optional.empty();
        }
        return Optional.of(ask("Order #: ", this::orderByNumber));
    }

    private Order orderByNumber(String answer) {
        int id;
        try {
            id = Integer.parseInt(answer);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Please enter an order number, such as 1");
        }
        for (Order order : orders) {
            if (order.getId() == id) {
                return order;
            }
        }
        throw new IllegalArgumentException("No order #" + id);
    }

    private PaymentStrategy choosePayment(double total) {
        String method = ask("Pay by (cash/card): ", this::cashOrCard);
        if (method.equals("cash")) {
            return askForCash(total);
        }
        return ask("Card number (16 digits): ", CardPayment::new);
    }

    private String cashOrCard(String answer) {
        String method = answer.toLowerCase();
        if (!method.equals("cash") && !method.equals("card")) {
            throw new IllegalArgumentException("Please type cash or card");
        }
        return method;
    }

    private PaymentStrategy askForCash(double total) {
        long givenCents = ask("Cash given: ", this::toCents);
        long totalCents = Math.round(total * 100);
        while (givenCents < totalCents) {
            givenCents += ask(String.format("Insert $%.2f more: ", (totalCents - givenCents) / 100.0), this::toCents);
        }
        return new CashPayment(givenCents / 100.0);
    }

    // shortcut: money is a double elsewhere; cents here avoid "Insert $0.00 more" rounding loops
    private long toCents(String amount) {
        long cents;
        try {
            cents = Math.round(Double.parseDouble(amount) * 100);
        } catch (NumberFormatException e) {
            cents = 0;
        }
        if (cents <= 0) {
            throw new IllegalArgumentException("Please enter a positive amount, such as 5 or 2.50");
        }
        return cents;
    }

    private void showMenu() {
        Menu menu = Menu.getInstance();
        System.out.println("Drinks:");
        for (Map.Entry<String, Double> e : menu.drinks().entrySet()) {
            System.out.printf("  %-12s $%.2f%n", e.getKey(), e.getValue());
        }
        System.out.println("Add-ons:");
        for (Map.Entry<String, Double> e : menu.addOns().entrySet()) {
            System.out.printf("  %-12s $%.2f%n", e.getKey(), e.getValue());
        }
    }
}
