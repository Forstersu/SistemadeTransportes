package transportes;

public class Taxi extends Transporte implements Transportavel {
    public Taxi(int capacidade, double velocidadeMaxima) {
        super(capacidade, velocidadeMaxima);
    }

    @Override
    public void transportar() {
        System.out.println("Táxi: Transportando " + capacidade + " passageiro(s) a " + velocidadeMaxima + " km/h - Corrida local");
    }
}
