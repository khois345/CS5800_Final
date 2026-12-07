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
        System.out.print("Customer name: ");
        builder.customer(in.nextLine().trim());

        do {
            showMenu();
            Drink drink = askForDrink();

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
            System.out.print("Another drink? (y/n): ");
        } while (in.nextLine().trim().equalsIgnoreCase("y"));

        System.out.print("Pickup time (blank for ASAP): ");
        String pickup = in.nextLine().trim();
        if (!pickup.isEmpty()) {
            builder.pickupTime(pickup);
        }
        System.out.print("Notes (blank for none): ");
        String notes = in.nextLine().trim();
        if (!notes.isEmpty()) {
            builder.notes(notes);
        }

        Order order = builder.build();
        order.addListener(new BaristaDisplay());
        order.addListener(new CustomerNotifier());
        System.out.printf("Total: $%.2f%n", order.total());
        PaymentStrategy payment = choosePayment();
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

    private Drink askForDrink() {
        while (true) {
            System.out.print("Drink: ");
            try {
                return DrinkFactory.create(in.nextLine());
            } catch (IllegalArgumentException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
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
        }
    }

    private Optional<Order> findOrder() {
        System.out.print("Order #: ");
        int id = Integer.parseInt(in.nextLine().trim());
        for (Order order : orders) {
            if (order.getId() == id) {
                return Optional.of(order);
            }
        }
        System.out.println("No order #" + id);
        return Optional.empty();
    }

    private PaymentStrategy choosePayment() {
        System.out.print("Pay by (cash/card): ");
        String method = in.nextLine().trim().toLowerCase();
        if (method.equals("cash")) {
            System.out.print("Cash given: ");
            return new CashPayment(Double.parseDouble(in.nextLine().trim()));
        } else if (method.equals("card")) {
            System.out.print("Card number (16 digits): ");
            return new CardPayment(in.nextLine().trim());
        }
        throw new IllegalArgumentException("Unknown payment method: " + method);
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
