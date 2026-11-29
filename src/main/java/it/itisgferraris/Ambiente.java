package it.itisgferraris;

import java.util.HashMap;

public class Ambiente implements Tickable{
    private HashMap<String, Object> parametri;

    public Ambiente() {
        parametri = new HashMap<>();
    }
    
    public Ambiente(HashMap<String, Object> parametri) {
        this.parametri = new HashMap<>(parametri);
    }

    public HashMap<String, Object> getParametri() {
        return parametri;
    }

    public void setParametri(HashMap<String, Object> parametri) {
        this.parametri.clear();
        this.parametri.putAll(parametri);
    }

    public Object getParametro(String key) {
        return this.parametri.get(key);
    }

    public void setParametro(String key, Object val) {
        this.parametri.put(key, val);
    }

    @Override
    public void tick() {

    }
}