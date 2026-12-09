# Neon Dash 3D

**Desenvolvido por Loba.**

[Baixar o projeto Android completo (ZIP)](https://github.com/Otalona33/neon-dash-3d/archive/refs/heads/main.zip) · [Repositório público no GitHub](https://github.com/Otalona33/neon-dash-3d)

Um jogo 3D de corrida infinita para Android, feito em Java com libGDX. Corra por seis distritos futuristas numa pista com curvas e ladeiras, troque de faixa, pule barreiras, desvie de sentinelas e muralhas, colete moedas, atire nos obstáculos e nos rivais, dispute posição com 3 corredores rivais e use escudo, ímã, multiplicador de pontos, câmera lenta e estrela. Desbloqueie veículos e visuais na garagem e bata seu recorde local.

## Como jogar

- Deslize para a esquerda ou para a direita para trocar de faixa.
- Deslize para cima ou toque para pular.
- Toque no botão `ATIRAR` no canto inferior direito (ou tecla `Espaço` no teclado) para disparar projéteis de neon: obstáculos altos levam 1 tiro para explodir (a Muralha leva 2, +25 pontos cada) e rivais atingidos rodopiam por 2 segundos.
- Dispute a corrida com 3 rivais (kart magenta, compacto dourado e esportivo violeta): o HUD mostra sua posição ao vivo (1º a 4º) e o fim de jogo mostra a posição final. Os rivais trocam de faixa, desviam e pulam obstáculos e aceleram/desaceleram para manter a disputa acirrada.
- Caixas de item flutuantes (cubos ciano brilhantes) dão um poder aleatório: escudo, ímã, 2X, câmera lenta ou estrela.
- Toque no botão `II` no alto à direita para pausar.
- Toque no botão `SOM`/`MUDO` (ou tecla `M` no teclado) para ligar/desligar a música.
- Recolha moedas e poderes: escudo, ímã de moedas, pontuação em dobro, câmera lenta e estrela (invencível e destrói obstáculos).
- Obstáculos: caixas baixas (dá para pular ou atirar), barreiras altas com faixas de neon, sentinelas que deslizam entre as faixas, muralhas que bloqueiam duas faixas e sequências em zigue-zague.
- A pista tem curvas suaves e subidas/descidas que ficam mais fortes conforme a corrida avança, com câmera cinematográfica baixa atrás do veículo, arcos de neon, postes de luz e linhas de velocidade.
- A cada 24 segundos a corrida entra em um novo distrito — Metro Neon, Vale Cristal, Porto Cibernético, Cidade Aurora, Zona Industrial e Jardim Vertical — cada um com céu, cor neon, prédios e ritmo próprios.
- Abra a garagem pelo menu para equipar ou comprar veículos e cores.
- Veículos (aba VEÍCULOS da garagem): Nave "Cometa" (ÓRBITA, grátis), Kart "Tucano" (TUCANO, grátis, troca de faixa mais rápida), Compacto "Brisa 1.0" (BRISA MOTORS, 150 moedas) e Esportivo "Falcão GT" (FALCÃO, 300 moedas, mais veloz). A cor escolhida na aba CORES pinta a carroceria. Cada veículo tem visual próprio e detalhado (rodas com calota, aerofólio, faróis, faixa de neon, escapamento).
- A música do menu ("Neon Amanhecer", synthwave calma) toca no menu e na pausa; na corrida toca "Neon Velocidade" (synthwave energética). Ambas são trilhas originais compostas para o jogo ("Neon Dash Sound") e tocam em loop; se uma faixa não carregar, o jogo segue mudo.
- No teclado: setas ou A/D para mudar de faixa; seta para cima ou W para pular; Espaço para atirar; M para mudo.

Ao abrir, o jogo mostra uma splash com a logo "NEON DASH 3D" sobre a cidade viva; o menu traz a logo grande, o slogan "DESVIE • COLETE • SOBREVIVA" e o recorde em destaque.

## Efeitos sonoros

Por enquanto só há música — o tiro ainda não tem som. Está registrado como melhoria futura.

## Abrir e compilar

1. Instale o Android Studio, um JDK 17 e o Android SDK Platform 36.
2. Abra a pasta `neon-dash-3d` no Android Studio e aguarde a sincronização do Gradle.
3. Execute o app em um dispositivo Android ou emulador com OpenGL ES 2.0 ou superior.
4. Instale Python 3 e Pillow (`python3 -m pip install Pillow`) e execute `python3 scripts/fetch_game_assets.py` para baixar os pacotes CC0 e preparar os modelos. A primeira execução baixa cerca de 430 MiB. Com Gradle 8.11.1 instalado, gere um APK de depuração com `gradle :android:assembleDebug`. O arquivo será criado em `android/build/outputs/apk/debug/`.

O projeto usa Android `minSdk 23`, `targetSdk 35` e libGDX `1.14.2`. A primeira sincronização precisa baixar as dependências do Maven Central e do Google Maven.

## Estrutura

- `core/`: código do jogo, renderização 3D e controles.
- `android/`: inicializador Android e configuração do aplicativo.

O veículo do jogador usa o modelo gratuito Spaceship3, com opções de cor na garagem; se o arquivo não puder ser carregado, o jogo mantém o modelo 3D integrado como fallback. Os prédios usam os modelos glTF `Building_Large_2`, `Building_Small_1` e `Building_Medium_2` e os obstáculos baixos usam o modelo glTF `Prop_Crate_Large`, carregados com a extensão [gdx-gltf](https://github.com/mgsx-dev/gdx-gltf) 2.3.0 (via JitPack); se um modelo glTF não puder ser carregado, o jogo mantém o modelo primitivo integrado como fallback. A biblioteca de assets CC0 acompanha o APK. O projeto mira um APK acima de 300 MB conforme solicitado; o workflow verifica esse limite e executa um teste de inicialização em emulador.

## Versão 1.7.0

- Visual completo: câmera cinematográfica baixa atrás do veículo (FOV abre com a velocidade, inclina na troca de faixa e nas curvas), pista com curvas suaves e ladeiras que ficam mais fortes com o tempo, pista segmentada com textura de asfalto, trilhos de neon, arcos de neon para passar por baixo, postes de luz e linhas de velocidade no ar.
- Obstáculos com textura de verdade: barreiras altas, sentinelas e muralhas com corpo escuro, faixas de neon em cima/embaixo e listras luminosas na frente; moedas mais grossas e brilhantes.
- Tiro: botão `ATIRAR` na corrida (ou Espaço) dispara projéteis de neon com cooldown de 0,35s; obstáculos altos explodem com 1 tiro (Muralha com 2, +25 pontos cada) com efeito de explosão.
- Rivais estilo Mario Kart: 3 corredores (kart magenta, compacto dourado, esportivo violeta) com troca de faixa, desvio/pulo de obstáculos, rubber-banding leve e rodopio de 2s quando atingidos por tiro; HUD mostra a posição ao vivo (1º a 4º) e o fim de jogo mostra a posição final.
- Caixas de item flutuantes que dão um poder aleatório (escudo, ímã, 2X, câmera lenta ou estrela), convivendo com as esferas de poder.
- Veículos detalhados: cada veículo agora é um modelo multi-partes (carroceria, cabine com vidro, rodas com calota, aerofólio, faróis, faixa de neon, escapamento, grade/para-choques), reconhecível de longe — vale para o jogador e para os rivais.
- Música nova: trilhas originais de synthwave compostas para o jogo ("Neon Dash Sound"): "Neon Amanhecer" no menu (96 BPM) e "Neon Velocidade" na corrida (128 BPM), substituindo as faixas anteriores, que soavam como chiptune/8-bit.

Futuro: DLC Brasil (veículos e distritos com identidade brasileira) e DLCs de outros países; a tabela `VehicleDef` permite adicionar veículos como dados. Efeito sonoro de tiro (hoje só há música).

- Fontes Orbitron Bold (títulos) e Chakra Petch SemiBold (interface), via gdx-freetype — corrigem o `•` e os acentos que apareciam como quadradinhos.
- Correção da sombra: a nave agora acompanha a faixa certa ao trocar de faixa.
- Fim de jogo e pausa com painel opaco; a nave não aparece atrás dos botões.
- Terceiro modelo de prédio (`Building_Medium_2`) alternando com os outros dois.
- Veículos na garagem (abas VEÍCULOS | CORES): Nave Cometa, Kart Tucano, Compacto Brisa 1.0 e Esportivo Falcão GT, com preços e velocidades próprias.
- Música de fundo em loop (Kevin MacLeod, CC-BY): "Mining by Moonlight" no menu e "Bit Shift" na corrida, com botão de mudo e tecla M.

Futuro: DLC Brasil (veículos e distritos com identidade brasileira) e DLCs de outros países; a tabela `VehicleDef` permite adicionar veículos como dados.

## Desempenho (1.7.0)

- **Modo gráfico LEVE / NORMAL** (botão no canto superior esquerdo do menu e na tela de pausa, salvo em Preferences): no LEVE, metade dos prédios e dos arcos/postes, sem faixas de luz dos prédios, sem linhas de velocidade, sem sombras dos obstáculos e explosões com 3 partículas em vez de 6 — cerca de 90 draw calls a menos por frame. O NORMAL mantém o visual completo.
- **Limite de 60 FPS** (`setForegroundFPS(60)`): em telas de 120 Hz o jogo tentava renderizar até 120 quadros por segundo, dobrando o trabalho sem ganho visível num runner.
- **Menos draw calls**: as faixas tracejadas da pista agora são desenhadas na textura do asfalto (72 modelos a menos por frame); as partes dos veículos foram fundidas por material (Kart 21 → 7, Compacto 27 → 8, Esportivo 25 → 8) e as faixas de neon dos obstáculos viraram uma só parte (5 → 2 por obstáculo) — mesmo visual, uma chamada de desenho por material em vez de uma por peça.
- **Zero alocação por frame**: HUD reutiliza cores estáticas e objetos `GlyphLayout`/`Color` reaproveitados; `Vector3` temporário reutilizado em obstáculos e coletáveis; a cor dos trilhos e o neon dos arcos só são refeitos quando o distrito muda; o nevoeiro falso dos prédios é atualizado a cada 3 quadros.
- **Pooling**: projéteis e explosões são reutilizados (5 explosões × 6 partes pré-criadas) em vez de criar um `ModelInstance` novo a cada tiro/explosão.
- **Mipmaps** no cenário de fundo e no logo, para não sobrecarregar o cache de textura ao reduzir a imagem para a tela.

## Licença

O código original deste projeto está sob a licença MIT. Veja `LICENSE`.

## Créditos e dependências

Veja [`ASSET_CREDITS.md`](ASSET_CREDITS.md) para a origem, autoria e licença dos pacotes e modelos utilizados. As licenças originais CC0 acompanham os arquivos. O projeto usa [libGDX](https://github.com/libgdx/libgdx), framework open source para jogos Java e Android, versão `1.14.2`, sob Apache License 2.0. A dependência é obtida pelo Maven; o código-fonte do framework não foi copiado para este repositório. Veja `THIRD_PARTY_NOTICES.md`.
