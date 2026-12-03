# Detecção de Fraude Bancária com Weka
 
Exemplo didático em Java que usa Machine Learning para classificar transações bancárias como fraude ou não, com o algoritmo de árvore de decisão **J48** da biblioteca [Weka](https://ml.cms.waikato.ac.nz/weka/).
 
## Como funciona
 
| Atributo | Tipo | Valores | Papel |
|----------|------|---------|-------|
| `valor` | numérico | qualquer número | entrada |
| `origem` | nominal | `internacional`, `nacional` | entrada |
| `fraude` | nominal | `nao`, `sim` | classe a prever |
 
Etapas do código (a etapa 1 são os imports):
 
2. **Definir os atributos** (colunas)
3. **Criar o dataset**, com `fraude` como classe (feito dentro do método da etapa 2)
4. **Adicionar os exemplos** de treino
5. **Treinar o modelo** J48
6. **Classificar** transações
 
## Requisitos
 
- JDK 8 ou superior
- Weka 3.8
 
Com Maven, adicione ao `pom.xml`:
 
```xml
<dependency>
    <groupId>nz.ac.waikato.cms.weka</groupId>
    <artifactId>weka-stable</artifactId>
    <version>3.8.6</version>
</dependency>
```
 
## Como executar
 
1. Coloque a classe em `src/main/java/com/ia/ml/weka/DeteccaoDeFraudeBancaria.java`.
2. Carregue as dependências do Maven na IDE.
3. Execute o método `main`.
 
## Dados de treino
 
| Valor | Origem | Fraude |
|------:|--------|--------|
| 5000 | internacional | sim |
| 10000 | internacional | sim |
| 7500 | internacional | sim |
| 8000 | internacional | sim |
| 200 | nacional | nao |
| 150 | nacional | nao |
| 300 | nacional | nao |
| 400 | nacional | nao |
 
## Saída esperada
 
```
Teste 1: Fraude: sim
Teste 2: Fraude: nao
Teste 3: Fraude: sim
Teste 4: Fraude: nao
Teste 5: Fraude: sim
Teste 6: Fraude: nao
Teste 7: Fraude: sim
Teste 8: Fraude: nao
```
 
## Limitações
 
- São apenas 8 exemplos de treino, insuficientes para um cenário real.
- `valor` e `origem` separam as classes sozinhos, então o modelo tende a usar só um deles.
- Os testes repetem os dados de treino e, por isso, não medem a capacidade de generalização.
- Este projeto é para estudo e não deve ser usado para decisões reais sobre fraude.
