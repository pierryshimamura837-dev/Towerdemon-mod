# AKATSUKI CLIENT

Mod client-side para Minecraft Java 1.21.11, Fabric e Java 21.

## Estado real desta branch
A compilação automatizada está passando e produz um JAR de desenvolvimento. Isso não significa que todas as funções planejadas estejam prontas.

### Implementado nesta base
- Menu client-side com tema vermelho/preto.
- Keybinds para troca de slots, com atraso opcional e retorno ao slot anterior.
- Salvamento local das keybinds e dos cosméticos locais.
- Migração automática do arquivo antigo `towerdemon-keybinds-advanceds.json` para `akatsuki-client.json`.
- Cosméticos locais de cabeça/ombro desenhados com geometria 3D vanilla (protótipos, não os modelos profissionais finais).
- Comandos client-side `/ak help` e `/ak cosmeticos`.
- Backend Supabase com catálogo, consulta da conta, compra/equipamento, banimento e heartbeat de tempo de jogo.

### Ainda não pronto para teste final
- Login/registro completo para jogadores e sessão persistente no mod.
- Integração do catálogo/inventário/compra com a interface do Minecraft.
- Comandos administrativos integrados à autenticação Owner/Admin.
- Cosméticos 3D profissionais com modelos/skins finais e visibilidade multiplayer.
- Importador de GIF para escudos e renderização animada no jogo.
- Testes dentro do Minecraft em cliente real e servidor multiplayer.

## Build
O GitHub Actions executa `gradle --no-daemon clean build` e publica o JAR como artefato de desenvolvimento.

## Segurança
Não confiar em nickname para conceder Owner/Admin. Ações administrativas devem ser autorizadas no servidor com sessão autenticada e papéis do banco. Nunca colocar chaves secretas do Supabase no JAR.

## Backend
Projeto Supabase: `exekkbxjjadctzzarlfn`. As funções protegidas exigem JWT válido. O heartbeat registra períodos de atividade reportados pelo cliente; ele não consegue provar sozinho que o processo Minecraft está aberto.

## Próximos passos
Consultar `docs/IMPLEMENTATION_PLAN.md` e `COSMETIC_ASSETS.md`.