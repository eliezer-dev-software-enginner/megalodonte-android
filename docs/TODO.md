# TODO

- [ ] Publicar localmente e validar em `confere-dgb` as novas sobrecargas de `Image(String, ...)`; a execução do Gradle ficou bloqueada pela restrição de sockets deste ambiente.
- [ ] Validar visualmente tint e alinhamento de `ResourceIcon` em temas claro e escuro num dispositivo/emulador Android.

## Importação no IntelliJ — 2026-10-06

- [x] Reproduzir a ausência de `:app:prepareKotlinBuildScriptModel`.
- [x] Delegar a preparação dos três módulos à tarefa real da raiz.
- [x] Validar tarefas dos módulos, `:app:assembleDebug` e `:app:lintDebug` por CLI.
- [ ] Confirmar Reload All Gradle Projects na interface do IntelliJ do usuário.

## Core/contratos e expansão — 2026-10-06

- [x] MVP aceito pelo usuário; bibliotecas auditadas em LIBRARY_ANALYSIS.md.
- [x] Core publicável com estado/tema/escala e contratos comuns.
- [x] Tema Gradle real e reatividade portátil com os mesmos fontes.
- [x] Assinaturas descartáveis, lifecycle, matcher e capacidades versão 1.
- [x] Inputs, checkbox, progresso, layouts/scroll/espaçadores e Show Android.
- [x] Input Material plain/filled/outlined e ações IME portáveis com callback que pode executar a ação padrão (2026-11-19).
- [x] `Switch` nativo Material com binding bidirecional e `onCheckedChange` equivalente ao contrato desktop (2026-11-20).
- [x] Exibir na interface o rótulo informado no construtor de `Switch` (2026-11-20).
- [x] Aplicar cor/typografia do tema ao rótulo e expor `SwitchProps` (2026-11-20).
- [x] Impedir colapso de largura em `Show.when` com `Column` e filhos `fillWidth` (2026-11-20).
- [x] Fontes originais dos clientes 1–4 compilados e executados nos testes.
- [x] Módulos JavaFX recompilados; tema/core e reatividade neutra testados;
  APK/lint passaram.
- [x] Compatibilidade do Android Studio: AGP 8.12.0, Gradle 8.13 e JDK 17;
  framework, aplicativo consumidor e projeto novo do CLI validados (2026-11-18).
- [x] Checks de imports/bytecode e grafo Android sem JavaFX.
- [x] Instrumentação nativa em API 37: cliente, input, checkbox, progresso, Show, tema e descarte.
- [ ] Validar especificamente em API 35, incluindo rotação/layouts/acessibilidade.
- [x] Unificar os contratos básicos de `Component`, `Ref` e `ScreenComponent`
  entre Desktop e Android (2026-11-18).
- [x] Unificar por método todas as classes concretas de props desktop/Android (2026-12-01).
- [ ] Unificar os contratos de eventos ainda específicos de plataforma.
- [x] Criar `TextPropsContract` neutro no núcleo e implementar os métodos de texto no Android (2026-11-30).
- [x] Ampliar contratos de botão, imagem, input, layouts, seleção, data, card, canvas, fluxos e tabela após inventário completo (2026-12-01).
- [x] Criar contratos iniciais para botão, imagem e input, com implementações Android e desktop (2026-11-30).
- [x] Criar contratos iniciais de layout, Row, Column e Container, incluindo onClick em layout Android (2026-11-30).
- [x] Aceitar `TextProps.fontSize(State<Integer>)` e `fontSize(ReadableState<Integer>)` no Android, com atualização da TextView e descarte da assinatura na desmontagem (2026-11-30).
- [x] Portar as sobrecargas reativas de tamanho, peso e cor de `TextProps` para Android (2026-11-30).
- [x] Aplicar `TextProps.tone(...)` e alinhamentos adicionais de `RowProps` na bridge Android (2026-11-30).
- [x] Portar estilos e limites de `InputProps` e vincular estilos reativos de texto em Input e Checkbox (2026-11-30).
- [x] Aplicar limites de tamanho de layouts e fundos de tema/imagem de Container no Android (2026-11-30).
- [x] Aplicar texto reativo e família de fonte de `ButtonProps` no botão Android (2026-11-30).
- [x] Adicionar `SelectProps` e busca nativa ao Select Android (2026-11-30).
- [x] Adicionar `DatePickerProps` e sincronização de data formatada no Android (2026-11-30).
- [x] Adicionar Card e `CardProps` nativos ao Android (2026-11-30).
- [x] Adicionar Canva e `CanvaProps` nativos ao Android (2026-12-01).
- [x] Adicionar FlowRow/GridFlow e suas props nativas ao Android (2026-12-01).
- [x] Adicionar SimpleTable tipada e todas as `SimpleTableProps` ao Android (2026-12-01).
- [ ] Testar no renderer Android as mudanças reativas de texto e botão, o descarte de assinaturas, estilos de imagem e eventos de layout.
- [x] Compartilhar contratos iniciais de condição e lista entre desktop e Android (`ConditionalContent` e `ForEachState`, 2026-11-18).
- [ ] Espalhar os contratos neutros já iniciados por props, router e demais bibliotecas, criando artefatos Android separados quando a fronteira estabilizar.
- [ ] Router Android/Navigator neutro com back stack e restauração.
- [x] `UI.runOnUi` com `Handler(Looper.getMainLooper())` e teste instrumentado vindo de thread de fundo (2026-11-15).
- [ ] TaskExecutor/logging comuns para Async/Scope.
- [x] List rendering reativo (`ForEach`, `items(ReadableState<List<T>>, ...)`) e descarte da subárvore anterior.
- [x] `Ref<T>` e `Component.ref(...)` no `base-android`, com teste de contrato JVM (2026-11-15).
- [ ] Reconciliação por identidade e preservação de foco/estado de views em listas reativas.
- [x] SimpleTable tipada com seleção, paginação e renderer Android (2026-12-01).
- [ ] Unificar TableModel, exportação, edição e multisseleção entre plataformas.
- [x] Portar Select, DatePicker e Image com props nativas (2026-12-01).
- [ ] Portar Icon, CurrencyInput e fontes/recursos avançados.
- [x] `MenuBar` nativa com título, subtítulo, cores, grupos e overflow (2026-11-18).
- [x] Compartilhar `MenuBarPropsContract`, zerar insets implícitos e aplicar
  padding configurável no desktop e Android (2026-12-02).
- [x] Portar GridFlow, FlowRow e Canva com props nativas (2026-12-01).
- [ ] Portar Modal, Stack, TextFlow e animações.
- [x] Remover o wrapper `megalodonte-reactivity-portable` e compilar os fontes
  neutros diretamente em `megalodonte-base-android` (2026-11-18).
- [ ] Versionar a migração antes de distribuição externa.

## Concluído — estrutura inicial, 2026-10-05

- [x] Projeto Gradle com core, bridge e app separados.
- [x] Declaração de texto, botão e coluna sem widgets no core.
- [x] Reutilização do `State` original sem dependência JavaFX.
- [x] Renderer com views nativas e retorno de eventos pelo runtime.
- [x] Contador na tela e restauração pelo estado da Activity.
- [x] Insets Android 15, dp/sp e descarte dos listeners.
- [x] Documentação no padrão `/docs`.

## Validação

- [x] API cliente alinhada ao app1-welcome: `Main`, tela/props, tema e `context.useView`.
- [x] IDs automáticos e binding de `Text(ReadableState)` encapsulado no runtime.
- [x] Activity genérica do framework; a Activity cliente somente chama Main.
- [x] Compilar e executar Main/WelcomeScreen originais do app1-welcome sem alterações.
- [x] Testar cliques, estado derivado, descarte, troca de tela e restauração.

- [x] Executar `:megalodonte-base-android:check`: testes de contrato passaram em 2026-10-05.
- [x] Contrato `LIST_RENDERING` e teste Java de lista reativa (`:megalodonte-base-android:listRenderingTest`, 2026-11-15).
- [x] Instrumentação API 35 em 2026-11-15: montar, adicionar, remover, limpar, clique em item dinâmico e binding de texto em lista reativa.
- [x] Gerar APK com `:app:assembleDebug`: `app/build/outputs/apk/debug/app-debug.apk`.
- [x] Executar `:app:lintDebug`: build/check/lint concluídos com sucesso em 2026-10-05.
- [x] Ícone da aplicação e regras de extração de dados definidos no manifest.
- Avisos esperados do lint: API 35 não é o target/compile SDK mais recente;
  mantida por solicitação explícita de mirar Android 15. Nenhum erro de lint.
- [ ] Validar texto, cliques, rotação e acessibilidade em dispositivo Android 15.

## Próximos passos

- [x] Extrair estado publicável (workspace usa includeBuild; artefatos também publicam em Maven).
- [x] Definir contratos compartilhados de componente, referência e tela com o backend JavaFX (2026-11-18).
- [x] Definir contratos compartilhados para todas as props concretas equivalentes (2026-12-01).
- [ ] Definir contratos compartilhados de eventos restantes com o backend JavaFX.
- [x] Adicionar observe/unsubscribe e remover bindings ao fechar.
- [ ] Adicionar testes instrumentados do renderer e da Activity.
- [x] Evoluir props/temas e componentes além de Text/Button/Container (2026-12-01).
- [ ] Evoluir atualização/reconciliação da árvore preservando identidade e foco.
- [ ] Avaliar navegação e eventual fila assíncrona após estabilizar o contrato inicial.
