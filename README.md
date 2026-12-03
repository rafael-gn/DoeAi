# DoeAí 💚

Aplicativo Android que **conecta quem quer doar com quem recebe doações**.
O doador cadastra o que quer doar e escolhe um ponto de coleta; o instituto responsável pelo ponto
recebe uma notificação e **confirma o recebimento**, o que evita doações falsas.

Trabalho final da disciplina **Programação Mobile** — Prof. Msc. Marnes Adão Simão Cassule · UNASP-SP · 2026/2.

---

## Funcionalidades

| Tela | O que faz |
| --- | --- |
| **Login / Criar conta** | Conta com e-mail e senha (Firebase Authentication). O **CNPJ é opcional**: preenchido, a conta passa a ser de um **instituto**. |
| **Início** | Campo de **CEP** (com máscara) que define a localização do usuário; **"Perto de você"** com as doações até 8 km, ordenadas pela distância; filtro por categoria; favoritar doações. Para institutos, **sino de notificações** com o número de doações aguardando confirmação. |
| **Explorar** | Lista dos **pontos de coleta cadastrados**, com busca, filtros (Alimentos, Roupas, Móveis), distância até o CEP e se está aberto agora. |
| **Favoritos** | Doações marcadas com o coração (cada conta tem os seus). |
| **Mapa** | Mapa ilustrado (desenhado em Canvas) com os pontos de coleta **até 20 km**; busca por CEP, bairro, cidade ou endereço; **zoom** com pinça ou botões. |
| **Detalhe do ponto** | Endereço, horário (aberto/fechado agora), telefone, CNPJ, rota a pé/carro e mini mapa. Menu **⋮** para **editar** ou **excluir** o ponto. |
| **Novo ponto / Editar ponto** | Formulário com validação: nome, **CNPJ validado** (dígitos verificadores), endereço, telefone e horários com máscara. Institutos podem marcar **"Validar as doações deste ponto"**. |
| **Nova doação** | Um ou mais itens (tipo + descrição) e o **ponto de coleta** onde será entregue. |
| **Perfil** | Dados da conta, total de doações e as doações realizadas com o status **Aguardando → Confirmado**. Doações aguardando podem ser **editadas ou excluídas**. |
| **Notificações** *(só instituto)* | Doações feitas para os pontos do instituto, com o botão **Confirmar recebimento**. |

## Capturas de tela

> As imagens ficam na pasta [`docs/capturas`](docs/capturas).

| Login | Início | Mapa |
| --- | --- | --- |
| ![Login](docs/capturas/01-login.png) | ![Início](docs/capturas/02-inicio.png) | ![Mapa](docs/capturas/03-mapa.png) |

| Explorar | Nova doação | Perfil |
| --- | --- | --- |
| ![Explorar](docs/capturas/04-explorar.png) | ![Nova doação](docs/capturas/05-nova-doacao.png) | ![Perfil](docs/capturas/06-perfil.png) |

| Detalhe do ponto | Novo ponto | Notificações |
| --- | --- | --- |
| ![Detalhe](docs/capturas/07-detalhe-ponto.png) | ![Formulário](docs/capturas/08-novo-ponto.png) | ![Notificações](docs/capturas/09-notificacoes.png) |

## Requisitos

- **Android Studio** recente (Narwhal ou mais novo), com o JDK 17 que já vem junto.
- **Android 8.0 (API 26)** ou superior no celular ou emulador (`minSdk 26`, `targetSdk 35`).
- **Internet** no primeiro acesso (login, sincronização e busca de endereços). Depois, o app funciona offline com os dados salvos.
- Uma conta Google para criar o projeto no **Firebase** (plano gratuito Spark).

## Tecnologias

| Área | Biblioteca | Versão |
| --- | --- | --- |
| Linguagem | Kotlin | 2.2.20 |
| Interface | Jetpack Compose (BOM) + Material Design 3 | 2025.06.00 |
| Navegação | Navigation Compose (NavHost + Bottom Navigation) | 2.9.0 |
| Arquitetura | ViewModel / Lifecycle (MVVM) | 2.9.0 |
| Banco local | Room (com KSP) | 2.7.1 |
| Banco na nuvem | Firebase Cloud Firestore (BoM) | 34.4.0 |
| Contas | Firebase Authentication (e-mail e senha) | 34.4.0 |
| API externa | Ktor Client + kotlinx.serialization | 3.2.3 |
| Assíncrono | Coroutines + Flow (`kotlinx-coroutines-play-services`) | 1.10.2 |

**APIs externas consumidas com Ktor:**
[ViaCEP](https://viacep.com.br) (CEP → endereço) e
[Nominatim / OpenStreetMap](https://nominatim.org) (endereço → latitude e longitude).

## Instalação

### 1. Baixar o projeto
```bash
git clone https://github.com/rafael-gn/DoeAi.git
```
Ou, no GitHub, **Code → Download ZIP** e extraia.

### 2. Configurar o Firebase (uma vez)
O arquivo `google-services.json` liga o app a um projeto Firebase. Para usar o seu próprio projeto, gere o seu:

1. Em [console.firebase.google.com](https://console.firebase.google.com), crie um projeto.
2. **Adicionar app → Android**, com o pacote **`com.example.doeai`** → **Registrar app**.
3. Baixe o **`google-services.json`** e coloque dentro da pasta **`app/`**.
4. **Authentication → Sign-in method → Email/Password → Ativar**.
5. **Firestore Database → Criar banco de dados** (região `southamerica-east1`, modo de produção).
6. Na aba **Rules** do Firestore, cole o conteúdo do arquivo [`firestore.rules`](firestore.rules) e clique em **Publish**.

### 3. Abrir no Android Studio
1. **File → Open** → selecione a pasta **`DoeAi`** (a que tem `settings.gradle.kts`).
2. Espere o **Gradle Sync** terminar.

## Guia de execução

1. Escolha um emulador (ou um celular com **Depuração USB** ativada) e clique em ▶ **Run 'app'**.
2. Na tela de login, toque em **"Ainda não tenho conta"** e crie uma conta.
3. No **Início**, digite seu **CEP** e toque na lupa: todas as distâncias do app passam a usar esse endereço.

### Roteiro de teste completo (duas contas)
1. **Conta do instituto:** crie uma conta **com CNPJ** (ex.: `11.222.333/0001-81`).
   No **Mapa**, abra um ponto → **⋮ → Editar** → marque **"Validar as doações deste ponto"** → **Salvar**.
2. **Conta do doador:** em outro emulador (ou saindo pelo **Perfil → Sair da conta**), crie uma conta **sem CNPJ**.
   Toque no **+** do Início → preencha a **Nova doação** escolhendo esse ponto → **Continuar**.
   No **Perfil**, a doação aparece como **Aguardando**.
3. Entre de novo com o **instituto**: o **sino** do Início mostra **1**. Abra e toque em **Confirmar recebimento**.
4. Na conta do doador, o status muda para **Confirmado**.

## Arquitetura

O app segue **MVVM** com repositórios:

```
Tela (Compose)  ──observa──▶  ViewModel (StateFlow / Flow)  ──▶  Repositório  ──▶  Room (cópia no celular)
                                                                     │                    ▲
                                                                     └──▶ Firestore ──────┘ (Sincronizador)
                                                                     └──▶ Ktor (ViaCEP / Nominatim)
```

- **Leitura:** as telas sempre leem do **Room** (rápido e funciona offline).
- **Escrita:** o repositório grava no Room (a tela muda na hora) **e** no Firestore (os outros usuários veem).
- **Sincronização:** `nuvem/Sincronizador.kt` ouve o Firestore (`addSnapshotListener`) e copia as mudanças para o Room.

### Estrutura de pastas (`app/src/main/java/com/example/doeai`)
| Pasta | Conteúdo |
| --- | --- |
| `DoeAiApp.kt` / `MainActivity.kt` | NavHost, barra de navegação inferior e entrada do app |
| `data/` | Banco principal (`doeai.db`): usuário, doações, favoritos e `PerfilRepository` |
| `nuvem/` | Firebase: `Conta` (login), `Sincronizador`, `Conversores`, `DadosIniciais` |
| `inicio/` | Início, "Perto de você" e Favoritos |
| `explorar/` | Explorar (pontos de coleta cadastrados) |
| `mapa/` | Mapa: `data` (Room `mapa.db` + Ktor), `domain` (regras: rota, horário, CNPJ) e `ui` |
| `ui/conta/` | Login e cadastro |
| `ui/novadoacao/` | Nova doação |
| `ui/perfil/` | Perfil, editar perfil, lista de doações, editar/excluir doação |
| `ui/notificacoes/` | Notificações do instituto |
| `ui/mascaras/` | Máscaras dos campos (CEP, CNPJ, telefone, horário) |
| `ui/theme/` | Cores, medidas e fontes (Material 3) |

## Banco de dados

| Coleção no Firestore | Tabela no Room | Quem altera |
| --- | --- | --- |
| `usuarios/{uid}` | `usuario` | só o dono |
| `usuarios/{uid}/favoritos` | `favoritos` | só o dono |
| `doacoes` | `doacoes` | quem doou; o status só o instituto do ponto confirma |
| `pontos` | `pontos_coleta` (`mapa.db`) | qualquer usuário logado (vínculo com instituto protegido) |
| `doacoes_pontos` | `doacoes` (`mapa.db`) | qualquer usuário logado |

As regras de segurança estão em [`firestore.rules`](firestore.rules).

## Tratamento de erros

- **Sem internet:** mensagens claras e uso dos dados salvos no Room; a busca do mapa usa o último resultado guardado.
- **Entradas inválidas:** validação de e-mail, senha, CEP, CNPJ (dígitos verificadores), telefone e horários, com a mensagem embaixo do campo.
- **Falhas do Firebase:** erros de login traduzidos (senha incorreta, e-mail já usado…) e aviso quando o servidor recusa uma confirmação.
- **Falhas das APIs:** `try/catch` para erro de rede, resposta inesperada e serviço fora do ar, sem fechar o app.

## Gerar o APK assinado

1. **Build → Generate Signed App Bundle or APK → APK → Next**.
2. **Create new…** para criar a chave (`.jks`): escolha onde salvar, senha e um alias. **Guarde esse arquivo e as senhas.**
3. Escolha **release** → **Create**.
4. O arquivo fica em `app/release/app-release.apk`.

O ícone em alta resolução está em [`docs/icone-doeai-512.png`](docs/icone-doeai-512.png) (e [1024 px](docs/icone-doeai-1024.png)).

## Documentação da entrega
- **Relatório técnico:** decisões de projeto, bibliotecas, justificativa do banco, desafios e soluções.
- **Diário de IA:** registro do uso de IA durante o desenvolvimento.

## Link FireBase

https://console.firebase.google.com
