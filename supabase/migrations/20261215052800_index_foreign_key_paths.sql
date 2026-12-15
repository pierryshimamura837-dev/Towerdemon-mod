-- Applied to the connected Supabase project as index_foreign_key_paths.
create index if not exists ak_admin_audit_actor_user_idx on public.ak_admin_audit(actor_user_id);
create index if not exists ak_admin_audit_target_user_idx on public.ak_admin_audit(target_user_id);
create index if not exists ak_coin_transactions_actor_user_idx on public.ak_coin_transactions(actor_user_id);
create index if not exists ak_equipped_cosmetics_cosmetic_idx on public.ak_equipped_cosmetics(cosmetic_id);
create index if not exists ak_player_roles_granted_by_idx on public.ak_player_roles(granted_by);
create index if not exists ak_player_roles_role_idx on public.ak_player_roles(role_id);
create index if not exists ak_purchases_cosmetic_idx on public.ak_purchases(cosmetic_id);
create index if not exists ak_tags_created_by_idx on public.ak_tags(created_by);
create index if not exists private_ak_player_bans_created_by_idx on private.ak_player_bans(created_by);
