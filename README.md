# Opsexy Ghost Flight · Meteor 1.21.11

[Baixar o addon para o Meteor 1.21.11](Opsexy-Ghost-Flight-1.21.11.jar?raw=1)

> [!IMPORTANT]
> Antes de ativar o **Trident Fly** ou o **Elytra Bounce Ghost**, equipe a elytra e coloque estes três itens na barra rápida.
>
> - **Tridente com Riptide III (Correnteza III)**
> - **Escudo**
> - **Balde de água**

## Instalação

1. Feche a instância de Minecraft. No PrismLauncher, abra a pasta de mods da instância br.
2. Coloque apenas Opsexy-Ghost-Flight-1.21.11.jar junto do Meteor Client, Fabric API e ViaFabricPlus. O Opsexy original não é necessário para jogar.
3. Abra o jogo em 1.21.11 e selecione 1.20.4 no ViaFabricPlus antes de entrar. O motor original exige um protocolo até 1.20.6. O modo nativo de 1.21.11 e o mundo integrado nessa versão não atendem a esse requisito.
4. Abra o menu do Meteor na aba Opsexy. Desligue outros módulos de voo que possam interferir.

## Ghost Block e Any Height

Fora da chuva, mantenha **Ghost Block** ligado. Para usar **Any Height** longe do chão, leve também um bloco inteiro, como pedra, na barra rápida.

## Módulos

- **Trident Fly** — entre em voo com a elytra. Segure o tridente na mão principal, aponte e mantenha o botão de usar pressionado. Solte para parar de pedir impulsos.
- **Elytra Bounce Ghost** — em uma área livre, ative o módulo com a elytra equipada. Ele avança, salta e tenta reabrir a elytra. O impulso com tridente é automático e horizontal. Desligue para parar o avanço. Agachar ou abrir uma tela pausa o controle.
- Os módulos se alternam. A tecla de ativação pode ser definida pelo menu do Meteor.

## Opções

- **Ghost Block** corresponde a BlockDesync. Fora da chuva, usa a lógica de colocação do bloco e da água do Opsexy.
- **Any Height** permite usar um bloco inteiro longe do solo. Vem ligado nos dois módulos. Foi estendido ao Bounce, que originalmente usava o impulso perto do chão.
- **Max Speed** suspende novos impulsos quando a velocidade alcança o valor configurado. Não limita a velocidade já adquirida. O padrão é 300 km/h, considerando a velocidade horizontal no Bounce e a total no Fly.
- **Pitch Lock** controla a inclinação do Bounce. Com Auto Pitch ligado, alterna entre 90° e 2° conforme a queda. Desligue Auto Pitch para escolher Bounce Pitch.
- Após uma correção de posição, há uma pausa de um segundo. A aceitação do movimento depende das regras e da versão do mundo de destino.

## Projeto

A pasta src contém a integração com Meteor e os controles. Os nomes class_ e method_ são do mapeamento intermediary do Fabric. Port.java usa ASM durante a compilação para reaproveitar do JAR original apenas RiptideBoost, GhostBlocks, ElapsedTimer e suas classes internas. As referências ao cliente original foram substituídas pelas integrações do addon. O projeto não contém o cliente completo nem os seus arquivos de configuração.

Para recompilar no PC de origem, execute `.\build.ps1` no PowerShell na raiz deste repositório. Requer o JDK 25, o JAR do Opsexy que contém GhostBlocks e RiptideBoost, as bibliotecas locais do PrismLauncher e a instância br já iniciada ao menos uma vez com Meteor 1.21.11-86 e ViaFabricPlus 4.4.15. O script aceita os parâmetros -Prism, -JavaHome, -MeteorInstance e -Original. O resultado usa bytecode Java 21.

A validação local cobre carregamento e integração. Não houve teste de voo em servidor.
