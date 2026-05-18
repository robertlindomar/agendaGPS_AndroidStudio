# agedaGPS

App Android para cadastrar contatos com localização GPS, listar os mais próximos, buscar por nome e receber alertas quando você estiver perto de alguém.

## Como rodar

1. Abra o projeto no **Android Studio**.
2. Conecte um celular ou emulador com Google Play Services.
3. Execute o app (Run) e conceda as permissões de **localização** e **notificação**.

## Arquitetura (MVVM)

O app usa uma única Activity com duas abas (Contatos e Busca). Os dados fluem assim:

```mermaid
flowchart TB
    subgraph ui [Interface]
        AtividadePrincipal
        FragmentoListaContatos
        FragmentoFormularioContato
        FragmentoBusca
    end
    subgraph vm [ViewModel]
        ViewModelContato
        ViewModelBusca
    end
    subgraph dados [Dados]
        RepositorioContato
        RepositorioLocalizacao
        BancoDadosApp
        GerenciadorGeocerca
    end
    ui --> vm --> dados
```

## Pastas do projeto

| Pasta | O que faz |
|-------|-----------|
| `data/` | Banco de dados Room e acesso aos contatos |
| `location/` | GPS do dispositivo e geocercas (alertas de proximidade) |
| `ui/` | Telas e listas visuais |
| `viewmodel/` | Lógica de cada tela (estado e ações) |
| `util/` | Funções auxiliares (distância, mapas externos, permissões) |

## Arquivos principais

| Arquivo | Responsabilidade |
|---------|------------------|
| `AplicacaoAgedaGps.kt` | Inicializa o app e cria canais de notificação |
| `AtividadePrincipal.kt` | Activity única com barra inferior (Contatos / Busca) |
| **data/** | |
| `Contato.kt` | Modelo do contato (nome, telefone, GPS, etc.) |
| `ContatoDao.kt` | Consultas SQL no banco (buscar, inserir, excluir) |
| `BancoDadosApp.kt` | Configuração do Room (banco SQLite) |
| `RepositorioContato.kt` | Camada entre ViewModel e banco; gerencia geocercas |
| **location/** | |
| `RepositorioLocalizacao.kt` | Obtém a posição GPS do usuário |
| `GerenciadorGeocerca.kt` | Cria/remove cercas virtuais em torno dos contatos |
| `ReceptorBroadcastGeocerca.kt` | Dispara notificação ao entrar na geocerca |
| **viewmodel/** | |
| `ViewModelContato.kt` | Lista por proximidade, salva e exclui contatos |
| `ViewModelBusca.kt` | Busca por nome/telefone em ordem alfabética |
| `FabricaViewModel*.kt` | Cria os ViewModels (injeção manual) |
| **ui/contact/** | |
| `FragmentoListaContatos.kt` | Lista de contatos ordenada do mais próximo ao mais distante |
| `FragmentoFormularioContato.kt` | Cadastro, edição e botão para abrir mapa externo |
| `AdaptadorContato.kt` | Item da lista na tela de contatos |
| `AdaptadorResultadoBusca.kt` | Item da lista na tela de busca |
| **ui/search/** | |
| `FragmentoBusca.kt` | Busca por nome ou telefone (ordem A–Z) |
| **util/** | |
| `UtilitarioDistancia.kt` | Cálculo de distância (Haversine) |
| `AuxiliarGeocodificacao.kt` | Converte endereço em coordenadas |
| `NavegacaoMapas.kt` | Abre Google Maps (app externo) para ir até o contato |
| `AuxiliarNotificacao.kt` | Exibe alerta de proximidade |
| `AuxiliarPermissao.kt` | Solicita permissões de GPS e notificação |

## Fluxo do usuário

```mermaid
flowchart LR
    A[Cadastrar contato] --> B[Capturar GPS ou endereço]
    B --> C[Lista por proximidade]
    C --> D[Busca alfabética]
    D --> E[Mapa externo ou notificação]
```

1. **Contatos** — lista ordenada do mais próximo ao mais distante (com distância em metros/km).
2. **Formulário** — cadastre dados e use "Ir até contato" para abrir o Google Maps externamente.
3. **Busca** — filtre por nome ou telefone; resultados em ordem alfabética.
4. **Geocerca** — ao entrar num raio de 200 m de um contato, o app envia notificação.

## Observações

- Não há mapa embutido no app; a navegação usa o Google Maps instalado no celular.
- Textos da interface estão em `res/values/strings.xml` (português).
- O banco Room está na versão 2 com migração destrutiva (dados antigos são apagados na atualização).
