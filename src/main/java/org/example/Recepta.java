package org.example;

public class Recepta {
    private int id;
    private int idWizyty;
    private String leki;
    private String dawkowanie;
    private String odplatnosc;
    private String uwagi;

    public Recepta(int id, int idWizyty, String leki, String dawkowanie, String odplatnosc, String uwagi) {
        this.id = id;
        this.idWizyty = idWizyty;
        this.leki = leki;
        this.dawkowanie = dawkowanie;
        this.odplatnosc = odplatnosc;
        this.uwagi = uwagi;
    }

    // Gettery
    public int getId() { return id; }
    public int getIdWizyty() { return idWizyty; }
    public String getLeki() { return leki; }
    public String getDawkowanie() { return dawkowanie; }
    public String getOdplatnosc() { return odplatnosc; }
    public String getUwagi() { return uwagi; }

    // Settery
    public void setLeki(String leki) { this.leki = leki; }
    public void setDawkowanie(String dawkowanie) { this.dawkowanie = dawkowanie; }
    public void setOdplatnosc(String odplatnosc) { this.odplatnosc = odplatnosc; }
    public void setUwagi(String uwagi) { this.uwagi = uwagi; }
}