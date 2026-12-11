package it.itisgferraris;

import java.time.Duration;
import java.time.Instant;

public class Simulazione implements Runnable {
    private final Object lock = new Object(); //Così non blocca l'EDT come prima
    private final Data data;
    private final Ambiente ambiente;

    private Instant inizio;
    private Instant fine;
    private Duration durata;

    public Simulazione(Data data) {
        this.data = data;
        this.ambiente = new Ambiente();
    }

    public void wake() {
        synchronized (lock) {
            lock.notifyAll();
        }
    }

    @Override
    public void run() {
        System.out.println("Simulazione creata");
        long durataSleep = data.getSleepTime();

        try {
            int totalTicks = data.getTicks();
            for (int i = 0; i < totalTicks; i++) {
                synchronized (lock) {
                    while (!data.getRunning() && !data.getTerminata()) {
                        lock.wait();
                    }
                }

                if (!data.getAvviata()) {
                    data.setAvviata(true);
                    ambiente.setDatiAmbiente(data.getDatiAmbiente());
                    ambiente.setMappa(data.getMapGen().generaMappa());
                    inizio = Instant.now();
                }

                data.setCurrentTick(i + 1);
                ambiente.tick();

                Thread.sleep(durataSleep);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            data.addErrore(e);
        } catch(Exception e) {
            data.addErrore(e);
        } finally {
            fine = Instant.now();
            durata = Duration.between(inizio, fine);

            data.setRunning(false);
            data.setTicks(0);
            data.setCurrentTick(0);
            data.setTerminata(true);
            System.out.println("Simulazione terminata (durata: " + durata.toSeconds() + "s)");
        }
    }
}