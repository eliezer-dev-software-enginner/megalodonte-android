# Contexto do Projeto

## Atualização de 2026-12-28 — campo de senha

`PasswordInput` mostra um botão de olho no fim do campo. Na variante `PLAIN`, o
bridge envolve o `EditText` em `PasswordBox`; nas variantes com Material, usa o
botão do `TextInputLayout`. O bridge reaplica a máscara depois de
`setSingleLine`, que a removia e deixava a senha visível. Validado no celular na
variante `PLAIN`; na `OUTLINED`, só a aparência.

## Atualização de 2026-12-01 — drawables declarativos

O cliente Android agora pode declarar `ResourceIcon` por nome de drawable e
associá-lo a `Button.icon(...)`. A bridge resolve recursos da plataforma
(`android:drawable/...`) e do aplicativo (`drawable/...`), aplica tamanho,
descrição acessível, tint e posição sem entregar a view nativa ao código cliente.
Os artefatos `megalodonte-base-android` e `megalodonte-bridge-android` também têm
publicação Maven Local própria para bibliotecas consumidoras como
`disgust-components-android`.

## Objetivo

Criar o primeiro passo do Megalodonte para Android: texto e botão nativos,
com uma bridge entre a declaração da interface e o renderer da plataforma.

Em 2026-10-06, o usuário confirmou o MVP e pediu análise/refatoração e expansão.
Core/tema comuns já foram extraídos; a migração de toda a UI ainda está em andamento.

## Estrutura

- Java 17 como nível de código/bytecode e JVM do Gradle; Gradle 8.13;
  Android Gradle Plugin 8.12.0.
- `compileSdk`, `targetSdk` e `minSdk` da aplicação: 35 (Android 15).
- `megalodonte-base-android` (diretório `base-android`): API cliente nos pacotes clássicos `megalodonte.application`,
  `megalodonte.base.components`, `megalodonte.components`, `megalodonte.props` e tema.
  `BridgeRuntime` e `NativeBridge` são infraestrutura interna em `megalodonte.android.core`.
- `megalodonte-bridge-android` (diretório `android-bridge`): `AndroidNativeBridge` e `MegalodonteActivity`, com widgets, insets
  e ciclo de vida Android encapsulados no framework.
- `Switch(String, State<Boolean>)` exibe o texto informado junto ao controle e
  reutiliza-o como descrição acessível.
- `app`: `my_app.Main`, `WelcomeScreen implements ScreenComponent` e `MainActivity`
  que somente liga o ponto de entrada `Main.main()` ao host.
- Estado, tema, escala, lifecycle e matcher vêm do artefato megalodonte-core.
- O cliente declara `megalodonte-theme` real. `megalodonte-base-android`
  compila os fontes neutros originais de
  ComputedState/ListState/ForEachState/ListenerManager diretamente do checkout
  `megalodonte-reactivity`; não há artefato portable intermediário.
- Composite builds ligam core e tema; não há cópia de estado no backend.
- Os módulos delegam `prepareKotlinBuildScriptModel` à raiz para atender à
  solicitação de preparação dos scripts Gradle pelo IntelliJ.

## Comportamento atual

A tela exibe “Hello World”, “Cliques: 0” e um botão “Clique aqui”.
`Main` configura `ThemeManager` e chama `MegalodonteApp.run(context -> context.useView(...))`.
`WelcomeScreen.render()` compõe `Container`, `Text` e `Button` com props e `State.map`.
IDs e assinaturas são automáticos; a tela não importa nem chama a bridge.
O clique altera o `State` e o runtime atualiza o texto. Hooks opcionais de
`saveState`/`restoreState` preservam o contador na recriação da Activity.
O layout respeita barras do sistema, recortes, dp e sp.

Listas reativas são suportadas em `Column.items`/`Row.items` com um
`ReadableState<List<T>>` (por exemplo, `ListState`) e um mapper. O runtime
substitui apenas as views do bloco quando a lista muda. `render()` executa antes
de `onMount()`; como as assinaturas já existem nesse momento, mudanças de estado
em `onMount` (inclusive em uma `ListState`) aparecem na UI sem novo render.

## Limites desta etapa

A bridge é síncrona, em Java e na thread principal. `megalodonte.base.UI.runOnUi`
volta de threads de fundo ao looper principal (`Handler`), análogo ao
`Platform.runLater` do desktop. Não há runtime JavaScript,
serialização, diff da árvore, roteamento ou equivalência completa com o backend JavaFX.
Suportados: Text/Button, Container/Column/Row, Scroll, espaçadores,
Input/PasswordInput/TextAreaInput (incluindo variantes Material e ações IME), Checkbox, Switch, ProgressBar, Show.when, listas

`Show.when` preenche a largura quando usado em uma `Column`, inclusive quando o
ramo contém outra `Column` com inputs ou botões `fillWidth`; quando oculto, não
reserva espaço no layout.
reativas via `ForEach`/`items(ReadableState<List<T>>, ...)` e `Ref<T>` com
`Component.ref(...)`, com recriação das views ao mudar (sem reconciliação por
identidade nem preservação de foco); a
API parcial detalhada em COMPATIBILITY.md. ThemeInterface/tokens são os tipos
reais do core. O renderer reestiliza as views quando ThemeManager muda.
BackendContract v1, ScreenLifecycle e RouteMatcher são comuns. O matcher já é
usado no desktop; Router Android completo ainda não foi implementado.
`Show` implementa o contrato comum `ConditionalContent<Component>` e `ForEach`
implementa `ForEachState<T, Component>`. `Component`, `Ref` e
`ScreenComponent` também implementam contratos neutros compartilhados com o
Desktop; identidade e montagem continuam específicas do renderer Android.
State/map e estados calculados/listas têm assinaturas descartáveis; o runtime
remove seus bindings ao fechar. Os clientes originais 1–4 passam como fixtures.
`MenuBar` já usa `Toolbar` nativa com título, subtítulo, cores, overflow e
`MenuBarProps` portátil; seu conteúdo começa sem inset implícito e aceita padding
explícito por lado. Tabelas,
modais, recursos, router/async e props avançadas continuam pendentes.
Os contratos comuns serão ampliados progressivamente para props, router e
demais bibliotecas; todo artefato específico Android termina em `-android`.
Um emulador existente API 37 foi iniciado sem janela para instrumentação: cliente,
input formatado, checkbox, progresso, Show, tema reativo e descarte passaram.
Android 15/API 35, rotação e layouts avançados ainda precisam de validação específica.

## Documentação da sessão

Ler `AI_RULES.md`, `CONTEXT.md`, `DECISIONS.md`, `TODO.md`, `PROMPT.md` e o README
no início de uma sessão. O status de validação fica em `TODO.md`.
# Contratos iniciais de props entre Android e desktop (2026-11-30)

`TextPropsContract<P>` no núcleo define tamanho, peso e cor do texto, família
da fonte e as sobrecargas reativas. `TextComponentProps` desktop implementa o
contrato. `TextProps` Android também o implementa; o bridge observa os estados
enquanto a `TextView` está montada e encerra as assinaturas na desmontagem.
Valores nulos de estado usam o tema. Uma chamada estática posterior substitui
o vínculo reativo correspondente no Android.
`TextProps.tone(...)` usa os mesmos papéis de cor do desktop. A implementação
Android mantém a enumeração no artefato da plataforma para evitar dividir o
pacote `megalodonte.props` entre módulos JPMS.

Contratos iniciais de botão, imagem e input também foram adicionados ao núcleo.
Contratos de layout, Row, Column e Container cobrem as operações comuns de
espaçamento, tamanho, alinhamento e clique; o bridge Android chama `onClick`
quando a view do layout recebe um toque.
`RowProps` também aceita alinhamento inicial, central e final na horizontal e
alinhamento inferior na vertical; a bridge aplica a gravidade ao layout nativo.
Os layouts Android aplicam largura mínima e limites máximos durante a medição
nativa. `ContainerProps` acompanha fundo de tema ou superfície nas trocas de tema
e carrega `bgImage` como recurso do classpath, recortado proporcionalmente para
cobrir o container. Um caminho sem recurso acessível mantém o fundo de cor.
`InputProps` agora expõe os limites de tamanho, fundo, borda, padding e tom do
texto compartilhados com desktop. A bridge aplica esses valores a `EditText` e,
nos modos Material, a `TextInputLayout`. As sobrecargas reativas de tamanho, cor
e peso do texto de `InputProps` e `CheckboxProps` mantêm retorno fluente e
assinaturas descartáveis.
`ButtonProps` também herda as opções reativas de tamanho, cor, peso e família
de fonte; a bridge refaz o estilo do botão quando esses estados mudam.
`SelectProps` tipada foi adicionada ao seletor Android. `searchable()` troca o
spinner por um `AutoCompleteTextView`, mantendo o valor escolhido no `State`;
a digitação de filtro não confirma uma escolha. Os dois modos aplicam dimensões,
borda, padding e estilo de texto, com assinaturas reativas descartadas na
desmontagem.
`DatePickerProps` configura formato, locale, edição, `State<LocalDate>` opcional
e aparência do campo Android. O estado original do componente continua ISO;
o bridge sincroniza as duas formas ao montar. No modo editável, o usuário
digita a data e confirma ao sair do campo; um toque longo abre o calendário.
`Card` e `CardProps` criam uma superfície nativa de um filho, com padding,
dimensões, fundo, borda e elevação; o renderer aplica o tema novamente quando
ele muda.
`Canva` mantém cada filho com coordenadas absolutas em unidades escaláveis. A
bridge usa `FrameLayout`, aplica limites de medição, padding, clique, fundo e
borda definidos em `CanvaProps`.
`FlowRow` usa um `ViewGroup` que mede os filhos e quebra linhas pela largura
disponível, com espaçamentos horizontal e vertical independentes. `GridFlow`
mede células fixas e calcula a quantidade de colunas durante cada layout.
`SimpleTable<T>` recebe colunas tipadas e `ReadableState<List<T>>`, suporta
paginação local, seleção e toque duplo. `SimpleTableProps` controla limites,
cabeçalho, zebra, seleção, foco, separadores, fundo e borda no renderer Android.
O inventário das classes concretas de props desktop foi encerrado em 2026-12-01.
`ButtonProps.iconOnRight()` também existe no Android e move o drawable inicial
para o lado final quando o botão possuir um ícone nativo.
No Android, a cor de fundo reativa do botão é observada enquanto montado;
`Image` aceita caminho fixo como `String` (inclusive `new Image("logo.png")` com
tamanho padrão de 100 × 100 dp) ou `State<String>` para fonte mutável.
`ImageProps` controla tamanho e preservação de proporção. O inventário integral
das props desktop e os testes visuais dos adaptadores ainda são pendentes.
O core e os componentes desktop passaram em `test publishToMavenLocal`. Os testes
de contrato Android, a compilação da bridge e a compilação do app consumidor
passaram com Gradle 9.2. O wrapper Android 8.13 não inicia com o JDK `25-ea`
disponível neste ambiente. Ainda faltam testes instrumentados dos novos efeitos
visuais, mudanças reativas e descarte no renderer Android.

O repositório publica `megalodonte-base-android` e
`megalodonte-bridge-android` no JitPack com o grupo multimódulo derivado de
`GROUP.ARTIFACT`. O `jitpack.yml` instala somente as duas publicações e fixa
separadamente as tags de core, theme e reactivity; o fluxo local continua com
os módulos compostos e as coordenadas `megalodonte:*`.
