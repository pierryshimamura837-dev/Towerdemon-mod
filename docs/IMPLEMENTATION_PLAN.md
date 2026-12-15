# AKATSUKI CLIENT — plano de implementação

## 1. Base técnica
- [ ] Renomear artefatos, mod id, pacote e metadados para AKATSUKI.
- [ ] Confirmar mappings/API de Fabric 1.21.11 e compilar com JDK 21.
- [ ] Organizar módulos: config, UI, cosmetics, animated textures, account, economy, store, admin e networking.
- [ ] Adicionar testes automatizados e pipeline CI que publique JAR apenas após build/testes verdes.

## 2. Persistência local
- [ ] Migrar keybinds e preferências para esquema versionado.
- [ ] Salvar toggles, HUDs, cosmético equipado e preferências de animação atomicamente.
- [ ] Testar troca de servidor, desconexão, reinício e atualização de versão.

## 3. Cosméticos 3D
- [ ] Importar modelos com licença compatível ou assets originais.
- [ ] Converter para formato suportado pelo renderer do mod.
- [ ] Criar renderização de cabeça/ombros/costas, escala e alinhamento por skin.
- [ ] Prévia, equipar/remover, compatibilidade de slots e sincronização para usuários do client.
- [ ] Testar em primeira e terceira pessoa, diferentes skins e outros mods.

## 4. Shields com GIF
- [ ] Importador local de GIF com validação de dimensões, número de quadros e duração.
- [ ] Converter GIF em spritesheet/PNG e metadados .mcmeta (Minecraft não renderiza GIF diretamente).
- [ ] Aplicar textura no escudo vanilla sem alterar comportamento de jogo.
- [ ] Prévia, velocidade/loop, persistência e fallback para arquivos inválidos.
- [ ] Testar em mão principal/secundária e em renderizações de inventário/terceira pessoa.

## 5. Loja e AKTSK Coins
- [ ] Catálogo com preços econômicos e IDs estáveis.
- [ ] Compra transacional no backend; nunca confiar no saldo calculado pelo cliente.
- [ ] Inventário permanente, equipar e restaurar ao entrar.
- [ ] Recompensa de 1 moeda por 30 minutos elegíveis com cooldown/tempo validado server-side.
- [ ] Exibir saldo, histórico e erros de conexão.

## 6. Conta, cargos e administração
- [ ] Autenticação segura; não usar senha fixa embutida no mod nem autenticar apenas por nickname.
- [ ] Papéis e permissões consultados no backend.
- [ ] Comandos /ak help, ban/unban, setar moedas e consultas administrativas.
- [ ] Validar cada ação no servidor, registrar autor, alvo, motivo e timestamp.
- [ ] Não conceder Owner por nickname informado pelo cliente.

## 7. Supabase
- [ ] Tabelas de profiles, wallets, transactions, cosmetics, inventory, purchases, roles, bans e audit_logs.
- [ ] RLS restritiva; operações sensíveis por Edge Functions/RPC.
- [ ] Chaves públicas apenas no client; service-role key somente em ambiente server-side.
- [ ] Migrações SQL, índices, constraints e testes de autorização.

## 8. Critérios de entrega
- [ ] Build Gradle verde com JDK 21.
- [ ] Teste manual em Minecraft 1.21.11 + Fabric.
- [ ] Testes de persistência, renderização, compra, reconexão e permissões.
- [ ] JAR publicado em GitHub Actions e changelog com limitações conhecidas.

## Estado inicial desta branch
O repositório ainda contém código legado Towerdemon. Este documento é um plano de migração, não uma declaração de que as funcionalidades acima já existem.
