package it.itisgferraris;

import java.util.HashMap;

import it.itisgferraris.DatiSpecie.TipiRiproduzione;

public class Animale implements Tickable{
    private String nome;
    private int age;
    private DatiSpecie specie;
    private int y, x;

    private boolean vivo;

    public Animale(String nome, DatiSpecie specie, HashMap<String,Object> parametri, int y, int x) {
        this.nome = nome;
        this.specie = specie;
        this.y = y;
        this.x = x;
        init();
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

    public int getY() {
        return y;
    }

    public int getX() {
        return x;
    }

    public boolean isVivo() {
        return vivo;
    }

    @Override
    public void tick() {
        
    }

    private void init() {
        this.vivo = true;
        this.age = 0;
        if (specie.getTipoRiproduzione() == TipiRiproduzione.ASESSUATO) {
            
        } else {

        }
    }
}