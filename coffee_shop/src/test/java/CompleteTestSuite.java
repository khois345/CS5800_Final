import org.junit.platform.suite.api.SelectClasses;
import org.junit.platform.suite.api.Suite;

/** Runs every unit and acceptance test; run it before and after each refactoring step. */
@Suite
@SelectClasses({
        // Unit tests
        MenuTest.class,
        DrinkFactoryTest.class,
        BaseDrinkTest.class,
        AddOnTest.class,
        OrderBuilderTest.class,
        PaymentStrategyTest.class,
        OrderStateTest.class,
        OrderObserverTest.class,
        CoffeeShopFacadeTest.class,

        // Acceptance tests, one class per use case
        UC1ViewMenuAcceptanceTest.class,
        UC2PlaceOrderAcceptanceTest.class,
        UC3PayForOrderAcceptanceTest.class,
        UC4MarkOrderAcceptanceTest.class,
        UC5CancelOrderAcceptanceTest.class,
        UC6ReadyNotificationAcceptanceTest.class,
        UC7ListOrdersAcceptanceTest.class
})
public class CompleteTestSuite {
}
