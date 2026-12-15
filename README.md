# AKATSUKI CLIENT

Mod client-side para Minecraft Java 1.21.11, Fabric e Java 21.

## Funcionalidades desta versão de desenvolvimento
- Menu vermelho/preto e keybinds persistentes.
- Conta AKATSUKI com registro/login por nickname e senha.
- Sessão local com refresh token.
- Loja AKTSK Coin, catálogo, compra e inventário no Supabase.
- Equipar/remover cosméticos e restaurar cosméticos equipados ao iniciar.
- Recompensa de 1 AKTSK Coin por 30 minutos elegíveis, com heartbeat validado no backend.
- Comandos \`/ak help\`, \`/ak conta\`, administração de moedas e banimento; permissões são verificadas no Supabase.

## Instalar e testar
Leia [docs/TESTING.md](docs/TESTING.md). Baixe o artefato \`AKATSUKI-CLIENT-1.21.11\` no GitHub Actions da branch de desenvolvimento.

## Limitações que ainda faltam
- Cosméticos do catálogo ainda usam geometria vanilla provisória; os modelos profissionais finais não estão integrados.
- Renderização de cosméticos ainda é local, não sincronizada para outros jogadores.
- Importador de GIF e escudo animado individual ainda não estão implementados.
- O bootstrap da conta Owner depende da configuração segura de \`AK_OWNER_BOOTSTRAP_TOKEN\` nas secrets das Edge Functions.
- A compilação automatizada não substitui os testes dentro do Minecraft 1.21.11.

## Backend Supabase
Projeto: \`exekkbxjjadctzzarlfn\`.
As Edge Functions estão versionadas em \`supabase/functions\`; migrações em \`supabase/migrations\`.
A chave publishable no mod é pública por definição. Chaves secret/service-role nunca devem ser incluídas no JAR.

## Segurança e privacidade
O nickname não concede privilégios. Ações Owner/Admin passam por RPCs protegidas no backend. O token de sessão fica no arquivo local \`config/akatsuki-client.json\`; não compartilhe esse arquivo.
