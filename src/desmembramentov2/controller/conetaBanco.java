/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package desmembramentov2.controller;

import desmembramentov2.view.analiseDesmembramento;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import net.proteanit.sql.DbUtils;

/**
 *
 * @author Fabinhu
 */
public class conetaBanco {

    private analiseDesmembramento view;

    public conetaBanco(analiseDesmembramento view) {
        this.view = view;
    }

    double soma = 0;
    Statement stm = null;
// Responsavel por preparar e realizar pesquisas no banco de dados
    ResultSet rs;
// Responsavel por armazenar o resultado de um pesquisa passada para o statement;
    Connection conexao;
// Responsavel por realizar a conexão com o banco de dados;

    PreparedStatement pstm = null;
    
      int id = 0;
      String descricao = null;
      double custoImposto=0;
      double precovenda=0;
      double vendamedia=0;
      double estoque=0;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public double getCustoImposto() {
        return custoImposto;
    }

    public void setCustoImposto(double custoImposto) {
        this.custoImposto = custoImposto;
    }

    public double getPrecovenda() {
        return precovenda;
    }

    public void setPrecovenda(double precovenda) {
        this.precovenda = precovenda;
    }

    public double getVendamedia() {
        return vendamedia;
    }

    public void setVendamedia(double vendamedia) {
        this.vendamedia = vendamedia;
    }

    public double getEstoque() {
        return estoque;
    }

    public void setEstoque(double estoque) {
        this.estoque = estoque;
    }
    
      
    

    @SuppressWarnings({"UseSpecificCatch", "null"})
    public void consultaDesmembramentoTabela() throws SQLException {

        String driver = "org.postgresql.Driver";
        String caminho = "jdbc:postgresql://localhost:5432/vr"; // O "meubanco" representa a minha database
        String usuario = "postgres"; // Usuario default
        String senha = "VrPost@Server";

        System.setProperty("jdbc.Drivers", driver); // Seta a propriedade do driver de conexão;
        conexao = DriverManager.getConnection(caminho, usuario, senha); // Realiza a conexão com o banco;

        String sql = "select desmembramento.id,produto.id, produto.descricaocompleta from desmembramento inner join produto  on desmembramento.id_produto = produto.id";
        try {
            pstm = conexao.prepareStatement(sql);
            //pstm.setString(1, ades.getTxtNomeDesmem().getText() + "%");
            rs = pstm.executeQuery();

            view.getListaDesmembramentoBD().setModel(DbUtils.resultSetToTableModel(rs));
        } catch (Exception e) {
            e.printStackTrace();
        }

        // desconectar();
    }

    public void setarCamposDesmembramento() throws SQLException {

        int setar = view.getListaDesmembramentoBD().getSelectedRow();
        view.getTxtIdDesmembramentoCar().setText(view.getListaDesmembramentoBD().getModel().getValueAt(setar, 0).toString());
        view.getIdProdutoNotaEntrada().setText(view.getListaDesmembramentoBD().getModel().getValueAt(setar, 1).toString());
        
        view.getTxtProdutoDesmembramentoCar().setText(view.getListaDesmembramentoBD().getModel().getValueAt(setar, 1).toString());
        view.getDescricaoProdutoNotaEntrada().setText(view.getListaDesmembramentoBD().getModel().getValueAt(setar, 2).toString());
        
        view.getTxtDescricaoDesmembramentoCar().setText(view.getListaDesmembramentoBD().getModel().getValueAt(setar, 2).toString());

        consultaDesmembramentoItem();

    }

    public void consultaDesmembramentoItem() throws SQLException {

        String codigoDesm = view.getTxtIdDesmembramentoCar().getText();

        String driver = "org.postgresql.Driver";
        String caminho = "jdbc:postgresql://localhost:5432/vr"; // O "meubanco" representa a minha database
        String usuario = "postgres"; // Usuario default
        String senha = "VrPost@Server";

        System.setProperty("jdbc.Drivers", driver); // Seta a propriedade do driver de conexão;
        conexao = DriverManager.getConnection(caminho, usuario, senha); // Realiza a conexão com o banco;

        String sql = "select\n"
                + "desmembramentoitem.id_produto,produto.descricaocompleta,desmembramentoitem.percentualestoque,\n"
                + "desmembramentoitem.percentualperda,desmembramentoitem.percentualdesossa\n"
                + "from desmembramento \n"
                + "inner join desmembramentoitem on desmembramento.id = desmembramentoitem.id_desmembramento\n"
                + "inner join produto on produto.id=desmembramentoitem.id_produto\n"
                + "where desmembramento.id='" + codigoDesm + "'";
        try {
            pstm = conexao.prepareStatement(sql);
            //pstm.setString(1, ades.getTxtNomeDesmem().getText() + "%");
            rs = pstm.executeQuery();

            view.getListaItemDesm().setModel(DbUtils.resultSetToTableModel(rs));
        } catch (Exception e) {
            e.printStackTrace();
        }

        // desconectar();
    }

    public void setarCampositem() {

        int setar = view.getListaItemDesm().getSelectedRow();
        view.getCodigoItemDesmembramento().setText(view.getListaItemDesm().getModel().getValueAt(setar, 0).toString());
        view.getDescricaoItemDesmembramento().setText(view.getListaItemDesm().getModel().getValueAt(setar, 1).toString());
        view.getPorcentagemItemDesmembramento().setText(view.getListaItemDesm().getModel().getValueAt(setar, 2).toString());

        somaPorcentagem();
        
    }

    public void somaPorcentagem() {
        soma = 0;
        int numeroLinhas = view.getListaItemDesm().getRowCount();

        for (int i = 0; i < numeroLinhas; i++) {
            Double valor = Double.parseDouble(view.getListaItemDesm().getValueAt(i, 2).toString());
            soma = soma + valor.doubleValue();
        }
        System.out.println(soma);
        view.somaEstoqueTabela.setText(String.valueOf(soma));
    }

    public void consultaProduto() throws SQLException {
        String driver = "org.postgresql.Driver";
        String caminho = "jdbc:postgresql://localhost:5432/vr";
        String usuario = "postgres";
        String senha = "VrPost@Server";
        System.setProperty("jdbc.Drivers", driver);
        conexao = DriverManager.getConnection(caminho, usuario, senha);

//--------------------------------------------------------------
        String termoBusca = "%" + view.getDescricaoItemDesmembramento().getText() + "%";

        String sql = "select\n"
                + "produto.id, produto.descricaocompleta\n"
                + " from produto\n"
                + " inner join produtocomplemento on produto.id = produtocomplemento.id_produto\n"
                + " where produtocomplemento.id_situacaocadastro = 1 and produto.id_tipoembalagem = 4 and produto.descricaocompleta LIKE ?";
        try {
            //pstm.setString(0, termoBusca);
            pstm = conexao.prepareStatement(sql);
            pstm.setString(1, termoBusca + "%");
            rs = pstm.executeQuery();

            view.getResultadoConsultaProduto().setModel(DbUtils.resultSetToTableModel(rs));
        } catch (Exception e) {
            e.printStackTrace();
        }

        // desconectar();
    }

    public void setarConsultaItem() {

        int setar = view.getResultadoConsultaProduto().getSelectedRow();
        view.getCodigoItemDesmembramento().setText(view.getResultadoConsultaProduto().getModel().getValueAt(setar, 0).toString());
   
        view.getDescricaoItemDesmembramento().setText(view.getResultadoConsultaProduto().getModel().getValueAt(setar, 1).toString());

    }

    public void adioncaItemDesmem() {

        DefaultTableModel tbl_produtos = (DefaultTableModel) view.getListaItemDesm().getModel();

        String[] novaLinha = {view.getCodigoItemDesmembramento().getText(), view.getDescricaoItemDesmembramento().getText(), view.getPorcentagemItemDesmembramento().getText(), view.getTxtPerdaDesm().getText(), view.getTxtDesosDesm().getText()};
        tbl_produtos.addRow(novaLinha);

    }

    public void removerItemDesmem() {

        int linhaSelecionada = view.getListaItemDesm().getSelectedRow();

        if (linhaSelecionada != -1) {

            DefaultTableModel model = (DefaultTableModel) view.getListaItemDesm().getModel();

            model.removeRow(linhaSelecionada);

        } else {
            // Se nenhuma linha estiver selecionada, mostra uma mensagem
            // {Link: YouTube video https://www.youtube.com/watch?v=ubwf5WGrmpc}
            JOptionPane.showMessageDialog(null, "Por favor, selecione uma linha para excluir.", "Atenção", JOptionPane.WARNING_MESSAGE);
        }

    }

   
    
    @SuppressWarnings("empty-statement")
    public void moverDados() throws SQLException {
        
        
                String listaCodigoInterno,compilado = null;
        int contador = 0;
        
        
       do {
        
           if (contador < 1) {
               compilado = String.valueOf(view.getListaItemDesm().getValueAt(contador, 0));
               contador ++;
           } else {
            listaCodigoInterno = String.valueOf(view.getListaItemDesm().getValueAt(contador, 0));
            //item = listaCodigoInterno;
            compilado = compilado +","+ listaCodigoInterno;
            System.out.println(compilado);
            contador++;
           }
        } while (view.getListaItemDesm().getRowCount()> contador); 
        
    
            String driver = "org.postgresql.Driver";
            String caminho = "jdbc:postgresql://localhost:5432/vr";
            String usuario = "postgres";
            String senha = "VrPost@Server";
            System.setProperty("jdbc.Drivers", driver);
            conexao = DriverManager.getConnection(caminho, usuario, senha);

//-------------------- Código

            String sql = "select produto.id,produto.descricaocompleta,produtocomplemento.custocomimposto,\n" +
"produtocomplemento.precovenda,vendamedia.quantidade,produtocomplemento.estoque\n" +
"from produto\n" +
"inner join produtocomplemento on produto.id=produtocomplemento.id_produto\n" +
"left join vendamedia on produto.id=vendamedia.id_produto\n" +
"where produto.id in ("+compilado+") ";
            
            
            //"where produto.id in ( ? ) ";
            //"where produto.id in ( '"+compilado+"') ";
        try {
                //pstm.setString(0, termoBusca);
                pstm = conexao.prepareStatement(sql);
               // pstm.setString(1, compilado);
                
                System.out.println(sql);
                rs = pstm.executeQuery();

    view.getListaResultadosDesmembramento().setModel(DbUtils.resultSetToTableModel(rs));     

       
            } catch (Exception e) {
                e.printStackTrace();
            } finally {
        // Fechar recursos (conexão, statement, resultSet) em um bloco finally
           // if (rs != null) rs.close();
            //if (pstm != null) pstm.close();
            //if (conexao != null) conexao.close();
                }
        
        
           // i++;
     /*   } while (i < view.getListaItemDesm().getRowCount());*/
    }
    
    public void pegaIdTabelas(){
        //Pegar Valores de uma JTABLE
        //jtable.getValueAt(int coluna, int linha);
        // Contar Linhas        
        //jTextField.setText(suaTabela.getRowCount());
        String listaCodigoInterno,item,compilado = null;
        int contador = 0;
        
        
       do {
        
           if (contador < 1) {
               compilado = String.valueOf(view.getListaItemDesm().getValueAt(contador, 0));
               contador ++;
           } else {
            listaCodigoInterno = String.valueOf(view.getListaItemDesm().getValueAt(contador, 0));
            //item = listaCodigoInterno;
            compilado = compilado +","+ listaCodigoInterno;
            System.out.println(compilado);
            contador++;
           }
        } while (view.getListaItemDesm().getRowCount()> contador); 
        
    }
    
    public void calculoNotaEntrada(){
        
                double pesonota = 0;
                double valorkg = 0;
                double valorTotalNota = 0;
                double despesaNota = 0;
                double totalnotafiscal = 0;
                
                
pesonota = Double.parseDouble(view.getQuantidadeProdutoNotaEntrada().getText());
        System.out.println("peso nota"+pesonota);

despesaNota = Double.parseDouble(view.getOutrasDespesasValorNotaEntrada().getText());
        System.out.println("Valor da Despesa"+despesaNota);

valorTotalNota = Double.parseDouble(view.getTotalValorNotaEntrada().getText());
        System.out.println("Valor da Nota"+valorTotalNota);

/*totalnotafiscal = Double.parseDouble(view.getTotalNotaFiscal().getText()); 
        System.out.println(totalnotafiscal);*/
        
totalnotafiscal =  valorTotalNota+despesaNota;   
        System.out.println("valor total somado"+totalnotafiscal);
        
valorkg = totalnotafiscal / pesonota;
        System.out.println("Valor por Kilo "+valorkg);
        
view.getTotalNotaFiscal().setText(String.valueOf(totalnotafiscal));
        
view.getValorProdutoNotaEntrada().setText(String.valueOf(valorkg));

view.getTotalNotaFiscal().setText(String.valueOf(totalnotafiscal));


    }
    
    
    public void calculoIndividual(){

        
double quantidadepesonota = Double.valueOf(view.getQuantidadeProdutoNotaEntrada().getText());
        System.out.println("qtd peso nota ="+quantidadepesonota);

double percentualdesmembramento =  Double.valueOf(view.getArPercentualDesm().getText());
        System.out.println("Percentual ="+percentualdesmembramento);
                
double estoquegerado = (quantidadepesonota / 100)* percentualdesmembramento;
        System.out.println("Estoque gerado ="+estoquegerado);

view.getArEstoqueGeradoDesm().setText(String.valueOf(estoquegerado));

double precovenda = Double.valueOf(view.getArPrecoVenda().getText());
System.out.println(" Preco Venda ="+precovenda);
        
        
double vendaDesmembramento = estoquegerado * precovenda;
System.out.println("Venda Desm ="+vendaDesmembramento);
        
view.getArTotalVendaDesm().setText(String.valueOf(vendaDesmembramento));

double custonota = Double.valueOf(view.getValorProdutoNotaEntrada().getText());
System.out.println("Custo de Nota ="+custonota);
        
double valorcustonota = estoquegerado * custonota;
System.out.println("Valor Custo Nota ="+valorcustonota);
        
view.getArCustoDesm().setText(String.valueOf(valorcustonota));

double lucroBruto = vendaDesmembramento - valorcustonota;
System.out.println("Lucro Bruto  ="+lucroBruto);
        
        
view.getArLucroBruto().setText(String.valueOf(lucroBruto));

double diasVendas = Double.valueOf(view.getArVendaDia().getText());
System.out.println("Dias Vendas ="+diasVendas);

double totalvendadia = estoquegerado / diasVendas;
System.out.println("total de venda por dia ="+totalvendadia);
        
view.getArDiasVenda().setText(String.valueOf(totalvendadia));


    }
    
    public void setaritensAnalise(){
     int setar = view.getListaResultadosDesmembramento().getSelectedRow();
      
     view.getArid().setText(view.getListaResultadosDesmembramento().getModel().getValueAt(setar, 0).toString());
     
     view.getArDescricao().setText(view.getListaResultadosDesmembramento().getModel().getValueAt(setar, 1).toString());
     
     view.getArCusto().setText(view.getListaResultadosDesmembramento().getModel().getValueAt(setar, 2).toString());
     
     view.getArPrecoVenda().setText(view.getListaResultadosDesmembramento().getModel().getValueAt(setar, 3).toString());
    
     view.getArVendaDia().setText(view.getListaResultadosDesmembramento().getModel().getValueAt(setar, 4).toString());

     carregarPercentualDesm(); 
     
        
    }
    
    public void carregarPercentualDesm(){
        
        
        String codigoConsulta = view.getArid().getText();
             
        
        String listaCodigoInterno,compilado = null;
        int contador = 0;
        
       do {
         compilado = String.valueOf(view.getListaItemDesm().getValueAt(contador, 0));        
        
           if (codigoConsulta.equals(compilado)) {
               view.getArPercentualDesm().setText(view.getListaItemDesm().getValueAt(contador, 2).toString());
               contador ++;
           } 
     
            contador++;
           
        } while (view.getListaItemDesm().getRowCount()> contador); 
     
       calculoIndividual();
    }
    
    
        }


