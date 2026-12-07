package it.itisgferraris;

public class Main {
    public static void main(String[] args) {
        Data data = new Data();
        Simulazione simulazione = new Simulazione(data);
        Interfaccia interfaccia = new Interfaccia(simulazione, data);
        interfaccia.show();
    }
}

/*  TODO RICONTROLLA TUTTE LE VALIDAZIONI E AGGIUNGI LE RISPETTIVE ECCEZIONI
    TODO SMETTERE DI ESSERE MASOCHISTA E IMPLEMENTARE DAVVERO INVECE DI ESPANDERE IL PROGETTO.DA IMPLEMENTARE:AMBIENTE, ANIMALE, STATISTICA, MAPPA
*/