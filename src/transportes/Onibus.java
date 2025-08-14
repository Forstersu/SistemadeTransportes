package transportes;

public class Onibus extends Transporte implements Transportavel {
    public Onibus(int capacidade, double velocidadeMaxima) {
        super(capacidade, velocidadeMaxima);
    }

    @Override
    public void transportar() {
        System.out.println("Ônibus: Transportando " + capacidade + " passageiros a " + velocidadeMaxima + " km/h - Linha circular");
    }
}

