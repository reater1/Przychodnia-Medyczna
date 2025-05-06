package org.example;

public class Skierowanie {
    private int id;
    private int idWizyty;
    private String rozpoznanie;
    private String opis;

    public Skierowanie(int id, int idWizyty, String rozpoznanie, String opis) {
        this.id = id;
        this.idWizyty = idWizyty;
        this.rozpoznanie = rozpoznanie;
        this.opis = opis;
    }

    // Gettery
    public int getId() { return id; }
    public int getIdWizyty() { return idWizyty; }
    public String getRozpoznanie() { return rozpoznanie; }
    public String getOpis() { return opis; }
}