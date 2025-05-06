package org.example;

import java.time.LocalDateTime;

public class Wizyta {
    private int id;
    private int idPacjenta;
    private int idLekarza;
    private LocalDateTime dataWizyty;
    private String pacjentImieNazwisko;
    private String notatki;

    // Konstruktor
    public Wizyta(int id, int idPacjenta, int idLekarza, LocalDateTime dataWizyty) {
        this.id = id;
        this.idPacjenta = idPacjenta;
        this.idLekarza = idLekarza;
        this.dataWizyty = dataWizyty;
    }

    // Gettery i settery
    public int getId() { return id; }
    public int getIdPacjenta() { return idPacjenta; }
    public int getIdLekarza() { return idLekarza; }
    public LocalDateTime getDataWizyty() { return dataWizyty; }
    public String getPacjentImieNazwisko() { return pacjentImieNazwisko; }
    public void setPacjentImieNazwisko(String pacjentImieNazwisko) { this.pacjentImieNazwisko = pacjentImieNazwisko; }
    public String getNotatki() { return notatki; }
    public void setNotatki(String notatki) { this.notatki = notatki; }
    public int getIdWizyty() {
        return id;
    }

}