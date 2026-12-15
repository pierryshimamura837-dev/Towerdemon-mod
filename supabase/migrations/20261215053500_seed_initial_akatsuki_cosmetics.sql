-- Starter catalog for AKATSUKI CLIENT. These entries use built-in geometry IDs;
-- replace asset_path only after importing and validating final model assets.
insert into public.ak_cosmetics(code,name,description,price,asset_path,animated,active)
values
('crown_gold','Coroa Real','Coroa 3D dourada com joias.',25,'builtin:crown',false,true),
('hat_santa','Gorro Natalino','Gorro 3D vermelho e branco.',15,'builtin:santa',false,true),
('horns_dark','Chifres Sombrios','Par de chifres 3D.',20,'builtin:horns',false,true),
('pet_dog','Cachorrinho','Mascote 3D no ombro.',35,'builtin:dog',false,true),
('pet_dragon','Dragão','Mascote dragão no ombro.',50,'builtin:dragon',false,true)
on conflict(code) do update set
 name=excluded.name,description=excluded.description,price=excluded.price,
 asset_path=excluded.asset_path,animated=excluded.animated,active=excluded.active;