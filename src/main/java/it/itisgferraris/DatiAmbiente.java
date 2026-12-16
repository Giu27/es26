// Copyright (c) 2026 Giuseppe Caruso
package it.itisgferraris;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

public class DatiAmbiente {
    private int larghezza = 100;
    private int altezza = 100;
    private int seed = 0;
    private Random RNG = new Random(seed);

    private double percentualeTerra = 70.0;
    private double percentualeAcquaDolce = 20.0;
    private double percentualeAcquaSalata = 10.0;
    private boolean spazioAereo = true;
    private double forzaBordo = 6;
    private int distanzaLaghiDaMare = 3;

    private double temperaturaMedia = 15.0;
    private double escursioneGiornaliera = 5.0;   // +/- °C tra giorno e notte
    private double escursioneStagionale = 10.0;   // +/- °C tra le stagioni
    private int tickPerGiorno = 24;
    private int giorniPerAnno = 365;
    private double percentualeOreDiurne = 50.0;

    private double ciboInizialePerCella = 50.0;
    private double ciboMassimoPerCella = 100.0;
    private double rigenerazioneCiboPerCella = 1.0;      // per cella, per tick
    private double acquaInizialePerCella = 50.0;
    private double acquaMassimaPerCella = 100.0;
    private double rigenerazioneAcquaPerCella = 1.0;      // per cella, per tick

    // Popolazioni iniziali (nome specie -> numero individui)
    private Map<String, Integer> popolazioniIniziali = new HashMap<>();

    // Valori derivati
    public double getTemperaturaMinimaAmbiente() {
        return temperaturaMedia - escursioneGiornaliera - escursioneStagionale;
    }

    public double getTemperaturaMassimaAmbiente() {
        return temperaturaMedia + escursioneGiornaliera + escursioneStagionale;
    }

    public int getLarghezza() { 
        return larghezza; 
    }
    public void setLarghezza(int larghezza) { 
        this.larghezza = larghezza; 
    }

    public int getAltezza() { 
        return altezza; 
    }

    public void setAltezza(int altezza) {
        this.altezza = altezza; 
    }

    public int getSeed() { 
        return seed; 
    }

    public void setSeed(int seed) { 
        this.seed = seed; 
        resetRNG();;
    }

    public void resetRNG() {
        RNG = new Random(seed);
    }

    public Random getRNG() {
        return RNG;
    }

    public double getPercentualeTerra() { 
        return percentualeTerra; 
    }

    public void setPercentualeTerra(double v) { 
        this.percentualeTerra = v; 
    }

    public double getPercentualeAcquaDolce() { 
        return percentualeAcquaDolce; 
    }
    public void setPercentualeAcquaDolce(double v) { 
        this.percentualeAcquaDolce = v; 
    }

    public double getPercentualeAcquaSalata() { 
        return percentualeAcquaSalata; 
    }

    public void setPercentualeAcquaSalata(double v) { 
        this.percentualeAcquaSalata = v; 
    }

    public boolean isSpazioAereo() { 
        return spazioAereo;
    }

    public void setSpazioAereo(boolean spazioAereo) { 
        this.spazioAereo = spazioAereo; 
    }

    public double getForzaBordo() {
        return forzaBordo;
    }

    public void setForzaBordo(double forzaBordo) {
        this.forzaBordo = forzaBordo;
    }

    public int getDistanzaLaghiMare() {
        return distanzaLaghiDaMare;
    }

    public void setDistanzaLaghiMare(int distanzaLaghiDaMare) {
        this.distanzaLaghiDaMare = distanzaLaghiDaMare;
    }

    public double getTemperaturaMedia() { 
        return temperaturaMedia; 
    }

    public void setTemperaturaMedia(double v) { 
        this.temperaturaMedia = v; 
    }

    public double getEscursioneGiornaliera() { 
        return escursioneGiornaliera; 
    }

    public void setEscursioneGiornaliera(double v) { 
        this.escursioneGiornaliera = v; 
    }

    public double getEscursioneStagionale() { 
        return escursioneStagionale; 
    }
    public void setEscursioneStagionale(double v) { 
        this.escursioneStagionale = v; 
    }

    public int getTickPerGiorno() { 
        return tickPerGiorno; 
    }
    public void setTickPerGiorno(int v) { 
        this.tickPerGiorno = v; 
    }

    public int getGiorniPerAnno() { 
        return giorniPerAnno; 
    }
    public void setGiorniPerAnno(int v) { 
        this.giorniPerAnno = v; 
    }

    public double getPercentualeOreDiurne() { 
        return percentualeOreDiurne; 
    }

    public void setPercentualeOreDiurne(double v) { 
        this.percentualeOreDiurne = v; 
    }

    public double getCiboInizialePerCella() { 
        return ciboInizialePerCella; 
    }

    public void setCiboInizialePerCella(double v) { 
        this.ciboInizialePerCella = v; 
    }

    public double getCiboMassimoPerCella() { 
        return ciboMassimoPerCella; 
    }

    public void setCiboMassimoPerCella(double v) { 
        this.ciboMassimoPerCella = v; 
    }

    public double getRigenerazioneCiboPerCella() { 
        return rigenerazioneCiboPerCella; 
    }

    public void setRigenerazioneCiboPerCella(double v) { 
        this.rigenerazioneCiboPerCella = v; 
    }

    public double getAcquaInizialePerCella() { 
        return acquaInizialePerCella; 
    }

    public void setAcquaInizialePerCella(double v) { 
        this.acquaInizialePerCella = v; 
    }

    public double getAcquaMassimaPerCella() { 
        return acquaMassimaPerCella; 
    }

    public void setAcquaMassimaPerCella(double v) { 
        this.acquaMassimaPerCella = v; 
    }

    public double getRigenerazioneAcquaPerCella() { 
        return rigenerazioneAcquaPerCella; 
    }

    public void setRigenerazioneAcquaPerCella(double v) { 
        this.rigenerazioneAcquaPerCella = v; 
    }

    public Map<String, Integer> getPopolazioniIniziali() { 
        return popolazioniIniziali; 
    }

    public void setPopolazioniIniziali(Map<String, Integer> popolazioniIniziali) {
        this.popolazioniIniziali = popolazioniIniziali;
    }
}