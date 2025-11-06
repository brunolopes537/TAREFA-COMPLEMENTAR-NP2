package com.mycompany.produto;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProdutoDAO {
    
    private static final String HOST = "localhost"; 
    private static final String PORT = "3306";      
    private static final String DATABASE = "sistemaestoque"; 
    
    private static final String URL = "jdbc:mysql://" + HOST + ":" + PORT + "/" + DATABASE + "?useTimezone=true&serverTimezone=UTC";
    private static final String USER = "root";  
    private static final String PASSWORD = "1234"; 

    private Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("Driver JDBC do MySQL não encontrado.", e);
        }
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    
    public void salvar(Produto produto) throws SQLException { 
        String sql = "INSERT INTO Produtos (nome, descricao, preco, quantidade) VALUES (?, ?, ?, ?)";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, produto.getNome());
            stmt.setString(2, produto.getDescricao());
            stmt.setDouble(3, produto.getPreco());
            stmt.setInt(4, produto.getQuantidade());

            int linhasAfetadas = stmt.executeUpdate();

            if (linhasAfetadas > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        produto.setId(generatedKeys.getInt(1));
                    }
                }
            } else {
                throw new SQLException("Falha ao inserir o produto, nenhuma linha afetada.");
            }

        } catch (SQLException e) {
            throw new SQLException("Erro ao salvar o produto: " + e.getMessage(), e);
        }
    }

    public List<Produto> buscarTodos() throws SQLException { 
        List<Produto> listaProdutos = new ArrayList<>();
        String sql = "SELECT id, nome, descricao, preco, quantidade FROM Produtos ORDER BY nome";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Produto produto = new Produto(
                    rs.getInt("id"),
                    rs.getString("nome"),
                    rs.getString("descricao"),
                    rs.getDouble("preco"),
                    rs.getInt("quantidade")
                );
                listaProdutos.add(produto);
            }

        } catch (SQLException e) {
            throw new SQLException("Erro ao buscar todos os produtos: " + e.getMessage(), e);
        }

        return listaProdutos;
    }

    public void atualizar(Produto produto) throws SQLException {
        String sql = "UPDATE Produtos SET nome = ?, descricao = ?, preco = ?, quantidade = ? WHERE id = ?";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, produto.getNome());
            stmt.setString(2, produto.getDescricao());
            stmt.setDouble(3, produto.getPreco());
            stmt.setInt(4, produto.getQuantidade());
            stmt.setInt(5, produto.getId());

            int linhas = stmt.executeUpdate();
            if (linhas == 0) {
                throw new SQLException("Nenhum produto foi atualizado (ID não encontrado).");
            }

        } catch (SQLException e) {
            throw new SQLException("Erro ao atualizar produto: " + e.getMessage(), e);
        }
    }
}