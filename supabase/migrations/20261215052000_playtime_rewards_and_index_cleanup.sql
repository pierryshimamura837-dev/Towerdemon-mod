-- Applied to the connected Supabase project as migration playtime_rewards_and_index_cleanup.
-- Keep this file in sync with the hosted schema migration.
create table if not exists public.ak_playtime (
  user_id uuid primary key references public.ak_profiles(user_id) on delete cascade,
  active_seconds integer not null default 0 check (active_seconds >= 0 and active_seconds < 1800),
  last_heartbeat_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);
alter table public.ak_playtime enable row level security;
revoke all on public.ak_playtime from anon, authenticated;
create index if not exists ak_playtime_last_heartbeat_idx on public.ak_playtime(last_heartbeat_at);

create or replace function private.ak_playtime_heartbeat()
returns jsonb language plpgsql security definer set search_path = ''
as $$
declare
  v_user uuid := auth.uid();
  v_row public.ak_playtime%rowtype;
  v_delta integer;
  v_awarded boolean := false;
  v_balance bigint;
begin
  if v_user is null then raise exception 'Sign in required'; end if;
  insert into public.ak_playtime(user_id, active_seconds, last_heartbeat_at)
  values (v_user, 0, now()) on conflict (user_id) do nothing;
  select * into v_row from public.ak_playtime where user_id = v_user for update;
  v_delta := greatest(0, least(90, floor(extract(epoch from (now() - v_row.last_heartbeat_at)))::integer));
  if now() - v_row.last_heartbeat_at > interval '90 seconds' then
    v_row.active_seconds := 0;
  else
    v_row.active_seconds := v_row.active_seconds + v_delta;
  end if;
  if v_row.active_seconds >= 1800 then
    insert into public.ak_wallets(user_id, balance) values (v_user, 0) on conflict (user_id) do nothing;
    update public.ak_wallets set balance = balance + 1, updated_at = now()
      where user_id = v_user returning balance into v_balance;
    insert into public.ak_coin_transactions(user_id, actor_user_id, amount, balance_after, reason)
      values (v_user, v_user, 1, v_balance, 'playtime_30m');
    v_row.active_seconds := v_row.active_seconds - 1800;
    v_awarded := true;
  else
    select balance into v_balance from public.ak_wallets where user_id = v_user;
  end if;
  update public.ak_playtime set active_seconds = v_row.active_seconds,
    last_heartbeat_at = now(), updated_at = now() where user_id = v_user;
  return jsonb_build_object('ok', true, 'awarded', v_awarded, 'balance', coalesce(v_balance, 0),
    'active_seconds', v_row.active_seconds, 'seconds_to_next_coin', greatest(0, 1800 - v_row.active_seconds));
end;
$$;

create or replace function public.ak_playtime_heartbeat()
returns jsonb language sql security invoker set search_path = ''
as $$ select private.ak_playtime_heartbeat(); $$;
revoke all on function private.ak_playtime_heartbeat() from public, anon, authenticated;
revoke all on function public.ak_playtime_heartbeat() from public, anon;
grant execute on function public.ak_playtime_heartbeat() to authenticated;
drop index if exists public.ak_purchases_user_cosmetic_uidx;
