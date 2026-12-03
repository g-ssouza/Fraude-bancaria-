package com.ia.ml.weka;

// ========================================
// ETAPA 1: IMPORTÇÃO DE BIBLIOTECAS
// ========================================


import org.hibernate.engine.jdbc.env.spi.IdentifierCaseStrategy;
import weka.classifiers.Classifier; // INTERFAACE QUE DEFINE METODOS OBRIGATORIOS PARA ALGORITIMOS DE CLASSIFIAÇÃO
import weka.classifiers.trees.J48; //; ALGORITIMO DESIÇÃO QUE APRENDE A RESPONDER: "e" fraude? sim ou não

import weka.core.Attribute; // REPRESENTA UMA COLUNA DOS DADOS EX.("valor," "Origem")
import weka.core.Instance; // REPRESENTA UMA LINHA DE DAODS(como se fosse o exel)
import weka.core.DenseInstance; // REPRESENTA UMA LINHA COMPLETA DE DADOS(com valores de dados)
import weka.core.Instances; // O CONJUNTO COMPLETO DE DADOS (como uma planilha)

//FERRAMENTAS DE LOG USADAS PARA OCULTAR AVISOS DO WEKA(nao afetam o funcionamento do codigo)
import java.util.logging.Level; // CONTROLA O NIVEL DE IMPORTANCIA DOS AVISOS EXIBIDOS
import java.util.logging.Logger;// USADAS PARA CONFIGURAR O SISTEMA DE LOGS DO JAVA

import java.util.ArrayList;

public class DeteccaoDeFraudeBancaria {
    private Classifier classificador; //MODELO DE CLASSIFICAO ULTILIZADO
    private Instances dadosTreinamento; // CONJUNTO DE DADOS PARA TREINAR O MODELO

    //ATributos do nosso valor de dados
    private  Attribute atributoValor;
    private Attribute atributoOrigem;
    private  Attribute attributoFraude;

    // ========================================
    //ETAPA 2: DEFINIÇÃO DOS ATRIBUTOS(colunas da "planilhas")
    // ========================================

    public void etapa2_definirAtributo(){
        atributoValor = new Attribute("valor"); // valor da transação
        ArrayList<String> valoresdeOrigem = new ArrayList<>();
        valoresdeOrigem.add("internacional");
        valoresdeOrigem.add("nacional");
        atributoOrigem = new Attribute("origem", valoresdeOrigem); // origem da transação

        ArrayList<String> valoresFraude = new ArrayList<>();
        valoresFraude.add("nao");
        valoresFraude.add("sim");
        attributoFraude = new Attribute("fraude", valoresFraude); // rotulo: se é fraude ou nao

        ArrayList<Attribute> atributos = new ArrayList<>();

        atributos.add(atributoValor);
        atributos.add(atributoOrigem);
        atributos.add(attributoFraude);

        // ========================================
        // ETAPA 3 : CRIAÇÃO DO DATASET ( estrutura base da planilha)
        // ========================================

        //cria o dataset chamado "transções" com os atributos definidos. comeca vazio (0 linhas).
        dadosTreinamento = new Instances("transacoes", atributos, 0);

        // Define o ultimo atributo ("fraude") como classe alvo para a previsao
        dadosTreinamento.setClassIndex(dadosTreinamento.numAttributes() - 1);
    }

    // Metodo auxiliar para criar e adicionar uma nova transação ao dataset de treino
    /* Significa que aqui sera criada uma nova instancia de dados (uma linha)
    /* com a mesma quantidade de colunas (atributos) do dadaset de treinamento
    /* E como criar uma linha em branco em uma planilha , onde voce vai
    /* Preecher as colunas: valor, origem e fraude
    */

    private void adicionarTransacao(double valor, String origem, String fraude){
        Instance instancia = new DenseInstance(dadosTreinamento.numAttributes());
        //setDataset(...) e uma configuracao obrigatoria que diz a instancia:
        // "Voce vai seguir a mesma estrutura do dataset - os mesmos atributos,
        // na mesma ordem e com os mesmos tipos de dados."
        instancia.setDataset(dadosTreinamento);

        instancia.setValue(atributoValor, valor);
        instancia.setValue(atributoOrigem, origem);
        instancia.setValue(attributoFraude, fraude);
        dadosTreinamento.add(instancia);
    }

    // ========================================
    // ETAPA 4: ADICAO DE EXEMPLOS ( dados de treino para o modelo aprender)
    // ========================================

    public void etapa4_adicionarExemplos(){
        // Exemplos de transacoes FRAUDULENTAS (valores altos + origem internacional)
        adicionarTransacao(5000, "internacional", "sim" );
        adicionarTransacao(10000, "internacional", "sim");
        adicionarTransacao(7500, "internacional", "sim");
        adicionarTransacao(8000, "internacional", "sim");

        //Exemplos de transacoes NORMAIS (valores basicos + origem nacional)
        adicionarTransacao(200, "nacional", "nao");
        adicionarTransacao(150, "nacional" , "nao");
        adicionarTransacao(300, "nacional", "nao");
        adicionarTransacao(400, "nacional", "nao");

        //Exemplos adicionais :
        // Transacoes com valores meios/altos em territorio nacional
        // Pode ser usado para demonstrar variacao ou desafiar o modelo

//        adicionarTransacao(1000, "nacional", "sim");
//        adicionarTransacao(1500, "nacional", "sim");
//        adicionarTransacao(20000, "nacional", "sim");
    }

    // ========================================
    // ETAPA 5: TREINAMENTO DO MODELO
    // ========================================

    public void etapa5_treinarModelo() throws Exception{
        classificador = new J48(); //Cria o modelo desicao chamado J48 (modelo matematico)
        classificador.buildClassifier(dadosTreinamento);
    }
    // ========================================
    // ETAPA 6 : CLASSIFICADOR DE NOVAS TRANSAÇÕES
    // ========================================

    public String classificarTransacoes(double valor, String origem) throws Exception{
        // Cria uma nova transação para prever se é fraude ou não
        Instance novaInstancia = new DenseInstance(dadosTreinamento.numAttributes());
        novaInstancia.setDataset(dadosTreinamento);
        novaInstancia.setValue(atributoValor, valor);
        novaInstancia.setValue(atributoOrigem, origem);

        // Pedir para o classificador prever se a nova transação é fraude ou nao
        // O resultado será 0.0 (não fraude) ou 1.0(é fraude), conforme o treinamento.
        double previsao = classificador.classifyInstance(novaInstancia);
        /*Obs: classifyInstance retorna um numero decimal porque usa metodo para prever classes e numeros */
        //Transformar o numero orevisto em texto (ex. 0 "nao", 1 "sim")

        return "Fraude: " + dadosTreinamento.classAttribute().value((int) previsao);
    }

    // ========================================
    // TEST ECOMPLETO DO PROCESSO DE ML
    // ========================================

    public static void main(String[] args){
        //oculta avisos sobre bibliotecas nativas (nao afeta o funcionamento)
        Logger.getLogger("com.github.fommil.netlib").setLevel(Level.SEVERE);

        //criacao do detector
        DeteccaoDeFraudeBancaria detector = new DeteccaoDeFraudeBancaria();
        try{
            //======================
            //ETAPA 2 - definir atributos
            detector.etapa2_definirAtributo();

            //ETAPA 4 - Adicionar Exemplos
            detector.etapa4_adicionarExemplos();

            //ETAPA 5 - Treinar modelo
            detector.etapa5_treinarModelo();

            //ETAPA 6 - Classificar novas transações
            String resultado1 = detector.classificarTransacoes(5000, "internacional");
            String resultado2 = detector.classificarTransacoes(200, "nacional");
            String resultado3= detector.classificarTransacoes(10000, "internacional");
            String resultado4 = detector.classificarTransacoes(150, "nacional");
            String resultado5 = detector.classificarTransacoes(7500, "internacional");
            String resultado6 = detector.classificarTransacoes(300, "nacional");
            String resultado7 = detector.classificarTransacoes(8000, "internacional");
            String resultado8 = detector.classificarTransacoes(400, "nacional");

            //String resultado9 = detector.classificarTransacoes(1000, "nacional");

            // IMPRESSAO DOS RESULTADOS

            System.out.println("Teste 1: " + resultado1);
            System.out.println("Teste 2: " + resultado2);
            System.out.println("Teste 3: " + resultado3);
            System.out.println("Teste 4: " + resultado4);
            System.out.println("Teste 5: " + resultado5);
            System.out.println("Teste 6: " + resultado6);
            System.out.println("Teste 7: " + resultado7);
            System.out.println("Teste 8: " + resultado8);
//            System.out.println("Teste 9: " + resultado9);
        } catch (Exception e) {
            System.err.println("Erro ao classificar Transação: " + e.getMessage());
        }
    }

}
