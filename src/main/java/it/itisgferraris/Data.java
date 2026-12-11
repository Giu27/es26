package it.itisgferraris;

import java.util.HashMap;
public class Data {
    private volatile int ticks = 0;
    private volatile int currentTick = 0;
    private boolean ambienteDisponibile;
    private volatile boolean avviata = false;
    private volatile boolean running = false;
    private volatile boolean terminata = false;
    private HashMap<String, DatiSpecie> specieSalvate = new HashMap<>();
    private DatiAmbiente datiAmbiente = new DatiAmbiente();
    private GeneratoreMappa mapGen;

    public Data() {}

    public HashMap<String, DatiSpecie> getSpecieSalvate() {
        return specieSalvate;
    }

    public void setSpecieSalvate(HashMap<String, DatiSpecie> specieSalvate) {
        this.specieSalvate = specieSalvate;
    }

    public DatiAmbiente getDatiAmbiente() {
        return datiAmbiente;
    }
    
    public GeneratoreMappa getMapGen() {
        return mapGen;
    }

    public void setDatiAmbiente(DatiAmbiente datiAmbiente) {
        this.datiAmbiente = datiAmbiente;
        mapGen = new GeneratoreMappa(datiAmbiente);
    }

    public boolean getAmbienteDisponibile() {
        return ambienteDisponibile;
    }

    public void setAmbienteDisponibile(boolean disponibile) {
        this.ambienteDisponibile = disponibile;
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

    public synchronized void setTicks(int ticks) {
        if (ticks == 0 && !avviata) {
            throw new IllegalStateException("I tick devono essere maggiori di 0.");
        }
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
            throw new IllegalStateException("Non puoi avviare senza aver impostato i tick di simulazione.");
        }
        if (!ambienteDisponibile) {
            throw new IllegalStateException("Non puoi avviare senza aver impostato l'ambiente.");
        }
        running = r;
    }

    public boolean getTerminata() {
        return terminata;
    }

    public synchronized void setTerminata(boolean terminata) {
        this.terminata = terminata;
    }

    public boolean getAvviata() {
        return avviata;
    }

    public synchronized void setAvviata(boolean avviata) {
        this.avviata = avviata;
    }
}