import java.util.*;

/*
 * Part B implementation based on the supplied UML.
 *
 * Command format used by this Main (one command per line; fields separated
 * by | so names/titles may contain spaces):
 * ADD_BOOK|id|title|author
 * ADD_MAGAZINE|id|title|issue
 * ADD_REFERENCE_BOOK|id|title|author
 * ADD_MEMBER|id|name|Faculty|Staff|Student
 * INVENTORY
 * BORROW|memberId|itemId
 * RETURN|itemId
 * ADVANCE|numberOfDays
 * EXIT
 *
 * The assignment's exact command/output specification was not included.
 * If it specifies a different delimiter or output wording, change Main only.
 */

class Main {
    private final Map<String, LibraryItem> items = new LinkedHashMap<>();
    private final Map<String, Member> members = new LinkedHashMap<>();
    private final Map<String, Loan> activeLoans = new LinkedHashMap<>();
    private int currentDay = 0;

    public void addBook(String id, String title, String author) {
        addItem(new Book(id, title, author));
    }

    public void addMagazine(String id, String title, String issue) {
        addItem(new Magazine(id, title, issue));
    }

    public void addReferenceBook(String id, String title, String author) {
        addItem(new ReferenceBook(id, title, author));
    }

    private void addItem(LibraryItem item) {
        if (items.containsKey(item.getId())) {
            throw new LibraryException("Item ID already exists: " + item.getId());
        }
        items.put(item.getId(), item);
    }

    public void addMember(String id, String name, String type) {
        if (members.containsKey(id)) {
            throw new LibraryException("Member ID already exists: " + id);
        }

        Member member;
        switch (type.toUpperCase(Locale.ROOT)) {
            case "FACULTY": member = new Faculty(id, name); break;
            case "STAFF":   member = new Staff(id, name); break;
            case "STUDENT": member = new Student(id, name); break;
            default: throw new LibraryException("Unknown member type: " + type);
        }
        members.put(id, member);
    }

    public int borrowItem(String memberId, String itemId) {
        Member member = getMemberOrThrow(memberId);
        LibraryItem item = getItemOrThrow(itemId);

        if (!item.isBorrowable()) {
            throw new ItemNotAvailableException(itemId + " cannot be borrowed");
        }
        if (!item.isAvailable()) {
            throw new ItemNotAvailableException(itemId + " is on loan");
        }
        if (!member.canBorrow()) {
            throw new BorrowLimitExceededException(memberId, member.getMaxItems());
        }

        int dueDay = currentDay + member.getLoanPeriod();
        Loan loan = new Loan(item, member, dueDay);
        item.setCurrentLoan(loan);
        member.addLoan(loan);
        activeLoans.put(itemId, loan);
        return dueDay;
    }

    public int returnItem(String itemId) {
        LibraryItem item = getItemOrThrow(itemId);
        Loan loan = item.getCurrentLoan();

        if (loan == null) {
            throw new ItemNotOnLoanException(itemId);
        }

        int fine = loan.calculateFine(currentDay);
        loan.getMember().removeLoan(loan);
        item.setCurrentLoan(null);
        activeLoans.remove(itemId);
        return fine;
    }

    public int advanceDays(int days) {
        if (days < 0) {
            throw new LibraryException("Days to advance cannot be negative");
        }
        currentDay += days;
        return currentDay;
    }


    public List<LibraryItem> searchItems(String query) {
        List<LibraryItem> result = new ArrayList<>();
        String q = query.toLowerCase(Locale.ROOT);

        for (LibraryItem item : items.values()) {
            if (item.getTitle().toLowerCase(Locale.ROOT).contains(q)) {
                result.add(item);
            }
        }

        result.sort(Comparator.comparing(
                LibraryItem::getTitle,
                String.CASE_INSENSITIVE_ORDER
        ).thenComparing(LibraryItem::getId));
        return result;
    }

    public List<Loan> getMemberLoans(String memberId) {
        Member member = getMemberOrThrow(memberId);
        List<Loan> result = new ArrayList<>(member.getLoans());

        result.sort(Comparator.comparingInt(Loan::getDueDay)
                .thenComparing(loan -> loan.getItem().getId()));
        return result;
    }

    public List<Loan> getOverdueLoans() {
        List<Loan> result = new ArrayList<>();

        for (Loan loan : activeLoans.values()) {
            if (loan.isOverdue(currentDay)) {
                result.add(loan);
            }
        }

        result.sort(Comparator
                .comparingInt((Loan loan) -> loan.getDaysLate(currentDay))
                .reversed()
                .thenComparing(loan -> loan.getItem().getId()));
        return result;
    }

    public List<LibraryItem> getInventory() {
        List<LibraryItem> result = new ArrayList<>(items.values());
        result.sort(Comparator.comparing(LibraryItem::getId));
        return result;
    }

    public int getCurrentDay() {
        return currentDay;
    }

    public Member getMember(String id) {
        return members.get(id);
    }

    public LibraryItem getItem(String id) {
        return items.get(id);
    }

    private Member getMemberOrThrow(String id) {
        Member member = getMember(id);
        if (member == null) throw new MemberNotFoundException(id);
        return member;
    }

    private LibraryItem getItemOrThrow(String id) {
        LibraryItem item = getItem(id);
        if (item == null) throw new ItemNotFoundException(id);
        return item;
    }

    /* ---------- Command-line driver: Part B commands only ---------- */

        public static void main(String[] args) {
            Main library = new Main();
            Scanner scanner = new Scanner(System.in);

            while (scanner.hasNextLine()) {
                String line = scanner.nextLine().trim();
                if (line.isEmpty()) continue;

                String[] p = line.split("\\|", -1);
                String command = p[0].trim().toUpperCase(Locale.ROOT);

                try {
                    switch (command) {
                        case "ADD_BOOK":
                            require(p, 4);
                            library.addBook(p[1].trim(), p[2].trim(), p[3].trim());
                            System.out.println("OK");
                            break;
                        case "ADD_MAGAZINE":
                            require(p, 4);
                            library.addMagazine(p[1].trim(), p[2].trim(), p[3].trim());
                            System.out.println("OK");
                            break;
                        case "ADD_REFERENCE":
                            require(p, 4);
                            library.addReferenceBook(p[1].trim(), p[2].trim(), p[3].trim());
                            System.out.println("OK");
                            break;
                        case "ADD_MEMBER":
                            require(p, 4);
                            library.addMember(p[1].trim(), p[2].trim(), p[3].trim());
                            System.out.println("OK");
                            break;
                        case "INVENTORY":
                            for (LibraryItem item : library.getInventory()) {
                                if (!item.isBorrowable()) {
                                    System.out.println(item.getId() + "|REFERENCE|NOT_BORROWABLE");
                                } else if (item.isAvailable()) {
                                    System.out.println(item.getId() + "|" + item.getType()
                                            + "|AVAILABLE");
                                } else {
                                    System.out.println(item.getId() + "|" + item.getType()
                                            + "|ON_LOAN|" + item.getCurrentLoan().getMember().getId());
                                }
                            }
                            break;
                        case "BORROW":
                            require(p, 3);
                            System.out.println("OK due on day " +
                                    library.borrowItem(p[1].trim(), p[2].trim()));
                            break;
                        case "RETURN":
                            require(p, 2);
                            System.out.println("OK fine " + library.returnItem(p[1].trim()));
                            break;
                        case "ADVANCE":
                            require(p, 2);
                            System.out.println("OK today is day " +
                                    library.advanceDays(Integer.parseInt(p[1].trim())));
                            break;

                        case "SEARCH":
                            require(p, 2);
                            List<LibraryItem> matches =
                                    library.searchItems(p[1].trim());
                            if (matches.isEmpty()) {
                                System.out.println("NONE");
                            } else {
                                for (LibraryItem item : matches) {
                                    System.out.println(item.getId() + "|"
                                            + item.getType() + "|"
                                            + item.getTitle());
                                }
                            }
                            break;

                        case "LOANS":
                            require(p, 2);
                            List<Loan> memberLoans =
                                    library.getMemberLoans(p[1].trim());
                            if (memberLoans.isEmpty()) {
                                System.out.println("NONE");
                            } else {
                                for (Loan loan : memberLoans) {
                                    System.out.println(loan.getItem().getId() + "|"
                                            + loan.getItem().getTitle() + "|"
                                            + loan.getDueDay());
                                }
                            }
                            break;

                        case "OVERDUE":
                            require(p, 1);
                            List<Loan> overdueLoans = library.getOverdueLoans();
                            if (overdueLoans.isEmpty()) {
                                System.out.println("NONE");
                            } else {
                                for (Loan loan : overdueLoans) {
                                    int daysLate = loan.getDaysLate(
                                            library.getCurrentDay());
                                    System.out.println(loan.getItem().getId() + "|"
                                            + loan.getMember().getId() + "|"
                                            + daysLate + "|"
                                            + loan.calculateFine(library.getCurrentDay()));
                                }
                            }
                            break;

                        case "EXIT":
                            return;
                        default:
                            throw new LibraryException("Unknown command: " + command);
                    }
                } catch (LibraryException | IllegalArgumentException ex) {
                    System.out.println("ERROR " + ex.getMessage());
                }
            }
        }

        private static void require(String[] parts, int expected) {
            if (parts.length != expected) {
                throw new IllegalArgumentException("Wrong number of fields for " + parts[0]);
            }
        }
}


/* ---------- Items ---------- */

abstract class LibraryItem {
    private final String id;
    private final String title;
    private Loan currentLoan;

    protected LibraryItem(String id, String title) {
        this.id = Objects.requireNonNull(id);
        this.title = Objects.requireNonNull(title);
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public Loan getCurrentLoan() { return currentLoan; }
    public void setCurrentLoan(Loan loan) { currentLoan = loan; }
    public boolean isAvailable() { return currentLoan == null; }

    public abstract String getType();
    public abstract boolean isBorrowable();
}

interface Borrowable {
    int getFineRate();
}

class Book extends LibraryItem implements Borrowable {
    private final String author;

    public Book(String id, String title, String author) {
        super(id, title);
        this.author = Objects.requireNonNull(author);
    }

    public String getAuthor() { return author; }
    public String getType() { return "BOOK"; }
    public boolean isBorrowable() { return true; }
    public int getFineRate() { return 2; }
}

class Magazine extends LibraryItem implements Borrowable {
    private final String issue;

    public Magazine(String id, String title, String issue) {
        super(id, title);
        this.issue = Objects.requireNonNull(issue);
    }

    public String getIssue() { return issue; }
    public String getType() { return "MAGAZINE"; }
    public boolean isBorrowable() { return true; }
    public int getFineRate() { return 1; }
}

class ReferenceBook extends LibraryItem {
    private final String author;

    public ReferenceBook(String id, String title, String author) {
        super(id, title);
        this.author = Objects.requireNonNull(author);
    }

    public String getAuthor() { return author; }
    public String getType() { return "REFERENCE"; }
    public boolean isBorrowable() { return false; }
}

/* ---------- Members ---------- */

abstract class Member {
    private final String id;
    private final String name;
    private final List<Loan> loans = new ArrayList<>();

    protected Member(String id, String name) {
        this.id = Objects.requireNonNull(id);
        this.name = Objects.requireNonNull(name);
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public List<Loan> getLoans() { return Collections.unmodifiableList(loans); }
    public void addLoan(Loan loan) { loans.add(loan); }
    public void removeLoan(Loan loan) { loans.remove(loan); }
    public boolean canBorrow() { return loans.size() < getMaxItems(); }

    public abstract int getMaxItems();
    public abstract int getLoanPeriod();
}

class Faculty extends Member {
    public Faculty(String id, String name) { super(id, name); }
    public int getMaxItems() { return 5; }
    public int getLoanPeriod() { return 30; }
}

class Staff extends Member {
    public Staff(String id, String name) { super(id, name); }
    public int getMaxItems() { return 4; }
    public int getLoanPeriod() { return 21; }
}

class Student extends Member {
    public Student(String id, String name) { super(id, name); }
    public int getMaxItems() { return 3; }
    public int getLoanPeriod() { return 14; }
}

/* ---------- Loan and exceptions ---------- */

class Loan {
    private final LibraryItem item;
    private final Member member;
    private final int dueDay;

    public Loan(LibraryItem item, Member member, int dueDay) {
        this.item = Objects.requireNonNull(item);
        this.member = Objects.requireNonNull(member);
        this.dueDay = dueDay;
    }

    public LibraryItem getItem() { return item; }
    public Member getMember() { return member; }
    public int getDueDay() { return dueDay; }

    public boolean isOverdue(int currentDay) {
        return currentDay > dueDay;
    }

    public int getDaysLate(int currentDay) {
        return Math.max(0, currentDay - dueDay);
    }

    public int calculateFine(int currentDay) {
        if (!(item instanceof Borrowable)) return 0;
        return getDaysLate(currentDay) * ((Borrowable) item).getFineRate();
    }
}

class LibraryException extends RuntimeException {
    public LibraryException(String message) { super(message); }
}

class ItemNotFoundException extends LibraryException {
    public ItemNotFoundException(String id) { super("item " + id + " not found"); }
}

class MemberNotFoundException extends LibraryException {
    public MemberNotFoundException(String id) { super("member " + id + " not found"); }
}

class ItemNotAvailableException extends LibraryException {
    public ItemNotAvailableException(String message) { super(message); }
}

class ItemNotOnLoanException extends LibraryException {
    public ItemNotOnLoanException(String id) { super(id + " is not on loan"); }
}

class BorrowLimitExceededException extends LibraryException {
    public BorrowLimitExceededException(String memberId, int max) {
        super(memberId + " has reached the limit of " + max);
    }
}

