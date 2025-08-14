package transportes;

public class Metro extends Transporte implements Transportavel {
    public Metro(int capacidade, double velocidadeMaxima) {
        super(capacidade, velocidadeMaxima);
    }

    @Override
    public void transportar() {
        System.out.println("Metrô: Transportando " + capacidade + " passageiros a " + velocidadeMaxima + " km/h - Linha vermelha");
    }
}

