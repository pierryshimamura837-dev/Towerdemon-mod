import { createClient } from "npm:@supabase/supabase-js@2";

const corsHeaders = {
  "Access-Control-Allow-Origin": "*",
  "Access-Control-Allow-Headers": "authorization, x-client-info, apikey, content-type",
  "Access-Control-Allow-Methods": "POST, OPTIONS",
};

function reply(body: unknown, status = 200) {
  return new Response(JSON.stringify(body), {
    status,
    headers: { ...corsHeaders, "Content-Type": "application/json" },
  });
}

Deno.serve(async (req: Request) => {
  if (req.method === "OPTIONS") return new Response("ok", { headers: corsHeaders });
  if (req.method !== "POST") return reply({ error: "Method not allowed" }, 405);

  const authorization = req.headers.get("Authorization");
  if (!authorization?.startsWith("Bearer ")) return reply({ error: "Sign in required" }, 401);

  const url = Deno.env.get("SUPABASE_URL");
  const anonKey = Deno.env.get("SUPABASE_ANON_KEY");
  if (!url || !anonKey) return reply({ error: "Server configuration missing" }, 500);

  const supabase = createClient(url, anonKey, {
    global: { headers: { Authorization: authorization } },
    auth: { persistSession: false, autoRefreshToken: false, detectSessionInUrl: false },
  });

  const token = authorization.slice("Bearer ".length);
  const { data: authData, error: authError } = await supabase.auth.getUser(token);
  if (authError || !authData.user) return reply({ error: "Invalid session" }, 401);

  const secretRaw = Deno.env.get("SUPABASE_SECRET_KEYS");
  if (!secretRaw) return reply({ error: "Server configuration missing" }, 500);
  let secretKeys: Record<string, string>;
  try { secretKeys = JSON.parse(secretRaw); } catch { return reply({ error: "Server configuration invalid" }, 500); }
  const secretKey = secretKeys["default"];
  if (!secretKey) return reply({ error: "Server configuration missing" }, 500);
  const adminClient = createClient(url, secretKey, { auth: { persistSession: false, autoRefreshToken: false } });
  const { data: banStatus, error: banCheckError } = await adminClient.rpc("ak_check_player_ban", { p_user_id: authData.user.id });
  if (banCheckError) return reply({ error: "Could not verify account status" }, 503);
  if (banStatus?.banned) return reply({ error: "AKATSUKI access blocked", reason: banStatus.reason, expires_at: banStatus.expires_at }, 403);

  let body: Record<string, unknown>;
  try {
    body = await req.json();
  } catch {
    return reply({ error: "Invalid JSON body" }, 400);
  }

  const action = String(body.action ?? "");
  const username = String(body.username ?? "");
  const rpcArgs: Record<string, unknown> = {};
  let rpcName = "";

  switch (action) {
    case "catalog": {
      const { data, error } = await supabase.from("ak_cosmetics")
        .select("code,name,description,price,asset_path,animated,active")
        .eq("active", true).order("price", { ascending: true });
      if (error) return reply({ error: "Could not load cosmetic catalog" }, 503);
      return reply({ currency: "AKTSK", items: data ?? [] });
    }
    case "playtime_heartbeat": {
      const { data, error } = await supabase.rpc("ak_playtime_heartbeat");
      if (error) return reply({ error: "Could not record playtime" }, 503);
      return reply(data);
    }
    case "me": {
      const uid = authData.user.id;
      const [profile, wallet, role, tags, purchases, equipped] = await Promise.all([
        supabase.from("ak_profiles").select("username,display_name").eq("user_id", uid).maybeSingle(),
        supabase.from("ak_wallets").select("balance").eq("user_id", uid).maybeSingle(),
        supabase.from("ak_player_roles").select("ak_roles(code,label,color,rank)").eq("user_id", uid).maybeSingle(),
        supabase.from("ak_tags").select("text,color").eq("user_id", uid),
        supabase.from("ak_purchases").select("ak_cosmetics(code,name,asset_path,animated,price)").eq("user_id", uid),
        supabase.from("ak_equipped_cosmetics").select("ak_cosmetics(code,name,asset_path,animated)").eq("user_id", uid),
      ]);
      const errors = [profile.error, wallet.error, role.error, tags.error, purchases.error, equipped.error].filter(Boolean);
      if (errors.length) return reply({ error: "Could not load account data", details: errors.map(e => e?.message) }, 400);
      return reply({
        user_id: uid,
        profile: profile.data,
        balance: wallet.data?.balance ?? 0,
        currency: "AKTSK",
        role: role.data?.ak_roles ?? null,
        tags: tags.data ?? [],
        purchases: purchases.data ?? [],
        equipped: equipped.data ?? [],
      });
    }
    case "role_set": rpcName = "ak_admin_set_role"; Object.assign(rpcArgs, { p_username: username, p_role_code: String(body.role ?? "") }); break;
    case "role_remove": rpcName = "ak_admin_remove_role"; Object.assign(rpcArgs, { p_username: username }); break;
    case "tag_set": rpcName = "ak_admin_set_tag"; Object.assign(rpcArgs, { p_username: username, p_tag: String(body.tag ?? ""), p_color: String(body.color ?? "#FFFFFF") }); break;
    case "tag_remove": rpcName = "ak_admin_remove_tag"; Object.assign(rpcArgs, { p_username: username, p_tag: String(body.tag ?? "") }); break;
    case "coins_set": rpcName = "ak_admin_set_coins"; Object.assign(rpcArgs, { p_username: username, p_balance: Number(body.balance) }); break;
    case "coins_add": rpcName = "ak_admin_adjust_coins"; Object.assign(rpcArgs, { p_username: username, p_delta: Number(body.amount) }); break;
    case "coins_remove": rpcName = "ak_admin_adjust_coins"; Object.assign(rpcArgs, { p_username: username, p_delta: -Number(body.amount) }); break;
    case "player_check": rpcName = "ak_admin_check_player"; Object.assign(rpcArgs, { p_username: username }); break;
    case "ban": rpcName = "ak_admin_ban_player"; Object.assign(rpcArgs, { p_username: username, p_reason: String(body.reason ?? ""), p_expires_at: body.expires_at == null ? null : String(body.expires_at) }); break;
    case "unban": rpcName = "ak_admin_unban_player"; Object.assign(rpcArgs, { p_username: username }); break;
    case "players_list": rpcName = "ak_admin_list_players"; Object.assign(rpcArgs, { p_search: body.search == null ? null : String(body.search), p_limit: Number(body.limit ?? 50), p_offset: Number(body.offset ?? 0) }); break;
    case "cosmetic_save":
      rpcName = "ak_admin_save_cosmetic";
      Object.assign(rpcArgs, {
        p_code: String(body.code ?? ""), p_name: String(body.name ?? ""),
        p_description: body.description == null ? null : String(body.description),
        p_price: Number(body.price), p_asset_path: body.asset_path == null ? null : String(body.asset_path),
        p_animated: Boolean(body.animated), p_active: body.active !== false,
      });
      break;
    case "cosmetic_remove": rpcName = "ak_admin_remove_cosmetic"; Object.assign(rpcArgs, { p_code: String(body.code ?? "") }); break;
    case "buy_cosmetic": rpcName = "ak_buy_cosmetic"; Object.assign(rpcArgs, { p_code: String(body.code ?? "") }); break;
    case "equip_cosmetic": rpcName = "ak_equip_cosmetic"; Object.assign(rpcArgs, { p_code: String(body.code ?? ""), p_equipped: body.equipped !== false }); break;
    default: return reply({ error: "Unknown action" }, 400);
  }

  if (["coins_set", "coins_add", "coins_remove"].includes(action)) {
    const value = action === "coins_set" ? Number(body.balance) : Number(body.amount);
    if (!Number.isSafeInteger(value) || value < 0) return reply({ error: "Coin amount must be a non-negative safe integer" }, 400);
  }
  if (["role_set", "role_remove", "tag_set", "tag_remove", "coins_set", "coins_add", "coins_remove", "player_check", "ban", "unban"].includes(action) && !username.trim()) {
    return reply({ error: "Username is required" }, 400);
  }

  const { data, error } = await supabase.rpc(rpcName, rpcArgs);
  if (error) return reply({ error: error.message, code: error.code }, 400);
  return reply(data ?? { ok: true });
});