import java.util.*;

class Product {
    String id;
    String name;
    double price;
    int quantity;

    Product(String id, String name, double price, int quantity) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.quantity = quantity;
    }
}

interface State {
    void insertMoney(double amount, VendingMachine machine);
    void selectProduct(Product product, VendingMachine machine);
    void dispenseProduct(Product product, VendingMachine machine);
}

class IdleState implements State {
    public void insertMoney(double amount, VendingMachine machine) {
        machine.balance += amount;
        System.out.println(amount + " Rs. inserted");
        machine.changeState(new HasMoney());
    }

    public void selectProduct(Product product, VendingMachine machine) {
        System.out.println("Insert money first");
    }

    public void dispenseProduct(Product product, VendingMachine machine) {
        System.out.println("Insert money first");
    }
}

class HasMoney implements State {
    public void insertMoney(double amount, VendingMachine machine) {
        machine.balance += amount;
        System.out.println(amount + " Rs. more inserted");
    }

    public void selectProduct(Product product, VendingMachine machine) {
        if (product.quantity == 0) {
            System.out.println("Product is out of stock");
            return;
        }

        if (machine.balance < product.price) {
            System.out.println("Insufficient balance");
            return;
        }

        machine.changeState(new ProductDispenser());
    }

    public void dispenseProduct(Product product, VendingMachine machine) {
        System.out.println("Select product first");
    }
}

class ProductDispenser implements State {
    public void insertMoney(double amount, VendingMachine machine) {
        System.out.println("Cannot insert money while dispensing");
    }

    public void selectProduct(Product product, VendingMachine machine) {
        System.out.println("Product already selected");
    }

    public void dispenseProduct(Product product, VendingMachine machine) {
        product.quantity--;
        System.out.println(product.name + " dispensed");

        machine.balance -= product.price;

        if (machine.balance > 0)
            System.out.println("Collect change: Rs. " + machine.balance);

        machine.balance = 0;
        machine.selectedProduct = null;
        machine.changeState(new IdleState());
    }
}

class VendingMachine {
    Map<String, Product> map = new HashMap<>();
    double balance = 0;
    Product selectedProduct;
    State state = new IdleState();

    void changeState(State state) {
        this.state = state;
    }

    void addProduct(Product product) {
        map.put(product.id, product);
    }

    void insertMoney(double amount) {
        state.insertMoney(amount, this);
    }

    void selectProduct(String id) {
        Product product = map.get(id);

        if (product == null) {
            System.out.println("Invalid Product");
            return;
        }

        selectedProduct = product;
        state.selectProduct(product, this);
    }

    void dispense() {
        if (selectedProduct == null) {
            System.out.println("No product selected");
            return;
        }

        state.dispenseProduct(selectedProduct, this);
    }

    void cancelTransaction() {
        System.out.println("Returning Rs. " + balance);
        balance = 0;
        selectedProduct = null;
        changeState(new IdleState());
    }
}

public class VendingMachineSystem {
    public static void main(String[] args) {
        VendingMachine machine = new VendingMachine();

        machine.addProduct(new Product("1", "Chips", 10, 2));
        machine.addProduct(new Product("2", "Water", 20, 2));
        machine.addProduct(new Product("3", "Juice", 30, 2));
        machine.addProduct(new Product("4", "Chocolate", 25, 1));

        machine.insertMoney(50);
        machine.selectProduct("2");
        machine.dispense();

        machine.insertMoney(15);
        machine.selectProduct("1");
        machine.dispense();

        machine.insertMoney(20);
        machine.selectProduct("4");
        machine.cancelTransaction();
    }
}