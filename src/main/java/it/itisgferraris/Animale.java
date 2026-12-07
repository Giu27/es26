package it.itisgferraris;

import java.util.HashMap;

public class Animale implements Tickable{
    private String nome;
    private int age;
    private DatiSpecie specie;
    private HashMap<String, Object> parametri; //Dizionario che contiene vari parametri di simulazione del singolo animale

    public Animale(String nome, DatiSpecie specie, HashMap<String,Object> parametri) {
        this.nome = nome;
        this.age = 1;
        this.specie = specie;
        this.parametri = new HashMap<>(parametri);
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public DatiSpecie getSpecie() {
        return specie;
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