import { createClient } from "npm:@supabase/supabase-js@2";

const cors = {
  "Access-Control-Allow-Origin": "*",
  "Access-Control-Allow-Headers": "content-type, apikey, x-client-info",
  "Access-Control-Allow-Methods": "POST, OPTIONS",
};

function reply(body: unknown, status = 200) {
  return new Response(JSON.stringify(body), {
    status,
    headers: { ...cors, "Content-Type": "application/json", "Cache-Control": "no-store" },
  });
}

function safeEqual(a: string, b: string) {
  const aa = new TextEncoder().encode(a);
  const bb = new TextEncoder().encode(b);
  if (aa.length !== bb.length) return false;
  let diff = 0;
  for (let i = 0; i < aa.length; i++) diff |= aa[i] ^ bb[i];
  return diff === 0;
}

function normalizeUsername(value: unknown) {
  return String(value ?? "").trim();
}

Deno.serve(async (req: Request) => {
  if (req.method === "OPTIONS") return new Response("ok", { headers: cors });
  if (req.method !== "POST") return reply({ error: "Method not allowed" }, 405);

  let body: Record<string, unknown>;
  try { body = await req.json(); } catch { return reply({ error: "Invalid JSON" }, 400); }

  const action = String(body.action ?? "");
  const username = normalizeUsername(body.username);
  const password = String(body.password ?? "");
  if (!/^[A-Za-z0-9_]{3,16}$/.test(username)) return reply({ error: "Nickname must use 3-16 letters, numbers or underscore" }, 400);
  if (password.length < 10 || password.length > 128) return reply({ error: "Password must contain 10-128 characters" }, 400);

  const url = Deno.env.get("SUPABASE_URL");
  const publishableRaw = Deno.env.get("SUPABASE_PUBLISHABLE_KEYS");
  const secretRaw = Deno.env.get("SUPABASE_SECRET_KEYS");
  if (!url || !publishableRaw || !secretRaw) return reply({ error: "Server auth configuration missing" }, 500);

  let publishable: Record<string, string>;
  let secrets: Record<string, string>;
  try {
    publishable = JSON.parse(publishableRaw);
    secrets = JSON.parse(secretRaw);
  } catch { return reply({ error: "Server key configuration invalid" }, 500); }
  const publicKey = publishable["default"];
  const secretKey = secrets["default"];
  if (!publicKey || !secretKey) return reply({ error: "Default API keys unavailable" }, 500);

  const auth = createClient(url, publicKey, { auth: { persistSession: false, autoRefreshToken: false } });
  const admin = createClient(url, secretKey, { auth: { persistSession: false, autoRefreshToken: false } });
  const normalized = username.toLowerCase();
  const syntheticEmail = `${normalized}@players.akatsuki.invalid`;

  if (action === "register") {
    if (normalized === "towerdemon") return reply({ error: "This nickname is reserved for the Owner account." }, 403);
    const { data: existing } = await admin.from("ak_profiles").select("user_id").ilike("username", username).maybeSingle();
    if (existing) return reply({ error: "Nickname already registered" }, 409);

    const { data: created, error: createError } = await admin.auth.admin.createUser({
      email: syntheticEmail,
      password,
      email_confirm: true,
      user_metadata: { username, display_name: username },
    });
    if (createError || !created.user) return reply({ error: "Could not create account" }, 400);

    const uid = created.user.id;
    const { error: profileError } = await admin.from("ak_profiles").insert({
      user_id: uid, username, display_name: username,
    });
    if (profileError) {
      await admin.auth.admin.deleteUser(uid);
      return reply({ error: "Could not create player profile" }, 500);
    }
    const { error: walletError } = await admin.from("ak_wallets").insert({ user_id: uid, balance: 0 });
    if (walletError) {
      await admin.auth.admin.deleteUser(uid);
      return reply({ error: "Could not create player wallet" }, 500);
    }
    const { data: signed, error: signError } = await auth.auth.signInWithPassword({ email: syntheticEmail, password });
    if (signError || !signed.session) return reply({ created: true, message: "Account created. Sign in again." }, 201);
    return reply({
      access_token: signed.session.access_token,
      refresh_token: signed.session.refresh_token,
      expires_at: signed.session.expires_at,
      user_id: uid,
      username,
      balance: 0,
    }, 201);
  }

  if (action === "claim_owner") {
    if (normalized !== "towerdemon") return reply({ error: "Owner nickname is reserved" }, 400);
    const configuredToken = Deno.env.get("AK_OWNER_BOOTSTRAP_TOKEN") ?? "";
    const suppliedToken = String(body.bootstrap_token ?? "");
    if (!configuredToken || !suppliedToken || !safeEqual(configuredToken, suppliedToken)) {
      return reply({ error: "Owner setup is not authorized yet" }, 403);
    }
    const { data: existingProfile } = await admin.from("ak_profiles").select("user_id").ilike("username", "TowerDemon").maybeSingle();
    if (existingProfile) return reply({ error: "Owner account already initialized. Use login." }, 409);

    const { data: created, error: createError } = await admin.auth.admin.createUser({
      email: syntheticEmail, password, email_confirm: true,
      user_metadata: { username: "TowerDemon", display_name: "TowerDemon" },
    });
    if (createError || !created.user) return reply({ error: "Could not create Owner account" }, 400);
    const uid = created.user.id;
    const { error: profileError } = await admin.from("ak_profiles").insert({ user_id: uid, username: "TowerDemon", display_name: "TowerDemon" });
    if (profileError) { await admin.auth.admin.deleteUser(uid); return reply({ error: "Could not create Owner profile" }, 500); }
    const { error: ownerError } = await admin.rpc("ak_bootstrap_owner", { p_user_id: uid });
    if (ownerError) { await admin.auth.admin.deleteUser(uid); return reply({ error: "Could not initialize Owner permissions" }, 500); }
    const { data: signed, error: signError } = await auth.auth.signInWithPassword({ email: syntheticEmail, password });
    if (signError || !signed.session) return reply({ created: true, message: "Owner created. Sign in again." }, 201);
    return reply({
      access_token: signed.session.access_token,
      refresh_token: signed.session.refresh_token,
      expires_at: signed.session.expires_at,
      user_id: uid,
      username: "TowerDemon",
      role: "OWNER",
      balance: 999999,
    });
  }

  if (action === "login") {
    const { data, error } = await auth.auth.signInWithPassword({ email: syntheticEmail, password });
    if (error || !data.session) return reply({ error: "Nickname or password incorrect" }, 401);
    const { data: ban, error: banError } = await admin.rpc("ak_check_player_ban", { p_user_id: data.user.id });
    if (banError) return reply({ error: "Could not verify account status" }, 503);
    if (ban?.banned) {
      await auth.auth.signOut({ scope: "local" });
      return reply({ error: "AKATSUKI access blocked", reason: ban.reason, expires_at: ban.expires_at }, 403);
    }
    const { data: profile } = await admin.from("ak_profiles").select("username").eq("user_id", data.user.id).maybeSingle();
    if (!profile) return reply({ error: "Player profile not found" }, 403);
    const { data: wallet } = await admin.from("ak_wallets").select("balance").eq("user_id", data.user.id).maybeSingle();
    return reply({
      access_token: data.session.access_token,
      refresh_token: data.session.refresh_token,
      expires_at: data.session.expires_at,
      user_id: data.user.id,
      username: profile.username,
      balance: wallet?.balance ?? 0,
    });
  }

  return reply({ error: "Unknown action" }, 400);
});