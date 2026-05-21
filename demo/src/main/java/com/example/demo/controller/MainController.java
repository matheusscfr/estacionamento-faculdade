package com.example.demo.controller;

import com.example.demo.dao.MovimentacaoDAO;
import com.example.demo.dao.VagaDAO;
import com.example.demo.dao.VeiculoDAO;
import com.example.demo.model.Caminhonete;
import com.example.demo.model.Carro;
import com.example.demo.model.Moto;
import com.example.demo.model.Movimentacao;
import com.example.demo.model.Vaga;
import com.example.demo.model.Veiculo;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.net.URL;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;

public class MainController implements Initializable {

    private static final DateTimeFormatter DTF = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    // ---- Tab Cadastro ----
    @FXML private TextField txtPlaca;
    @FXML private TextField txtModelo;
    @FXML private TextField txtCor;
    @FXML private ComboBox<String> cbTipo;
    @FXML private Label lblMsgCadastro;
    @FXML private TableView<Veiculo> tabelaVeiculos;
    @FXML private TableColumn<Veiculo, String> colVeiculoPlaca;
    @FXML private TableColumn<Veiculo, String> colVeiculoModelo;
    @FXML private TableColumn<Veiculo, String> colVeiculoCor;
    @FXML private TableColumn<Veiculo, String> colVeiculoTipo;

    // ---- Tab Entrada ----
    @FXML private ComboBox<Veiculo> cbVeiculoEntrada;
    @FXML private ComboBox<Vaga> cbVagaEntrada;
    @FXML private Label lblMsgEntrada;

    // ---- Tab Saída ----
    @FXML private ComboBox<Veiculo> cbVeiculoSaida;
    @FXML private Label lblEntradaSaida;
    @FXML private Label lblVagaSaida;
    @FXML private Label lblMsgSaida;

    // ---- Tab Estacionados ----
    @FXML private TableView<Movimentacao> tabelaEstacionados;
    @FXML private TableColumn<Movimentacao, String> colEstPlaca;
    @FXML private TableColumn<Movimentacao, String> colEstModelo;
    @FXML private TableColumn<Movimentacao, String> colEstCor;
    @FXML private TableColumn<Movimentacao, String> colEstTipo;
    @FXML private TableColumn<Movimentacao, String> colEstVaga;
    @FXML private TableColumn<Movimentacao, String> colEstEntrada;

    // ---- Tab Histórico ----
    @FXML private TableView<Movimentacao> tabelaHistorico;
    @FXML private TableColumn<Movimentacao, String> colHistPlaca;
    @FXML private TableColumn<Movimentacao, String> colHistModelo;
    @FXML private TableColumn<Movimentacao, String> colHistTipo;
    @FXML private TableColumn<Movimentacao, String> colHistVaga;
    @FXML private TableColumn<Movimentacao, String> colHistEntrada;
    @FXML private TableColumn<Movimentacao, String> colHistSaida;
    @FXML private TableColumn<Movimentacao, String> colHistValor;
    @FXML private TableColumn<Movimentacao, String> colHistDuracao;

    private final VeiculoDAO veiculoDAO           = new VeiculoDAO();
    private final VagaDAO vagaDAO                 = new VagaDAO();
    private final MovimentacaoDAO movimentacaoDAO = new MovimentacaoDAO();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        configurarComboBoxes();
        configurarColunas();
        atualizarTudo();
    }

    // -------------------------------------------------------------------------
    // Configuração inicial
    // -------------------------------------------------------------------------

    private void configurarComboBoxes() {
        cbTipo.setItems(FXCollections.observableArrayList("CARRO", "MOTO", "CAMINHONETE"));
        cbTipo.getSelectionModel().selectFirst();

        cbVeiculoEntrada.setCellFactory(lv -> celulaVeiculo());
        cbVeiculoEntrada.setButtonCell(celulaVeiculo());

        cbVeiculoSaida.setCellFactory(lv -> celulaVeiculo());
        cbVeiculoSaida.setButtonCell(celulaVeiculo());

        cbVagaEntrada.setCellFactory(lv -> celulaVaga());
        cbVagaEntrada.setButtonCell(celulaVaga());

        cbVeiculoSaida.getSelectionModel().selectedItemProperty().addListener((obs, antigo, novo) -> {
            if (novo != null) {
                Optional<Movimentacao> mov = movimentacaoDAO.buscarEntradaAtiva(novo.getId());
                mov.ifPresentOrElse(m -> {
                    lblEntradaSaida.setText(m.getDataEntrada().format(DTF));
                    lblVagaSaida.setText("Vaga " + m.getVaga().getNumero());
                }, () -> {
                    lblEntradaSaida.setText("-");
                    lblVagaSaida.setText("-");
                });
            } else {
                lblEntradaSaida.setText("-");
                lblVagaSaida.setText("-");
            }
        });
    }

    private ListCell<Veiculo> celulaVeiculo() {
        return new ListCell<>() {
            @Override
            protected void updateItem(Veiculo v, boolean empty) {
                super.updateItem(v, empty);
                setText(empty || v == null ? null : v.getPlaca() + " — " + v.getModelo() + " (" + v.getTipo() + ")");
            }
        };
    }

    private ListCell<Vaga> celulaVaga() {
        return new ListCell<>() {
            @Override
            protected void updateItem(Vaga v, boolean empty) {
                super.updateItem(v, empty);
                setText(empty || v == null ? null : "Vaga " + v.getNumero());
            }
        };
    }

    private void configurarColunas() {
        colVeiculoPlaca.setCellValueFactory(d  -> new SimpleStringProperty(d.getValue().getPlaca()));
        colVeiculoModelo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getModelo()));
        colVeiculoCor.setCellValueFactory(d    -> new SimpleStringProperty(d.getValue().getCor()));
        colVeiculoTipo.setCellValueFactory(d   -> new SimpleStringProperty(d.getValue().getTipo()));

        colEstPlaca.setCellValueFactory(d    -> str(d.getValue().getVeiculo(), v -> v.getPlaca()));
        colEstModelo.setCellValueFactory(d   -> str(d.getValue().getVeiculo(), v -> v.getModelo()));
        colEstCor.setCellValueFactory(d      -> str(d.getValue().getVeiculo(), v -> v.getCor()));
        colEstTipo.setCellValueFactory(d     -> str(d.getValue().getVeiculo(), v -> v.getTipo()));
        colEstVaga.setCellValueFactory(d     -> new SimpleStringProperty(
                d.getValue().getVaga() != null ? "Vaga " + d.getValue().getVaga().getNumero() : ""));
        colEstEntrada.setCellValueFactory(d  -> new SimpleStringProperty(
                d.getValue().getDataEntrada() != null ? d.getValue().getDataEntrada().format(DTF) : ""));

        colHistPlaca.setCellValueFactory(d   -> str(d.getValue().getVeiculo(), v -> v.getPlaca()));
        colHistModelo.setCellValueFactory(d  -> str(d.getValue().getVeiculo(), v -> v.getModelo()));
        colHistTipo.setCellValueFactory(d    -> str(d.getValue().getVeiculo(), v -> v.getTipo()));
        colHistVaga.setCellValueFactory(d    -> new SimpleStringProperty(
                d.getValue().getVaga() != null ? "Vaga " + d.getValue().getVaga().getNumero() : ""));
        colHistEntrada.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getDataEntrada() != null ? d.getValue().getDataEntrada().format(DTF) : ""));
        colHistSaida.setCellValueFactory(d   -> new SimpleStringProperty(
                d.getValue().getDataSaida() != null ? d.getValue().getDataSaida().format(DTF) : "Em andamento"));
        colHistValor.setCellValueFactory(d   -> new SimpleStringProperty(
                d.getValue().getDataSaida() != null
                        ? String.format("R$ %.2f", d.getValue().getValorPago()) : "-"));
        colHistDuracao.setCellValueFactory(d -> {
            Movimentacao m = d.getValue();
            if (m.getDataEntrada() == null) return new SimpleStringProperty("-");
            LocalDateTime fim = m.getDataSaida() != null ? m.getDataSaida() : LocalDateTime.now();
            long mins = ChronoUnit.MINUTES.between(m.getDataEntrada(), fim);
            return new SimpleStringProperty(mins / 60 + "h " + mins % 60 + "min");
        });

        tabelaVeiculos.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tabelaEstacionados.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tabelaHistorico.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
    }

    private interface Extrator {
        String extrair(Veiculo v);
    }

    private SimpleStringProperty str(Veiculo v, Extrator e) {
        return new SimpleStringProperty(v != null ? e.extrair(v) : "");
    }

    // -------------------------------------------------------------------------
    // Ações — Tab Cadastro
    // -------------------------------------------------------------------------

    @FXML
    private void cadastrarVeiculo() {
        String placa  = txtPlaca.getText().trim().toUpperCase();
        String modelo = txtModelo.getText().trim();
        String cor    = txtCor.getText().trim();
        String tipo   = cbTipo.getValue();

        if (placa.isEmpty() || modelo.isEmpty() || cor.isEmpty()) {
            msg(lblMsgCadastro, "Preencha todos os campos.", true);
            return;
        }
        if (veiculoDAO.existePlaca(placa)) {
            msg(lblMsgCadastro, "Placa já cadastrada no sistema!", true);
            return;
        }

        Veiculo v = switch (tipo) {
            case "MOTO"        -> new Moto(placa, modelo, cor);
            case "CAMINHONETE" -> new Caminhonete(placa, modelo, cor);
            default            -> new Carro(placa, modelo, cor);
        };
        veiculoDAO.salvar(v);
        msg(lblMsgCadastro, "Veículo cadastrado com sucesso!", false);
        limparCadastro();
        atualizarTudo();
    }

    @FXML
    private void limparCadastro() {
        txtPlaca.clear();
        txtModelo.clear();
        txtCor.clear();
        cbTipo.getSelectionModel().selectFirst();
        lblMsgCadastro.setText("");
    }

    // -------------------------------------------------------------------------
    // Ações — Tab Entrada
    // -------------------------------------------------------------------------

    @FXML
    private void registrarEntrada() {
        Veiculo veiculo = cbVeiculoEntrada.getValue();
        Vaga vaga       = cbVagaEntrada.getValue();

        if (veiculo == null) { msg(lblMsgEntrada, "Selecione um veículo.", true); return; }
        if (vaga == null)    { msg(lblMsgEntrada, "Selecione uma vaga.", true);   return; }

        if (movimentacaoDAO.veiculoEstaEstacionado(veiculo.getId())) {
            msg(lblMsgEntrada, "Este veículo já está estacionado!", true);
            return;
        }

        movimentacaoDAO.registrarEntrada(veiculo.getId(), vaga.getId(), LocalDateTime.now());
        vagaDAO.ocupar(vaga.getId());

        msg(lblMsgEntrada,
            "Entrada registrada! " + veiculo.getPlaca() + " na Vaga " + vaga.getNumero() + ".", false);
        atualizarTudo();
    }

    // -------------------------------------------------------------------------
    // Ações — Tab Saída
    // -------------------------------------------------------------------------

    @FXML
    private void registrarSaida() {
        Veiculo veiculo = cbVeiculoSaida.getValue();
        if (veiculo == null) { msg(lblMsgSaida, "Selecione um veículo.", true); return; }

        Optional<Movimentacao> movOpt = movimentacaoDAO.buscarEntradaAtiva(veiculo.getId());
        if (movOpt.isEmpty()) {
            msg(lblMsgSaida, "Veículo não está estacionado!", true);
            return;
        }

        Movimentacao mov = movOpt.get();
        if (mov.getDataEntrada() == null) {
            msg(lblMsgSaida, "Erro: entrada sem data registrada.", true);
            return;
        }

        LocalDateTime saida = LocalDateTime.now();
        long minutos = ChronoUnit.MINUTES.between(mov.getDataEntrada(), saida);
        double valor = veiculo.calcularValor(minutos);

        movimentacaoDAO.registrarSaida(mov.getId(), saida, valor);
        vagaDAO.liberar(mov.getVaga().getId());

        msg(lblMsgSaida,
            String.format("Saída registrada! Tempo: %dh %dmin  |  Valor: R$ %.2f",
                          minutos / 60, minutos % 60, valor), false);
        atualizarTudo();
    }

    // -------------------------------------------------------------------------
    // Ações — Atualizar tabelas
    // -------------------------------------------------------------------------

    @FXML private void atualizarEstacionados() { recarregarEstacionados(); }
    @FXML private void atualizarHistorico()    { recarregarHistorico(); }

    // -------------------------------------------------------------------------
    // Helpers de atualização
    // -------------------------------------------------------------------------

    private void atualizarTudo() {
        tabelaVeiculos.setItems(FXCollections.observableArrayList(veiculoDAO.listarTodos()));

        List<Veiculo> naoEstacionados = veiculoDAO.listarNaoEstacionados();
        cbVeiculoEntrada.setItems(FXCollections.observableArrayList(naoEstacionados));
        cbVagaEntrada.setItems(FXCollections.observableArrayList(vagaDAO.listarLivres()));

        List<Veiculo> estacionados = veiculoDAO.listarEstacionados();
        cbVeiculoSaida.setItems(FXCollections.observableArrayList(estacionados));
        lblEntradaSaida.setText("-");
        lblVagaSaida.setText("-");

        recarregarEstacionados();
        recarregarHistorico();
    }

    private void recarregarEstacionados() {
        tabelaEstacionados.setItems(FXCollections.observableArrayList(movimentacaoDAO.listarAtivas()));
    }

    private void recarregarHistorico() {
        tabelaHistorico.setItems(FXCollections.observableArrayList(movimentacaoDAO.listarHistorico()));
    }

    private void msg(Label lbl, String texto, boolean erro) {
        lbl.setText(texto);
        lbl.setStyle("-fx-font-weight: bold; -fx-text-fill: " + (erro ? "#c0392b" : "#27ae60") + ";");
    }
}
