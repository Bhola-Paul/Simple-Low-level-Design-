// package LLD;

import java.time.LocalDate;
import java.util.*;

class Book{
    String id;
    String name;
    String author;
    boolean isAvailable;
    Book(String id,String name,String author){
        this.id=id;
        this.name=name;
        this.author=author;
        isAvailable=true;
        // this.quantity=quantity;
    }
}
class Borrower{
    String id;
    String name;
    Borrower(String id,String name){
        this.id=id;
        this.name=name;
    }
}
class Loan{
    String id;
    Borrower borrower;
    Book book;
    long borrowedOn;
    long returnDate;
    Loan(String id,Borrower borrower, Book book){
        this.id=id;
        this.borrower=borrower;
        this.book=book;
        borrowedOn=LocalDate.now().getDayOfMonth();
        returnDate=LocalDate.now().getDayOfMonth()+7;
        System.err.println("BorrowedOn: "+borrowedOn+" "+"returnDate: "+returnDate);
    }
}
interface FineStrategy{
    double getFine(Loan loan);
}
class PerDayFineStrategy implements FineStrategy{
    public double getFine(Loan loan){
        long today=LocalDate.now().getDayOfMonth();
        return Math.max(today-loan.returnDate,0)*10.0;
    }
}
class Library{
    Map<String,Book>books=new HashMap<>();
    FineStrategy fineStrategy;
    Map<String,Loan>loans;
    Library(FineStrategy fineStrategy){
        this.fineStrategy=fineStrategy;
        loans=new HashMap<>();
    }
    void addBook(Book book){
        books.put(book.id,book);
    } 
    String BorrowBook(Borrower borrower, String id){
        Book book=books.get(id);
        if(book.isAvailable){
            Loan loan=new Loan(UUID.randomUUID().toString(),borrower,book);
            loans.put(loan.id,loan);
            book.isAvailable=false;
            System.out.println("Book borrowed");
            return loan.id;
        }
        System.out.println("Book Not Available");
        return null;
    }
    void returnBook(String id){
        Loan loan=loans.get(id);
        double fine=fineStrategy.getFine(loan);
        System.out.println("Total fine is Rs."+fine);
        loans.remove(loan.id);
        loan.book.isAvailable=true;
    }
}
public class LibrarySystem {
    public static void main(String[] args) {
        FineStrategy strategy=new PerDayFineStrategy();
        Library libraray=new Library(strategy);
        libraray.addBook(new Book("1","Science","Bhola"));
        libraray.addBook(new Book("2","Science2","Bhola"));
        libraray.addBook(new Book("3","Science3","Bhola"));
        libraray.addBook(new Book("4","Science4","Bhola"));
        String id=libraray.BorrowBook(new Borrower("1", "Amit"),"1");
        if(id!=null) libraray.returnBook(id);
        String id2=libraray.BorrowBook(new Borrower("2", "Sudip"),"1");
    }
}
