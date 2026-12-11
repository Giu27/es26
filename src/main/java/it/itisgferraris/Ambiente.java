package it.itisgferraris;

import java.util.ArrayList;

public class Ambiente implements Tickable {
    private DatiAmbiente datiAmbiente;
    private Cella[][] mappa;
    private ArrayList<Animale> animali;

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
    
    @Override
    public void tick() {
        for (Cella[] riga : mappa)  {
            for (Cella c : riga) {
                c.tick();
            }
        }
        
        for (Animale animale : animali) {
            animale.tick();
        }
    }
}