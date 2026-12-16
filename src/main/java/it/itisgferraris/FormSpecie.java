// Copyright (c) 2026 Giuseppe Caruso
package it.itisgferraris;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;

public class FormSpecie extends JDialog {
    private DatiSpecie risultato = null;

    // Campi generali ed enum
    private final JTextField txtNome = new JTextField(18);
    private final JComboBox<DatiSpecie.Dieta> cmbDieta = new JComboBox<>(DatiSpecie.Dieta.values());
    private final JComboBox<DatiSpecie.TipiRiproduzione> cmbRiproduzione = new JComboBox<>(DatiSpecie.TipiRiproduzione.values());

    // Flag booleani (attività e habitat)
    private final JCheckBox chkDiurno = new JCheckBox("Diurno");
    private final JCheckBox chkNotturno = new JCheckBox("Notturno");
    private final JCheckBox chkVolante = new JCheckBox("Volante");
    private final JCheckBox chkTerrestre = new JCheckBox("Terrestre");
    private final JCheckBox chkAcquaDolce = new JCheckBox("Acqua dolce");
    private final JCheckBox chkAcquaSalata = new JCheckBox("Acqua salata");

    // Parametri numerici (double / int)
    private final JTextField txtCiboRichiesto = new JTextField("10.0", 8);
    private final JTextField txtAcquaRichiesta = new JTextField("10.0", 8);
    private final JTextField txtVelocitaBase = new JTextField("1.0", 8);
    private final JTextField txtEnergiaMassima = new JTextField("100.0", 8);
    private final JTextField txtConsumoEnergiaBase = new JTextField("1.0", 8);
    private final JTextField txtEfficienzaAssimilazione = new JTextField("0.8", 8);
    private final JTextField txtTemperaturaMinima = new JTextField("-10.0", 8);
    private final JTextField txtTemperaturaMassima = new JTextField("40.0", 8);

    // Sensi e movimento (celle)
    private final JSpinner spnRaggioVisivo = new JSpinner(new SpinnerNumberModel(5, 0, 1000, 1));
    private final JSpinner spnRaggioInterazione = new JSpinner(new SpinnerNumberModel(1, 0, 1000, 1));
    private final JTextField txtFattoreVisivoFuoriTurno = new JTextField("0.5", 8);

    private final JSpinner spnFigliMedi = new JSpinner(new SpinnerNumberModel(2, 0, 1000, 1));
    private final JTextField txtProbRiproduzione = new JTextField("0.5", 8);
    private final JTextField txtProbFemmina = new JTextField("0.5", 8);
    private final JSpinner spnEtaMaturita = new JSpinner(new SpinnerNumberModel(1, 0, 10000, 1));
    private final JSpinner spnEtaMassima = new JSpinner(new SpinnerNumberModel(10, 0, 10000, 1));

    // Tabella per predeCacciate (Map<String, Double>)
    private final DefaultTableModel modelloPrede = new DefaultTableModel(new Object[]{"Preda", "Valore"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }

        @Override
        public Class<?> getColumnClass(int columnIndex) {
            return columnIndex == 1 ? Double.class : String.class;
        }
    };

    private final JTable tabellaPrede = new JTable(modelloPrede);
    private final JTextField txtNomePreda = new JTextField(12);
    private final JTextField txtValorePreda = new JTextField("1.0", 7);

    public FormSpecie(Frame frame) {
        super(frame, "Nuova Specie", true);
        setSize(640, 560);
        setLocationRelativeTo(frame);
        setLayout(new BorderLayout(10, 10));

        JTabbedPane tabPane = new JTabbedPane();
        tabPane.addTab("Generale & Habitat", creaPannelloGenerale());
        tabPane.addTab("Fisiologia & Riproduzione", creaPannelloFisiologia());
        tabPane.addTab("Sensi & Movimento", creaPannelloSensi());
        tabPane.addTab("Prede Cacciate", creaPannelloPrede());

        add(tabPane, BorderLayout.CENTER);
        add(creaPannelloBottoni(), BorderLayout.SOUTH);
    }

    private JPanel creaPannelloGenerale() {
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel form = new JPanel(new GridLayout(3, 2, 8, 8));
        form.add(new JLabel("Nome specie:"));
        form.add(txtNome);
        form.add(new JLabel("Dieta:"));
        form.add(cmbDieta);
        form.add(new JLabel("Tipo riproduzione:"));
        form.add(cmbRiproduzione);

        JPanel flagPanel = new JPanel(new GridLayout(2, 3, 8, 8));
        flagPanel.setBorder(BorderFactory.createTitledBorder("Attività e Habitat"));
        flagPanel.add(chkDiurno);
        flagPanel.add(chkNotturno);
        flagPanel.add(chkVolante);
        flagPanel.add(chkTerrestre);
        flagPanel.add(chkAcquaDolce);
        flagPanel.add(chkAcquaSalata);

        p.add(form, BorderLayout.NORTH);
        p.add(flagPanel, BorderLayout.CENTER);
        return p;
    }

    private JPanel creaPannelloFisiologia() {
        JPanel p = new JPanel(new GridLayout(12, 2, 8, 6));
        p.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        p.add(new JLabel("Cibo richiesto:"));
        p.add(txtCiboRichiesto);
        p.add(new JLabel("Acqua richiesta:"));
        p.add(txtAcquaRichiesta);
        p.add(new JLabel("Energia massima:"));
        p.add(txtEnergiaMassima);
        p.add(new JLabel("Consumo energia base:"));
        p.add(txtConsumoEnergiaBase);
        p.add(new JLabel("Efficienza assimilazione:"));
        p.add(txtEfficienzaAssimilazione);
        p.add(new JLabel("Figli medi:"));
        p.add(spnFigliMedi);
        p.add(new JLabel("Probabilità riproduzione:"));
        p.add(txtProbRiproduzione);
        p.add(new JLabel("Probabilità nasca una femmina: (Ignorato se asessuato)"));
        p.add(txtProbFemmina);
        p.add(new JLabel("Età maturità:"));
        p.add(spnEtaMaturita);
        p.add(new JLabel("Età massima:"));
        p.add(spnEtaMassima);
        p.add(new JLabel("Temperatura minima (°C):"));
        p.add(txtTemperaturaMinima);
        p.add(new JLabel("Temperatura massima (°C):"));
        p.add(txtTemperaturaMassima);

        return p;
    }

    private JPanel creaPannelloSensi() {
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel form = new JPanel(new GridLayout(4, 2, 8, 8));
        form.add(new JLabel("Velocità base (celle/tick):"));
        form.add(txtVelocitaBase);
        form.add(new JLabel("Raggio visivo (celle):"));
        form.add(spnRaggioVisivo);
        form.add(new JLabel("Raggio di interazione (celle):"));
        form.add(spnRaggioInterazione);
        form.add(new JLabel("Visibilità fuori turno (0-1):"));
        form.add(txtFattoreVisivoFuoriTurno);

        JLabel nota = new JLabel("<html><b>Raggio visivo:</b> fino a dove l'animale individua cibo, acqua, prede, "
                + "predatori e partner.<br><br><b>Raggio di interazione:</b> distanza entro cui può mangiare, bere, "
                + "attaccare o riprodursi (0 = stessa cella).<br><br><b>Visibilità fuori turno:</b> frazione del raggio "
                + "visivo mantenuta nella fase opposta al proprio turno (es. specie diurna di notte). "
                + "Con 1.0 non c'è penalità; ha effetto solo se la specie è solo diurna o solo notturna.</html>");
        nota.setVerticalAlignment(SwingConstants.TOP);

        p.add(form, BorderLayout.NORTH);
        p.add(nota, BorderLayout.CENTER);
        return p;
    }

    private JPanel creaPannelloPrede() {
        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel aggiungiPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnAggiungi = new JButton("Aggiungi preda");
        JButton btnRimuovi = new JButton("Rimuovi selezionata");

        aggiungiPanel.add(new JLabel("Nome:"));
        aggiungiPanel.add(txtNomePreda);
        aggiungiPanel.add(new JLabel("Valore:"));
        aggiungiPanel.add(txtValorePreda);
        aggiungiPanel.add(btnAggiungi);
        aggiungiPanel.add(btnRimuovi);

        btnAggiungi.addActionListener(e -> aggiungiPreda());
        btnRimuovi.addActionListener(e -> {
            int riga = tabellaPrede.getSelectedRow();
            if (riga != -1) {
                modelloPrede.removeRow(riga);
            }
        });

        p.add(aggiungiPanel, BorderLayout.NORTH);
        p.add(new JScrollPane(tabellaPrede), BorderLayout.CENTER);
        return p;
    }

    private void aggiungiPreda() {
        String preda = txtNomePreda.getText().trim();
        if (preda.isEmpty()) {
            mostraErrore("Inserisci il nome della preda.");
            return;
        }
        try {
            double valore = parseDouble(txtValorePreda.getText());
            if (valore < 0 || Double.isNaN(valore) || Double.isInfinite(valore)) {
                mostraErrore("Il valore deve essere un numero non negativo.");
                return;
            }

            for (int i = 0; i < modelloPrede.getRowCount(); i++) {
                Object cella = modelloPrede.getValueAt(i, 0);
                if (cella != null && cella.toString().equalsIgnoreCase(preda)) {
                    modelloPrede.setValueAt(valore, i, 1);
                    txtNomePreda.setText("");
                    txtNomePreda.requestFocus();
                    return;
                }
            }
            modelloPrede.addRow(new Object[]{preda, valore});
            txtNomePreda.setText("");
            txtNomePreda.requestFocus();
        } catch (NumberFormatException ex) {
            mostraErrore("Il valore della preda deve essere un numero valido (es. 1.5).");
        }
    }

    private JPanel creaPannelloBottoni() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnAnnulla = new JButton("Annulla");
        JButton btnSalva = new JButton("Crea Specie");

        getRootPane().setDefaultButton(btnSalva);

        btnAnnulla.addActionListener(e -> {
            risultato = null;
            setVisible(false);
        });

        btnSalva.addActionListener(e -> {
            DatiSpecie costruita = validaECostruisci();
            if (costruita != null) {
                risultato = costruita;
                setVisible(false);
            }
        });

        p.add(btnAnnulla);
        p.add(btnSalva);
        return p;
    }

    private DatiSpecie validaECostruisci() {
        String nome = txtNome.getText().trim();
        if (nome.isEmpty()) {
            mostraErrore("Il campo 'Nome' è obbligatorio.");
            return null;
        }

        int etaMaturita = (Integer) spnEtaMaturita.getValue();
        int etaMassima = (Integer) spnEtaMassima.getValue();
        if (etaMaturita > etaMassima) {
            mostraErrore("L'età di maturità non può superare l'età massima.");
            return null;
        }

        try {
            double temperaturaMinima = parseDouble(txtTemperaturaMinima.getText());
            double temperaturaMassima = parseDouble(txtTemperaturaMassima.getText());

            if (Double.isNaN(temperaturaMinima) || Double.isInfinite(temperaturaMinima)
                    || Double.isNaN(temperaturaMassima) || Double.isInfinite(temperaturaMassima)) {
                mostraErrore("Le temperature devono essere numeri finiti.");
                return null;
            }

            if (temperaturaMinima > temperaturaMassima) {
                mostraErrore("La temperatura minima non può superare la massima.");
                return null;
            }

            double ciboRichiesto = parseDouble(txtCiboRichiesto.getText());
            double acquaRichiesta = parseDouble(txtAcquaRichiesta.getText());
            double velocitaBase = parseDouble(txtVelocitaBase.getText());
            double energiaMassima = parseDouble(txtEnergiaMassima.getText());
            double consumoEnergiaBase = parseDouble(txtConsumoEnergiaBase.getText());
            double efficienzaAssimilazione = parseDouble(txtEfficienzaAssimilazione.getText());
            double probRiproduzione = parseDouble(txtProbRiproduzione.getText());
            double probFemmina = parseDouble(txtProbFemmina.getText());
            double fattoreFuoriTurno = parseDouble(txtFattoreVisivoFuoriTurno.getText());

            if (Double.isNaN(fattoreFuoriTurno) || fattoreFuoriTurno < 0 || fattoreFuoriTurno > 1) {
                mostraErrore("La visibilità fuori turno deve essere compresa tra 0 e 1.");
                return null;
            }

            int raggioVisivo = (Integer) spnRaggioVisivo.getValue();
            int raggioInterazione = (Integer) spnRaggioInterazione.getValue();
            if (raggioInterazione > raggioVisivo) {
                mostraErrore("Il raggio di interazione non può superare il raggio visivo.");
                return null;
            }

            Map<String, Double> prede = new HashMap<>();
            for (int i = 0; i < modelloPrede.getRowCount(); i++) {
                String chiave = modelloPrede.getValueAt(i, 0).toString();
                double valore = ((Number) modelloPrede.getValueAt(i, 1)).doubleValue();
                prede.put(chiave, valore);
            }

            DatiSpecie specie = new DatiSpecie();
            specie.setNome(nome);
            specie.setDiurno(chkDiurno.isSelected());
            specie.setNotturno(chkNotturno.isSelected());
            specie.setVolante(chkVolante.isSelected());
            specie.setTerrestre(chkTerrestre.isSelected());
            specie.setAcquaDolce(chkAcquaDolce.isSelected());
            specie.setAcquaSalata(chkAcquaSalata.isSelected());
            specie.setTemperaturaMinima(temperaturaMinima);
            specie.setTemperaturaMassima(temperaturaMassima);

            specie.setCiboRichiesto(ciboRichiesto);
            specie.setAcquaRichiesta(acquaRichiesta);
            specie.setVelocitaBase(velocitaBase);
            specie.setEnergiaMassima(energiaMassima);
            specie.setConsumoEnergiaBase(consumoEnergiaBase);
            specie.setEfficienzaAssimilazione(efficienzaAssimilazione);

            specie.setFigliMedi((Integer) spnFigliMedi.getValue());
            specie.setProbabilitaRiproduzione(probRiproduzione);
            specie.setProbabilitaFemmina(probFemmina);
            specie.setEtaMaturita(etaMaturita);
            specie.setEtaMassima(etaMassima);

            specie.setRaggioVisivo(raggioVisivo);
            specie.setRaggioInterazione(raggioInterazione);
            specie.setFattoreVisivoFuoriTurno(fattoreFuoriTurno);

            specie.setTipoRiproduzione((DatiSpecie.TipiRiproduzione) cmbRiproduzione.getSelectedItem());
            specie.setDieta((DatiSpecie.Dieta) cmbDieta.getSelectedItem());
            specie.setPredeCacciate(prede);

            return specie;
        } catch (NumberFormatException ex) {
            mostraErrore("Controlla i campi numerici: inserisci numeri validi (es. 12.5).");
            return null;
        } catch (IllegalArgumentException ex) {
            // Valori rifiutati dai setter di DatiSpecie (es. probabilità fuori da 0-1)
            mostraErrore(ex.getMessage());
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

    public DatiSpecie getRisultato() {
        return risultato;
    }
}