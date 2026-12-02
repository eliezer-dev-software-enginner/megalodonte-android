# Props desktop e Android

Inventário de `megalodonte-components-desktop` comparado com o Android em
2026-11-30. Uma prop só conta como portada quando o método configura a view
nativa, além de compilar. Tipos ligados a JavaFX exigem um equivalente Android;
um método vazio não representa paridade.

Em 2026-12-01, todas as classes concretas `*Props` do artefato desktop possuem
uma implementação Android equivalente e todos os métodos públicos de configuração
foram inventariados. `Props` e `TextComponentProps` são bases abstratas JavaFX;
no Android, seu comportamento está em `LayoutProps` e `TextProps`.

| Família desktop | Estado Android | Trabalho restante |
| --- | --- | --- |
| TextProps / TextComponentProps | Texto, botão, input e checkbox aplicam tamanho, peso, cor, família e estados reativos; texto e input aplicam tom | Testar os efeitos e o descarte no dispositivo |
| ButtonProps | Variante, tamanho, borda, padding e estilo de texto aplicados | `iconOnRight` depende de um ícone nativo para Button; testar visualmente |
| ImageProps | Tamanho e preservação de proporção aplicados | Testar fontes de imagem e troca de tema no dispositivo |
| InputProps | Cor, borda, padding, limites de tamanho, tom e texto reativo aplicados | Testar campos simples e Material, incluindo multiline, no dispositivo |
| LayoutProps / RowProps / ColumnProps / ContainerProps | Tamanho, limites, alinhamento, clique, fundos e `ContainerProps.fillWidth()` aplicados | Testar medição, imagem de fundo e mudanças de tema no dispositivo |
| CheckboxProps | Estilo de texto herdado e aplicado | Testar estados reativos e ciclo de vida no dispositivo |
| DatePickerProps | Formatação, locale, edição, dimensões, borda e padding aplicados ao campo Android; `State<LocalDate>` sincroniza com o estado ISO | Testar digitação, diálogo, locale e ciclo de vida no dispositivo |
| SelectProps | Controle tipado com busca nativa, dimensões, borda, padding, tom e texto reativo | Testar filtro, popup e estados no dispositivo; seleção de objetos tipados ainda não portada |
| CardProps | Card nativo com conteúdo, dimensões, padding, borda, fundo e elevação | Testar aparência e comportamento de preenchimento no dispositivo |
| CanvaProps | Superfície nativa com filhos posicionados, limites, clique, fundo e borda | Testar posicionamento e medição no dispositivo |
| FlowRowProps | Layout nativo mede filhos, quebra linhas, aplica espaçamento, alinhamento, fundo e clique | Testar redimensionamento e conteúdo heterogêneo no dispositivo |
| GridFlowProps | Grid nativo mede células fixas, quebra linhas e aplica espaçamento/alinhamento | Testar diferentes larguras e listas grandes no dispositivo |
| SimpleTableProps | Tabela Java tipada com colunas, dados reativos, paginação, seleção, toque duplo e todas as cores/dimensões das props | Testar rolagem, foco, seleção e tabelas grandes no dispositivo; edição e multisseleção ainda são APIs futuras |
| MenuBarProps | Padding total ou por lado implementa `MenuBarPropsContract`; padrão sem inset implícito na `Toolbar` | Testar visualmente título, navegação e overflow com paddings diferentes no dispositivo |

`TextTone` tem o mesmo nome e valores em cada artefato de plataforma. Ele não
está no core porque `megalodonte.props` já pertence ao módulo JPMS desktop;
duplicar esse pacote no core quebraria a composição dos módulos. O contrato
neutro de tom deve usar um tipo de `megalodonte.common_platform` quando a
migração das APIs consumidoras estiver definida.
