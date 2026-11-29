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
    private final JTextField txtVelocitaBase = new JTextField("5.0", 8);
    private final JTextField txtEnergiaMassima = new JTextField("100.0", 8);
    private final JTextField txtConsumoEnergiaBase = new JTextField("1.0", 8);
    private final JTextField txtEfficienzaAssimilazione = new JTextField("0.8", 8);

    private final JSpinner spnFigliMedi = new JSpinner(new SpinnerNumberModel(2, 0, 1000, 1));
    private final JTextField txtProbRiproduzione = new JTextField("0.5", 8);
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
        JPanel p = new JPanel(new GridLayout(10, 2, 8, 6));
        p.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        p.add(new JLabel("Cibo richiesto:"));
        p.add(txtCiboRichiesto);
        p.add(new JLabel("Acqua richiesta:"));
        p.add(txtAcquaRichiesta);
        p.add(new JLabel("Velocità base:"));
        p.add(txtVelocitaBase);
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
        p.add(new JLabel("Età maturità:"));
        p.add(spnEtaMaturita);
        p.add(new JLabel("Età massima:"));
        p.add(spnEtaMassima);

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
            double ciboRichiesto = parseDouble(txtCiboRichiesto.getText());
            double acquaRichiesta = parseDouble(txtAcquaRichiesta.getText());
            double velocitaBase = parseDouble(txtVelocitaBase.getText());
            double energiaMassima = parseDouble(txtEnergiaMassima.getText());
            double consumoEnergiaBase = parseDouble(txtConsumoEnergiaBase.getText());
            double efficienzaAssimilazione = parseDouble(txtEfficienzaAssimilazione.getText());
            double probRiproduzione = parseDouble(txtProbRiproduzione.getText());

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

            specie.setCiboRichiesto(ciboRichiesto);
            specie.setAcquaRichiesta(acquaRichiesta);
            specie.setVelocitaBase(velocitaBase);
            specie.setEnergiaMassima(energiaMassima);
            specie.setConsumoEnergiaBase(consumoEnergiaBase);
            specie.setEfficienzaAssimilazione(efficienzaAssimilazione);

            specie.setFigliMedi((Integer) spnFigliMedi.getValue());
            specie.setProbabilitaRiproduzione(probRiproduzione);
            specie.setEtaMaturita(etaMaturita);
            specie.setEtaMassima(etaMassima);

            specie.setTipoRiproduzione((DatiSpecie.TipiRiproduzione) cmbRiproduzione.getSelectedItem());
            specie.setDieta((DatiSpecie.Dieta) cmbDieta.getSelectedItem());
            specie.setPredeCacciate(prede);

            return specie;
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

    public DatiSpecie getRisultato() {
        return risultato;
    }
}
