import menu.Menu;

import java.util.Map;
import java.util.Scanner;

public class InitCoffeeShop {
    private final Scanner in;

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
            System.out.println("0) Exit");
            System.out.print("> ");
            if (!in.hasNextLine()) {
                return;
            }
            String choice = in.nextLine().trim();
            switch (choice) {
                case "1":
                    showMenu();
                    break;
                case "2":
                    placeOrder();
                    break;
                case "0":
                    System.out.println("Bye!");
                    return;
                default:
                    System.out.println("Unknown option");
            }
        }
    }

    private void placeOrder() {
        throw new RuntimeException("Not implemented yet");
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
