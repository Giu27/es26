// Copyright (c) 2026 Giuseppe Caruso
package it.itisgferraris;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

public class FormAmbiente extends JDialog {
    private DatiAmbiente risultato = null;

    // Campi generali ed enum
    private final JSpinner spnLarghezza = new JSpinner(new SpinnerNumberModel(100, 1, 100000, 1));
    private final JSpinner spnAltezza = new JSpinner(new SpinnerNumberModel(100, 1, 100000, 1));
    private final JSpinner spnSeed = new JSpinner(new SpinnerNumberModel(0, 0, Integer.MAX_VALUE, 1));

    // Composizione habitat (percentuali)
    private final JTextField txtPercTerra = new JTextField("70.0", 8);
    private final JTextField txtPercAcquaDolce = new JTextField("20.0", 8);
    private final JTextField txtPercAcquaSalata = new JTextField("10.0", 8);
    private final JCheckBox chkSpazioAereo = new JCheckBox("Spazio aereo (per specie volanti)", true);

    private final JTextField txtForzaBordo = new JTextField("6", 8);
    private final JTextField txtDistanzaLaghiMare = new JTextField("3", 8);

    // Clima e ciclo giorno/notte
    private final JTextField txtTemperaturaMedia = new JTextField("15.0", 8);
    private final JTextField txtEscursioneGiornaliera = new JTextField("5.0", 8);
    private final JTextField txtEscursioneStagionale = new JTextField("10.0", 8);
    private final JSpinner spnTickPerGiorno = new JSpinner(new SpinnerNumberModel(24, 1, 100000, 1));
    private final JSpinner spnGiorniPerAnno = new JSpinner(new SpinnerNumberModel(365, 1, 100000, 1));
    private final JTextField txtPercOreDiurne = new JTextField("50.0", 8);

    // Risorse
    private final JTextField txtCiboInizialePerCella = new JTextField("50.0", 8);
    private final JTextField txtCiboMassimoPerCella = new JTextField("100.0", 8);
    private final JTextField txtRigenerazioneCiboPerCella = new JTextField("1.0", 8);
    private final JTextField txtAcquaInizialePerCella = new JTextField("50.0", 8);
    private final JTextField txtAcquaMassimaPerCella = new JTextField("100.0", 8);
    private final JTextField txtRigenerazioneAcquaPerCella = new JTextField("1.0", 8);

    // Tabella per popolazioniIniziali (Map<String, Integer>)
    private final DefaultTableModel modelloPopolazioni = new DefaultTableModel(new Object[]{"Specie", "Individui"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }

        @Override
        public Class<?> getColumnClass(int columnIndex) {
            return columnIndex == 1 ? Integer.class : String.class;
        }
    };

    private final JTable tabellaPopolazioni = new JTable(modelloPopolazioni);
    private final JComboBox<String> cmbNomeSpecie = new JComboBox<>();
    private final JSpinner spnNumeroIndividui = new JSpinner(new SpinnerNumberModel(10, 1, 1000000, 1));

    public FormAmbiente(Frame frame) {
        this(frame, null);
    }

    public FormAmbiente(Frame frame, Collection<String> specieDisponibili) {
        super(frame, "Nuovo Ambiente", true);
        setSize(640, 560);
        setLocationRelativeTo(frame);
        setLayout(new BorderLayout(10, 10));

        cmbNomeSpecie.setEditable(true);
        if (specieDisponibili != null) {
            for (String s : specieDisponibili) {
                cmbNomeSpecie.addItem(s);
            }
        }

        JTabbedPane tabPane = new JTabbedPane();
        tabPane.addTab("Generale & Habitat", creaPannelloGenerale());
        tabPane.addTab("Clima & Ciclo", creaPannelloClima());
        tabPane.addTab("Risorse (per cella)", creaPannelloRisorse());
        tabPane.addTab("Popolazioni Iniziali", creaPannelloPopolazioni());

        add(tabPane, BorderLayout.CENTER);
        add(creaPannelloBottoni(), BorderLayout.SOUTH);
    }

    private JPanel creaPannelloGenerale() {
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel form = new JPanel(new GridLayout(3, 2, 8, 8));
        form.add(new JLabel("Larghezza (celle):"));
        form.add(spnLarghezza);
        form.add(new JLabel("Altezza (celle):"));
        form.add(spnAltezza);
        form.add(new JLabel("Seed casuale:"));
        form.add(spnSeed);

        JPanel habitatPanel = new JPanel(new GridLayout(4, 2, 8, 8));
        habitatPanel.setBorder(BorderFactory.createTitledBorder("Composizione habitat (somma = 100%)"));
        habitatPanel.add(new JLabel("Terra (%):"));
        habitatPanel.add(txtPercTerra);
        habitatPanel.add(new JLabel("Acqua dolce (%):"));
        habitatPanel.add(txtPercAcquaDolce);
        habitatPanel.add(new JLabel("Acqua salata (%):"));
        habitatPanel.add(txtPercAcquaSalata);
        habitatPanel.add(chkSpazioAereo);

        JPanel genPanel = new JPanel(new GridLayout(2, 2, 8, 8));
        genPanel.add(new JLabel("Forza bordo:"));
        genPanel.add(txtForzaBordo);
        genPanel.add(new JLabel("Distanza laghi dal mare:"));
        genPanel.add(txtDistanzaLaghiMare);

        p.add(form, BorderLayout.NORTH);
        p.add(habitatPanel, BorderLayout.CENTER);
        p.add(genPanel, BorderLayout.SOUTH);
        return p;
    }

    private JPanel creaPannelloClima() {
        JPanel p = new JPanel(new GridLayout(10, 2, 8, 6));
        p.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        p.add(new JLabel("Temperatura media (°C):"));
        p.add(txtTemperaturaMedia);
        p.add(new JLabel("Escursione giornaliera (± °C):"));
        p.add(txtEscursioneGiornaliera);
        p.add(new JLabel("Escursione stagionale (± °C):"));
        p.add(txtEscursioneStagionale);
        p.add(new JLabel("Tick per giorno:"));
        p.add(spnTickPerGiorno);
        p.add(new JLabel("Giorni per anno:"));
        p.add(spnGiorniPerAnno);
        p.add(new JLabel("Ore diurne (%):"));
        p.add(txtPercOreDiurne);

        return p;
    }

    private JPanel creaPannelloRisorse() {
        JPanel p = new JPanel(new GridLayout(10, 2, 8, 6));
        p.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        p.add(new JLabel("Cibo iniziale per cella:"));
        p.add(txtCiboInizialePerCella);
        p.add(new JLabel("Cibo massimo per cella:"));
        p.add(txtCiboMassimoPerCella);
        p.add(new JLabel("Rigenerazione cibo per cella (per tick):"));
        p.add(txtRigenerazioneCiboPerCella);
        p.add(new JLabel("Acqua iniziale per cella:"));
        p.add(txtAcquaInizialePerCella);
        p.add(new JLabel("Acqua massima per cella:"));
        p.add(txtAcquaMassimaPerCella);
        p.add(new JLabel("Rigenerazione acqua per cella (per tick):"));
        p.add(txtRigenerazioneAcquaPerCella);

        return p;
    }

    private JPanel creaPannelloPopolazioni() {
        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel aggiungiPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnAggiungi = new JButton("Aggiungi specie");
        JButton btnRimuovi = new JButton("Rimuovi selezionata");

        aggiungiPanel.add(new JLabel("Specie:"));
        aggiungiPanel.add(cmbNomeSpecie);
        aggiungiPanel.add(new JLabel("Individui:"));
        aggiungiPanel.add(spnNumeroIndividui);
        aggiungiPanel.add(btnAggiungi);
        aggiungiPanel.add(btnRimuovi);

        btnAggiungi.addActionListener(e -> aggiungiPopolazione());
        btnRimuovi.addActionListener(e -> {
            int riga = tabellaPopolazioni.getSelectedRow();
            if (riga != -1) {
                modelloPopolazioni.removeRow(riga);
            }
        });

        p.add(aggiungiPanel, BorderLayout.NORTH);
        p.add(new JScrollPane(tabellaPopolazioni), BorderLayout.CENTER);
        return p;
    }

    private void aggiungiPopolazione() {
        Object selezionato = cmbNomeSpecie.getSelectedItem();
        String specie = selezionato == null ? "" : selezionato.toString().trim();
        if (specie.isEmpty()) {
            mostraErrore("Inserisci il nome della specie.");
            return;
        }

        int numero = (Integer) spnNumeroIndividui.getValue();

        for (int i = 0; i < modelloPopolazioni.getRowCount(); i++) {
            Object cella = modelloPopolazioni.getValueAt(i, 0);
            if (cella != null && cella.toString().equalsIgnoreCase(specie)) {
                modelloPopolazioni.setValueAt(numero, i, 1);
                return;
            }
        }
        modelloPopolazioni.addRow(new Object[]{specie, numero});
    }

    private JPanel creaPannelloBottoni() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnAnnulla = new JButton("Annulla");
        JButton btnSalva = new JButton("Crea Ambiente");

        getRootPane().setDefaultButton(btnSalva);

        btnAnnulla.addActionListener(e -> {
            risultato = null;
            setVisible(false);
        });

        btnSalva.addActionListener(e -> {
            DatiAmbiente costruito = validaECostruisci();
            if (costruito != null) {
                risultato = costruito;
                setVisible(false);
            }
        });

        p.add(btnAnnulla);
        p.add(btnSalva);
        return p;
    }

    private DatiAmbiente validaECostruisci() {
        try {
            double percTerra = parseDouble(txtPercTerra.getText());
            double percAcquaDolce = parseDouble(txtPercAcquaDolce.getText());
            double percAcquaSalata = parseDouble(txtPercAcquaSalata.getText());
            double forzaBordo = parseDouble(txtForzaBordo.getText());
            int distanzaLaghiMare = (int)parseDouble(txtDistanzaLaghiMare.getText());

            double temperaturaMedia = parseDouble(txtTemperaturaMedia.getText());
            double escursioneGiornaliera = parseDouble(txtEscursioneGiornaliera.getText());
            double escursioneStagionale = parseDouble(txtEscursioneStagionale.getText());
            double percOreDiurne = parseDouble(txtPercOreDiurne.getText());

            double ciboInizialePerCella = parseDouble(txtCiboInizialePerCella.getText());
            double ciboMassimoPerCella = parseDouble(txtCiboMassimoPerCella.getText());
            double rigenerazioneCiboPerCella = parseDouble(txtRigenerazioneCiboPerCella.getText());
            double acquaInizialePerCella = parseDouble(txtAcquaInizialePerCella.getText());
            double acquaMassimaPerCella = parseDouble(txtAcquaMassimaPerCella.getText());
            double rigenerazioneAcquaPerCella = parseDouble(txtRigenerazioneAcquaPerCella.getText());

            double[] tutti = {
                    percTerra, percAcquaDolce, percAcquaSalata,
                    temperaturaMedia, escursioneGiornaliera, escursioneStagionale, percOreDiurne,
                    ciboInizialePerCella, ciboMassimoPerCella, rigenerazioneCiboPerCella,
                    acquaInizialePerCella, acquaMassimaPerCella, rigenerazioneAcquaPerCella
            };
            for (double v : tutti) {
                if (Double.isNaN(v) || Double.isInfinite(v)) {
                    mostraErrore("Tutti i valori numerici devono essere numeri finiti.");
                    return null;
                }
            }

            // Habitat
            if (percTerra < 0 || percAcquaDolce < 0 || percAcquaSalata < 0) {
                mostraErrore("Le percentuali dell'habitat non possono essere negative.");
                return null;
            }
            if (Math.abs(percTerra + percAcquaDolce + percAcquaSalata - 100.0) > 0.01) {
                mostraErrore("Terra + acqua dolce + acqua salata devono sommare a 100%.");
                return null;
            }
            if (forzaBordo < 0 || forzaBordo > 10) {
                mostraErrore("Il valore della forza del bordo deve essere compresa tra 0 e 10.");
                return null;
            }
            if (distanzaLaghiMare < 1 || distanzaLaghiMare > 50) {
                mostraErrore("Le celle di distanza tra laghi e mare deve essere compreso tra 1 e 50.");
                return null;
            }

            // Clima
            if (escursioneGiornaliera < 0 || escursioneStagionale < 0) {
                mostraErrore("Le escursioni termiche non possono essere negative.");
                return null;
            }
            if (percOreDiurne < 0 || percOreDiurne > 100) {
                mostraErrore("Le ore diurne devono essere comprese tra 0 e 100%.");
                return null;
            }

            // Risorse
            if (ciboInizialePerCella < 0 || ciboMassimoPerCella < 0 || rigenerazioneCiboPerCella < 0
                    || acquaInizialePerCella < 0 || acquaMassimaPerCella < 0 || rigenerazioneAcquaPerCella < 0) {
                mostraErrore("I valori delle risorse non possono essere negativi.");
                return null;
            }
            if (ciboInizialePerCella > ciboMassimoPerCella) {
                mostraErrore("Il cibo iniziale per cella non può superare il massimo per cella.");
                return null;
            }
            if (acquaInizialePerCella > acquaMassimaPerCella) {
                mostraErrore("L'acqua iniziale per cella non può superare il massimo per cella.");
                return null;
            }

            // Popolazioni
            Map<String, Integer> popolazioni = new HashMap<>();
            for (int i = 0; i < modelloPopolazioni.getRowCount(); i++) {
                String chiave = modelloPopolazioni.getValueAt(i, 0).toString();
                int valore = ((Number) modelloPopolazioni.getValueAt(i, 1)).intValue();
                popolazioni.put(chiave, valore);
            }

            DatiAmbiente ambiente = new DatiAmbiente();
            ambiente.setLarghezza((Integer) spnLarghezza.getValue());
            ambiente.setAltezza((Integer) spnAltezza.getValue());
            ambiente.setSeed((Integer) spnSeed.getValue());

            ambiente.setPercentualeTerra(percTerra);
            ambiente.setPercentualeAcquaDolce(percAcquaDolce);
            ambiente.setPercentualeAcquaSalata(percAcquaSalata);
            ambiente.setSpazioAereo(chkSpazioAereo.isSelected());
            ambiente.setForzaBordo(forzaBordo);
            ambiente.setDistanzaLaghiMare(distanzaLaghiMare);

            ambiente.setTemperaturaMedia(temperaturaMedia);
            ambiente.setEscursioneGiornaliera(escursioneGiornaliera);
            ambiente.setEscursioneStagionale(escursioneStagionale);
            ambiente.setTickPerGiorno((Integer) spnTickPerGiorno.getValue());
            ambiente.setGiorniPerAnno((Integer) spnGiorniPerAnno.getValue());
            ambiente.setPercentualeOreDiurne(percOreDiurne);

            ambiente.setCiboInizialePerCella(ciboInizialePerCella);
            ambiente.setCiboMassimoPerCella(ciboMassimoPerCella);
            ambiente.setRigenerazioneCiboPerCella(rigenerazioneCiboPerCella);
            ambiente.setAcquaInizialePerCella(acquaInizialePerCella);
            ambiente.setAcquaMassimaPerCella(acquaMassimaPerCella);
            ambiente.setRigenerazioneAcquaPerCella(rigenerazioneAcquaPerCella);

            ambiente.setPopolazioniIniziali(popolazioni);

            return ambiente;
        } catch (NumberFormatException ex) {
            mostraErrore("Controlla i campi numerici: inserisci numeri validi (es. 12.5).");
            return null;
        }
    }

    private double parseDouble(String testo) {
        return Double.parseDouble(testo.trim().replace(',', '.'));
    }

    private void mostraErrore(String messaggio) {
        System.err.println(messaggio);
        JOptionPane.showMessageDialog(this, messaggio, "Errore di validazione", JOptionPane.ERROR_MESSAGE);
    }

    public DatiAmbiente getRisultato() {
        return risultato;
    }
}