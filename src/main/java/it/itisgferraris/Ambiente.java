package it.itisgferraris;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Ambiente implements Tickable {
    private DatiAmbiente datiAmbiente;
    private Cella[][] mappa;
    private ArrayList<Animale> animali;
    private final ArrayList<Animale> nati = new ArrayList<>(); //Aggiunti a fine tick per non sfalsare la simulazione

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
        init();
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

    private void init() {
        tickCorrente = 0;
        giorno = true;
        temperatura = 0;
        animali = new ArrayList<>();
        nati.clear();

        aggiornaClima();
    }
}