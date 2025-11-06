package com.mycompany.produto;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

public class ProdutoController {

    private ProdutoCadastroView cadastroView;
    private ProdutoConsultaView consultaView;
    private ProdutoDAO model;

    public ProdutoController(ProdutoCadastroView cadastroView, ProdutoConsultaView consultaView, ProdutoDAO model) {
        this.cadastroView = cadastroView;
        this.consultaView = consultaView;
        this.model = model;

        this.cadastroView.adicionarListenerBotaoSalvar(new SalvarListener());
        this.cadastroView.getBtnVoltar().addActionListener(e -> {
            abrirConsulta();
        });

        this.consultaView.adicionarListenerBotaoNovo(e -> { 
             abrirCadastro();
        });
        
        this.consultaView.adicionarListenerBotaoAlterar(e -> {
            try {
                int idSelecionado = consultaView.getIdProdutoSelecionado();
                if (idSelecionado == -1) {
                    consultaView.exibirMensagem("Selecione um produto para editar.", "Aviso");
                    return;
                }

                List<Produto> produtos = model.buscarTodos();
                Produto produtoSelecionado = null;
                for (Produto p : produtos) {
                    if (p.getId() == idSelecionado) {
                        produtoSelecionado = p;
                        break;
                    }
                }

                if (produtoSelecionado == null) {
                    consultaView.exibirMensagem("Produto não encontrado.", "Erro");
                    return;
                }

                cadastroView.setVisible(true);
                consultaView.setVisible(false);

                cadastroView.setTitle("Editar Produto");
                cadastroView.preencherCampos(produtoSelecionado);

            } catch (Exception ex) {
                consultaView.exibirMensagem("Erro ao editar produto: " + ex.getMessage(), "Erro");
            }
        });
        

        iniciarAplicacao();
    }


    private void iniciarAplicacao() {
        this.cadastroView.setVisible(false);
        this.consultaView.setVisible(true);
        carregarListaDeProdutos(); 
    }

    private void abrirConsulta() {
        cadastroView.setVisible(false);
        consultaView.setVisible(true);
        carregarListaDeProdutos(); 
    }

    private void abrirCadastro() {
        cadastroView.limparCampos();
        
        consultaView.setVisible(false);
        cadastroView.setVisible(true);
    }

    

    private void carregarListaDeProdutos() {
        try {
            List<Produto> produtos = model.buscarTodos();
            this.consultaView.atualizarTabela(produtos); 
        } catch (Exception e) {

            cadastroView.exibirMensagem("Erro ao carregar lista: " + e.getMessage(), "Erro de Banco de Dados");
            System.err.println("Erro ao carregar lista de produtos: " + e.getMessage());
            e.printStackTrace();
        }
    }



    class SalvarListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            try {
                String nome = cadastroView.getNomeInput();
                String descricao = cadastroView.getDescricaoInput();
                double preco = cadastroView.getPrecoInput();
                int quantidade = cadastroView.getQuantidadeInput();

                if (nome.trim().isEmpty() || preco <= 0) {
                    cadastroView.exibirMensagem("Nome e Preço devem ser preenchidos e válidos (Preço > 0).", "Erro de Validação");
                    return;
                }

                Produto produto = new Produto();
                produto.setNome(nome);
                produto.setDescricao(descricao);
                produto.setPreco(preco);
                produto.setQuantidade(quantidade);

                if (cadastroView.getTitle().equals("Editar Produto")) {
                    int idSelecionado = consultaView.getIdProdutoSelecionado();
                    produto.setId(idSelecionado);
                    model.atualizar(produto);
                    cadastroView.exibirMensagem("Produto atualizado com sucesso!", "Sucesso");
                } else {
                    model.salvar(produto);
                    cadastroView.exibirMensagem("Produto cadastrado com sucesso!", "Sucesso");
                }

                cadastroView.limparCampos();
                abrirConsulta();

            } catch (NumberFormatException ex) {
                cadastroView.exibirMensagem("Preço e Quantidade devem ser números válidos.", "Erro de Formato");
            } catch (Exception ex) {
                cadastroView.exibirMensagem("Erro ao salvar produto: " + ex.getMessage(), "Erro de Sistema");
                ex.printStackTrace();
            }
        }
    }
}