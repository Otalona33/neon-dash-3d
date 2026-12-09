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

Trilhas de [Kevin MacLeod](https://incompetech.com/) (incompetech.com), sob [CC-BY](https://creativecommons.org/licenses/by/3.0/) — atribuição obrigatória, registrada aqui. Arquivos em `android/src/main/assets/music/`:

- "Mining by Moonlight" — menu (calma, 81 BPM, 3:24). https://incompetech.com/music/royalty-free/mp3-royaltyfree/Mining%20by%20Moonlight.mp3
- "Bit Shift" — corrida (synthwave/arcade energético, 3:12). https://incompetech.com/music/royalty-free/mp3-royaltyfree/Bit%20Shift.mp3

## Fundo

A imagem de fundo atual do jogo (céu/cidade 2D) não tem origem nem licença registradas neste repositório — a fonte não consta nos registros do projeto. Se a origem for identificada, registre-a aqui antes de redistribuir o jogo fora deste repositório.

## Ferramentas

- [libGDX 1.14.2](https://github.com/libgdx/libgdx) — Apache License 2.0. O carregador OBJ usado para a nave faz parte do libGDX. Os modelos glTF são carregados com a extensão [gdx-gltf 2.3.0](https://github.com/mgsx-dev/gdx-gltf) (Apache License 2.0), obtida via JitPack.
