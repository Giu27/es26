// Copyright (c) 2026 Giuseppe Caruso
package it.itisgferraris;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class DatiSpecie {
    public enum TipiRiproduzione {
        OVIPARO,
        VIVIPARO,
        OVOVIVIPARO,
        ASESSUATO
    }

    public enum Dieta {
        ERBIVORO,
        CARNIVORO,
        ONNIVORO,
        DETRITIVORO
    }

    private String nome;
    private boolean diurno;
    private boolean notturno;
    private boolean volante;
    private boolean terrestre;
    private boolean acquaDolce;
    private boolean acquaSalata;
    private double temperaturaMinima;
    private double temperaturaMassima;

    private double ciboRichiesto;
    private double acquaRichiesta;
    private double velocitaBase;
    private double energiaMassima;
    private double consumoEnergiaBase;
    private double efficienzaAssimilazione;

    // Sensi e movimento (distanze in celle)
    private int raggioVisivo = 5;
    private int raggioInterazione = 1;
    private double fattoreVisivoFuoriTurno = 0.5; // frazione del raggio visivo mantenuta fuori dal proprio turno (giorno/notte)

    private int figliMedi;
    private double probabilitaRiproduzione;
    private double probabilitaFemmina; // Probabilità che nasca una femmina
    private int etaMaturita;
    private int etaMassima;
    

    private TipiRiproduzione tipoRiproduzione;
    private Dieta dieta;
    
    private Map<String, Double> predeCacciate = new HashMap<>(); // Mappa "nomeSpeciePreda" -> peso/preferenza di caccia (es. 0.0 - 1.0)

    public DatiSpecie() {}

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public boolean isDiurno() {
        return diurno;
    }

    public void setDiurno(boolean diurno) {
        this.diurno = diurno;
    }

    public boolean isNotturno() {
        return notturno;
    }

    public void setNotturno(boolean notturno) {
        this.notturno = notturno;
    }

    public boolean isVolante() {
        return volante;
    }

    public void setVolante(boolean volante) {
        this.volante = volante;
    }

    public boolean isTerrestre() {
        return terrestre;
    }

    public void setTerrestre(boolean terrestre) {
        this.terrestre = terrestre;
    }

    public boolean isAcquaDolce() {
        return acquaDolce;
    }

    public void setAcquaDolce(boolean acquaDolce) {
        this.acquaDolce = acquaDolce;
    }

    public boolean isAcquaSalata() {
        return acquaSalata;
    }

    public void setAcquaSalata(boolean acquaSalata) {
        this.acquaSalata = acquaSalata;
    }

    public double getTemperaturaMinima() {
        return temperaturaMinima;
    }

    public void setTemperaturaMinima(double temperaturaMinima) {
        this.temperaturaMinima = temperaturaMinima;
    }

    public double getTemperaturaMassima() {
        return temperaturaMassima;
    }

    public void setTemperaturaMassima(double temperaturaMassima) {
        this.temperaturaMassima = temperaturaMassima;
    }

    public double getCiboRichiesto() {
        return ciboRichiesto;
    }

    public void setCiboRichiesto(double ciboRichiesto) {
        if (ciboRichiesto < 0) {
            throw new IllegalArgumentException("Il cibo richiesto non può essere negativo.");
        }
        this.ciboRichiesto = ciboRichiesto;
    }

    public double getAcquaRichiesta() {
        return acquaRichiesta;
    }

    public void setAcquaRichiesta(double acquaRichiesta) {
        if (acquaRichiesta < 0) {
            throw new IllegalArgumentException("L'acqua richiesta non può essere negativa.");
        }
        this.acquaRichiesta = acquaRichiesta;
    }

    public double getVelocitaBase() {
        return velocitaBase;
    }

    public void setVelocitaBase(double velocitaBase) {
        if (velocitaBase < 0) {
            throw new IllegalArgumentException("La velocità base non può essere negativa.");
        }
        this.velocitaBase = velocitaBase;
    }

    public double getEnergiaMassima() {
        return energiaMassima;
    }

    public void setEnergiaMassima(double energiaMassima) {
        if (energiaMassima < 0) {
            throw new IllegalArgumentException("L'energia massima non può essere negativa.");
        }
        this.energiaMassima = energiaMassima;
    }

    public double getConsumoEnergiaBase() {
        return consumoEnergiaBase;
    }

    public void setConsumoEnergiaBase(double consumoEnergiaBase) {
        if (consumoEnergiaBase < 0) {
            throw new IllegalArgumentException("Il consumo energetico base non può essere negativo.");
        }
        this.consumoEnergiaBase = consumoEnergiaBase;
    }

    public double getEfficienzaAssimilazione() {
        return efficienzaAssimilazione;
    }

    public void setEfficienzaAssimilazione(double efficienzaAssimilazione) {
        if (efficienzaAssimilazione < 0) {
            throw new IllegalArgumentException("L'efficienza di assimilazione non può essere negativa.");
        }
        this.efficienzaAssimilazione = efficienzaAssimilazione;
    }

    public int getFigliMedi() {
        return figliMedi;
    }

    public void setFigliMedi(int figliMedi) {
        if (figliMedi < 0) {
            throw new IllegalArgumentException("Il numero medio di figli non può essere negativo.");
        }
        this.figliMedi = figliMedi;
    }

    public double getProbabilitaRiproduzione() {
        return probabilitaRiproduzione;
    }

    public void setProbabilitaRiproduzione(double probabilitaRiproduzione) {
        if (probabilitaRiproduzione < 0 || probabilitaRiproduzione > 1) {
            throw new IllegalArgumentException("La probabilità di riproduzione deve essere tra 0 e 1.");
        }
        this.probabilitaRiproduzione = probabilitaRiproduzione;
    }

    public double getProbabilitaFemmina() {
        return probabilitaFemmina;
    }

    public void setProbabilitaFemmina(double probabilitaFemmina) {
        if (probabilitaFemmina < 0 || probabilitaFemmina > 1) {
            throw new IllegalArgumentException("La probabilità nasca una femmina deve essere tra 0 e 1.");
        }
        this.probabilitaFemmina = probabilitaFemmina;
    }

    public int getEtaMaturita() {
        return etaMaturita;
    }

    public void setEtaMaturita(int etaMaturita) {
        if (etaMaturita < 0) {
            throw new IllegalArgumentException("L'età di maturità non può essere negativa.");
        }
        this.etaMaturita = etaMaturita;
    }

    public int getEtaMassima() {
        return etaMassima;
    }

    public void setEtaMassima(int etaMassima) {
        if (etaMassima < 0) {
            throw new IllegalArgumentException("L'età massima non può essere negativa.");
        }
        this.etaMassima = etaMassima;
    }

    public int getRaggioVisivo() {
        return raggioVisivo;
    }

    public void setRaggioVisivo(int raggioVisivo) {
        if (raggioVisivo < 0) {
            throw new IllegalArgumentException("Il raggio visivo non può essere negativo.");
        }
        this.raggioVisivo = raggioVisivo;
    }

    public int getRaggioInterazione() {
        return raggioInterazione;
    }

    public void setRaggioInterazione(int raggioInterazione) {
        if (raggioInterazione < 0) {
            throw new IllegalArgumentException("Il raggio di interazione non può essere negativo.");
        }
        this.raggioInterazione = raggioInterazione;
    }

    public double getFattoreVisivoFuoriTurno() {
        return fattoreVisivoFuoriTurno;
    }

    public void setFattoreVisivoFuoriTurno(double fattoreVisivoFuoriTurno) {
        if (fattoreVisivoFuoriTurno < 0 || fattoreVisivoFuoriTurno > 1) {
            throw new IllegalArgumentException("La visibilità fuori turno deve essere tra 0 e 1.");
        }
        this.fattoreVisivoFuoriTurno = fattoreVisivoFuoriTurno;
    }

    /**
     * Raggio visivo effettivo in base al momento della giornata.
     * Se la specie è attiva sia di giorno sia di notte (o in nessuno dei due casi)
     * il raggio non cambia; altrimenti, fuori dal proprio turno, viene ridotto
     * del fattore indicato.
     */
    public double getRaggioVisivoEffettivo(boolean giorno) {
        if (diurno == notturno) {
            return raggioVisivo;
        }
        boolean inTurno = giorno ? diurno : notturno;
        return inTurno ? raggioVisivo : raggioVisivo * fattoreVisivoFuoriTurno;
    }

    public TipiRiproduzione getTipoRiproduzione() {
        return tipoRiproduzione;
    }

    public void setTipoRiproduzione(TipiRiproduzione tipoRiproduzione) {
        this.tipoRiproduzione = tipoRiproduzione;
    }

    public Dieta getDieta() {
        return dieta;
    }

    public void setDieta(Dieta dieta) {
        this.dieta = dieta;
    }

    public Map<String, Double> getPredeCacciate() {
        return Collections.unmodifiableMap(predeCacciate);
    }

    public void setPredeCacciate(Map<String, Double> predeCacciate) {
        this.predeCacciate.clear();
        if (predeCacciate != null) {
            for (Map.Entry<String, Double> entry : predeCacciate.entrySet()) {
                aggiungiPreda(entry.getKey(), entry.getValue());
            }
        }
    }

    public void aggiungiPreda(String nomeSpeciePreda, double preferenza) {
        Objects.requireNonNull(nomeSpeciePreda, "Il nome della specie preda non può essere null.");
        if (preferenza < 0) {
            throw new IllegalArgumentException("La preferenza di caccia non può essere negativa.");
        }
        this.predeCacciate.put(nomeSpeciePreda, preferenza);
    }

    public void rimuoviPreda(String nomeSpeciePreda) {
        this.predeCacciate.remove(nomeSpeciePreda);
    }

    public boolean puoCacciare(String nomeSpeciePreda) {
        return (dieta == Dieta.CARNIVORO || dieta == Dieta.ONNIVORO) && predeCacciate.containsKey(nomeSpeciePreda);
    }
}