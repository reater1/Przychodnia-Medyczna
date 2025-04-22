package org.example;

public class Lekarz {
    private int id;
    private String imie;
    private String nazwisko;
    private String specjalizacja;

    public Lekarz(int id, String imie, String nazwisko, String specjalizacja) {
        this.id = id;
        this.imie = imie;
        this.nazwisko = nazwisko;
        this.specjalizacja = specjalizacja;
    }

    // Gettery i settery
    public int getId() { return id; }
    public String getImie() { return imie; }
    public String getNazwisko() { return nazwisko; }
    public String getSpecjalizacja() { return specjalizacja; }

    @Override
    public String toString() {
        return "Dr " + imie + " " + nazwisko + " (" + specjalizacja + ")";
    }
}