package uz.inha.library.common.model;

import java.io.Serializable;
import java.time.LocalDate;

/** Kitob berilganligi haqidagi yozuv. */
public class Loan implements Serializable {
    private static final long serialVersionUID = 1L;

    private final int id;
    private final int bookId;
    private final int memberId;
    private final String bookTitle;   // jadvalda ko'rsatish uchun
    private final String memberName;  // jadvalda ko'rsatish uchun
    private final LocalDate loanDate;
    private final LocalDate dueDate;
    private final LocalDate returnDate; // null = hali qaytarilmagan

    public Loan(int id, int bookId, int memberId, String bookTitle, String memberName,
                LocalDate loanDate, LocalDate dueDate, LocalDate returnDate) {
        this.id = id;
        this.bookId = bookId;
        this.memberId = memberId;
        this.bookTitle = bookTitle;
        this.memberName = memberName;
        this.loanDate = loanDate;
        this.dueDate = dueDate;
        this.returnDate = returnDate;
    }

    public int getId() { return id; }
    public int getBookId() { return bookId; }
    public int getMemberId() { return memberId; }
    public String getBookTitle() { return bookTitle; }
    public String getMemberName() { return memberName; }
    public LocalDate getLoanDate() { return loanDate; }
    public LocalDate getDueDate() { return dueDate; }
    public LocalDate getReturnDate() { return returnDate; }

    public boolean isReturned() { return returnDate != null; }

    public boolean isOverdue() {
        return !isReturned() && LocalDate.now().isAfter(dueDate);
    }

    public String getStatus() {
        if (isReturned()) return "Qaytarilgan";
        if (isOverdue()) return "Muddati o'tgan";
        return "Berilgan";
    }
}
