package org.example;

import java.time.LocalDate;
import java.time.LocalTime;

public class Harmonogram {
    private int idHarmonogramu;
    private int idLekarza;
    private LocalDate data;
    private LocalTime godzinaStart;
    private LocalTime godzinaKoniec;

    public Harmonogram(int idHarmonogramu, int idLekarza, LocalDate data, LocalTime godzinaStart, LocalTime godzinaKoniec) {
        this.idHarmonogramu = idHarmonogramu;
        this.idLekarza = idLekarza;
        this.data = data;
        this.godzinaStart = godzinaStart;
        this.godzinaKoniec = godzinaKoniec;
    }

    // Gettery
    public int getIdHarmonogramu() { return idHarmonogramu; }
    public int getIdLekarza() { return idLekarza; }
    public LocalDate getData() { return data; }
    public LocalTime getGodzinaStart() { return godzinaStart; }
    public LocalTime getGodzinaKoniec() { return godzinaKoniec; }
}