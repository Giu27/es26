package it.itisgferraris;

import it.itisgferraris.DatiSpecie.TipiRiproduzione;

public class Animale implements Tickable{
    private final Ambiente ambiente; // Il riferimento serve affinchè l'animale possa accedere ai metodi di ambiente
    private final DatiSpecie specie;
    private int age;
    private int y, x;

    private boolean vivo;

    public Animale(Ambiente ambiente, DatiSpecie specie, int y, int x) {
        this.ambiente = ambiente;
        this.specie = specie;
        this.y = y;
        this.x = x;
        init();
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

    public void setPosizione(int x, int y) {
        this.x = x;
        this.y = y;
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