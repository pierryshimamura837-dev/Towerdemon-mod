# AKATSUKI CLIENT

Cliente/mod client-side para Minecraft Java 1.21.11, Fabric e Java 21.

> **Estado:** reconstrução em andamento. Esta branch é a base de migração; ainda não representa um JAR completo ou testado. Não instale como versão final.

## Direção do projeto
- Interface vermelha e preta, com páginas de HUD, configurações, cosméticos, loja, inventário e comandos.
- Persistência local de preferências e keybinds, independente de troca de servidor ou reinício do jogo.
- Cosméticos 3D equipáveis (coroa, chifres, máscaras, auréolas, acessórios e olhos estilizados), com prévia e compatibilidade entre peças.
- Shields cosméticos do Minecraft com texturas animadas importadas pelo usuário: converter GIF em quadros de textura e metadados de animação; não carregar GIF diretamente como textura.
- Loja com preços baixos em AKTSK Coins, compras permanentes e inventário sincronizado pelo backend.
- Recompensa de 1 AKTSK Coin por 30 minutos elegíveis, validada no servidor para impedir manipulação do relógio local.
- Ferramentas administrativas com autorização validada no backend e trilha de auditoria.
- Integração Supabase para perfis, saldo, compras, inventário e permissões.

## Desenvolvimento e compilação
Requer JDK 21, Minecraft 1.21.11, Fabric Loader e Fabric API compatíveis. Execute ./gradlew build (ou gradlew.bat build no Windows). O JAR de saída fica em build/libs/.

## Segurança
- Não coloque chaves secretas do Supabase, senhas ou tokens no código-fonte ou no JAR.
- Use Supabase RLS e funções server-side para operações de moedas, compras, bans e permissões.
- Nunca confie no nickname local como prova de identidade ou autorização.
- Conta offline/pirata não oferece identidade forte; recursos de conta e economia precisam de autenticação real e regras claras do servidor.

## Situação das funcionalidades
A branch contém código legado de keybinds e protótipos locais de cosméticos. A loja, sincronização, economia, comandos administrativos, importador GIF e cosméticos finais ainda precisam ser implementados e testados. Consulte docs/IMPLEMENTATION_PLAN.md.
