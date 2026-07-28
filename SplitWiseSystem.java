import java.util.*;

class User{
    String id;
    String name;
    User(String name){
        this.id=UUID.randomUUID().toString();
        this.name=name;
    }
}

class Split{
    String id;
    User user;
    double owed;
    Split(User user,double owed){
        this.id=UUID.randomUUID().toString();
        this.user=user;
        this.owed=owed;
    }
}

interface SplitStrategy{
    List<Split> split(List<User>users,double amount,User paidBy);
}

class EqualSplitStrategy implements SplitStrategy{
    public List<Split> split(List<User>users,double amount,User paidBy){
        List<Split>list=new ArrayList<>();
        int ct=users.size();
        double each=(double) amount/(ct);
        for(User user:users){
            if(user!=paidBy){
                System.out.println(user.name+" "+"need to pay "+each+" to "+paidBy.name);
                list.add(new Split(user, each));
            }
        }
        return list;
    }
}
class SplitWise{
    Map<User,List<Split>>list;
    SplitWise(){
        list=new HashMap<>();
    }
    List<Split> addExpense(List<User>users,double amount,User paidBy,SplitStrategy strategy){
        List<Split>lst= strategy.split(users, amount, paidBy);
        for(Split split:lst){
            if(list.get(paidBy)==null){
                list.put(paidBy,new ArrayList<>());
            }
            list.get(paidBy).add(split);
        }
        return lst;
    }
}
public class SplitWiseSystem {
    public static void main(String[] args) {
        SplitWise splitWise=new SplitWise();
        User u1=new User("Bhola");
        User u2=new User("Amit");
        User u3=new User("Sudip");
        User u4=new User("Sagnik");
        User u5=new User("Krishan");
        List<User>users=new ArrayList<>();
        users.add(u1);
        users.add(u2);
        users.add(u3);
        users.add(u4);
        users.add(u5);
        double amount=400.0;
        splitWise.addExpense(users, amount, u5, new EqualSplitStrategy());
    }
}
