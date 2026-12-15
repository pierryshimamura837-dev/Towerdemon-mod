# Towerdemon keybinds advanceds

Mod client-side para Minecraft Java Edition **1.21.11**, Fabric e Java 21.

## Compilação

O GitHub Actions compila o projeto a cada push na branch `main` e também pode ser iniciado manualmente em **Actions → Build Towerdemon mod → Run workflow**. Quando a compilação terminar com sucesso, baixe o artefato `Towerdemon-keybinds-advanceds-1.21.11` na execução.

## O que já está no código

- Menu client-side aberto pela tecla **M**, reconfigurável em Opções → Controles.
- Editor de atalhos para selecionar uma tecla e um slot da hotbar (1–9).
- Ação opcional em um segundo slot, com intervalo em segundos.
- Opção para retornar ao slot anterior após um tempo.
- Detecção de teclas duplicadas entre as próprias configurações do mod.
- Salvamento local em `.minecraft/config/towerdemon-keybinds-advanceds.json`.
- Avisos iniciais exibidos uma única vez.
- Páginas de termos e regras.

## Ainda em desenvolvimento

A aba de cosméticos está apenas como aviso de desenvolvimento. Os modelos 3D (coroa, gorro, chifres, cão e dragão no ombro) e o visual de escudo com PNG/JPG/GIF ainda precisam da implementação de renderização e importação. Portanto, esta versão **não é a versão completa prometida** e não deve ser anunciada como contendo esses recursos.

## Compatibilidade

Requer Minecraft 1.21.11, Fabric Loader 0.20.1 ou superior, Fabric API e Java 21. Os atalhos apenas selecionam slots da hotbar; ainda assim, verifique as regras do servidor onde jogar.
