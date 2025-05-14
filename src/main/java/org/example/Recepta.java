package org.example;

public class Recepta {
    private int id;
    private int idWizyty;
    private String leki;
    private String dawkowanie;
    private String uwagi;

    public Recepta(int id, int idWizyty, String leki, String dawkowanie, String uwagi) {
        this.id = id;
        this.idWizyty = idWizyty;
        this.leki = leki;
        this.dawkowanie = dawkowanie;
        this.uwagi = uwagi;
    }

    // Gettery
    public int getId() { return id; }
    public int getIdWizyty() { return idWizyty; }
    public String getLeki() { return leki; }
    public String getDawkowanie() { return dawkowanie; }
    public String getUwagi() { return uwagi; }
}