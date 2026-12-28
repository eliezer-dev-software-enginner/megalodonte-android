# API da Aplicação Cliente

## Main — mesmo formato do app1-welcome

```java
package my_app;

import megalodonte.application.MegalodonteApp;
import megalodonte.base.theme.ThemeManager;
import megalodonte.theme.DefaultTheme;

public class Main {
    public static void main() {
        ThemeManager.setTheme(new DefaultTheme());
        MegalodonteApp.run(context -> context.useView(new WelcomeScreen()));
    }
}
```

## Tela — componentes e props clássicos

```java
package my_app;

import megalodonte.base.components.Component;
import megalodonte.base.components.ScreenComponent;
import megalodonte.base.state.State;
import megalodonte.components.Button;
import megalodonte.components.Text;
import megalodonte.components.layout_components.Container;
import megalodonte.props.ContainerProps;
import megalodonte.props.TextProps;

public class WelcomeScreen implements ScreenComponent {
    private final State<Integer> clicks = State.of(0);

    @Override public Component render() {
        return new Container(new ContainerProps().paddingAll(20).spacingOf(16)).children(
            new Text("Hello World", new TextProps().fontSize(50)),
            new Text(clicks.map(value -> "Cliques: " + value)),
            new Button("Clique aqui").onClick(() -> clicks.set(clicks.get() + 1))
        );
    }
}
```

O `Text` recebe o estado observável como no desktop. O framework assina o estado,
gera os IDs e envia as atualizações à view nativa. A aplicação só descreve a tela
e altera seu estado no callback.

## Borda tracejada

As props com borda implementam `DashedBorder`: `CardProps`, `ButtonProps`,
`InputProps`, `SelectProps`, `DatePickerProps`, `ShapeProps` (`Square`, `Circle`,
`Rectangle`), `SimpleTableProps` e `CanvaProps`. `borderDashed()` desenha traços
de 4dp separados por 4dp; `borderDashed(dash, gap)` recebe os comprimentos em dp.
Como `borderColor`, ele liga a borda sozinho, com a espessura do tema quando
`borderWidth` não foi definido.

```java
new Card(conteudo, new CardProps().elevation(0).borderRadius(18)
        .borderColor(theme.colors().textSecondary()).borderDashed(3, 3));

new Square(48, new ShapeProps().borderColor("#94a3b8").borderDashed());
```

Limitação: no `Input` com variante `filled()` ou `outlined()` a borda é a caixa do
Material (`TextInputLayout`), que não tem tracejado; lá `borderDashed` é ignorado.
Por enquanto só o Android tem o recurso; o desktop e o contrato do
`megalodonte-core` ainda não.

## Inputs Material e ações do teclado

O mesmo `Input` cobre a apresentação simples, preenchida e contornada. Não é
necessário criar componentes distintos apenas para reproduzir `TextField` e
`OutlinedTextField`: `InputProps.Variant` seleciona o renderer nativo e `label`
define o rótulo flutuante. `PasswordInput` e `TextAreaInput` permanecem separados
porque alteram comportamento, não apenas aparência.

```java
private final State<String> username = State.of("Username");

new Input(username, new InputProps()
        .label("Usuário")
        .placeHolder("Digite seu usuário")
        .outlined()
        .maxWidth(320)
        .borderRadius(8)
        .paddingAll(12)
        .imeAction(InputProps.ImeAction.NEXT))
    .onKeyboardAction(performDefaultAction -> {
        validateUsername();
        performDefaultAction.run();
    });
```

`icon(ResourceIcon)` mostra um ícone nativo antes do texto e do placeholder, a
12dp de distância. Sem `tint`, o ícone usa a cor secundária de texto do tema e
acompanha a troca de tema:

```java
new Input(busca, new InputProps().placeHolder("Buscar").paddingAll(12).borderRadius(10))
    .icon(new ResourceIcon("ic_search", "Buscar", 20));
```

As opções são `DEFAULT`, `DONE`, `NEXT`, `PREVIOUS`, `GO`, `SEARCH` e `SEND`.
Sem `onKeyboardAction`, a ação nativa continua automática: `NEXT`/`PREVIOUS`
movem o foco e `DONE` fecha o teclado. Com um handler, a aplicação decide se e
quando chama `performDefaultAction.run()`, podendo executar validação antes. O
callback antigo `onEnter(Runnable)` permanece compatível, mas, por não receber a
ação padrão, é preferível usar a nova API em formulários com navegação de foco.

## Seletor de data

Para preservar um `State<LocalDate>` pertencente à tela ou ViewModel, use a
fábrica tipada; o estado ISO auxiliar fica encapsulado pelo componente:

```java
private final State<LocalDate> delivery = State.of(LocalDate.now());

DatePicker.localDate(delivery, new DatePickerProps()
        .pattern("dd/MM/yyyy", new Locale("pt", "BR"))
        .placeHolder("dd/mm/aaaa"));
```

O construtor `DatePicker(State<String>)` permanece disponível para modelos que
já armazenam a data em ISO-8601.

## Switch

O texto informado é exibido junto ao controle e também funciona como descrição
acessível:

```java
private final State<Boolean> notifications = State.of(false);

new Switch("Ativar notificações", notifications)
    .onCheckedChange(currentState -> {
        saveNotificationPreference(currentState);
    });
```

Toques na view nativa atualizam o `State`, e mudanças programáticas no `State`
atualizam o controle. `onCheckedChange` roda depois que uma interação do usuário
já atualizou o estado; uma alteração programática no `State` não dispara esse
callback. As cores de thumb e track acompanham o tema. O rótulo usa
`theme.colors().textPrimary()` e a tipografia de corpo por padrão; personalize
um caso específico com props:

```java
new Switch("Ativar notificações", notifications,
    new SwitchProps().textColor("#123456").fontSize(16));
```

## Ícones de recursos Android

Para imagens em `app/src/main/assets`, `new Image("logo.png")` aceita um caminho
fixo e usa o tamanho padrão de `ImageProps` (100 × 100 dp). Essa forma é
decorativa e não define descrição para leitores de tela. Use
`new Image("logo.png", "Logo da aplicação", 96, 96)` para uma imagem com descrição
e tamanho explícitos, ou `new Image(sourceState, "Foto do perfil", 96, 96)`
quando o caminho precisar mudar em tempo de execução. As sobrecargas com
`ImageProps` permitem ajustar tamanho e preservação de proporção.
Estas sobrecargas estão no código atual da biblioteca; o artefato JitPack
`0.0.1` ainda não as inclui.

`ResourceIcon` representa um drawable Android sem expor `ImageView` à aplicação.
Use `android:drawable/nome` para um recurso da plataforma ou `drawable/nome`
para um vector drawable do próprio aplicativo. O mesmo componente pode ser
mostrado isoladamente ou associado a um botão:

```java
var saveIcon = new ResourceIcon(
        "android:drawable/ic_menu_save", "Salvar", 20);

var save = new Button("Salvar", new ButtonProps().primary())
        .icon(saveIcon)
        .onClick(this::save);

var iconOnly = new Button("")
        .icon(saveIcon)
        .accessibleLabel("Salvar pedido")
        .onClick(this::save);
```

O renderer aplica a cor do texto do botão quando o ícone não define `tint` e
respeita `ButtonProps.iconOnRight()`. Nomes inexistentes falham explicitamente na
montagem. Bibliotecas visuais podem fornecer catálogos de fábricas sobre esse
contrato; o framework não precisa conhecer cada coleção.

## Referências de componentes

`Ref<T>` guarda a instância de um componente criado em `render()`, com o mesmo
FQN e assinatura do desktop:

```java
import megalodonte.base.components.Component;
import megalodonte.base.components.Ref;
import megalodonte.components.Button;

private final Ref<Button> botaoSalvar = new Ref<>();

@Override public Component render() {
    return new Button("Salvar").ref(botaoSalvar);
}
```

`botaoSalvar.current()` devolve o componente assim que a árvore é composta, antes
da montagem. No Android a referência expõe apenas o componente declarativo
(label, props, estado associado); a view nativa continua encapsulada na bridge.
Use `State`/`ListState` para mudanças de dados e `Ref` somente quando uma operação
imperativa realmente não puder ser expressa por estado.

## Listas reativas

`Column.items` e `Row.items` aceitam um `ReadableState<List<T>>` — por exemplo um
`ListState` — e um mapper que devolve um componente por item:

```java
private final ListState<String> nomes = ListState.ofEmpty();

@Override public Component render() {
    return new Column(new ColumnProps().fillWidth()).items(
        nomes,
        nome -> new Button(nome, new ButtonProps().fillWidth())
    );
}

@Override public void onMount() {
    nomes.set(List.of("Ana", "Bruno"));
}
```

Também existe `Column.items(List<T>, mapper)` para uma lista estática já materializada.
No overload reativo, cada mudança do estado recria apenas as views do bloco,
mantendo posição, espaçamento e largura no layout pai. O mapper precisa devolver
uma instância nova por item; reutilizar a mesma instância é recusado. Mutar a
lista no lugar não é observado: publique uma nova lista, como as operações do
`ListState` fazem. Ainda não há reconciliação por identidade nem preservação de
foco/estado das views; itens são recriados a cada mudança.

## Atualizações vindas de threads

O helper é o mesmo do desktop: `megalodonte.base.UI.runOnUi(Runnable)`. No Android
ele encapsula um `Handler` do looper principal — o análogo nativo de
`Platform.runLater`. Se o chamador já estiver na thread principal, a tarefa roda
imediatamente (como `Activity.runOnUiThread`); caso contrário, é enfileirada.

```java
new Thread(() -> {
    String resultado = consultaDemorada();
    UI.runOnUi(() -> status.set(resultado));
}).start();
```

Use-o ao voltar de thread de fundo, executor ou callback assíncrono para alterar
`State`/`ListState` que alimentam a tela. Não é necessário (nem permitido) tocar
em views nativas: a bridge só aceita comandos na thread principal e falha
explicitamente fora dela. Alterações de estado feitas na própria thread principal
não precisam do helper.

## Ponto de entrada Android

```java
package my_app;

import megalodonte.android.bridge.MegalodonteActivity;

public final class MainActivity extends MegalodonteActivity {
    @Override protected void main() { Main.main(); }
}
```

Declare `my_app.MainActivity` como launcher no manifest. Essa pequena conexão é
necessária porque Android inicia Activities. O host do framework cuida da bridge,
insets, montagem e descarte. `Main.main()` deve ser chamado por esse host.

## Ciclo de vida opcional

`onMount()` e `onDestroy()` podem ser sobrescritos como no desktop.
Para preservar dados na recriação Android, uma tela também pode implementar:

```java
@Override public Map<String, String> saveState() {
    return Map.of("clicks", clicks.get().toString());
}
@Override public void restoreState(Map<String, String> saved) {
    clicks.set(Integer.parseInt(saved.getOrDefault("clicks", "0")));
}
```

O host salva o mapa em Bundle e o Context restaura antes de chamar `render()`.
O mapa entregue a `restoreState` nunca é nulo, mas fica vazio em uma abertura
nova e pode não conter uma chave opcional; portanto `saved.get("chave")` pode
retornar `null`. Use `getOrDefault`, como no exemplo, ou teste `containsKey`
antes de substituir o valor inicial de um `State`.
Esses hooks são extensões Android opcionais; uma tela estática só precisa de render.

A ordem no `Context.useView` é `restoreState` → `render()` → montagem/assinaturas →
`onMount()`. Ou seja, `render()` sempre roda antes de `onMount()` e não é chamado
de novo quando o estado muda. Como as assinaturas já estão ativas em `onMount`,
preencher um `State` ou uma `ListState` nesse hook atualiza a UI montada
reativamente, inclusive listas. O javadoc de `render()`/`onMount()` registra essa
ordem em inglês.

## Escopo suportado

| Recurso clássico | Implementado no Android |
| --- | --- |
| `Component` / `ScreenComponent` | Árvore neutra, render, onMount/onDestroy |
| `Container` | Construtor vazio/com props e children |
| `ContainerProps` | padding, spacing, limites de tamanho, fundo de tema/superfície e imagem do classpath |
| `Text` | String ou ReadableState, com/sem props |
| `TextProps` | tamanho, peso, cor e família da fonte; `center()` para parágrafos centralizados; estados reativos e tom do tema |
| `Button` | Label, ButtonProps opcional, onClick; `onLongPress(() -> boolean)` no toque longo, em que `true` vibra e cancela o clique |
| `ButtonProps` | variante, fundo, borda, padding, tamanho e texto reativo |
| `State` / `ReadableState` | Fontes originais, incluindo map |
| `ThemeManager` / `DefaultTheme` | Core/tema reais, com todos os tokens; dependência Gradle do cliente |
| `MegalodonteApp.run` / `context.useView` | Inicialização e montagem/troca de tela |
| `ListState` / `ForEachState` | Artefato portátil; `ListState` funciona como `ReadableState<List<T>>` |
| `Ref<T>` / `Component.ref(Ref<T>)` | Holder do componente declarativo; `ref` atribui durante a composição, antes da montagem |
| `UI.runOnUi` | `Handler` do looper principal; executa na hora se já estiver na main thread |
| `Haptics` | Vibração breve: `onTaps(true)` em todos os toques de botão, `perform(Type)` para uma só; segue a configuração do sistema; a biblioteca declara `VIBRATE`, concedida sem perguntar |
| `Column` / `Row` | children/c_child, items estático e items reativo (`ReadableState<List<T>>`) |
| `Input` / `InputProps` | simples, filled e outlined; label/placeholder; ícone inicial (`icon(ResourceIcon)`); ações IME; cor, borda, padding, tamanho e texto reativo |
| `Switch` | Mesmo FQN/construtor desktop; `State<Boolean>`, descrição acessível e binding bidirecional Material |
| `Select` / `SelectProps` | Seleção por `State<String>`; `searchable()`, `fillWidth()`, limites de tamanho e aparência nativa |
| `Stack` / `CircleIndicator` | Camadas nativas com âncoras de canto; círculo decorativo em dp para indicar estado |
| `Rectangle` / `Swipeable` | Retângulo decorativo em dp com `ShapeProps` (indicadores, divisórias); arraste horizontal com `onSwipeLeft`/`onSwipeRight`, sem bloquear toques nem rolagem vertical |
| `PullToRefresh` | Puxar a tela para baixo recarrega o conteúdo; o indicador segue um `State<Boolean>`, que o aplicativo liga no callback e desliga quando os dados chegam. Ocupa o espaço do pai e respeita um `Scroll` interno, em qualquer nível |
| `Modal` | Popup sobre a tela, com fundo escurecido, visível enquanto o `State<Boolean>` for `true`; tocar fora ou voltar grava `false`. O conteúdo traz a própria superfície, como um `Card` |
| `DatePicker` / `DatePickerProps` | Estado ISO com formatação, locale, edição e `State<LocalDate>` opcional; toque longo abre o calendário quando editável |
| `Card` / `CardProps` | Um filho, fundo e borda do tema, padding, tamanho e elevação nativa |
| `Canva` / `CanvaProps` | Filhos em coordenadas absolutas, dimensões, clique, fundo e borda nativa |
| `FlowRow` / `FlowRowProps` | Filhos horizontais com quebra de linha, espaçamentos e alinhamento |
| `GridFlow` / `GridFlowProps` | Células fixas com quebra conforme a largura, espaçamentos e alinhamento |
| `SimpleTable<T>` / `SimpleTableProps` | Colunas tipadas, dados reativos, paginação, seleção/toque duplo e aparência completa |

Os nomes/imports preservam a experiência clássica nesse subconjunto. As classes
Android substituem as implementações JavaFX e não devem ser combinadas com os
jars desktop. APIs específicas de JavaFX, o contrato completo de temas, outros
props/componentes e roteamento ainda não foram portados.

Desde 2026-10-06, consulte [COMPATIBILITY.md](COMPATIBILITY.md) para layouts,
inputs, checkbox, progresso, Show e reatividade portátil. O tema agora é um
artefato real: `implementation("megalodonte:megalodonte-theme:1.0.0-beta")`.
`context.backendContract().supports(Capability.DESKTOP_WINDOWS)` permite
distinguir capacidades. Use isso junto da matriz: não significa que todos os
overloads legados de uma categoria foram portados.

## MenuBar nativa no Android

`megalodonte.components.MenuBar`, `Menu` e `MenuItem` mantêm a API fluida de menus e ações do desktop. No Android, `AndroidNativeBridge` renderiza o componente como uma `android.widget.Toolbar` completa e com largura total por padrão: `.title(...)`, `.subtitle(...)`, `.bgColor(...)` e `.textColor(...)` configuram a apresentação nativa, enquanto os comandos abrem no menu de três pontos. Um único grupo é apresentado diretamente, enquanto vários grupos aparecem como submenus. `MenuItem.showAsAction()` solicita exibição na barra quando houver espaço; os demais itens ficam no overflow.

Por padrão, o conteúdo da barra começa na borda do próprio componente: os
content insets e a margem de título nativos da `Toolbar` são zerados. Para
adicionar recuo explicitamente, use `new MenuBar(new MenuBarProps().paddingAll(12))`
ou os métodos por lado `paddingTop`, `paddingRight`, `paddingDown` e
`paddingLeft`. Essa API implementa o mesmo contrato neutro usado no desktop.

```java
return new MenuBar()
        .title("My App")
        .bgColor("#D32F2F")
        .textColor("#FFFFFF")
        .menu(new Menu("Detalhes").item("Sobre", action));
```

O adaptador `AndroidMenuBar.create(context, bar)` atende telas Megalodonte; o overload legado `create(context, bar, title, subtitle)` continua disponível para Activities Android tradicionais. As ações são `Runnable` executadas na thread da UI. Componentes arbitrários via `trailing(...)` continuam exclusivos da barra Desktop.

`new Menu("Atualizar", action)` representa uma ação direta: no Android ela entra
como item clicável do overflow e executa o callback, sem criar submenu. Esse modo
é uma folha e não pode receber `.item(...)`; use `new Menu("Grupo").item(...)`
quando houver comandos internos.
