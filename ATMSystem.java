import java.util.*;

class Account {
    String id;
    String name;
    double balance;

    Account(String name, double balance) {
        this.id = UUID.randomUUID().toString();
        this.name = name;
        this.balance = balance;
    }
}

class Card {
    String id;
    Account account;
    int pin;

    Card(Account account, int pin) {
        this.id = UUID.randomUUID().toString();
        this.account = account;
        this.pin = pin;
    }

    boolean validatePin(int pin) {
        return this.pin == pin;
    }
}

class CashDispenser {
    double cashAvailable;

    CashDispenser(double cashAvailable) {
        this.cashAvailable = cashAvailable;
    }

    boolean dispense(double amount) {
        if (cashAvailable < amount) {
            System.out.println("ATM has insufficient cash");
            return false;
        }

        cashAvailable -= amount;
        System.out.println("Dispensed Rs. " + amount);
        return true;
    }
}

interface ATMState {
    void insertCard(Card card, ATM atm);
    void enterPin(int pin, ATM atm);
    void checkBalance(ATM atm);
    void withdraw(double amount, ATM atm);
    void ejectCard(ATM atm);
}

class IdleState implements ATMState {

    public void insertCard(Card card, ATM atm) {
        atm.card = card;
        System.out.println("Card Inserted");
        atm.changeState(new CardInsertedState());
    }

    public void enterPin(int pin, ATM atm) {
        System.out.println("Insert card first");
    }

    public void checkBalance(ATM atm) {
        System.out.println("Insert card first");
    }

    public void withdraw(double amount, ATM atm) {
        System.out.println("Insert card first");
    }

    public void ejectCard(ATM atm) {
        System.out.println("No card inserted");
    }
}

class CardInsertedState implements ATMState {

    public void insertCard(Card card, ATM atm) {
        System.out.println("Card already inserted");
    }

    public void enterPin(int pin, ATM atm) {
        if (atm.card.validatePin(pin)) {
            System.out.println("PIN Verified");
            atm.changeState(new AuthenticatedState());
        } else {
            System.out.println("Invalid PIN");
        }
    }

    public void checkBalance(ATM atm) {
        System.out.println("Enter PIN first");
    }

    public void withdraw(double amount, ATM atm) {
        System.out.println("Enter PIN first");
    }

    public void ejectCard(ATM atm) {
        atm.card = null;
        atm.changeState(new IdleState());
        System.out.println("Card Ejected");
    }
}

class AuthenticatedState implements ATMState {

    public void insertCard(Card card, ATM atm) {
        System.out.println("Card already inserted");
    }

    public void enterPin(int pin, ATM atm) {
        System.out.println("Already Authenticated");
    }

    public void checkBalance(ATM atm) {
        System.out.println("Balance : Rs. " + atm.card.account.balance);
    }

    public void withdraw(double amount, ATM atm) {

        if (amount <= 0) {
            System.out.println("Invalid Amount");
            return;
        }

        synchronized (atm.card.account) {

            if (atm.card.account.balance < amount) {
                System.out.println("Insufficient Balance");
                return;
            }

            if (atm.dispenser.dispense(amount)) {
                atm.card.account.balance -= amount;
            }
        }
    }

    public void ejectCard(ATM atm) {
        atm.card = null;
        atm.changeState(new IdleState());
        System.out.println("Card Ejected");
    }
}

class ATM {

    Card card;
    CashDispenser dispenser;
    ATMState state;

    ATM(CashDispenser dispenser) {
        this.dispenser = dispenser;
        state = new IdleState();
    }

    void changeState(ATMState state) {
        this.state = state;
    }

    void insertCard(Card card) {
        state.insertCard(card, this);
    }

    void enterPin(int pin) {
        state.enterPin(pin, this);
    }

    void checkBalance() {
        state.checkBalance(this);
    }

    void withdraw(double amount) {
        state.withdraw(amount, this);
    }

    void ejectCard() {
        state.ejectCard(this);
    }
}

public class ATMSystem {

    public static void main(String[] args) {

        Account account = new Account("Bhola", 10000);

        Card card = new Card(account, 6909);

        ATM atm = new ATM(new CashDispenser(50000));

        atm.insertCard(card);

        atm.enterPin(1234);

        atm.enterPin(6909);

        atm.checkBalance();

        atm.withdraw(1500);

        atm.checkBalance();

        atm.ejectCard();

        atm.checkBalance();
    }
}