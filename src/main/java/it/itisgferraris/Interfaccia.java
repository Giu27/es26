// Copyright (c) 2026 Giuseppe Caruso
package it.itisgferraris;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;

public class Interfaccia {
    private final Simulazione simulazione;
    private final Data data;
    private final JFrame frame;

    private JLabel labelTick;
    private JLabel labelCurrentTick;
    private JButton handleTicksButton;
    private JButton handleStartButton;
    private JButton nuovaSpecieButton;
    private JButton nuovoAmbienteButton;
    private JButton nuovoStatisticheButton;
    private Timer refreshTimer;

    public Interfaccia(Simulazione simulazione, Data data) {
        this.simulazione = simulazione;
        this.data = data;

        impostaLookAndFeel();

        frame = new JFrame("Controllo Simulazione");
        frame.setSize(360, 440);
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setResizable(false);

        JPanel root = new JPanel();
        root.setLayout(new BoxLayout(root, BoxLayout.Y_AXIS));
        root.setBorder(new EmptyBorder(14, 14, 14, 14));
        frame.setContentPane(root);
    }

    private void impostaLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Mantiene il Look and Feel predefinito se non disponibile
        }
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
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
        return panel;
    }

    private void statusBar(JPanel root) {
        JPanel statusPanel = creaBox("Stato");
        statusPanel.setLayout(new GridLayout(1, 2, 12, 0));

        labelTick = new JLabel("Tick totali: " + data.getTicks());
        labelCurrentTick = new JLabel("Tick attuale: " + data.getCurrentTick());

        Font statoFont = labelTick.getFont().deriveFont(Font.BOLD, 12.5f);
        labelTick.setFont(statoFont);
        labelCurrentTick.setFont(statoFont);

        statusPanel.add(labelTick);
        statusPanel.add(labelCurrentTick);
        root.add(statusPanel);
        root.add(Box.createVerticalStrut(10));
    }

    private void tickPrompt(JPanel root) {
        JPanel tickPanel = creaBox("Imposta durata");
        tickPanel.setLayout(new BorderLayout(8, 8));

        JLabel istruzioniDurata = new JLabel("Tempo tra due tick (s):");
        JTextField sleepField = new JTextField("3", 8);
        sleepField.setPreferredSize(new Dimension(125, 28));

        JLabel istruzioni = new JLabel("Numero di tick da eseguire:");
        JTextField ticksField = new JTextField();
        ticksField.setPreferredSize(new Dimension(100, 28));

        handleTicksButton = new JButton("Conferma tick");
        handleTicksButton.setPreferredSize(new Dimension(125, 28));

        JPanel rigaInputSleep = new JPanel(new BorderLayout(8, 0));
        rigaInputSleep.add(istruzioniDurata, BorderLayout.CENTER);
        rigaInputSleep.add(sleepField, BorderLayout.EAST);

        JPanel rigaInput = new JPanel(new BorderLayout(8, 0));
        rigaInput.add(ticksField, BorderLayout.CENTER);
        rigaInput.add(handleTicksButton, BorderLayout.EAST);

        tickPanel.add(rigaInputSleep, BorderLayout.NORTH);
        tickPanel.add(istruzioni, BorderLayout.CENTER);
        tickPanel.add(rigaInput, BorderLayout.SOUTH);

        root.add(tickPanel);
        root.add(Box.createVerticalStrut(10));

        handleTicksButton.addActionListener(e -> {
            try {
                data.setTicks(Integer.parseInt(ticksField.getText().trim()));
                data.setSleepTime((int) (parseDouble(sleepField.getText().trim()) * 1000));
                ticksField.setText("");
                handleTicksButton.setEnabled(false);
                Thread t = new Thread(simulazione);
                t.setUncaughtExceptionHandler((thread, ex) -> {
                    mostraErrore("LOG: " + ex.getMessage());
                    data.setRunning(false);
                    data.setTicks(0);
                    data.setTerminata(true);
                });
                t.start();
            } catch (NumberFormatException ex) {
                mostraErrore("Devi inserire un numero intero.");
            } catch (IllegalStateException ex) {
                mostraErrore(ex.getMessage());
            } catch (Exception ex) {
                mostraErrore("LOG: " + ex);
            }
        });
    }

    private void specieSection(JPanel root) {
        JPanel speciePanel = creaBox("Specie");
        speciePanel.setLayout(new BorderLayout(0, 6));

        nuovaSpecieButton = new JButton("Configura nuova specie...");
        nuovaSpecieButton.setPreferredSize(new Dimension(0, 34));
        speciePanel.add(nuovaSpecieButton, BorderLayout.NORTH);

        nuovaSpecieButton.addActionListener(e -> {
            FormSpecie dialogo = new FormSpecie(frame);
            dialogo.setVisible(true);

            DatiSpecie nuovaSpecie = dialogo.getRisultato();
            if (nuovaSpecie != null) {
                data.setSingolaSpecie(nuovaSpecie);
            }
            dialogo.dispose();
        });

        root.add(speciePanel);
        root.add(Box.createVerticalStrut(10));
    }

    private void ambienteSection(JPanel root) {
        JPanel ambientePanel = creaBox("Ambiente");
        ambientePanel.setLayout(new BorderLayout(0, 6));

        nuovoAmbienteButton = new JButton("Configura ambiente...");
        nuovoAmbienteButton.setPreferredSize(new Dimension(0, 34));
        ambientePanel.add(nuovoAmbienteButton, BorderLayout.NORTH);

        nuovoAmbienteButton.addActionListener(e -> {
            FormAmbiente dialogo = new FormAmbiente(frame, data.getSpecieSalvate().keySet());
            dialogo.setVisible(true);

            DatiAmbiente datiAmbiente = dialogo.getRisultato();
            if (datiAmbiente != null) {
                data.setAmbienteDisponibile(true);
                data.setDatiAmbiente(datiAmbiente);
            }
            dialogo.dispose();
        });

        root.add(ambientePanel);
        root.add(Box.createVerticalStrut(10));
    }

    private void statisticheSection(JPanel root) {
        JPanel statistichePanel = creaBox("Statistiche");
        statistichePanel.setLayout(new BorderLayout(0, 6));

        nuovoStatisticheButton = new JButton("visualizza statistiche...");
        nuovoStatisticheButton.setPreferredSize(new Dimension(0, 34));
        statistichePanel.add(nuovoStatisticheButton, BorderLayout.NORTH);

        nuovoStatisticheButton.addActionListener(e -> {
            try {
                Statistiche stats = new Statistiche(frame, data, simulazione);
                stats.setVisible(true);
            } catch (Exception ex) {
                mostraErrore(ex.getMessage());
            }
        });

        root.add(statistichePanel);
        root.add(Box.createVerticalStrut(10));
    }

    private void startButton(JPanel root) {
        JPanel controlloPanel = creaBox("Esecuzione");
        controlloPanel.setLayout(new BorderLayout());

        handleStartButton = new JButton("Avvia");
        handleStartButton.setPreferredSize(new Dimension(0, 38));
        handleStartButton.setFont(handleStartButton.getFont().deriveFont(Font.BOLD, 13f));

        controlloPanel.add(handleStartButton, BorderLayout.CENTER);
        root.add(controlloPanel);

        handleStartButton.addActionListener(e -> {
            try {
                boolean nowRunning = !data.getRunning();
                data.setRunning(nowRunning);
                if (nowRunning && nuovaSpecieButton != null) {
                    nuovaSpecieButton.setEnabled(false);
                    nuovoAmbienteButton.setEnabled(false);
                }
                handleStartButton.setText(nowRunning ? "Pausa" : "Avvia");
                simulazione.wake();
            } catch (IllegalStateException ex) {
                mostraErrore(ex.getMessage());
            }
        });
    }

    private void avviaAggiornamento() {
        refreshTimer = new Timer(100, e -> {
            labelTick.setText("Tick totali: " + data.getTicks());
            labelCurrentTick.setText("Tick attuale: " + data.getCurrentTick());

            Exception errore = data.getErrore();
            if (errore != null) {
                mostraErrore(errore.getMessage());
            }

            if (data.getTerminata()) {
                if (handleTicksButton != null) {
                    handleTicksButton.setEnabled(true);
                }
                if (nuovaSpecieButton != null) {
                    nuovaSpecieButton.setEnabled(true);
                }
                if (nuovoAmbienteButton != null) {
                    nuovoAmbienteButton.setEnabled(true);
                }
                if (handleStartButton != null) {
                    handleStartButton.setText("Avvia");
                }
                data.setTerminata(false);
                data.setAvviata(false);
            }
        });
        refreshTimer.start();
    }

    private void mostraErrore(String messaggio) {
        System.err.println(messaggio);
        JOptionPane.showMessageDialog(frame, messaggio, "Errore", JOptionPane.ERROR_MESSAGE);
    }

    public void show() {
        SwingUtilities.invokeLater(() -> {
            JPanel root = (JPanel) frame.getContentPane();
            statusBar(root);
            tickPrompt(root);
            specieSection(root);
            ambienteSection(root);
            statisticheSection(root);
            startButton(root);
            avviaAggiornamento();
            frame.pack();
            frame.setMinimumSize(frame.getSize());
            frame.setVisible(true);
        });
    }

    private double parseDouble(String testo) {
        return Double.parseDouble(testo.trim().replace(',', '.'));
    }
}