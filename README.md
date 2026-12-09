# Neon Dash 3D

[Baixar o projeto Android completo (ZIP)](https://github.com/Otalona33/neon-dash-3d/archive/refs/heads/main.zip) · [Repositório público no GitHub](https://github.com/Otalona33/neon-dash-3d)

Um jogo 3D de corrida infinita para Android, feito em Java com libGDX. Corra por seis distritos futuristas, troque de faixa, pule barreiras, desvie de sentinelas e muralhas, colete moedas e use escudo, ímã, multiplicador de pontos, câmera lenta e estrela. Desbloqueie veículos e visuais na garagem e bata seu recorde local.

## Como jogar

- Deslize para a esquerda ou para a direita para trocar de faixa.
- Deslize para cima ou toque para pular.
- Toque no botão `II` no alto à direita para pausar.
- Toque no botão `SOM`/`MUDO` (ou tecla `M` no teclado) para ligar/desligar a música.
- Recolha moedas e poderes: escudo, ímã de moedas, pontuação em dobro, câmera lenta e estrela (invencível e destrói obstáculos).
- Obstáculos: caixas baixas (dá para pular), barreiras altas, sentinelas que deslizam entre as faixas, muralhas que bloqueiam duas faixas e sequências em zigue-zague.
- A cada 24 segundos a corrida entra em um novo distrito — Metro Neon, Vale Cristal, Porto Cibernético, Cidade Aurora, Zona Industrial e Jardim Vertical — cada um com céu, cor neon, prédios e ritmo próprios.
- Abra a garagem pelo menu para equipar ou comprar veículos e cores.
- Veículos (aba VEÍCULOS da garagem): Nave "Cometa" (ÓRBITA, grátis), Kart "Tucano" (TUCANO, grátis, troca de faixa mais rápida), Compacto "Brisa 1.0" (BRISA MOTORS, 150 moedas) e Esportivo "Falcão GT" (FALCÃO, 300 moedas, mais veloz). A cor escolhida na aba CORES pinta a carroceria.
- A música do menu ("Mining by Moonlight", Kevin MacLeod) toca no menu e na pausa; na corrida toca "Bit Shift" (Kevin MacLeod). Ambas em loop; se uma faixa não carregar, o jogo segue mudo.
- No teclado: setas ou A/D para mudar de faixa; seta para cima, W ou Espaço para pular; M para mudo.

Ao abrir, o jogo mostra uma splash com a logo "NEON DASH 3D" sobre a cidade viva; o menu traz a logo grande, o slogan "DESVIE • COLETE • SOBREVIVA" e o recorde em destaque.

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

## Versão 1.6.0

- Fontes Orbitron Bold (títulos) e Chakra Petch SemiBold (interface), via gdx-freetype — corrigem o `•` e os acentos que apareciam como quadradinhos.
- Correção da sombra: a nave agora acompanha a faixa certa ao trocar de faixa.
- Fim de jogo e pausa com painel opaco; a nave não aparece atrás dos botões.
- Terceiro modelo de prédio (`Building_Medium_2`) alternando com os outros dois.
- Veículos na garagem (abas VEÍCULOS | CORES): Nave Cometa, Kart Tucano, Compacto Brisa 1.0 e Esportivo Falcão GT, com preços e velocidades próprias.
- Música de fundo em loop (Kevin MacLeod, CC-BY): "Mining by Moonlight" no menu e "Bit Shift" na corrida, com botão de mudo e tecla M.

Futuro: DLC Brasil (veículos e distritos com identidade brasileira) e DLCs de outros países; a tabela `VehicleDef` permite adicionar veículos como dados.

## Licença

O código original deste projeto está sob a licença MIT. Veja `LICENSE`.

## Créditos e dependências

Veja [`ASSET_CREDITS.md`](ASSET_CREDITS.md) para a origem, autoria e licença dos pacotes e modelos utilizados. As licenças originais CC0 acompanham os arquivos. O projeto usa [libGDX](https://github.com/libgdx/libgdx), framework open source para jogos Java e Android, versão `1.14.2`, sob Apache License 2.0. A dependência é obtida pelo Maven; o código-fonte do framework não foi copiado para este repositório. Veja `THIRD_PARTY_NOTICES.md`.
