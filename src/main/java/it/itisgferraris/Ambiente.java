package it.itisgferraris;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

import it.itisgferraris.Cella.TipoCella;

public class Ambiente implements Tickable {
    private DatiAmbiente datiAmbiente;
    private Cella[][] celle;
    private ArrayList<Animale> animali;

    public Ambiente() {
        animali = new ArrayList<>();
    }

    public DatiAmbiente getDatiAmbiente() {
        return datiAmbiente;
    }

    public void setDatiAmbiente(DatiAmbiente datiAmbiente) {
        this.datiAmbiente = datiAmbiente;
        this.datiAmbiente.resetRNG();
    }

    public Cella[][] getCelle() {
        return celle;
    }

    public void setCelle(Cella[][] celle) {
        this.celle = celle;
    }

    public void generaMappa() {
        double forzaBordo = datiAmbiente.getForzaBordo();
        int distanzaLaghiDaMare = datiAmbiente.getDistanzaLaghiMare();
        int larghezza = datiAmbiente.getLarghezza();
        int altezza = datiAmbiente.getAltezza();
        int totale = larghezza * altezza;
        Random rng = datiAmbiente.getRNG();

        // Quante celle per tipo
        int nSalata = (int) Math.round(totale * datiAmbiente.getPercentualeAcquaSalata() / 100.0);
        int nDolce = (int) Math.round(totale * datiAmbiente.getPercentualeAcquaDolce() / 100.0);
        if (nSalata + nDolce > totale) {
            nDolce = totale - nSalata;   // protezione dagli arrotondamenti
        }

        int base = Math.min(30, Math.max(3, Math.min(larghezza, altezza) / 8)); // Numero di passate del campo grande

        // 1. Altitudine: rumore grande + dettaglio fine + spinta verso il basso vicino ai bordi
        double[] grande = campoLiscio(larghezza, altezza, rng, base); // IL campo grande dà la forma base delle terre.
        double[] fine = campoLiscio(larghezza, altezza, rng, Math.max(1, base / 3));
        double[] quota = new double[totale];
        for (int y = 0; y < altezza; y++) {
            for (int x = 0; x < larghezza; x++) {
                int i = y * larghezza + x;
                double distBordo = Math.min(Math.min(x, larghezza - 1 - x), Math.min(y, altezza - 1 - y)) / (Math.min(larghezza, altezza) / 2.0); // Distanza dal bordo più vicino
                quota[i] = grande[i] + 0.35 * fine[i] + forzaBordo * Math.min(1.0, distBordo); // Alza le celle interne tramite il fattore forzaBordo
            }
        }

        // 2. Mare: le celle più basse
        boolean[] salata = new boolean[totale];
        Integer[] perQuota = ordinaPerValore(quota);
        for (int k = 0; k < nSalata; k++) {
            salata[perQuota[k]] = true; //Le nSalata celle più basse diventano acqua salata
        }

        // 3. Distanza di ogni cella dal mare
        int[] distMare = distanzaDalMare(salata, larghezza, altezza);

        // 4. Laghi: solo lontano dal mare, dove un secondo campo ha i valori più bassi
        double[] campoLaghi = campoLiscio(larghezza, altezza, rng, Math.max(2, base / 2));
        boolean[] dolce = new boolean[totale];
        for (int margine = distanzaLaghiDaMare; margine >= 1; margine--) { // distanzaLaghiDaMare fornisce quante celle di distanza dovrebbero idealmente avere, ma per ragioni di spazio lo diminuisce sino a 1 se necessario
            List<Integer> candidate = new ArrayList<>();
            for (int i = 0; i < totale; i++) {
                if (!salata[i] && distMare[i] >= margine) {
                    candidate.add(i); // Le celle che potrebbero diventare acqua dolce
                }
            }
            if (candidate.size() >= nDolce || margine == 1) {
                candidate.sort(Comparator.comparingDouble(i -> campoLaghi[i]));
                for (int k = 0; k < nDolce; k++) {
                    dolce[candidate.get(k)] = true; //solo le prime nDolce diventano davvero acqua dolce
                }
                break; // Se ha trovato un margine che funziona inutile cercare ancora
            }
        }

        // Costruzione delle celle, indicizzate celle[y][x]
        celle = new Cella[altezza][larghezza];
        for (int y = 0; y < altezza; y++) {
            for (int x = 0; x < larghezza; x++) {
                int i = y * larghezza + x;
                TipoCella tipo = salata[i] ? TipoCella.ACQUA_SALATA : dolce[i] ? TipoCella.ACQUA_DOLCE : TipoCella.TERRA; //Tutto ciò che non è nè salata nè dolce allora è terra
                celle[y][x] = new Cella(tipo, datiAmbiente);
            }
        }
        salvaMappaSuFile(Path.of("mappa.txt"));
    }

    // Distanza (in celle, anche in diagonale) dalla cella d'acqua salata più vicina. Utilizza una BFS multisorgente
    private int[] distanzaDalMare(boolean[] salata, int larghezza, int altezza) {
        int[] dist = new int[salata.length];
        Arrays.fill(dist, Integer.MAX_VALUE); // Max value per le celle non visitate
        ArrayDeque<Integer> coda = new ArrayDeque<>();
        for (int i = 0; i < salata.length; i++) {
            if (salata[i]) {
                dist[i] = 0; // sorgente
                coda.add(i);
            }
        }
        while (!coda.isEmpty()) {
            int cur = coda.poll();
            int cx = cur % larghezza;
            int cy = cur / larghezza;
            for (int dy = -1; dy <= 1; dy++) {
                for (int dx = -1; dx <= 1; dx++) {
                    if (dx == 0 && dy == 0) continue; //Salta la cella corrente, interessa il quadrato attorno cioè gli 8 vicini
                    int nx = cx + dx;
                    int ny = cy + dy;
                    if (nx >= 0 && nx < larghezza && ny >= 0 && ny < altezza) { //Controlla le coordinate del vicino sia entro la griglia
                        int ni = ny * larghezza + nx; //Converte nell'indice unidimensionale
                        if (dist[ni] == Integer.MAX_VALUE) { //Se la cella non è mai stata visitata, questa è la distanza più breve, cioè la distanza della scacchiera (Le mosse che impieghrebbe il re a raggiungere quel punto della scacchiera)
                            dist[ni] = dist[cur] + 1;
                            coda.add(ni);
                        }
                    }
                }
            }
        }
        return dist;
    }

    // Rumore casuale smussato con una media 3x3 ripetuta, normalizzato tra 0 e 1.
    private double[] campoLiscio(int larghezza, int altezza, Random rng, int passate) {
        double[] campo = new double[larghezza * altezza];
        for (int i = 0; i < campo.length; i++) {
            campo[i] = rng.nextDouble(); // Rumore bianco
        }
        double[] temp = new double[campo.length];

        for (int p = 0; p < passate; p++) {
            for (int y = 0; y < altezza; y++) {
                for (int x = 0; x < larghezza; x++) {
                    double somma = 0;
                    int n = 0;
                    for (int dy = -1; dy <= 1; dy++) { // Per ogni cella fa la media del quadrato attorno alla cella, così da creare correlazione tra celle vicine
                        for (int dx = -1; dx <= 1; dx++) {
                            int nx = x + dx;
                            int ny = y + dy;
                            if (nx >= 0 && nx < larghezza && ny >= 0 && ny < altezza) {
                                somma += campo[ny * larghezza + nx];
                                n++;
                            }
                        }
                    }
                    temp[y * larghezza + x] = somma / n; // Salva in temp in modo che non alteri i calcoli delle altre celle
                }
            }
            double[] scambio = campo; // Solo a fine passata applica la media a campo
            campo = temp;
            temp = scambio;
        }

        // Lo smussamento riduce la variazione, si riportano i valori tra 0 e 1 con normalizzazione min - max
        double min = Double.MAX_VALUE;
        double max = -Double.MAX_VALUE;
        for (double v : campo) {
            min = Math.min(min, v);
            max = Math.max(max, v);
        }
        double range = max > min ? max - min : 1.0;
        for (int i = 0; i < campo.length; i++) {
            campo[i] = (campo[i] - min) / range;
        }
        return campo;
    }

    private Integer[] ordinaPerValore(double[] valori) { // argsort. Invece di restituire i valori ordinati restituisce gli indici che darebbero i risultati ordinati
        Integer[] ordine = new Integer[valori.length];  // x = [40, 10, 30, 20]
        for (int i = 0; i < ordine.length; i++) {      // argsort(x) = [1, 3, 2, 0]
            ordine[i] = i;
        }
        Arrays.sort(ordine, Comparator.comparingDouble(i -> valori[i]));
        return ordine;
    }

    private void salvaMappaSuFile(Path percorsoFile) {
        int altezza = celle.length;
        int larghezza = celle[0].length;

        try (BufferedWriter writer = Files.newBufferedWriter(percorsoFile, StandardCharsets.UTF_8)) {
            for (int y = 0; y < altezza; y++) {
                StringBuilder riga = new StringBuilder(larghezza);
                for (int x = 0; x < larghezza; x++) {
                    TipoCella tipo = celle[y][x].getTipo();
                    riga.append(simboloPerTipo(tipo));
                }
                writer.write(riga.toString());
                writer.newLine();
            }
        } catch (IOException ex) {
            System.err.println("Impossibile salvare la mappa");
        }
    }

    private char simboloPerTipo(TipoCella tipo) {
        return switch (tipo) {
            case TERRA -> '#';
            case ACQUA_DOLCE -> '~';
            case ACQUA_SALATA -> '=';
        };
    }

    @Override
    public void tick() {
        for (Cella[] riga : celle)  {
            for (Cella c : riga) {
                c.tick();
            }
        }
        
        for (Animale animale : animali) {
            animale.tick();
        }
    }
}