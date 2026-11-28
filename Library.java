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
    public void removeloan(Loan returned){
        this.loans.remove(returned);
    }
    public void setLoan(Loan l){loans.add(l);}
    public abstract int getLoanPeriod();
    public abstract int getMaxItems();
}

class Faculty extends Member{
    public Faculty(String id, String name){
        super(id,name);
    }
    @Override 
    public int getMaxItems(){
        return 5; 
    }
    @Override 
    public int getLoanPeriod(){return 30;}
}
class Staff extends Member{
    public Staff(String id, String name){
        super(id,name);
    }
    @Override 
    public int getMaxItems(){
        return 4;//doubt
    }
    @Override 
    public int getLoanPeriod(){return 21;}
}
class Student extends Member{
    public Student (String id, String name){
        super(id,name);
    }
    @Override 
    public int getMaxItems(){
        return 3;
    }
    @Override 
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
    public int getFineRate(){
        if (item instanceof Book){
            return 2;
        }
        else if (item instanceof Magazine){
            return 1;
        }
        else return 0;//error
    }
    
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
    public Loan getcurreLoan(){return currentLoan;}
    public void setLoan(Loan newloan){this.currentLoan = newloan;}
    public void clearloan(){this.currentLoan = null;}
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
    private ArrayList<Loan> activeLoans;
    private int currentDay;
    public Library(){
        items = new HashMap<>();
        members = new HashMap<>();
        activeLoans=new ArrayList<Loan>();
        currentDay = 0;
    }
    public Member getMember(String id){
        for (Member mem:members.values()){
            if (mem.getId().equals(id)) return mem;
        }
        return null;
        //error if not got any member.
    }
    public List<Loan> getOverDueLoans(){
        List <Loan> overdues = new ArrayList<>();
        for (Loan loan:activeLoans){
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
    public LibraryItem getItem(String itemId){
        for (LibraryItem it:items.values()){
            if (it.getId().equals(itemId)){return it;}
        }
        return null; //error: if item not found.
    }
    public int getCurrentDay(){return currentDay;}
    public List<Loan> getMemberLoans(String memId){
        Member member = getMember(memId);
        return member.getLoans(); 
    }
    public int advanceDays(int days){
        currentDay += days;
        return currentDay;
    }
    void addBook(String id, String title ,String author){
        Book b = new Book(id,title,author);
        items.put(id, b);
    }
    void addMagazine(String id, String title ,String issue){
        Magazine b = new Magazine (id,title,issue);
        items.put(id, b);
    }
    void addReferenceBook(String id,String title,String author){
        ReferenceBook b = new ReferenceBook(id, title, author);
        items.put(id,b);
    }
    void addMember(String id, String name, String type){
        
        if (type.equals("Faculty")){
            Member m = new Faculty(id,name);
            members.put(id,m);
        }
        else if (type.equals("Student")){
            Member m = new Student(id, name);
            members.put(id,m);
        }
        else if (type.equals("Staff")){
            Member m = new Staff(id, name);
            members.put(id,m);
        }
    }
    public int borrowItem(String memberId, String itemId){
        Member borrower = getMember(memberId);
        LibraryItem it = getItem(itemId);
        Loan newloan = new Loan(it, borrower, currentDay+borrower.getLoanPeriod());
        it.setLoan(newloan);
        borrower.setLoan(newloan);
        activeLoans.add(newloan);
        return newloan.getDueDay();
    }
    public int returnItem(String itemId){
        LibraryItem tbr = getItem(itemId);
        for (Loan l:activeLoans){
            if (l.getItem().equals(tbr)){
                Member jisneborrowkiya = l.getMember();
                int due = Math.max(0,currentDay-l.getDueDay())*l.getFineRate();
                jisneborrowkiya.removeloan(l);
                activeLoans.removeIf(loan -> loan.equals(l));
                tbr.clearloan();
                return due;
            }
        }
        return 0;//error
    }
}