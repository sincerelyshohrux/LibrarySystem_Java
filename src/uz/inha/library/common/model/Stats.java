package uz.inha.library.common.model;

import java.io.Serializable;
import java.util.LinkedHashMap;

/** Bosh sahifadagi statistika (serverda SQL bilan hisoblanadi). */
public class Stats implements Serializable {
    private static final long serialVersionUID = 1L;

    private final int titles;
    private final int totalCopies;
    private final int availableCopies;
    private final int activeLoans;
    private final int overdueLoans;
    private final int members;
    private final LinkedHashMap<String, Integer> topBooks; // kitob nomi -> necha marta olingan

    public Stats(int titles, int totalCopies, int availableCopies, int activeLoans,
                 int overdueLoans, int members, LinkedHashMap<String, Integer> topBooks) {
        this.titles = titles;
        this.totalCopies = totalCopies;
        this.availableCopies = availableCopies;
        this.activeLoans = activeLoans;
        this.overdueLoans = overdueLoans;
        this.members = members;
        this.topBooks = topBooks;
    }

    public int getTitles() { return titles; }
    public int getTotalCopies() { return totalCopies; }
    public int getAvailableCopies() { return availableCopies; }
    public int getActiveLoans() { return activeLoans; }
    public int getOverdueLoans() { return overdueLoans; }
    public int getMembers() { return members; }
    public LinkedHashMap<String, Integer> getTopBooks() { return topBooks; }
}
