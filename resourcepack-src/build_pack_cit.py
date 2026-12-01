"""Pack CIT (OptiFine) : ajoute des textures aux seuls objets de pouvoir et Trésors Sacrés,
reconnus à leur nom exact. Les objets vanilla gardent leur apparence normale."""
import json, os, re, shutil, sys, glob

icons, out, src = sys.argv[1], sys.argv[2], sys.argv[3]

# objet vanilla (nom 1.8) et texture de chaque pouvoir
POWER = {
 "meliodas":("record_13","sds_full_counter"),"diane":("record_cat","sds_mere_gaia"),"ban":("record_blocks","sds_snatch"),
 "king":("record_chirp","sds_chastiefol"),"gowther":("record_far","sds_invasion"),"merlin":("record_mall","sds_perfect_cube"),
 "escanor":("record_mellohi","sds_the_one"),"elizabeth":("record_stal","sds_lumiere_deesse"),
 "elaine":("record_ward","sds_lecture_coeur"),"zeldris":("record_11","sds_ominous_nebula"),"estarossa":("record_wait","sds_tenebres"),
 "galand":("chest_minecart","sds_critical_over"),"monspeet":("furnace_minecart","sds_silence"),"derieri":("hopper_minecart","sds_elan"),
 "drole":("tnt_minecart","sds_ground_gladius"),"gloxinia":("command_block_minecart","sds_arbre_sacre"),"grayroad":("iron_horse_armor","sds_nymphose"),
 "fraudrin":("golden_horse_armor","sds_forme_geante"),"melascula":("diamond_horse_armor","sds_poison_mortel"),"gilthunder":("name_tag","sds_thunderbolt"),
 "howzer":("lead","sds_tempete"),"griamore":("firework_charge","sds_mur"),"guila":("prismarine_shard","sds_explosion"),
 "jericho":("prismarine_crystals","sds_ruee"),"dreyfus":("rabbit_hide","sds_break"),"slader":("armor_stand","sds_dimension_sombre"),
 "arthur":("nether_star","sds_chaos"),"hendrickson":("carrot_on_a_stick","sds_acide"),"chandler":("saddle","sds_feu_noir"),
 "cusack":("fireworks","sds_berceuse"),"roi_demons":("netherbrick","sds_chatiment"),"divinite":("clock","sds_jugement_divin"),
 "demon_ecarlate":("brick","sds_demon_ecarlate"),"demon_gris":("map","sds_demon_gris"),
}
TREASURES = [("Lostvayne","golden_sword","sds_lostvayne"),("Gideon","golden_axe","sds_gideon"),("Courechouse","golden_hoe","sds_courechouse"),
 ("Chastiefol","wooden_hoe","sds_chastiefol_lance"),("Herritt","stone_hoe","sds_herritt"),("Aldan","iron_hoe","sds_aldan"),
 ("Rhitta","diamond_hoe","sds_rhitta"),("Excalibur","golden_shovel","sds_excalibur")]

# noms des pouvoirs lus dans le code du plugin
code = "".join(open(f, encoding="utf-8").read() for f in glob.glob(os.path.join(src, "roles", "*.java")))
names = {}
for m in re.finditer(r'super\("([a-z_]+)", "[^"]*", (?:Camp\.[A-Z_]+, )?"([^"]+)"', code):
    names[m.group(1)] = m.group(2)
util = open(os.path.join(src, "Util.java"), encoding="utf-8").read()
POWER_PREFIX = re.search(r'POWER_PREFIX = "([^"]*)"', util).group(1)
tre = open(os.path.join(src, "SacredTreasures.java"), encoding="utf-8").read()
T_PREFIX = re.search(r'PREFIX = "([^"]*)"', tre).group(1)
missing = [r for r in POWER if r not in names]
assert not missing, missing

def esc(s):
    """Valeur de fichier .properties : caractères non ASCII en \\uXXXX."""
    return "".join(c if 32 <= ord(c) < 127 else "\\u%04x" % ord(c) for c in s)

root = os.path.join(out, "SevenDeadlySinsUHC-Pack")
shutil.rmtree(root, ignore_errors=True)
cit = os.path.join(root, "assets", "minecraft", "mcpatcher", "cit", "sds")
os.makedirs(cit)
n = 0
def rule(fname, item, texture, display):
    global n
    with open(os.path.join(cit, fname + ".properties"), "w", encoding="ascii") as f:
        f.write("type=item\nitems=%s\ntexture=%s\nnbt.display.Name=%s\n" % (item, texture, esc(display)))
    shutil.copy(os.path.join(icons, texture + ".png"), cit)
    n += 1
for role, (item, tex) in POWER.items():
    rule("pouvoir_" + role, item, tex, POWER_PREFIX + names[role])
for name, item, tex in TREASURES:
    rule("tresor_" + name.lower(), item, tex, T_PREFIX + "§l" + name)
# restes de Hawk : nom exact lu dans PechesRoles.java
RESTE_ITEMS = {"GRILLED_PORK": "cooked_porkchop", "BAKED_POTATO": "baked_potato", "COOKIE": "cookie",
               "COOKED_FISH": "cooked_fish", "MELON": "melon", "BREAD": "bread", "COOKED_CHICKEN": "cooked_chicken"}
RESTE_TEX = {"ROTI": "sds_reste_roti", "PATATE": "sds_reste_patate", "BISCUIT": "sds_reste_biscuit",
             "POISSON": "sds_reste_poisson", "MELON": "sds_reste_melon", "PAIN": "sds_reste_pain", "AILE": "sds_reste_aile_demon"}
peches = open(os.path.join(src, "roles", "PechesRoles.java"), encoding="utf-8").read()
R_PREFIX = re.search(r'class Hawk.*?PREFIX = "([^"]*)"', peches, re.S).group(1)
restes = re.findall(r'\b([A-Z]+)\(Material\.([A-Z_]+), "([^"]+)"', peches[peches.index("enum Reste"):])
assert sorted(k for k, _, _ in restes) == sorted(RESTE_TEX), restes
for key, mat, food in restes:
    rule("reste_" + key.lower(), RESTE_ITEMS[mat], RESTE_TEX[key], R_PREFIX + food)
shutil.copy(os.path.join(icons, "pack.png"), root)
with open(os.path.join(root, "pack.mcmeta"), "w", encoding="utf-8") as f:
    json.dump({"pack": {"pack_format": 1, "description": "§6Seven Deadly Sins UHC §7- textures CIT (OptiFine)"}}, f, indent=4)
print(n, "règles CIT")
