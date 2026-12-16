// Copyright (c) 2026 Giuseppe Caruso
package it.itisgferraris;

import java.util.HashMap;

import it.itisgferraris.DatiSpecie.Dieta;
import it.itisgferraris.DatiSpecie.TipiRiproduzione;

// Specie di prova, pensate per i valori di default di DatiAmbiente
public class SpecieDiProva {
    public static HashMap<String, DatiSpecie> crea() {
        HashMap<String, DatiSpecie> specie = new HashMap<>();
        specie.put("Coniglio", coniglio());
        specie.put("Volpe", volpe());
        specie.put("Pesce", pesce());
        return specie;
    }

    // Erbivoro terrestre diurno: preda della volpe
    private static DatiSpecie coniglio() {
        DatiSpecie s = new DatiSpecie();
        s.setNome("Coniglio");
        s.setDiurno(true);
        s.setNotturno(false);
        s.setTerrestre(true);
        s.setTemperaturaMinima(-10);
        s.setTemperaturaMassima(35);

        s.setDieta(Dieta.ERBIVORO);
        s.setCiboRichiesto(5);            // max cibo assunto per tick
        s.setAcquaRichiesta(0.5);
        s.setVelocitaBase(1.0);
        s.setEnergiaMassima(100);
        s.setConsumoEnergiaBase(1.0);
        s.setEfficienzaAssimilazione(1.0);

        s.setRaggioVisivo(5);
        s.setRaggioInterazione(1);
        s.setFattoreVisivoFuoriTurno(0.5);

        s.setTipoRiproduzione(TipiRiproduzione.VIVIPARO);
        s.setFigliMedi(2);
        s.setProbabilitaRiproduzione(0.6);
        s.setProbabilitaFemmina(0.5);
        s.setEtaMaturita(72);             // 3 giorni
        s.setEtaMassima(1500);
        return s;
    }

    // Carnivoro terrestre notturno: caccia i conigli
    private static DatiSpecie volpe() {
        DatiSpecie s = new DatiSpecie();
        s.setNome("Volpe");
        s.setDiurno(false);
        s.setNotturno(true);
        s.setTerrestre(true);
        s.setTemperaturaMinima(-15);
        s.setTemperaturaMassima(35);

        s.setDieta(Dieta.CARNIVORO);
        s.setCiboRichiesto(0);            // non usato: mangia solo prede
        s.setAcquaRichiesta(0.5);
        s.setVelocitaBase(1.5);
        s.setEnergiaMassima(200);
        s.setConsumoEnergiaBase(1.0);
        s.setEfficienzaAssimilazione(0.6); // un coniglio dà 100 * 0.6 = 60 energia

        s.setRaggioVisivo(8);
        s.setRaggioInterazione(1);
        s.setFattoreVisivoFuoriTurno(0.5);

        s.setTipoRiproduzione(TipiRiproduzione.VIVIPARO);
        s.setFigliMedi(2);
        s.setProbabilitaRiproduzione(0.01);
        s.setProbabilitaFemmina(0.5);
        s.setEtaMaturita(120);            // 5 giorni
        s.setEtaMassima(2000);
        s.aggiungiPreda("Coniglio", 1.0);
        return s;
    }

    // Erbivoro d'acqua dolce sempre attivo: non ha bisogno di bere
    private static DatiSpecie pesce() {
        DatiSpecie s = new DatiSpecie();
        s.setNome("Pesce");
        s.setDiurno(true);
        s.setNotturno(true);
        s.setAcquaDolce(true);
        s.setTemperaturaMinima(2);
        s.setTemperaturaMassima(28);

        s.setDieta(Dieta.ERBIVORO);
        s.setCiboRichiesto(2);
        s.setAcquaRichiesta(0);           // vive nell'acqua: niente sete
        s.setVelocitaBase(1.0);
        s.setEnergiaMassima(60);
        s.setConsumoEnergiaBase(0.5);
        s.setEfficienzaAssimilazione(1.0);

        s.setRaggioVisivo(4);
        s.setRaggioInterazione(1);

        s.setTipoRiproduzione(TipiRiproduzione.OVIPARO);
        s.setFigliMedi(3);
        s.setProbabilitaRiproduzione(0.02);
        s.setProbabilitaFemmina(0.5);
        s.setEtaMaturita(48);             // 2 giorni
        s.setEtaMassima(1000);
        return s;
    }
}