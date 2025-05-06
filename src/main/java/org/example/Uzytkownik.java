package org.example;

public class Uzytkownik {
    private int id;
    private String imie;
    private String nazwisko;
    private String email;
    private String haslo;
    private String rola;

    // Konstruktor z ID (np. do SELECTów)
    public Uzytkownik(int id, String imie, String nazwisko, String email, String haslo, String rola) {
        this.id = id;
        this.imie = imie;
        this.nazwisko = nazwisko;
        this.email = email;
        this.haslo = haslo;
        this.rola = rola;
    }

    // Konstruktor bez ID (np. do INSERTów)
    public Uzytkownik(String imie, String nazwisko, String email, String haslo, String rola) {
        this.imie = imie;
        this.nazwisko = nazwisko;
        this.email = email;
        this.haslo = haslo;
        this.rola = rola;
    }

    // Gettery i settery
    public int getId() {
        return id;
    }

    public int getIdUzytkownika() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getImie() {
        return imie;
    }

    public void setImie(String imie) {
        this.imie = imie;
    }

    public String getNazwisko() {
        return nazwisko;
    }

    public void setNazwisko(String nazwisko) {
        this.nazwisko = nazwisko;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getHaslo() {
        return haslo;
    }

    public void setHaslo(String haslo) {
        this.haslo = haslo;
    }

    public String getRola() {
        return rola;
    }

    public void setRola(String rola) {
        this.rola = rola;
    }
}
