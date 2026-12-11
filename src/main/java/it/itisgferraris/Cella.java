package it.itisgferraris;

import java.util.ArrayList;
import java.util.List;
import java.util.Collections;

public class Cella implements Tickable{
    public enum TipoCella {
        TERRA,
        ACQUA_DOLCE,
        ACQUA_SALATA
    }

    private final TipoCella tipo;
    private final DatiAmbiente datiAmbiente;
    private double cibo;
    private double acqua; //Se consumabile
    private double detrito;
    private final List<Animale> animali = new ArrayList<>();

    public Cella(TipoCella tipo, DatiAmbiente datiAmbiente) {
        this.tipo = tipo;
        this.datiAmbiente = datiAmbiente;
        this.cibo = datiAmbiente.getCiboInizialePerCella();
        this.acqua = (tipo != TipoCella.ACQUA_SALATA) ? datiAmbiente.getAcquaInizialePerCella() : 0;
        this.detrito = 0;
    }

    public TipoCella getTipo() {
        return tipo;
    }

    public void aggiungiAnimale(Animale a) {
        animali.add(a);
    }

    public void rimuoviAnimale(Animale a) {
        animali.remove(a);
    }

    public List<Animale> getAnimali() {
        return Collections.unmodifiableList(animali);
    }

    public double getCibo() {
        return cibo;
    }

    public void setCibo(double cibo) {
        this.cibo = cibo;
    }

    public double getAcqua() {
        return this.tipo == TipoCella.ACQUA_DOLCE ? datiAmbiente.getAcquaMassimaPerCella() : acqua;
    }

    public void setAcqua(double acqua) {
        this.acqua = acqua;
    }

    public double getDetrito() {
        return detrito;
    } 

    public void setDetrito(double detrito) {
        this.detrito = detrito;
    }

    @Override 
    public void tick() {
        double rigenCibo = datiAmbiente.getRigenerazioneCiboPerCella();
        double rigenAcqua = (tipo != TipoCella.ACQUA_SALATA) ? datiAmbiente.getRigenerazioneAcquaPerCella() : 0;
        
        cibo = Math.min(cibo + rigenCibo, datiAmbiente.getCiboMassimoPerCella());
        acqua = Math.min(acqua + rigenAcqua, datiAmbiente.getAcquaMassimaPerCella());
    }
}