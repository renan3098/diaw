# Modelagem

Arquivos PlantUML editáveis em [`diagramas/`](diagramas/).

## Histórias do Usuário

| ID | História |
|----|----------|
| US01 | Como **cliente**, quero me cadastrar e fazer login para usar o sistema. |
| US02 | Como **cliente**, quero consultar, alterar e excluir meu cadastro (com até 3 rendimentos). |
| US03 | Como **cliente**, quero criar um pedido de aluguel escolhendo o carro e as datas. |
| US04 | Como **cliente**, quero modificar ou cancelar meu pedido enquanto ele estiver pendente. |
| US05 | Como **cliente**, quero ver o status dos meus pedidos. |
| US06 | Como **agente**, quero ver e modificar os pedidos dos clientes. |
| US07 | Como **agente**, quero aprovar ou reprovar um pedido com um parecer; ao aprovar, o contrato é gerado. |
| US08 | Como **banco**, quero que o contrato aprovado por mim seja um contrato de crédito. |
| US09 | Como **usuário**, quero cadastrar automóveis (matrícula, ano, marca, modelo, placa). |

## Diagrama de Casos de Uso

```mermaid
flowchart LR
    Cliente([Cliente])
    Agente([Agente])
    Banco([Banco]) -. é um .-> Agente

    Cliente --- UC1((Cadastrar-se)) & UC2((Fazer login)) & UC3((Gerenciar meu cadastro)) & UC4((Criar pedido)) & UC5((Modificar pedido)) & UC6((Consultar pedidos)) & UC7((Cancelar pedido)) & UC10((Cadastrar automóvel))
    Agente --- UC2 & UC5 & UC6 & UC8((Avaliar pedido)) & UC10
    Banco --- UC9((Conceder crédito))
    UC9 -. extend .-> UC8
```

## Diagrama de Classes

```mermaid
classDiagram
    class Usuario {
        <<abstract>>
        -Long id
        -String login
        -String senha
        -String nome
        -String endereco
    }
    class Cliente {
        -String rg
        -String cpf
        -String profissao
    }
    class Rendimento {
        -String entidadeEmpregadora
        -BigDecimal valor
    }
    class Agente {
        -String cnpj
        -TipoAgente tipo
        +isBanco() boolean
    }
    class Automovel {
        -String matricula
        -Integer ano
        -String marca
        -String modelo
        -String placa
    }
    class Pedido {
        -LocalDate dataInicio
        -LocalDate dataFim
        -StatusPedido status
        -String parecer
        +avaliar(agente, aprovado, parecer)
        +cancelar()
    }
    class Contrato {
        -LocalDate dataAssinatura
        +isCredito() boolean
    }

    Usuario <|-- Cliente
    Usuario <|-- Agente
    Cliente "1" *-- "0..3" Rendimento
    Usuario "1" -- "0..*" Automovel : proprietário
    Cliente "1" -- "0..*" Pedido
    Pedido "0..*" --> "1" Automovel
    Pedido "1" -- "0..1" Contrato : gera
    Contrato --> "0..1" Agente : banco
```

## Diagrama de Pacotes

```mermaid
flowchart TB
    subgraph frontend [Front-end React + Vite]
        pages --> components
    end
    subgraph backend [Back-end Spring Boot MVC]
        controller --> service --> repository --> model
        controller --> dto
    end
    pages -- HTTP/JSON --> controller
    repository -- JDBC --> db[(Supabase)]
```

## Status do pedido

```mermaid
stateDiagram-v2
    [*] --> PENDENTE
    PENDENTE --> APROVADO : agente aprova (gera contrato)
    PENDENTE --> REPROVADO : agente reprova
    PENDENTE --> CANCELADO : cliente cancela
```

## Revisões

| Versão | Mudança |
|--------|---------|
| 1.0 | Primeira versão. |
| 1.1 | Modelo simplificado: o contrato é gerado ao aprovar o pedido; se quem aprovou for um banco, é um contrato de crédito. |
