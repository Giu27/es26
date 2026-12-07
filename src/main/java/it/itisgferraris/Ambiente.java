package it.itisgferraris;

import java.util.HashMap;

public class Ambiente implements Tickable {
    private DatiAmbiente datiAmbiente;
    private HashMap<String, Object> parametri;
    private HashMap<String, Animale> animali;

    public Ambiente() {
        parametri = new HashMap<>();
        animali = new HashMap<>();
    }

    public DatiAmbiente getDatiAmbiente() {
        return datiAmbiente;
    }

    public void setDatiAmbiente(DatiAmbiente datiAmbiente) {
        this.datiAmbiente = datiAmbiente;
    }

    public HashMap<String, Object> getParametri() {
        return parametri;
    }

    public void setParametri(HashMap<String, String> parametri) {
        this.parametri.clear();
        this.parametri.putAll(parametri);
    }

    public Object getParametro(String key) {
        return this.parametri.get(key);
    }

    public void setParametro(String key, String val) {
        this.parametri.put(key, val);
    }

    @Override
    public void tick() {
        for (Animale animale : animali.values()) {
                animale.tick();
        }
    }
}