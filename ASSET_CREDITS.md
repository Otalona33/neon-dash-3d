# Créditos dos assets

Os pacotes abaixo são distribuídos no APK como biblioteca local de conteúdo, e os modelos indicados são usados no jogo. Todos foram obtidos na edição Standard gratuita. Os arquivos de licença CC0 acompanham os pacotes originais em `android/src/main/assets/assetpacks/`.

## Quaternius

Autor dos modelos: [Quaternius](https://quaternius.com/). Os modelos listados estão sob [CC0 1.0 Universal](https://creativecommons.org/publicdomain/zero/1.0/).

- [LowPoly Spaceships](https://quaternius.itch.io/lowpoly-spaceships) — `Spaceship3.obj` e `Spaceship3.mtl` carregados como nave do jogador. A pintura do jogo aplica as cores selecionáveis da garagem.
- [Downtown City MegaKit](https://quaternius.itch.io/downtown-city-megakit) — biblioteca Standard incluída e modelos glTF `Building_Large_2`, `Building_Small_1` e `Building_Medium_2` usados em `android/src/main/assets/models/quaternius/city/`.
- [Sci-Fi Essentials Kit](https://quaternius.itch.io/sci-fi-essentials-kit) — biblioteca Standard incluída e modelo glTF `Prop_Crate_Large` usado em `android/src/main/assets/models/quaternius/scifi/`.
- [Modular SciFi MegaKit](https://quaternius.itch.io/modular-sci-fi-megakit) — biblioteca Standard incluída no APK.

Os pacotes originais são mantidos dentro do APK para conservar as atribuições e licenças dos autores, além de formar a biblioteca de conteúdo do jogo. Os modelos usados em runtime têm uma cópia preparada separadamente na pasta `models/quaternius/`. A licença CC0 não exige atribuição; estes créditos são mantidos a pedido do projeto.

## Fontes

- [Orbitron Bold 700](https://fonts.google.com/specimen/Orbitron) — títulos, em `android/src/main/assets/fonts/orbitron-700.ttf`. [SIL Open Font License 1.1](https://openfontlicense.org/).
- [Chakra Petch SemiBold 600](https://fonts.google.com/specimen/Chakra+Petch) — interface, em `android/src/main/assets/fonts/chakra-petch-600.ttf`. [SIL Open Font License 1.1](https://openfontlicense.org/).

## Música

Trilhas originais compostas para o jogo ("Neon Dash Sound", nome fictício — sem artista, banda ou selo real), em synthwave eletrônico moderno, geradas por síntese procedural. Arquivos em `android/src/main/assets/music/`:

- "Neon Amanhecer" (`menu-synthwave.mp3`) — menu (calma, 96 BPM, 2:00, em loop).
- "Neon Velocidade" (`race-synthwave.mp3`) — corrida (energética, 128 BPM, 2:00, em loop).

As faixas anteriores ("Mining by Moonlight" e "Bit Shift", de Kevin MacLeod, CC-BY) foram substituídas na versão 1.7.0 porque soavam como chiptune/8-bit.

## Veículos

Os veículos (Nave Cometa, Kart Tucano, Compacto Brisa 1.0 e Esportivo Falcão GT) são construídos no código a partir de primitivas libGDX (carroceria, cabine com vidro, rodas com calota, aerofólio, faróis, faixa de neon, escapamento, grade e para-choques) — nenhum modelo externo de veículo é usado. A nave do jogador usa o modelo `Spaceship3.obj` (Quaternius, CC0, acima). Marcas fictícias (ÓRBITA, TUCANO, BRISA MOTORS, FALCÃO) — nenhuma marca real.

## Fundo

A imagem de fundo atual do jogo (céu/cidade 2D) não tem origem nem licença registradas neste repositório — a fonte não consta nos registros do projeto. Se a origem for identificada, registre-a aqui antes de redistribuir o jogo fora deste repositório.

## Ferramentas

- [libGDX 1.14.2](https://github.com/libgdx/libgdx) — Apache License 2.0. O carregador OBJ usado para a nave faz parte do libGDX. Os modelos glTF são carregados com a extensão [gdx-gltf 2.3.0](https://github.com/mgsx-dev/gdx-gltf) (Apache License 2.0), obtida via JitPack.
