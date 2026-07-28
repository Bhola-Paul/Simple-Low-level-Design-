import java.util.*;

enum OrderStatus {
    PLACED,
    PREPARING,
    SERVED,
    PAID
}

class MenuItem {
    String id;
    String name;
    double price;

    MenuItem(String id, String name, double price) {
        this.id = id;
        this.name = name;
        this.price = price;
    }
}

class Table {
    int number;
    boolean available = true;

    Table(int number) {
        this.number = number;
    }
}

class Order {

    String id;
    Table table;
    List<MenuItem> items;
    double total;
    OrderStatus status;

    Order(Table table) {
        id = UUID.randomUUID().toString();
        this.table = table;
        items = new ArrayList<>();
        status = OrderStatus.PLACED;
    }

    void addItem(MenuItem item) {
        items.add(item);
        total += item.price;
    }
}

interface PaymentStrategy {
    void pay(double amount);
}

class CashPayment implements PaymentStrategy {

    @Override
    public void pay(double amount) {
        System.out.println("Paid Rs. " + amount + " via Cash");
    }
}

class UpiPayment implements PaymentStrategy {

    @Override
    public void pay(double amount) {
        System.out.println("Paid Rs. " + amount + " via UPI");
    }
}

class RestaurantService {

    Map<String, MenuItem> menu = new HashMap<>();
    List<Table> tables = new ArrayList<>();

    void addMenuItem(MenuItem item) {
        menu.put(item.id, item);
    }

    void addTable(Table table) {
        tables.add(table);
    }

    Table reserveTable() {

        for (Table table : tables) {

            if (table.available) {
                table.available = false;
                System.out.println("Table " + table.number + " Reserved");
                return table;
            }
        }

        System.out.println("No Table Available");
        return null;
    }

    Order placeOrder(Table table, List<String> itemIds) {

        Order order = new Order(table);

        for (String id : itemIds) {

            MenuItem item = menu.get(id);

            if (item != null)
                order.addItem(item);
        }

        System.out.println("Order Placed");

        return order;
    }

    void prepareOrder(Order order) {
        order.status = OrderStatus.PREPARING;
        System.out.println("Food is being prepared");
    }

    void serveOrder(Order order) {
        order.status = OrderStatus.SERVED;
        System.out.println("Food Served");
    }

    void generateBill(Order order) {
        System.out.println("Total Bill : Rs. " + order.total);
    }

    void pay(Order order, PaymentStrategy strategy) {
        strategy.pay(order.total);
        order.status = OrderStatus.PAID;
        order.table.available = true;
    }
}

public class RestaurantSystem {

    public static void main(String[] args) {

        RestaurantService service = new RestaurantService();

        service.addMenuItem(new MenuItem("1", "Burger", 120));
        service.addMenuItem(new MenuItem("2", "Pizza", 250));
        service.addMenuItem(new MenuItem("3", "Coke", 40));

        service.addTable(new Table(1));
        service.addTable(new Table(2));

        Table table = service.reserveTable();

        Order order = service.placeOrder(
                table,
                Arrays.asList("1", "2", "3")
        );

        service.prepareOrder(order);

        service.serveOrder(order);

        service.generateBill(order);

        service.pay(order, new UpiPayment());

        System.out.println("Order Status : " + order.status);
        System.out.println("Table Available : " + table.available);
    }
}