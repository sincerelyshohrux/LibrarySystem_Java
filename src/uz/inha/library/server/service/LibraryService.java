package uz.inha.library.server.service;

import uz.inha.library.common.exception.AuthenticationException;
import uz.inha.library.common.exception.BookNotAvailableException;
import uz.inha.library.common.exception.LibraryException;
import uz.inha.library.common.exception.NotFoundException;
import uz.inha.library.common.exception.ValidationException;
import uz.inha.library.common.model.Book;
import uz.inha.library.common.model.Loan;
import uz.inha.library.common.model.Member;
import uz.inha.library.common.model.Stats;
import uz.inha.library.common.model.User;
import uz.inha.library.server.dao.BookDao;
import uz.inha.library.server.dao.LoanDao;
import uz.inha.library.server.dao.MemberDao;
import uz.inha.library.server.dao.StatsDao;
import uz.inha.library.server.dao.UserDao;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/**
 * Kutubxonaning asosiy biznes logikasi.
 * Bir nechta client bir vaqtda murojaat qilgani uchun metodlar synchronized.
 */
public class LibraryService {

    private final Connection connection;
    private final BookDao books;
    private final MemberDao members;
    private final LoanDao loans;
    private final UserDao users;
    private final StatsDao stats;

    public LibraryService(Connection connection) {
        this.connection = connection;
        this.books = new BookDao(connection);
        this.members = new MemberDao(connection);
        this.loans = new LoanDao(connection);
        this.users = new UserDao(connection);
        this.stats = new StatsDao(connection);
    }

    // ---------------- Login ----------------

    public synchronized User login(String username, String password)
            throws SQLException, AuthenticationException {
        if (username == null || password == null) {
            throw new AuthenticationException();
        }
        return users.findByCredentials(username.trim(), PasswordUtil.hash(password))
                .orElseThrow(AuthenticationException::new);
    }

    // ---------------- Statistika ----------------

    public synchronized Stats getStats() throws SQLException {
        return stats.load();
    }

    // ---------------- Kitoblar ----------------

    public synchronized List<Book> getBooks() throws SQLException {
        return books.findAll();
    }

    public synchronized List<Book> searchBooks(String text) throws SQLException {
        if (text == null || text.isBlank()) {
            return books.findAll();
        }
        return books.search(text.trim());
    }

    public synchronized Book addBook(Book b) throws SQLException, ValidationException {
        validateBook(b);
        b.setAvailableCopies(b.getTotalCopies());
        b.setId(books.insert(b));
        return b;
    }

    public synchronized Book updateBook(Book b) throws SQLException, LibraryException {
        validateBook(b);
        Book old = books.findById(b.getId()).orElseThrow(() -> new NotFoundException("Kitob", b.getId()));
        int onLoan = old.getTotalCopies() - old.getAvailableCopies();
        if (b.getTotalCopies() < onLoan) {
            throw new ValidationException("Hozir " + onLoan + " ta nusxa berilgan, "
                    + "jami nusxalar undan kam bo'lishi mumkin emas");
        }
        b.setAvailableCopies(b.getTotalCopies() - onLoan);
        books.update(b);
        return b;
    }

    public synchronized void deleteBook(int id) throws SQLException, LibraryException {
        Book b = books.findById(id).orElseThrow(() -> new NotFoundException("Kitob", id));
        if (loans.countActive("book_id", id) > 0) {
            throw new LibraryException("\"" + b.getTitle() + "\" hozir kimdadir, avval qaytarilishi kerak");
        }
        inTransaction(() -> {
            loans.deleteBy("book_id", id);
            books.delete(id);
            return null;
        });
    }

    private void validateBook(Book b) throws ValidationException {
        if (b == null || b.getTitle() == null || b.getTitle().isBlank()) {
            throw new ValidationException("Kitob nomi kiritilmagan");
        }
        if (b.getAuthor() == null || b.getAuthor().isBlank()) {
            throw new ValidationException("Muallif kiritilmagan");
        }
        if (b.getTotalCopies() < 1) {
            throw new ValidationException("Nusxalar soni kamida 1 bo'lishi kerak");
        }
        int nextYear = LocalDate.now().getYear() + 1;
        if (b.getYear() < 0 || b.getYear() > nextYear) {
            throw new ValidationException("Yil noto'g'ri");
        }
    }

    // ---------------- A'zolar ----------------

    public synchronized List<Member> getMembers() throws SQLException {
        return members.findAll();
    }

    public synchronized Member addMember(Member m) throws SQLException, ValidationException {
        validateMember(m);
        m.setId(members.insert(m));
        return m;
    }

    public synchronized Member updateMember(Member m) throws SQLException, LibraryException {
        validateMember(m);
        members.findById(m.getId()).orElseThrow(() -> new NotFoundException("A'zo", m.getId()));
        members.update(m);
        return m;
    }

    public synchronized void deleteMember(int id) throws SQLException, LibraryException {
        Member m = members.findById(id).orElseThrow(() -> new NotFoundException("A'zo", id));
        if (loans.countActive("member_id", id) > 0) {
            throw new LibraryException(m.getFullName() + " hali kitoblarni qaytarmagan");
        }
        inTransaction(() -> {
            loans.deleteBy("member_id", id);
            members.delete(id);
            return null;
        });
    }

    private void validateMember(Member m) throws ValidationException {
        if (m == null || m.getFullName() == null || m.getFullName().isBlank()) {
            throw new ValidationException("Ism-familiya kiritilmagan");
        }
        String email = m.getEmail();
        if (email != null && !email.isBlank() && !email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            throw new ValidationException("Email noto'g'ri formatda");
        }
    }

    // ---------------- Berish / qaytarish ----------------

    public synchronized List<Loan> getLoans() throws SQLException {
        return loans.findAll();
    }

    public synchronized Loan issueBook(int bookId, int memberId, int days)
            throws SQLException, LibraryException {
        if (days < 1 || days > 90) {
            throw new ValidationException("Muddat 1 dan 90 kungacha bo'lishi kerak");
        }
        Book book = books.findById(bookId).orElseThrow(() -> new NotFoundException("Kitob", bookId));
        members.findById(memberId).orElseThrow(() -> new NotFoundException("A'zo", memberId));
        if (!book.isAvailable()) {
            throw new BookNotAvailableException(book.getTitle());
        }
        if (loans.hasActive(bookId, memberId)) {
            throw new LibraryException("Bu a'zo \"" + book.getTitle() + "\" kitobini allaqachon olgan");
        }
        LocalDate today = LocalDate.now();
        int loanId = inTransaction(() -> {
            int id = loans.insert(bookId, memberId, today, today.plusDays(days));
            books.changeAvailable(bookId, -1);
            return id;
        });
        return loans.findById(loanId).orElseThrow();
    }

    public synchronized Loan returnBook(int loanId) throws SQLException, LibraryException {
        Loan loan = loans.findById(loanId).orElseThrow(() -> new NotFoundException("Yozuv", loanId));
        if (loan.isReturned()) {
            throw new LibraryException("Bu kitob allaqachon qaytarilgan");
        }
        inTransaction(() -> {
            loans.markReturned(loanId, LocalDate.now());
            books.changeAvailable(loan.getBookId(), +1);
            return null;
        });
        return loans.findById(loanId).orElseThrow();
    }

    // ---------------- Tranzaksiya ----------------

    @FunctionalInterface
    private interface SqlAction<T> {
        T run() throws SQLException;
    }

    /** Bir nechta SQL amalini "hammasi yoki hech biri" tarzida bajaradi. */
    private <T> T inTransaction(SqlAction<T> action) throws SQLException {
        connection.setAutoCommit(false);
        try {
            T result = action.run();
            connection.commit();
            return result;
        } catch (SQLException e) {
            connection.rollback();
            throw e;
        } finally {
            connection.setAutoCommit(true);
        }
    }
}
