package uz.inha.library.common.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.LinkedHashMap;

/** Bosh sahifadagi statistika (serverda SQL bilan hisoblanadi). */
public class Stats implements Serializable {
    private static final long serialVersionUID = 2L;

    private final int titles;
    private final int totalCopies;
    private final int availableCopies;
    private final int activeLoans;
    private final int overdueLoans;
    private final int members;
    private final LinkedHashMap<String, Integer> topBooks; // kitob nomi -> necha marta olingan
    private final LinkedHashMap<String, Integer> genres;   // janr -> kitoblar soni
    private final LinkedHashMap<LocalDate, Integer> lastWeek; // kun -> berilgan kitoblar

    public Stats(int titles, int totalCopies, int availableCopies, int activeLoans,
                 int overdueLoans, int members, LinkedHashMap<String, Integer> topBooks,
                 LinkedHashMap<String, Integer> genres, LinkedHashMap<LocalDate, Integer> lastWeek) {
        this.titles = titles;
        this.totalCopies = totalCopies;
        this.availableCopies = availableCopies;
        this.activeLoans = activeLoans;
        this.overdueLoans = overdueLoans;
        this.members = members;
        this.topBooks = topBooks;
        this.genres = genres;
        this.lastWeek = lastWeek;
    }

    public int getTitles() { return titles; }
    public int getTotalCopies() { return totalCopies; }
    public int getAvailableCopies() { return availableCopies; }
    public int getActiveLoans() { return activeLoans; }
    public int getOverdueLoans() { return overdueLoans; }
    public int getMembers() { return members; }
    public LinkedHashMap<String, Integer> getTopBooks() { return topBooks; }
    public LinkedHashMap<String, Integer> getGenres() { return genres; }
    public LinkedHashMap<LocalDate, Integer> getLastWeek() { return lastWeek; }
}
