// Copyright (c) 2026 Giuseppe Caruso
package it.itisgferraris;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Random;

import it.itisgferraris.Cella.TipoCella;

public class Ambiente implements Tickable {
    private DatiAmbiente datiAmbiente;
    private Cella[][] mappa;
    private ArrayList<Animale> animali;
    private final ArrayList<Animale> nati = new ArrayList<>(); // Aggiunti a fine tick per non sfalsare la simulazione

    private long tickCorrente;
    private boolean giorno;
    private double temperatura;

    public Ambiente() {
        animali = new ArrayList<>();
    }

    public DatiAmbiente getDatiAmbiente() {
        return datiAmbiente;
    }

    public void setDatiAmbiente(DatiAmbiente datiAmbiente) {
        this.datiAmbiente = datiAmbiente;
        this.datiAmbiente.resetRNG();
    }

    public Cella[][] getMappa() {
        return mappa;
    }

    public void setMappa(Cella[][] mappa) {
        this.mappa = mappa;
    }

    public List<Animale> getAnimali() {
        return Collections.unmodifiableList(animali);
    }

    private void aggiungiAnimale(Animale a) {
        animali.add(a);
        mappa[a.getY()][a.getX()].aggiungiAnimale(a);
    }

    public void aggiungiNato(Animale a) {
        nati.add(a);
    }

    public void spostaAnimale(Animale a, int x, int y) { // Metodo centralizzato per evitare problemi di sincronizzazione
        mappa[a.getY()][a.getX()].rimuoviAnimale(a);
        a.setPosizione(x, y);
        mappa[y][x].aggiungiAnimale(a);
    }

    public boolean puoAbitare(DatiSpecie specie, TipoCella tipo) {
        if (specie.isVolante() && datiAmbiente.isSpazioAereo()) {
            return true;
        }
        switch (tipo) {
            case TERRA:
                return specie.isTerrestre();
            case ACQUA_DOLCE:
                return specie.isAcquaDolce();
            case ACQUA_SALATA:
                return specie.isAcquaSalata();
            default:
                return false;
        }
    }

    public boolean getGiorno() {
        return giorno;
    }

    public double getTemperatura() {
        return temperatura;
    }

    private void aggiornaClima() {
        int tickPerGiorno = datiAmbiente.getTickPerGiorno();
        int giorniPerAnno = datiAmbiente.getGiorniPerAnno();
        double frazioneDiurna = datiAmbiente.getPercentualeOreDiurne() / 100.0;

        double frazioneGiorno = (double) (tickCorrente % tickPerGiorno) / tickPerGiorno;
        long giornoCorrente = tickCorrente / tickPerGiorno;
        double frazioneAnno = (double) (giornoCorrente % giorniPerAnno) / giorniPerAnno;

        // Il giorno occupa la prima parte del ciclo, la notte il resto
        giorno = frazioneGiorno < frazioneDiurna;

        // Oscillazione giornaliera: massimo a metà della fase diurna.
        // Oscillazione stagionale: minimo a inizio anno, massimo a metà anno.
        // Il range totale coincide con getTemperaturaMinima/MassimaAmbiente() di DatiAmbiente.
        temperatura = datiAmbiente.getTemperaturaMedia() + datiAmbiente.getEscursioneGiornaliera() * Math.cos(2 * Math.PI * (frazioneGiorno - frazioneDiurna / 2)) - datiAmbiente.getEscursioneStagionale() * Math.cos(2 * Math.PI * frazioneAnno);
    }

    private void fineTick() {
        ArrayList<Animale> vivi = new ArrayList<>(animali.size());
        for (Animale a : animali) {
            if (a.isVivo()) {
                vivi.add(a);
            } else {
                mappa[a.getY()][a.getX()].rimuoviAnimale(a);
            }
        }
        animali = vivi;

        for (Animale n : nati) {
            aggiungiAnimale(n);
        }
        nati.clear();
    }
    
    @Override
    public void tick() {
        aggiornaClima();

        for (Cella[] riga : mappa)  {
            for (Cella c : riga) {
                c.tick();
            }
        }
        
        Collections.shuffle(animali, datiAmbiente.getRNG()); // Così non partono per primi sempre gli stessi animali
        for (Animale animale : animali) {
            if (animale.isVivo()) {
               animale.tick(); 
            } 
        }

        fineTick();
        tickCorrente++;
    }

    private int[] posizioneCasuale(DatiSpecie specie) {
        Random rng = datiAmbiente.getRNG();
        int altezza = mappa.length;
        int larghezza = mappa[0].length;

        // Tentativi casuali
        for (int t = 0; t < 200; t++) {
            int x = rng.nextInt(larghezza);
            int y = rng.nextInt(altezza);
            if (puoAbitare(specie, mappa[y][x].getTipo())) {
                return new int[]{y, x};
            }
        }

        // Fallback
        List<int[]> compatibili = new ArrayList<>();
        for (int y = 0; y < altezza; y++) {
            for (int x = 0; x < larghezza; x++) {
                if (puoAbitare(specie, mappa[y][x].getTipo())) {
                    compatibili.add(new int[]{y, x});
                }
            }
        }
        return compatibili.isEmpty() ? null : compatibili.get(rng.nextInt(compatibili.size()));
    }

    public void init(Map<String, DatiSpecie> specie) {
        tickCorrente = 0;
        giorno = true;
        temperatura = 0;
        animali = new ArrayList<>();
        nati.clear();

        aggiornaClima();
        
        for (Map.Entry<String, Integer> voce : datiAmbiente.getPopolazioniIniziali().entrySet()) {
            DatiSpecie s = specie.get(voce.getKey());
            if (s == null) {
                throw new IllegalStateException("Specie sconosciuta nelle popolazioni iniziali: " + voce.getKey());
            }
            for (int i = 0; i < voce.getValue(); i++) {
                int[] pos = posizioneCasuale(s);
                if (pos == null) {
                    throw new IllegalStateException("Nessuna cella compatibile con la specie " + s.getNome());
                }
                aggiungiAnimale(new Animale(this, s, pos[0], pos[1]));
            }
        }
    }
}