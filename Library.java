import java.util.*;

abstract class Member{
    private String id;
    private String name;
    private List<Loan> loans;
    protected Member(String id, String name) {
        this.id = id;
        this.name = name;
        this.loans = new ArrayList<>();
    }
    public String getName(){return this.name;}
    public String getId(){return this.id;} 
    public List<Loan> getLoans() {return this.loans;}
}

class Faculty extends Member{
    public Faculty(String id, String name){
        super(id,name);
    }
    public int getMaxItems(){
        return 5; 
    }
    public int getLoanPeriod(){return 30;}
}
class Staff extends Member{
    public Staff(String id, String name){
        super(id,name);
    }
    public int getMaxItems(){
        return 4;//doubt
    }
    public int getLoanPeriod(){return 21;}
}
class Student extends Member{
    public Student (String id, String name){
        super(id,name);
    }
    public int getMaxItems(){
        return 3;
    }
    public int getLoanPeriod(){return 14;}
}



class Loan{
    private LibraryItem item;
    private Member member;
    private int dueDay;
    public Loan(LibraryItem item,Member member,int dueday){
        this.item = item;
        this.member= member;
        this.dueDay = dueday;
    }
    public LibraryItem getItem(){return this.item;}
    public Member getMember(){return this.member;}
    public int getDueDay(){return this.dueDay;}
    
}

/**
 * Borrowable
 */
interface Borrowable {
    int getFineRate();
}
abstract class LibraryItem{
    private String id;
    private String title;
    private Loan currentLoan;
    protected LibraryItem(String id,String name){
        this.id = id;
        this.title = name;
    }
    public String getId(){return this.id;}
    public String getTitle(){return this.title;}
}

class ReferenceBook extends LibraryItem{
    private String author;
    public ReferenceBook(String id, String name,String author){
        super(id,name);
        this.author = author;
    }
    public String getAuthor(){return this.author;}
    public String getType(){return "Reference Book";}//doubt
}

class Book extends LibraryItem implements Borrowable{
    private String author;
    public Book(String id,String name,String author){
        super(id,name);
        this.author = author;
    }
    public String getAuthor(){return this.author;}
    public String getType(){return "Book";}
    public int getFineRate(){return 2;}//doubt
}

class Magazine extends LibraryItem implements Borrowable{
    private String issue;
    public Magazine(String id, String name,String issue){
        super(id,name);
        this.issue = issue;
    }
    public String getIssue(){return this.issue;}
    public String getType(){return "Magazine";}
    public int getFineRate(){return 1;}
}



public class Library{
    private Map<String,LibraryItem> items;
    private Map<String,Member> members;
    private Map<String,Loan> activeLoans;
    private int currentDay;
    public Member getMember(String id){
        for (Member mem:members.values()){
            if (mem.getId()==id) return mem;
        }
        return null;
        //error if not got any member.
    }
    public List<Loan> getOverDueLoans(){
        List <Loan> overdues = new ArrayList<>();
        for (Loan loan:activeLoans.values()){
            if (currentDay>loan.getDueDay()) {
                overdues.add(loan);
            }
        }
        return overdues;
    }
    public List<LibraryItem> getInventory(){
        List<LibraryItem>inventory = new ArrayList<>();
        for (LibraryItem it:items.values()){
            inventory.add(it);
        }
        return inventory;
    }
    public int getCurrentDay(){return currentDay;}
    public List<Loan> getMemberLoans(String memId){
        Member member = getMember(memId);
        return member.getLoans(); 
    }

}