# Como testar o AKATSUKI CLIENT

## Requisitos
- Minecraft Java 1.21.11.
- Fabric Loader compatível com 1.21.11 e Fabric API.
- Java 21 para executar o Minecraft.

## Instalação
1. Abra o workflow de build da branch \`akatsuki-client-rebuild\`.
2. Baixe o artefato \`AKATSUKI-CLIENT-1.21.11\`.
3. Extraia o JAR e coloque-o na pasta \`mods\` da instalação Fabric 1.21.11.
4. Inicie o jogo e pressione **M** para abrir o menu.

## Conta, loja e inventário
1. No menu principal, abra **Conta / Loja AKTSK**.
2. Crie uma conta com nickname de 3 a 16 letras/números/\`_\` e senha de 10 a 128 caracteres.
3. Entre na conta, abra a loja e compre um cosmético com saldo disponível.
4. Abra o inventário e use Equipar/Remover.
5. Feche e abra o jogo novamente; ao iniciar, o mod tenta restaurar saldo e cosméticos equipados do Supabase.

A senha não é salva no arquivo local. O token de sessão é salvo em \`config/akatsuki-client.json\`; proteja esse arquivo e não o compartilhe.

## Recompensa de tempo
O cliente envia um heartbeat autenticado a cada 60 segundos enquanto há um jogador no mundo e a janela do Minecraft está ativa. O backend acumula até 90 segundos por heartbeat e concede 1 AKTSK Coin a cada 1.800 segundos elegíveis. O backend não consegue provar sozinho que o processo do Minecraft está aberto; ele confia nos heartbeats autenticados.

## Comandos
- \`/ak help\`
- \`/ak conta\`
- \`/ak coins set <jogador> <saldo>\`
- \`/ak coins add <jogador> <quantia>\`
- \`/ak coins remove <jogador> <quantia>\`
- \`/ak ban <jogador> <motivo>\`
- \`/ak unban <jogador>\`

As ações administrativas são autorizadas no Supabase. O nickname por si só não concede Owner/Admin. O nickname \`TowerDemon\` fica reservado ao bootstrap Owner; para ativá-lo, o responsável pelo projeto precisa configurar o segredo \`AK_OWNER_BOOTSTRAP_TOKEN\` nas secrets das Edge Functions e usar o fluxo de claim_owner. Não coloque esse segredo no JAR ou no GitHub.

## Limitações conhecidas desta build
- Os cosméticos de catálogo são protótipos 3D feitos com modelos de blocos vanilla, não os modelos profissionais finais.
- A renderização atual é local; outros jogadores sem o mod não verão os cosméticos.
- O importador de GIF e a aplicação individual de escudo animado ainda não foram implementados.
- A build automatizada comprova compilação, não substitui o teste dentro do Minecraft.


## Importar GIF do escudo
1. No menu principal, abra **Escudo GIF**.
2. Selecione um arquivo `.gif` com 2 a 40 quadros e até 20 MB.
3. O mod cria o pacote `AKATSUKI-Shield-GIF` na pasta `resourcepacks`.
4. Em Opções > Pacotes de recursos, ative o pacote e pressione `F3+T`.

O importador gera quadros PNG animados a partir do GIF. Nesta primeira versão, o pacote substitui a textura-base dos escudos localmente (não é um cosmético individual por jogador e não é transmitido para outros jogadores). Escudos com estandarte ainda podem ter o padrão por cima da área central.
