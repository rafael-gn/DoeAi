# DoeAí — app completo

Kotlin + Jetpack Compose + Material 3 + MVVM + Room + Ktor + **Firebase (Authentication + Firestore)**.

## 1) Configurar o Firebase (só uma vez, ~10 minutos)
Sem isso o app **não compila** (falta o arquivo `google-services.json`).

1. Acesse **console.firebase.google.com** → **Criar projeto** → nome `DoeAi` → pode desligar o Google Analytics → **Criar**.
2. Na tela do projeto, clique no ícone do **Android** ("Adicionar app").
   - **Nome do pacote Android:** `com.example.doeai` (exatamente assim)
   - Clique **Registrar app**.
3. Clique **Baixar google-services.json** e coloque o arquivo dentro da pasta **`DoeAi/app/`**
   (ao lado do `build.gradle.kts` do app). Pule os outros passos do assistente (o Gradle já está pronto).
4. Menu da esquerda → **Criação → Authentication** → **Vamos começar** → aba **Método de login** →
   **E-mail/senha** → ativar → **Salvar**.
5. Menu da esquerda → **Criação → Firestore Database** → **Criar banco de dados** →
   local `southamerica-east1 (São Paulo)` → **Iniciar no modo de produção** → **Criar**.
6. Ainda no Firestore, aba **Regras** → apague tudo, cole o conteúdo do arquivo **`firestore.rules`**
   (está na raiz desta pasta) → **Publicar**.

Na primeira vez que alguém entrar no app, ele envia sozinho as organizações e os pontos de coleta
para a nuvem. O Início mostra só doações reais, feitas pelos usuários na tela Nova doação.

> **Atualizou do v4 para o v5?** Cole de novo o `firestore.rules` (as regras mudaram) e clique em **Publicar**.

## 2) Como executar
1. Android Studio → **File → Open** → selecione esta pasta `DoeAi` (a que tem `settings.gradle.kts`).
2. Espere o **Gradle Sync** terminar.
3. Escolha um emulador e clique em ▶ **Run 'app'**.
4. Na tela de login toque em **Criar conta**. Para testar com 2 usuários, crie outra conta em outro emulador
   (ou saia pelo Perfil → **Sair da conta** e crie outra).

## Como os dados funcionam
```
Tela ──lê──> Room (cópia no celular) <──Sincronizador── Firestore (nuvem, igual para todos)
Tela ──salva──> Repositório ──> Room (na hora)  +  Firestore (envia; sem internet, fica na fila)
```
| Coleção no Firestore | O que guarda | Quem altera |
| --- | --- | --- |
| `usuarios/{uid}` | perfil (nome, e-mail, contato) | só o dono |
| `usuarios/{uid}/favoritos` | corações marcados | só o dono |
| `doacoes` | doações da tela Nova doação (aparecem no "Perto de você" de todos) | quem doou |
| `organizacoes` | organizações do Explorar | qualquer usuário logado |
| `pontos` | pontos de coleta do Mapa | qualquer logado (editar/excluir no app: só quem criou) |
| `doacoes_pontos` | doações registradas nos pontos | qualquer usuário logado |

## Onde está cada parte (pacote `com.example.doeai`)
| Pasta | Tela / função |
| --- | --- |
| `DoeAiApp.kt` | NavHost (abre no Login ou no Início), barra de baixo (5 abas) e botão "+" (só no Início) |
| `nuvem/` | **Firebase**: `Conta` (login), `Sincronizador` (nuvem → Room), `Conversores`, `DadosIniciais` |
| `ui/conta/` | Tela de login / criar conta |
| `ui/theme/` | Design do app: cores (`Paleta`), medidas (`Medidas`), fontes e título padrão |
| `ui/animacao/` | Animação dos botões |
| `inicio/` | Início ("Perto de você" com distância real) e aba Favoritos |
| `explorar/` | Explorar e Detalhes da organização (banco `explorar.db`) |
| `mapa/` | Mapa (pontos da cidade inteira), detalhe e cadastro de ponto com CNPJ validado (`domain/Cnpj.kt`) |
| `ui/novadoacao/` | Nova doação (com a escolha do ponto de coleta) |
| `ui/perfil/` | Perfil, Editar perfil, Ver todas as doações e Sair da conta |
| `data/` | Banco principal (`doeai.db`): usuário, doações e favoritos + `PerfilRepository` |

Para mudar cores ou tamanhos do app inteiro, altere só `ui/theme/Design.kt`.
