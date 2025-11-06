package com.mycompany; 

import com.mycompany.produto.ProdutoController;
import com.mycompany.produto.ProdutoDAO;
import com.mycompany.produto.ProdutoCadastroView;
import com.mycompany.produto.ProdutoConsultaView;

import javax.swing.SwingUtilities;

public class Main {
    
    public static void main(String[] args) {
        
        SwingUtilities.invokeLater(() -> {
            
            ProdutoDAO model = new ProdutoDAO();
            
            ProdutoCadastroView cadastroView = new ProdutoCadastroView(); 
            ProdutoConsultaView consultaView = new ProdutoConsultaView(); 
            
            ProdutoController controller = new ProdutoController(cadastroView, consultaView, model);
            
            consultaView.setVisible(true);
            

        });
    }
}