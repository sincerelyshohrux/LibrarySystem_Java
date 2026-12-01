package uz.inha.library.common.net;

import java.io.Serializable;

/** ISSUE_BOOK so'rovi uchun ma'lumot: qaysi kitob, kimga, necha kunga. */
public class IssueData implements Serializable {
    private static final long serialVersionUID = 1L;

    private final int bookId;
    private final int memberId;
    private final int days;

    public IssueData(int bookId, int memberId, int days) {
        this.bookId = bookId;
        this.memberId = memberId;
        this.days = days;
    }

    public int getBookId() { return bookId; }
    public int getMemberId() { return memberId; }
    public int getDays() { return days; }
}
