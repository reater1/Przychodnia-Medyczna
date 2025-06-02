package org.example;

public class Pacjent {
    private int id;
    private String imie;
    private String nazwisko;
    private String pesel;
    private String dataUrodzenia;
    private String adres;
    private String telefon;

    // Konstruktor
    public Pacjent(int id, String imie, String nazwisko, String pesel, String dataUrodzenia, String adres, String telefon) {
        this.id = id;
        this.imie = imie;
        this.nazwisko = nazwisko;
        this.pesel = pesel;
        this.dataUrodzenia = dataUrodzenia;
        this.adres = adres;
        this.telefon = telefon;
    }

    // Gettery i settery
    public int getId() {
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

    public String getPesel() {
        return pesel;
    }

    public void setPesel(String pesel) {
        this.pesel = pesel;
    }

    public String getDataUrodzenia() {
        return dataUrodzenia;
    }

    public void setDataUrodzenia(String dataUrodzenia) {
        this.dataUrodzenia = dataUrodzenia;
    }

    public String getAdres() {
        return adres;
    }

    public void setAdres(String adres) {
        this.adres = adres;
    }

    public String getTelefon() {
        return telefon;
    }

    public void setTelefon(String telefon) {
        this.telefon = telefon;
    }
    // Potrzebne do testów
    public int getIdPacjenta() {
        return id;
    }

    // Konstruktor bez ID (do INSERT)
    public Pacjent(String imie, String nazwisko, String pesel, java.sql.Date dataUrodzenia, String adres, String telefon) {
        this.imie = imie;
        this.nazwisko = nazwisko;
        this.pesel = pesel;
        this.dataUrodzenia = dataUrodzenia.toString();
        this.adres = adres;
        this.telefon = telefon;
    }

    // Domyślny konstruktor dla testów
    public Pacjent() {
        this.imie = "";
        this.nazwisko = "";
        this.pesel = "";
        this.dataUrodzenia = "";
        this.adres = "";
        this.telefon = "";
    }
}
