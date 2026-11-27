package it.itisgferraris;

import java.util.HashMap;
public class Data {
    private int ticks = 0;
    private int currentTick = 0;
    private boolean running = false;
    private boolean terminata = false;
    private HashMap<String, DatiSpecie> specieSalvate = new HashMap<>();

    public Data() {}

    public HashMap<String, DatiSpecie> getSpecieSalvate() {
        return specieSalvate;
    }

    public void setSpecieSalvate(HashMap<String, DatiSpecie> specieSalvate) {
        this.specieSalvate = specieSalvate;
    }

    public DatiSpecie getSingolaSpecie(String specie) {
        return specieSalvate.get(specie);
    }

    public void setSingolaSpecie(DatiSpecie specie) {
        specieSalvate.put(specie.getNome(), specie);
    }

    public int getTicks() {
        return ticks;
    }

    public void setTicks(int ticks) {
        this.ticks = ticks;
    }

    public int getCurrentTick() {
        return currentTick;
    }

    public void setCurrentTick(int tick) {
        this.currentTick = tick;
    }

    public boolean getRunning() {
        return running;
    }

    public synchronized void setRunning(boolean r) {
        if (ticks == 0) {
            throw new IllegalStateException("Non puoi avviare senza aver impostato i tick di simulazione");
        }
        running = r;
    }

    public boolean getTerminata() {
        return terminata;
    }

    public void setTerminata(boolean terminata) {
        this.terminata = terminata;
    }
}
