package it.itisgferraris;

import java.util.ArrayList;

public class Ambiente implements Tickable {
    private DatiAmbiente datiAmbiente;
    private Cella[][] celle;
    private ArrayList<Animale> animali;

    public Ambiente() {
        animali = new ArrayList<>();
    }

    public DatiAmbiente getDatiAmbiente() {
        return datiAmbiente;
    }

    public void setDatiAmbiente(DatiAmbiente datiAmbiente) {
        this.datiAmbiente = datiAmbiente;
    }

    public Cella[][] getCelle() {
        return celle;
    }

    public void setCelle(Cella[][] celle) {
        this.celle = celle;
    }

    public void generaMappa() {
        celle = new Cella[datiAmbiente.getAltezza()][datiAmbiente.getLarghezza()];
        //TODO GENERARE
    }

    @Override
    public void tick() {
        for (Cella[] colonna : celle)  {
            for (Cella c : colonna) {
                c.tick();
            }
        }
        
        for (Animale animale : animali) {
            animale.tick();
        }
    }
}