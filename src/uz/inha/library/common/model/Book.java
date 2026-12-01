package uz.inha.library.common.model;

import java.io.Serializable;

/**
 * Kitob. Obyekt Builder pattern orqali yaratiladi:
 *   Book b = new Book.Builder().title("Java").author("Deitel").copies(3).build();
 */
public class Book implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private String title;
    private String author;
    private String isbn;
    private String genre;
    private int year;
    private int totalCopies;
    private int availableCopies;

    private Book(Builder b) {
        this.id = b.id;
        this.title = b.title;
        this.author = b.author;
        this.isbn = b.isbn;
        this.genre = b.genre;
        this.year = b.year;
        this.totalCopies = b.totalCopies;
        this.availableCopies = b.availableCopies;
    }

    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public String getIsbn() { return isbn; }
    public String getGenre() { return genre; }
    public int getYear() { return year; }
    public int getTotalCopies() { return totalCopies; }
    public int getAvailableCopies() { return availableCopies; }
    public boolean isAvailable() { return availableCopies > 0; }

    public void setId(int id) { this.id = id; }
    public void setTitle(String title) { this.title = title; }
    public void setAuthor(String author) { this.author = author; }
    public void setIsbn(String isbn) { this.isbn = isbn; }
    public void setGenre(String genre) { this.genre = genre; }
    public void setYear(int year) { this.year = year; }
    public void setTotalCopies(int totalCopies) { this.totalCopies = totalCopies; }
    public void setAvailableCopies(int availableCopies) { this.availableCopies = availableCopies; }

    @Override
    public String toString() { return title + " — " + author; }

    /** Builder pattern: ko'p maydonli obyektni qulay yaratish. */
    public static class Builder {
        private int id;
        private String title = "";
        private String author = "";
        private String isbn = "";
        private String genre = "";
        private int year;
        private int totalCopies = 1;
        private int availableCopies = -1; // -1 = totalCopies bilan bir xil

        public Builder id(int id) { this.id = id; return this; }
        public Builder title(String title) { this.title = title; return this; }
        public Builder author(String author) { this.author = author; return this; }
        public Builder isbn(String isbn) { this.isbn = isbn; return this; }
        public Builder genre(String genre) { this.genre = genre; return this; }
        public Builder year(int year) { this.year = year; return this; }
        public Builder copies(int totalCopies) { this.totalCopies = totalCopies; return this; }
        public Builder available(int availableCopies) { this.availableCopies = availableCopies; return this; }

        public Book build() {
            if (title == null || title.isBlank()) {
                throw new IllegalStateException("Kitob nomi bo'sh bo'lishi mumkin emas");
            }
            if (totalCopies < 0) {
                throw new IllegalStateException("Nusxalar soni manfiy bo'lishi mumkin emas");
            }
            if (availableCopies < 0) {
                availableCopies = totalCopies;
            }
            return new Book(this);
        }
    }
}
