import drink.Drink;
import order.Order;
import payment.CardPayment;
import payment.CashPayment;
import payment.PaymentStrategy;
import shop.CoffeeShopFacade;

import java.util.Map;
import java.util.Optional;
import java.util.Scanner;
import java.util.function.Function;

/** Console input and output only; every coffee shop action goes through the facade. */
public class InitCoffeeShop {
    private final Scanner in;
    private final CoffeeShopFacade shop = new CoffeeShopFacade();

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

        double total = 0;
        do {
            showMenu();
            Drink drink = askForAddOns(ask("Drink: ", shop::makeDrink));
            builder.addItem(drink);
            total += drink.cost();
            System.out.printf("Added: %s ($%.2f)%n", drink.description(), drink.cost());
        } while (ask("Another drink? (y/n): ", this::yesOrNo));

        ask("Pickup time, e.g. 8am or 9:30pm (blank for ASAP): ",
                time -> time.isEmpty() ? builder : builder.pickupTime(time));
        System.out.print("Notes (blank for none): ");
        String notes = in.nextLine().trim();
        if (!notes.isEmpty()) {
            builder.notes(notes);
        }

        System.out.printf("Total: $%.2f%n", total);
        PaymentStrategy payment = choosePayment(total);
        Optional<Order> placed = shop.placeOrder(builder, payment);
        if (placed.isEmpty()) {
            System.out.println("Payment failed, order discarded.");
            return;
        }
        System.out.println("Paid with " + payment.name());
        if (payment instanceof CashPayment) {
            System.out.printf("Change: $%.2f%n", ((CashPayment) payment).change());
        }
        System.out.println("Order #" + placed.get().getId() + " placed, now preparing.");
    }

    private Drink askForAddOns(Drink drink) {
        while (true) {
            Drink current = drink;
            Optional<Drink> withAddOn = ask("Add-on (blank when done): ",
                    addOn -> addOn.isEmpty() ? Optional.<Drink>empty() : Optional.of(shop.addOn(current, addOn)));
            if (withAddOn.isEmpty()) {
                return drink;
            }
            drink = withAddOn.get();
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
        askForOrder(shop::markNextStep).ifPresent(order ->
                System.out.println("Order #" + order.getId() + " is now " + order.getStatus()));
    }

    private void cancelOrder() {
        askForOrder(shop::cancel).ifPresent(order -> {
            System.out.println("Order #" + order.getId() + " is now " + order.getStatus());
            if (order.isRefunded()) {
                System.out.printf("Refunded $%.2f%n", order.total());
            }
        });
    }

    private void listOrders() {
        if (shop.orders().isEmpty()) {
            System.out.println("No orders yet.");
            return;
        }
        for (Order order : shop.orders()) {
            System.out.printf("#%d %s [%s] $%.2f%n",
                    order.getId(), order.getCustomer(), order.getStatus(), order.total());
            for (Drink drink : order.getItems()) {
                System.out.println("   - " + drink.description());
            }
            System.out.println("   Pickup: " + order.getPickupTime().orElse("ASAP"));
            order.getNotes().ifPresent(notes -> System.out.println("   Notes: " + notes));
        }
    }

    /** Asks for an order number and runs the action; an unknown number asks again. */
    private Optional<Order> askForOrder(Function<Integer, Order> action) {
        if (shop.orders().isEmpty()) {
            System.out.println("No orders yet.");
            return Optional.empty();
        }
        return Optional.of(ask("Order #: ", answer -> action.apply(orderNumber(answer))));
    }

    private int orderNumber(String answer) {
        try {
            return Integer.parseInt(answer);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Please enter an order number, such as 1");
        }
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
        System.out.println("Drinks:");
        for (Map.Entry<String, Double> e : shop.drinks().entrySet()) {
            System.out.printf("  %-12s $%.2f%n", e.getKey(), e.getValue());
        }
        System.out.println("Add-ons:");
        for (Map.Entry<String, Double> e : shop.addOns().entrySet()) {
            System.out.printf("  %-12s $%.2f%n", e.getKey(), e.getValue());
        }
    }
}
