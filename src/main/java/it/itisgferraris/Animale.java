// Copyright (c) 2026 Giuseppe Caruso
package it.itisgferraris;

import java.util.Random;
import java.util.function.ToDoubleFunction;

import it.itisgferraris.Cella.TipoCella;
import it.itisgferraris.DatiSpecie.Dieta;
import it.itisgferraris.DatiSpecie.TipiRiproduzione;

public class Animale implements Tickable{
    public enum Sesso {
        MASCHIO,
        FEMMINA,
        ASESSUATO
    }

    // Per ora metto delle costanti, eventualmente si potrebbero spostare nella scheda delle specie
    // Soglie sotto cui l'animale ha bisogno di risorse
    private static final double SOGLIA_FAME = 0.8;
    private static final double SOGLIA_SETE = 0.5;

    // Consumi legati alla riproduzione
    private static final double SOGLIA_RIPRODUZIONE = 0.6;
    private static final double COSTO_RIPRODUZIONE = 0.3;

    // Se l'animale si trova fuori dalla temperatura abitabile riceve danno
    private static final double DANNO_TEMPERATURA = 0.02;

    // Quanti giorni può un animale restare senza bere se ha bevuto al massimo
    private static final double GIORNI_RISERVA_ACQUA = 2;

    // Quanta energia dell'animale morto diventa dibo dei detritivori
    private static final double FRAZIONE_DETRITO = 0.5;

    private final Ambiente ambiente; // Il riferimento serve affinchè l'animale possa accedere ai metodi di ambiente
    private final DatiSpecie specie;
    private boolean vivo;
    private int y, x;
    private int age;
    private Sesso sesso;
    private double energia;
    private double idratazione;
    private double movimentoAccumulato; // Se la velocità contiene dei decimali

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

    private Cella cellaCorrente() {
        return ambiente.getMappa()[y][x];
    }

    public boolean isVivo() {
        return vivo;
    }

    public Sesso getSesso() {
        return sesso;
    }

    public double getEnergia() {
        return energia;
    }

    public double getIdratazione() {
        return idratazione;
    }

    public boolean isMaturo() {
        return age >= specie.getEtaMaturita();
    }

    public void muori() {
        morte(true);
    }

    private void morte(boolean lasciaDetrito) {
        if (!vivo) {
            return;
        }
        vivo = false;
        if (lasciaDetrito) {
            Cella c = cellaCorrente();
            c.lasciaDetrito(specie.getEnergiaMassima() * FRAZIONE_DETRITO);
        }
    }

    @Override
    public void tick() {
        if (!vivo) {
            return;
        }

        age++;
        if (specie.getEtaMassima() > 0 && age >= specie.getEtaMassima()) {
            muori(); // Vecchiaia
            return;
        }

        consumaRisorse();
        if (!vivo) {
            return;
        }

        if (isAttivo()) {
            soddisfaBisogni();
            riproduci();
        }
    }

    private boolean isAttivo() {
        if (specie.isDiurno() == specie.isNotturno()) {
            return true; // Sempre attivo (o senza preferenza)
        }
        return ambiente.getGiorno() ? specie.isDiurno() : specie.isNotturno();
    }

    private double riservaIdricaMassima() {
        return specie.getAcquaRichiesta() * ambiente.getDatiAmbiente().getTickPerGiorno() * GIORNI_RISERVA_ACQUA; // Quanta acqua consuma per tick, per il numero di tick per giorno, per il numero di giorni di riserva
    }

    private void consumaRisorse() {
        energia -= specie.getConsumoEnergiaBase();

        // Stress termico: perde energia in proporzione a quanto è fuori dal range tollerato
        double t = ambiente.getTemperatura();
        double fuori = 0;
        if (t < specie.getTemperaturaMinima()) {
            fuori = specie.getTemperaturaMinima() - t;
        } else if (t > specie.getTemperaturaMassima()) {
            fuori = t - specie.getTemperaturaMassima();
        }
        energia -= fuori * DANNO_TEMPERATURA * specie.getEnergiaMassima();

        if (energia <= 0) {
            muori(); // Fame o stress termico
            return;
        }

        if (specie.isAcquaSalata() && cellaCorrente().getTipo() == TipoCella.ACQUA_SALATA) { // Se è una specie di mare e si trova in mare, salta il controllo dell'acqua
            return;
        }
        if (specie.getAcquaRichiesta() > 0) {
            idratazione -= specie.getAcquaRichiesta();
            if (idratazione <= 0) {
                muori(); // Sete
            }
        }
    }

    private void guadagnaEnergia(double quantita) {
        energia = Math.min(specie.getEnergiaMassima(), energia + quantita);
    }

    private void soddisfaBisogni() {
        double fame = specie.getEnergiaMassima() > 0 ? energia / specie.getEnergiaMassima() : 1;
        double riserva = riservaIdricaMassima();
        double sete = riserva > 0 ? idratazione / riserva : 1;

        boolean affamato = fame < SOGLIA_FAME;
        boolean assetato = sete < SOGLIA_SETE;
        boolean agito = false;

        // Prima il bisogno più urgente, poi l'altro se il primo non ha avuto successo
        if (assetato && (!affamato || sete <= fame)) {
            agito = cercaAcqua() || (affamato && cercaCibo());
        } else if (affamato) {
            agito = cercaCibo() || (assetato && cercaAcqua());
        }

        if (!agito) {
            agito = cercaPartner();
        }
        if (!agito) {
            muoviCasualmente();
        }
    }

    private boolean cercaPartner() {
        if (sesso == Sesso.ASESSUATO || !isMaturo()
                || energia < specie.getEnergiaMassima() * SOGLIA_RIPRODUZIONE) {
            return false;
        }
        Animale partner = trovaPartnerPiuVicino();
        if (partner == null) {
            return false;
        }
        if (distanza(partner.getX(), partner.getY()) > specie.getRaggioInterazione()) {
            muoviVerso(partner.getX(), partner.getY());
        }
        return true;
    }

    private Animale trovaPartnerPiuVicino() {
        Cella[][] mappa = ambiente.getMappa();
        int raggio = (int) Math.floor(specie.getRaggioVisivoEffettivo(ambiente.getGiorno()));
        Sesso cercato = sesso == Sesso.MASCHIO ? Sesso.FEMMINA : Sesso.MASCHIO;
        Animale migliore = null;
        int distMigliore = Integer.MAX_VALUE;

        for (int cy = Math.max(0, y - raggio); cy <= Math.min(mappa.length - 1, y + raggio); cy++) {
            for (int cx = Math.max(0, x - raggio); cx <= Math.min(mappa[0].length - 1, x + raggio); cx++) {
                int d = distanza(cx, cy);
                if (d >= distMigliore) {
                    continue;
                }
                for (Animale a : mappa[cy][cx].getAnimali()) {
                    if (a != this && a.isVivo() && a.getSpecie() == specie && a.getSesso() == cercato && a.isMaturo()) {
                        distMigliore = d;
                        migliore = a;
                        break;
                    }
                }
            }
        }
        return migliore;
    }

    private boolean cercaCibo() {
        Dieta dieta = specie.getDieta();

        if (dieta == Dieta.CARNIVORO || dieta == Dieta.ONNIVORO) {
            if (cacciaPreda()) {
                return true;
            }
        }

        if (specie.getEfficienzaAssimilazione() <= 0) {
            return false;
        }

        if (dieta == Dieta.ERBIVORO || dieta == Dieta.ONNIVORO) {
            if (cercaRisorsa(false)) {
                return true;
            }
        }
        if (dieta == Dieta.DETRITIVORO) {
            return cercaRisorsa(true);
        }
        return false;
    }

    private boolean cercaRisorsa(boolean detrito) {
        int[] t = trovaMiglioreCella(detrito ? Cella::getDetrito : Cella::getCibo);
        if (t == null) {
            return false;
        }
        if (distanza(t[0], t[1]) <= specie.getRaggioInterazione()) {
            mangiaDaCella(ambiente.getMappa()[t[1]][t[0]], detrito);
        } else {
            muoviVerso(t[0], t[1]);
        }
        return true;
    }

    private void mangiaDaCella(Cella c, boolean detrito) {
        double efficienza = specie.getEfficienzaAssimilazione();
        double disponibile = detrito ? c.getDetrito() : c.getCibo();
        double bisogno = (specie.getEnergiaMassima() - energia) / efficienza;

        // ciboRichiesto = quantità massima assumibile per tick (0 = nessun limite)
        double limite = specie.getCiboRichiesto() > 0 ? specie.getCiboRichiesto() : bisogno;
        double quantita = Math.min(Math.min(limite, disponibile), bisogno);
        if (quantita <= 0) {
            return;
        }

        if (detrito) {
            c.setDetrito(disponibile - quantita);
        } else {
            c.setCibo(disponibile - quantita);
        }
        guadagnaEnergia(quantita * efficienza);
    }

    private boolean cercaAcqua() {
        if (specie.getAcquaRichiesta() <= 0) {
            return false;
        }
        if (specie.isAcquaSalata() && cellaCorrente().getTipo() == TipoCella.ACQUA_SALATA) {
            return false;
        }
        int[] t = trovaMiglioreCella(Cella::getAcqua);
        if (t == null) {
            return false;
        }
        if (distanza(t[0], t[1]) <= specie.getRaggioInterazione()) {
            beviDa(ambiente.getMappa()[t[1]][t[0]]);
        } else {
            muoviVerso(t[0], t[1]);
        }
        return true;
    }

    private void beviDa(Cella c) {
        double quantita = Math.min(riservaIdricaMassima() - idratazione, c.getAcqua());
        if (quantita <= 0) {
            return;
        }
        c.consumaAcqua(quantita);
        idratazione += quantita;
    }

    private boolean cacciaPreda() {
        Animale preda = trovaMigliorePreda();
        if (preda == null) {
            return false;
        }
        if (distanza(preda.getX(), preda.getY()) <= specie.getRaggioInterazione()) {
            // La preda viene consumata, quindi non lascia detrito
            preda.morte(false);
            guadagnaEnergia(preda.getSpecie().getEnergiaMassima() * specie.getEfficienzaAssimilazione());
        } else {
            muoviVerso(preda.getX(), preda.getY());
        }
        return true;
    }

    private Animale trovaMigliorePreda() {
        Cella[][] mappa = ambiente.getMappa();
        int raggio = (int) Math.floor(specie.getRaggioVisivoEffettivo(ambiente.getGiorno()));
        Animale migliore = null;
        double punteggioMigliore = 0;

        for (int cy = Math.max(0, y - raggio); cy <= Math.min(mappa.length - 1, y + raggio); cy++) {
            for (int cx = Math.max(0, x - raggio); cx <= Math.min(mappa[0].length - 1, x + raggio); cx++) {
                for (Animale a : mappa[cy][cx].getAnimali()) {
                    if (a == this || !a.isVivo() || !specie.puoCacciare(a.getSpecie().getNome())) {
                        continue;
                    }
                    double preferenza = specie.getPredeCacciate().get(a.getSpecie().getNome());
                    double punteggio = preferenza / (distanza(cx, cy) + 1); // Direttamente proporzionale alla preferenza, inversamente alla distanza
                    if (punteggio > punteggioMigliore) {
                        punteggioMigliore = punteggio;
                        migliore = a;
                    }
                }
            }
        }
        return migliore;
    }

    private int[] trovaMiglioreCella(ToDoubleFunction<Cella> valore) {
        Cella[][] mappa = ambiente.getMappa();
        int raggio = (int) Math.floor(specie.getRaggioVisivoEffettivo(ambiente.getGiorno()));
        int[] migliore = null;
        double punteggioMigliore = 0;

        for (int cy = Math.max(0, y - raggio); cy <= Math.min(mappa.length - 1, y + raggio); cy++) {
            for (int cx = Math.max(0, x - raggio); cx <= Math.min(mappa[0].length - 1, x + raggio); cx++) {
                Cella c = mappa[cy][cx];
                if (!ambiente.puoAbitare(specie, c.getTipo())) {
                    continue;
                }
                double v = valore.applyAsDouble(c);
                if (v <= 0) {
                    continue;
                }
                double punteggio = v / (distanza(cx, cy) + 1);
                if (punteggio > punteggioMigliore) {
                    punteggioMigliore = punteggio;
                    migliore = new int[]{cx, cy};
                }
            }
        }
        return migliore;
    }

    private int distanza(int ox, int oy) { // Di nuovo la distanza dello scacchiere.
        return Math.max(Math.abs(x - ox), Math.abs(y - oy));
    }

    private int passiDisponibili() {
        movimentoAccumulato += specie.getVelocitaBase();
        int passi = (int) movimentoAccumulato;
        movimentoAccumulato -= passi;
        return passi;
    }

    private void muoviCasualmente() {
        Random rng = ambiente.getDatiAmbiente().getRNG();
        int passi = passiDisponibili();
        for (int i = 0; i < passi; i++) {
            provaMuovi(x + rng.nextInt(3) - 1, y + rng.nextInt(3) - 1);
        }
    }

    private void muoviVerso(int bersaglioX, int bersaglioY) {
        int passi = passiDisponibili();
        for (int i = 0; i < passi; i++) {
            int nx = x + Integer.signum(bersaglioX - x);
            int ny = y + Integer.signum(bersaglioY - y);
            if (!provaMuovi(nx, ny)) {
                break;
            }
        }
    }

    private boolean provaMuovi(int nx, int ny) {
        Cella[][] mappa = ambiente.getMappa();
        if (ny < 0 || ny >= mappa.length || nx < 0 || nx >= mappa[0].length) {
            return false;
        }
        if (nx == x && ny == y) {
            return false;
        }
        if (!ambiente.puoAbitare(specie, mappa[ny][nx].getTipo())) {
            return false;
        }
        ambiente.spostaAnimale(this, nx, ny);
        return true;
    }

    private void riproduci() {
        if (!isMaturo() || sesso == Sesso.MASCHIO) {
            return; // Solo femmine e asessuati generano i figli
        }
        if (energia < specie.getEnergiaMassima() * SOGLIA_RIPRODUZIONE) {
            return;
        }

        Random rng = ambiente.getDatiAmbiente().getRNG();
        if (rng.nextDouble() >= specie.getProbabilitaRiproduzione()) {
            return;
        }
        if (sesso == Sesso.FEMMINA && !haPartnerVicino()) {
            return;
        }

        energia -= specie.getEnergiaMassima() * COSTO_RIPRODUZIONE;
        for (int i = 0; i < specie.getFigliMedi(); i++) {
            ambiente.aggiungiNato(new Animale(ambiente, specie, y, x));
        }
    }

    private boolean haPartnerVicino() {
        Cella[][] mappa = ambiente.getMappa();
        int r = specie.getRaggioInterazione();

        for (int cy = Math.max(0, y - r); cy <= Math.min(mappa.length - 1, y + r); cy++) {
            for (int cx = Math.max(0, x - r); cx <= Math.min(mappa[0].length - 1, x + r); cx++) {
                for (Animale a : mappa[cy][cx].getAnimali()) {
                    if (a != this && a.isVivo() && a.getSpecie() == specie && a.getSesso() == Sesso.MASCHIO && a.isMaturo()) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private void init() {
        this.vivo = true;
        this.age = 0;
        this.energia = specie.getEnergiaMassima() * 0.5;
        this.idratazione = riservaIdricaMassima() * 0.5;
        this.movimentoAccumulato = 0;

        if (specie.getTipoRiproduzione() == TipiRiproduzione.ASESSUATO) {
            this.sesso = Sesso.ASESSUATO;
        } else {
            Random rng = ambiente.getDatiAmbiente().getRNG();
            this.sesso = rng.nextDouble() < specie.getProbabilitaFemmina() ? Sesso.FEMMINA : Sesso.MASCHIO;
        }
    }
}