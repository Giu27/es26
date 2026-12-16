// Copyright (c) 2026 Giuseppe Caruso
package it.itisgferraris;

import it.itisgferraris.Cella.TipoCella;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class Statistiche extends JFrame {
    private final Data data;
    private final Simulazione simulazione;

    // Valori dinamici principali
    private final JLabel lblStato = new JLabel("-");
    private final JLabel lblTick = new JLabel("0 / 0");
    private final JProgressBar barraTick = new JProgressBar(0, 100);
    private final JLabel lblFaseGiorno = new JLabel("-");
    private final JLabel lblTemperatura = new JLabel("-");
    private final JLabel lblAnimaliVivi = new JLabel("0");

    // Risorse dinamiche sulla mappa
    private final JLabel lblCiboTotale = new JLabel("-");
    private final JLabel lblAcquaTotale = new JLabel("-");
    private final JLabel lblDetritoTotale = new JLabel("-");
    private final JLabel lblCellePopolate = new JLabel("-");

    // Tabella dinamica per specie
    private final DefaultTableModel modelloPopolazioni = new DefaultTableModel(new Object[]{"Specie", "Vivi", "Età media","Energia media", "Idratazione media", "Maturi"},0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tabellaPopolazioni = new JTable(modelloPopolazioni);

    private final Timer refreshTimer;

    private static class StatsSpecie {
        int vivi = 0;
        int maturi = 0;
        long sommaEta = 0;
        double sommaEnergia = 0;
        double sommaIdratazione = 0;
    }

    public Statistiche(Frame owner, Data data, Simulazione simulazione) {
        super("Statistiche in Tempo Reale");
        this.data = data;
        this.simulazione = simulazione;

        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(740, 520);
        setMinimumSize(new Dimension(580, 400));
        if (owner != null) {
            setLocationRelativeTo(owner);
        } else {
            setLocationRelativeTo(null);
        }

        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(new EmptyBorder(12, 12, 12, 12));
        setContentPane(root);

        JTabbedPane tabPane = new JTabbedPane();
        tabPane.addTab("Dinamica & Popolazioni", creaPannelloDinamica());
        tabPane.addTab("Risorse Mappa", creaPannelloRisorse());

        root.add(tabPane, BorderLayout.CENTER);
        root.add(creaPannelloFooter(), BorderLayout.SOUTH);

        aggiorna();

        refreshTimer = new Timer(200, e -> aggiorna());
        refreshTimer.start();

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                refreshTimer.stop();
            }
        });
    }

    private JPanel creaBox(String titolo) {
        JPanel panel = new JPanel();
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(
                        BorderFactory.createEtchedBorder(),
                        titolo,
                        TitledBorder.LEFT,
                        TitledBorder.TOP
                ),
                new EmptyBorder(8, 10, 8, 10)
        ));
        return panel;
    }

    private JPanel creaPannelloDinamica() {
        JPanel container = new JPanel(new BorderLayout(10, 10));
        container.setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel liveBox = creaBox("Stato & Clima Attuale");
        liveBox.setLayout(new GridLayout(3, 4, 10, 8));

        lblStato.setFont(lblStato.getFont().deriveFont(Font.BOLD));
        lblTemperatura.setFont(lblTemperatura.getFont().deriveFont(Font.BOLD));
        lblAnimaliVivi.setFont(lblAnimaliVivi.getFont().deriveFont(Font.BOLD));

        liveBox.add(new JLabel("Stato:"));
        liveBox.add(lblStato);
        liveBox.add(new JLabel("Fase:"));
        liveBox.add(lblFaseGiorno);

        liveBox.add(new JLabel("Temperatura:"));
        liveBox.add(lblTemperatura);
        liveBox.add(new JLabel("Individui vivi:"));
        liveBox.add(lblAnimaliVivi);

        liveBox.add(new JLabel("Avanzamento tick:"));
        JPanel tickWrap = new JPanel(new BorderLayout(8, 0));
        tickWrap.add(lblTick, BorderLayout.WEST);
        barraTick.setStringPainted(true);
        tickWrap.add(barraTick, BorderLayout.CENTER);
        liveBox.add(tickWrap);

        liveBox.add(new JLabel("Intervallo:"));
        liveBox.add(new JLabel(String.format("%.2f s", data != null ? data.getSleepTime() / 1000.0 : 0.0)));

        JPanel popBox = creaBox("Andamento Specie Vive");
        popBox.setLayout(new BorderLayout(6, 6));
        tabellaPopolazioni.setFillsViewportHeight(true);
        tabellaPopolazioni.setAutoCreateRowSorter(true);
        popBox.add(new JScrollPane(tabellaPopolazioni), BorderLayout.CENTER);

        container.add(liveBox, BorderLayout.NORTH);
        container.add(popBox, BorderLayout.CENTER);
        return container;
    }

    private JPanel creaPannelloRisorse() {
        JPanel container = new JPanel(new BorderLayout(10, 10));
        container.setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel risorseBox = creaBox("Risorse Attuali sulle Celle");
        risorseBox.setLayout(new GridLayout(4, 2, 10, 10));

        risorseBox.add(new JLabel("Cibo totale (media/cella):"));
        risorseBox.add(lblCiboTotale);

        risorseBox.add(new JLabel("Acqua totale (media/cella):"));
        risorseBox.add(lblAcquaTotale);

        risorseBox.add(new JLabel("Detrito totale (media/cella):"));
        risorseBox.add(lblDetritoTotale);

        risorseBox.add(new JLabel("Celle con animali / celle totali:"));
        risorseBox.add(lblCellePopolate);

        container.add(risorseBox, BorderLayout.NORTH);
        return container;
    }

    private JPanel creaPannelloFooter() {
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        JButton btnAggiorna = new JButton("Aggiorna ora");
        JButton btnChiudi = new JButton("Chiudi");

        btnAggiorna.addActionListener(e -> aggiorna());
        btnChiudi.addActionListener(e -> dispose());

        footer.add(btnAggiorna);
        footer.add(btnChiudi);
        return footer;
    }

    private void aggiorna() {
        if (data == null) {
            return;
        }

        long currentTick = data.getCurrentTick();
        long totalTicks = data.getTicks();
        boolean running = data.getRunning();
        boolean avviata = data.getAvviata();
        boolean terminata = data.getTerminata();

        if (running) {
            lblStato.setText("In esecuzione");
        } else if (avviata) {
            lblStato.setText("In pausa");
        } else if (terminata) {
            lblStato.setText("Terminata");
        } else {
            lblStato.setText("In attesa");
        }

        lblTick.setText(currentTick + " / " + totalTicks);
        if (totalTicks > 0) {
            int perc = (int) Math.max(0, Math.min(100, Math.round((currentTick * 100.0) / totalTicks)));
            barraTick.setValue(perc);
        } else {
            barraTick.setValue(0);
        }

        Ambiente ambiente = recuperaAmbiente();
        if (ambiente == null) {
            lblFaseGiorno.setText("N/D");
            lblTemperatura.setText("N/D");
            lblAnimaliVivi.setText("0");
            lblCiboTotale.setText("N/D");
            lblAcquaTotale.setText("N/D");
            lblDetritoTotale.setText("N/D");
            lblCellePopolate.setText("N/D");
            modelloPopolazioni.setRowCount(0);
            return;
        }

        lblFaseGiorno.setText(ambiente.getGiorno() ? "Giorno" : "Notte");
        lblTemperatura.setText(String.format("%.2f °C", ambiente.getTemperatura()));

        Map<String, StatsSpecie> perSpecie = new TreeMap<>();
        if (data.getSpecieSalvate() != null) {
            for (String nomeSpecie : data.getSpecieSalvate().keySet()) {
                perSpecie.put(nomeSpecie, new StatsSpecie());
            }
        }

        int totaliVivi = 0;
        List<Animale> animali = ambiente.getAnimali();
        if (animali != null) {
            for (Animale a : animali) {
                if (a == null || !a.isVivo()) {
                    continue;
                }
                totaliVivi++;
                String nome = a.getSpecie() != null ? a.getSpecie().getNome() : "Sconosciuta";
                StatsSpecie st = perSpecie.computeIfAbsent(nome, k -> new StatsSpecie());
                st.vivi++;
                if (a.isMaturo()) {
                    st.maturi++;
                }
                st.sommaEta += a.getAge();
                st.sommaEnergia += a.getEnergia();
                st.sommaIdratazione += a.getIdratazione();
            }
        }
        lblAnimaliVivi.setText(String.valueOf(totaliVivi));

        aggiornaTabella(perSpecie);
        aggiornaRisorseMappa(ambiente.getMappa());
    }

    private void aggiornaTabella(Map<String, StatsSpecie> perSpecie) {
        int rigaSelezionata = tabellaPopolazioni.getSelectedRow();
        String nomeSelezionato = null;
        if (rigaSelezionata >= 0) {
            int modelRow = tabellaPopolazioni.convertRowIndexToModel(rigaSelezionata);
            Object val = modelloPopolazioni.getValueAt(modelRow, 0);
            if (val != null) {
                nomeSelezionato = val.toString();
            }
        }

        modelloPopolazioni.setRowCount(0);
        for (Map.Entry<String, StatsSpecie> entry : perSpecie.entrySet()) {
            String nome = entry.getKey();
            StatsSpecie st = entry.getValue();
            double etaMedia = st.vivi > 0 ? (double) st.sommaEta / st.vivi : 0.0;
            double energiaMedia = st.vivi > 0 ? st.sommaEnergia / st.vivi : 0.0;
            double idratazioneMedia = st.vivi > 0 ? st.sommaIdratazione / st.vivi : 0.0;

            modelloPopolazioni.addRow(new Object[]{
                    nome,
                    st.vivi,
                    String.format("%.1f", etaMedia),
                    String.format("%.1f", energiaMedia),
                    String.format("%.1f", idratazioneMedia),
                    st.maturi + " / " + st.vivi
            });
        }

        if (nomeSelezionato != null) {
            for (int i = 0; i < modelloPopolazioni.getRowCount(); i++) {
                if (nomeSelezionato.equals(modelloPopolazioni.getValueAt(i, 0))) {
                    int viewRow = tabellaPopolazioni.convertRowIndexToView(i);
                    if (viewRow >= 0) {
                        tabellaPopolazioni.setRowSelectionInterval(viewRow, viewRow);
                    }
                    break;
                }
            }
        }
    }

    private void aggiornaRisorseMappa(Cella[][] mappa) {
        if (mappa == null || mappa.length == 0 || mappa[0].length == 0) {
            lblCiboTotale.setText("Mappa non inizializzata");
            lblAcquaTotale.setText("Mappa non inizializzata");
            lblDetritoTotale.setText("Mappa non inizializzata");
            lblCellePopolate.setText("Mappa non inizializzata");
            return;
        }

        double ciboTot = 0;
        double acquaTot = 0;
        double detritoTot = 0;
        int celleTotali = 0;
        int celleConAnimali = 0;

        for (Cella[] riga : mappa) {
            if (riga == null) {
                continue;
            }
            for (Cella c : riga) {
                if (c == null) {
                    continue;
                }
                celleTotali++;
                ciboTot += c.getCibo();
                if (c.getTipo() != TipoCella.ACQUA_DOLCE) {
                    acquaTot += c.getAcqua();
                }
                detritoTot += c.getDetrito();
                if (c.getAnimali() != null && !c.getAnimali().isEmpty()) {
                    celleConAnimali++;
                }
            }
        }

        if (celleTotali == 0) {
            return;
        }

        lblCiboTotale.setText(String.format("%.1f (%.2f / cella)", ciboTot, ciboTot / celleTotali));
        lblAcquaTotale.setText(String.format("%.1f (%.2f / cella, laghi esclusi)", acquaTot, acquaTot / celleTotali));
        lblDetritoTotale.setText(String.format("%.1f (%.2f / cella)", detritoTot, detritoTot / celleTotali));
        lblCellePopolate.setText(celleConAnimali + " / " + celleTotali);
    }

    private Ambiente recuperaAmbiente() {
        if (simulazione == null) {
            return null;
        }
        for (Method m : simulazione.getClass().getMethods()) {
            if (m.getParameterCount() == 0 && Ambiente.class.isAssignableFrom(m.getReturnType())) {
                try {
                    return (Ambiente) m.invoke(simulazione);
                } catch (ReflectiveOperationException ignored) {
                    return null;
                }
            }
        }
        return null;
    }
}