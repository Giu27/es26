package it.itisgferraris;

import java.util.HashMap;

import it.itisgferraris.DatiSpecie.TipiRiproduzione;

public class Animale implements Tickable{
    private String nome;
    private int age;
    private DatiSpecie specie;

    public Animale(String nome, DatiSpecie specie, HashMap<String,Object> parametri) {
        this.nome = nome;
        this.specie = specie;
        initParametri();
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

    @Override
    public void tick() {
        
    }

    private void initParametri() {
        this.age = 0;
        if (specie.getTipoRiproduzione() == TipiRiproduzione.ASESSUATO) {
            
        } else {

        }
    }
}