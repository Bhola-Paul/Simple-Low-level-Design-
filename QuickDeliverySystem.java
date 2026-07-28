import java.util.*;

class Product {
    String id;
    String name;
    double price;

    Product(String id, String name, double price) {
        this.id = id;
        this.name = name;
        this.price = price;
    }
}

class Customer {
    String id;
    String name;

    Customer(String name) {
        id = UUID.randomUUID().toString();
        this.name = name;
    }
}

class DeliveryPartner {
    String id;
    String name;
    int distance;
    boolean available = true;

    DeliveryPartner(String name, int distance) {
        id = UUID.randomUUID().toString();
        this.name = name;
        this.distance = distance;
    }
}

enum OrderStatus {
    PLACED,
    ASSIGNED,
    OUT_FOR_DELIVERY,
    DELIVERED
}

class Order {

    String id;
    Customer customer;
    DeliveryPartner partner;

    List<Product> products;
    double total;

    OrderStatus status;

    Order(Customer customer) {
        id = UUID.randomUUID().toString();
        this.customer = customer;
        products = new ArrayList<>();
        status = OrderStatus.PLACED;
    }

    void addProduct(Product product) {
        products.add(product);
        total += product.price;
    }
}

interface DeliveryStrategy {
    DeliveryPartner assign(List<DeliveryPartner> partners);
}

class NearestPartnerStrategy implements DeliveryStrategy {

    @Override
    public DeliveryPartner assign(List<DeliveryPartner> partners) {

        DeliveryPartner nearest = null;

        for (DeliveryPartner partner : partners) {

            if (!partner.available)
                continue;

            if (nearest == null ||
                    partner.distance < nearest.distance)
                nearest = partner;
        }

        if (nearest != null)
            nearest.available = false;

        return nearest;
    }
}

interface PaymentStrategy {
    void pay(double amount);
}

class UpiPayment implements PaymentStrategy {

    @Override
    public void pay(double amount) {
        System.out.println("Paid Rs." + amount + " via UPI");
    }
}

class CashPayment implements PaymentStrategy {

    @Override
    public void pay(double amount) {
        System.out.println("Paid Rs." + amount + " via Cash");
    }
}

class DeliveryService {

    Map<String, Product> products = new HashMap<>();
    List<DeliveryPartner> partners = new ArrayList<>();

    DeliveryStrategy deliveryStrategy;
    PaymentStrategy paymentStrategy;

    DeliveryService(DeliveryStrategy ds,
                    PaymentStrategy ps) {

        deliveryStrategy = ds;
        paymentStrategy = ps;
    }

    void addProduct(Product product) {
        products.put(product.id, product);
    }

    void addPartner(DeliveryPartner partner) {
        partners.add(partner);
    }

    Order placeOrder(Customer customer,
                     List<String> productIds) {

        Order order = new Order(customer);

        for (String id : productIds) {

            Product product = products.get(id);

            if (product != null)
                order.addProduct(product);
        }

        System.out.println("Order Placed");

        return order;
    }

    void assignPartner(Order order) {

        order.partner =
                deliveryStrategy.assign(partners);

        if (order.partner == null) {
            System.out.println("No Delivery Partner");
            return;
        }

        order.status = OrderStatus.ASSIGNED;

        System.out.println(order.partner.name
                + " assigned.");
    }

    void startDelivery(Order order) {

        order.status = OrderStatus.OUT_FOR_DELIVERY;

        System.out.println("Order Out For Delivery");
    }

    void completeDelivery(Order order) {

        paymentStrategy.pay(order.total);

        order.status = OrderStatus.DELIVERED;

        order.partner.available = true;

        System.out.println("Order Delivered");
    }
}

public class QuickDeliverySystem {

    public static void main(String[] args) {

        DeliveryService service =
                new DeliveryService(
                        new NearestPartnerStrategy(),
                        new UpiPayment());

        service.addProduct(
                new Product("1", "Milk", 40));

        service.addProduct(
                new Product("2", "Bread", 35));

        service.addProduct(
                new Product("3", "Eggs", 70));

        service.addPartner(
                new DeliveryPartner("Rahul", 2));

        service.addPartner(
                new DeliveryPartner("Amit", 5));

        Customer customer =
                new Customer("Bhola");

        Order order =
                service.placeOrder(
                        customer,
                        Arrays.asList("1", "2", "3"));

        service.assignPartner(order);

        service.startDelivery(order);

        service.completeDelivery(order);

        System.out.println();

        System.out.println("Order Status : "
                + order.status);
    }
}