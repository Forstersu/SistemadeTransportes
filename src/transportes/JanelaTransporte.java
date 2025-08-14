package transportes;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class JanelaTransporte extends JFrame {

    private final JComboBox<String> cmbTipo;
    private final JSpinner spCapacidade;
    private final JSpinner spVelocidade;
    private final JTable tabela;
    private final DefaultTableModel modeloTabela;
    private final JTextArea areaLog;

    private final List<Transportavel> transportes = new ArrayList<>();

    public JanelaTransporte() {
        setTitle("Sistema de Transporte Público");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(920, 600);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBorder(new EmptyBorder(16, 16, 16, 16));
        setContentPane(root);

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);
        c.anchor = GridBagConstraints.WEST;

        JLabel lblTipo = new JLabel("Tipo:");
        JLabel lblCapacidade = new JLabel("Capacidade:");
        JLabel lblVelocidade = new JLabel("Velocidade máx. (km/h):");

        cmbTipo = new JComboBox<>(new String[]{"Ônibus", "Metrô", "Táxi"});
        spCapacidade = new JSpinner(new SpinnerNumberModel(50, 1, 1000, 1));
        spVelocidade = new JSpinner(new SpinnerNumberModel(80.0, 1.0, 500.0, 1.0));

        JButton btnAdicionar = novoBotao("Adicionar");
        JButton btnRemover = novoBotao("Remover selecionado");
        JButton btnTransportar = novoBotao("Transportar todos");
        JButton btnLimparLog = novoBotao("Limpar log");

        c.gridx = 0; c.gridy = 0; form.add(lblTipo, c);
        c.gridx = 1; c.gridy = 0; form.add(cmbTipo, c);

        c.gridx = 0; c.gridy = 1; form.add(lblCapacidade, c);
        c.gridx = 1; c.gridy = 1; form.add(spCapacidade, c);

        c.gridx = 0; c.gridy = 2; form.add(lblVelocidade, c);
        c.gridx = 1; c.gridy = 2; form.add(spVelocidade, c);

        JPanel acoes = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        acoes.add(btnAdicionar);
        acoes.add(btnRemover);
        acoes.add(btnTransportar);
        acoes.add(btnLimparLog);

        c.gridx = 0; c.gridy = 3; c.gridwidth = 2; form.add(acoes, c);

        root.add(form, BorderLayout.NORTH);

        String[] colunas = {"Tipo", "Capacidade", "Velocidade (km/h)", "Detalhe"};
        modeloTabela = new DefaultTableModel(colunas, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        tabela = new JTable(modeloTabela);
        tabela.setRowHeight(26);
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollTabela = new JScrollPane(tabela);
        scrollTabela.setBorder(BorderFactory.createTitledBorder("Transportes cadastrados"));
        root.add(scrollTabela, BorderLayout.CENTER);

        areaLog = new JTextArea(6, 20);
        areaLog.setEditable(false);
        areaLog.setLineWrap(true);
        areaLog.setWrapStyleWord(true);
        JScrollPane scrollLog = new JScrollPane(areaLog);
        scrollLog.setBorder(BorderFactory.createTitledBorder("Log de operações"));
        root.add(scrollLog, BorderLayout.SOUTH);

        btnAdicionar.addActionListener(e -> adicionarTransporte());
        btnRemover.addActionListener(e -> removerSelecionado());
        btnTransportar.addActionListener(e -> transportarTodos());
        btnLimparLog.addActionListener(e -> areaLog.setText(""));

        // Exemplo inicial
        adicionarTransporte("Ônibus", 50, 80.0);
        adicionarTransporte("Metrô", 300, 90.0);
        adicionarTransporte("Táxi", 4, 100.0);
    }

    private JButton novoBotao(String texto) {
        JButton b = new JButton(texto);
        b.setFont(b.getFont().deriveFont(Font.BOLD, 14f));
        b.setFocusPainted(false);
        b.setMargin(new Insets(10, 16, 10, 16));
        return b;
    }

    private void adicionarTransporte() {
        String tipo = (String) cmbTipo.getSelectedItem();
        int capacidade = ((Number) spCapacidade.getValue()).intValue();
        double vel = ((Number) spVelocidade.getValue()).doubleValue();

        // Validações de capacidade
        if ("Táxi".equals(tipo) && capacidade > 4) {
            JOptionPane.showMessageDialog(this, "A capacidade do táxi não pode ser maior que 4.", "Erro", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if ("Ônibus".equals(tipo) && capacidade > 70) {
            JOptionPane.showMessageDialog(this, "A capacidade do ônibus não pode ser maior que 70.", "Erro", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Validação de velocidade
        if (vel > 120.0) {
            JOptionPane.showMessageDialog(this, "A velocidade máxima permitida é 120 km/h.", "Erro", JOptionPane.ERROR_MESSAGE);
            return;
        }

        adicionarTransporte(tipo, capacidade, vel);
    }

    private void adicionarTransporte(String tipo, int capacidade, double vel) {
        Transportavel t;
        String detalhe;

        switch (tipo) {
            case "Ônibus":
                t = new Onibus(capacidade, vel);
                detalhe = "Linha circular";
                break;
            case "Metrô":
                t = new Metro(capacidade, vel);
                detalhe = "Linha vermelha";
                break;
            default:
                t = new Taxi(capacidade, vel);
                detalhe = "Corrida local";
                break;
        }

        transportes.add(t);
        modeloTabela.addRow(new Object[]{tipo, capacidade, String.format("%.1f", vel), detalhe});
        log("Adicionado: %s (cap=%d, vel=%.1f km/h).", tipo, capacidade, vel);
    }

    private void removerSelecionado() {
        int idx = tabela.getSelectedRow();
        if (idx < 0) {
            JOptionPane.showMessageDialog(this, "Selecione uma linha para remover.", "Atenção", JOptionPane.WARNING_MESSAGE);
            return;
        }
        transportes.remove(idx);
        modeloTabela.removeRow(idx);
        log("Removido transporte na linha %d.", idx + 1);
    }

    private void transportarTodos() {
        if (transportes.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nenhum transporte cadastrado.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        log("== Iniciando transporte de %d item(ns) ==", transportes.size());
        for (Transportavel t : transportes) {
            t.transportar();
            log(mensagemDoTransporte(t));
        }
        log("== Fim ==");
    }

    private String mensagemDoTransporte(Transportavel t) {
        if (t instanceof Onibus) {
            Onibus o = (Onibus) t;
            return String.format("Ônibus: Transportando %d passageiros a %.1f km/h - Linha circular", o.capacidade, o.velocidadeMaxima);
        } else if (t instanceof Metro) {
            Metro m = (Metro) t;
            return String.format("Metrô: Transportando %d passageiros a %.1f km/h - Linha vermelha", m.capacidade, m.velocidadeMaxima);
        } else if (t instanceof Taxi) {
            Taxi x = (Taxi) t;
            return String.format("Táxi: Transportando %d passageiro(s) a %.1f km/h - Corrida local", x.capacidade, x.velocidadeMaxima);
        }
        return "Transporte desconhecido.";
    }

    private void log(String fmt, Object... args) {
        areaLog.append(String.format(fmt, args) + "\n");
        areaLog.setCaretPosition(areaLog.getDocument().getLength());
    }
}
