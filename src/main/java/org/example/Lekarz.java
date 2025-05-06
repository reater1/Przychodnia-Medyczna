package org.example;

public class Lekarz {
    private int idLekarza;
    private int idUzytkownika;
    private String imie;
    private String nazwisko;
    private String specjalizacja;

    // Konstruktor z imieniem i nazwiskiem (np. do wyświetlania w GUI)
    public Lekarz(int idLekarza, String imie, String nazwisko, String specjalizacja) {
        this.idLekarza = idLekarza;
        this.imie = imie;
        this.nazwisko = nazwisko;
        this.specjalizacja = specjalizacja;
    }

    // Konstruktor do dodawania lekarza
    public Lekarz(int idUzytkownika, String specjalizacja) {
        this.idUzytkownika = idUzytkownika;
        this.specjalizacja = specjalizacja;
    }

    public int getIdLekarza() {
        return idLekarza;
    }

    public int getIdUzytkownika() {
        return idUzytkownika;
    }

    public String getImie() {
        return imie;
    }

    public String getNazwisko() {
        return nazwisko;
    }

    public String getSpecjalizacja() {
        return specjalizacja;
    }

    public int getId() {
        return idLekarza;
    }

    @Override
    public String toString() {
        return imie + " " + nazwisko + " (" + specjalizacja + ")";
    }
}
