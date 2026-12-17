#!/usr/bin/env python3
# Génère Exercises.java : 77 exercices (11 par groupe musculaire).
# Chaque ligne : nom|niveau|séries|dose|animation|muscles|consigne|erreur|facile|difficile
import os

GROUPS = [
 ("Pectoraux", [
  "Pompes classiques|Débutant|4|12 répétitions|PUSHUP|Pectoraux, triceps, épaules|Corps gainé en ligne droite, descends la poitrine près du sol puis pousse fort|Creuser le dos ou laisser tomber les hanches|Pompes sur les genoux|Pieds surélevés sur une chaise",
  "Pompes sur les genoux|Débutant|3|15 répétitions|PUSHUP|Pectoraux, triceps|Genoux au sol, hanches alignées avec les épaules, descends en contrôlant|Plier les hanches comme un V inversé|Pompes contre un mur|Pompes classiques",
  "Pompes inclinées (mains sur chaise)|Débutant|3|15 répétitions|PUSHUP|Pectoraux, épaules|Mains sur une chaise stable, corps droit, poitrine vers le bord de la chaise|Chaise qui glisse : bloque-la contre un mur|Mains sur un mur|Chaise plus basse",
  "Pompes déclinées (pieds sur chaise)|Intermédiaire|4|10 répétitions|PUSHUP|Haut des pectoraux, épaules|Pieds sur la chaise, descends lentement, tête entre les bras|Cambrer le bas du dos|Pompes classiques|Sac à dos chargé",
  "Pompes diamant|Intermédiaire|4|10 répétitions|PUSHUP|Pectoraux internes, triceps|Mains rapprochées sous la poitrine, pouces et index qui se touchent|Écarter les coudes trop loin du corps|Diamant sur les genoux|Diamant pieds surélevés",
  "Pompes larges|Intermédiaire|4|12 répétitions|PUSHUP|Pectoraux externes|Mains plus larges que les épaules, descends jusqu'à sentir l'étirement|Descendre trop bas et forcer sur les épaules|Amplitude réduite|Pause de 2 s en bas",
  "Pompes archer|Avancé|3|8 par côté|PUSHUP|Pectoraux, triceps|Un bras plié sous l'épaule, l'autre tendu sur le côté, transfère ton poids|Tourner les hanches|Amplitude partielle|Pompes à un bras assistées",
  "Pompes explosives|Avancé|4|8 répétitions|PUSHUP|Pectoraux, puissance|Pousse si fort que les mains décollent du sol, réception douce|Réceptionner bras verrouillés|Poussée rapide sans décoller|Clap entre les mains",
  "Pompes tenues (isométrique)|Débutant|3|30 secondes|PLANK|Pectoraux, gainage|Tiens la position basse des pompes, poitrine à quelques centimètres du sol|Retenir sa respiration|Position haute (planche)|Sac à dos sur le dos",
  "Écarté avec serviette au sol|Intermédiaire|3|10 répétitions|FLY|Pectoraux|À genoux, mains sur deux serviettes, écarte les bras en glissant puis ramène|Descendre trop bas d'un coup|Petite amplitude|Debout en position de pompes",
  "Poussée contre le mur (isométrique)|Débutant|3|40 secondes|PRESS_WALL|Pectoraux, épaules|Pousse le mur de toutes tes forces sans bouger, bras à hauteur de poitrine|Pousser seulement avec les bras, sans engager le corps|Effort à 50 %|Un seul bras",
 ]),
 ("Épaules", [
  "Pompes pike|Intermédiaire|4|10 répétitions|PIKE|Épaules, triceps|Hanches hautes en V inversé, descends la tête vers le sol entre les mains|Plier les genoux et transformer en pompes classiques|Amplitude réduite|Pieds sur une chaise",
  "Pompes en poirier contre le mur|Avancé|3|6 répétitions|HANDSTAND|Épaules, triceps, gainage|Dos au mur, corps vertical, descends lentement puis pousse|Descendre sans contrôle|Tenue statique contre le mur|Amplitude complète tête au sol",
  "Élévations latérales avec bouteilles|Débutant|3|15 répétitions|LATERAL|Deltoïdes moyens|Monte les bras sur les côtés jusqu'à hauteur d'épaules, coudes légèrement pliés|Balancer le buste pour aider|Bouteilles à moitié pleines|Sac à dos léger dans chaque main",
  "Élévations frontales avec sac|Débutant|3|12 répétitions|FRONT_RAISE|Deltoïdes antérieurs|Tiens un sac à dos à deux mains et monte-le devant toi jusqu'aux épaules|Cambrer le dos en haut|Sac plus léger|Pause de 2 s en haut",
  "Développé épaules avec sac à dos|Intermédiaire|4|10 répétitions|PRESS|Épaules, triceps|Sac à hauteur d'épaules, pousse au-dessus de la tête bras tendus|Creuser le bas du dos|Sac plus léger|Un bras à la fois",
  "Tirage menton avec serviette|Intermédiaire|3|12 répétitions|ROW|Épaules, trapèzes|Serviette sous les pieds, tire les mains vers le menton coudes hauts|Tirer avec le dos rond|Tirer moins haut|Serviette plus courte (plus de tension)",
  "Cercles de bras|Débutant|3|40 secondes|LATERAL|Épaules, endurance|Bras tendus sur les côtés, petits cercles rapides sans baisser les bras|Baisser les bras entre les séries|Cercles plus lents|Bouteilles dans les mains",
  "Planche tape-épaule|Intermédiaire|3|20 touches|PLANK|Épaules, gainage|En planche haute, touche l'épaule opposée sans faire bouger les hanches|Balancer les hanches de gauche à droite|Genoux au sol|Pieds rapprochés",
  "Marche de l'ours (bear crawl)|Intermédiaire|3|30 secondes|BEAR|Épaules, gainage, jambes|À quatre pattes genoux décollés, avance main et pied opposés|Lever les fesses trop haut|Sur place, lever une main|Marche arrière",
  "Wall walks (montée au mur)|Avancé|3|5 répétitions|HANDSTAND|Épaules, gainage|Pars en planche pieds au mur, monte les pieds et recule les mains vers le mur|Aller trop loin sans savoir redescendre|Monter à mi-hauteur|Tenir 10 s en haut",
  "Haussements d'épaules avec sac|Débutant|3|15 répétitions|SHRUG|Trapèzes|Sac lourd dans chaque main, monte les épaules vers les oreilles, pause, redescends|Rouler les épaules en cercle|Sac plus léger|Pause de 3 s en haut",
 ]),
 ("Triceps", [
  "Dips sur chaise|Débutant|4|12 répétitions|DIP|Triceps, pectoraux|Mains au bord de la chaise derrière toi, descends les fesses près de la chaise|Éloigner les fesses de la chaise (épaules en danger)|Genoux pliés, pieds près|Jambes tendues, pieds sur une autre chaise",
  "Pompes serrées|Intermédiaire|4|10 répétitions|PUSHUP|Triceps, pectoraux|Mains sous les épaules, coudes collés au corps pendant toute la descente|Écarter les coudes|Sur les genoux|Pieds surélevés",
  "Extensions triceps au mur|Débutant|3|12 répétitions|TRICEP_EXT|Triceps|Mains au mur à hauteur de tête, plie les coudes pour approcher le front du mur, puis pousse|Bouger les hanches au lieu des coudes|Se rapprocher du mur|S'éloigner du mur",
  "Extensions au sol (sphinx push-up)|Intermédiaire|3|10 répétitions|TRICEP_EXT|Triceps|En planche sur les avant-bras, pousse sur les mains pour tendre les bras|Utiliser les épaules au lieu des triceps|Sur les genoux|Pause bras tendus",
  "Kickback avec bouteille|Débutant|3|12 par bras|KICKBACK|Triceps|Penché en avant, coude collé au corps, tends le bras vers l'arrière|Balancer le bras entier|Bouteille légère|Sac plus lourd, pause en haut",
  "Dips entre deux chaises|Avancé|4|8 répétitions|DIP|Triceps, pectoraux|Une main sur chaque chaise, descends entre elles en contrôlant|Descendre trop bas (épaules)|Pieds au sol pour aider|Sac à dos chargé",
  "Pompes diamant serrées|Avancé|3|8 répétitions|PUSHUP|Triceps|Mains en diamant sous la poitrine, coudes près du corps|Laisser les coudes partir sur les côtés|Sur les genoux|Pieds surélevés",
  "Extension nuque avec sac|Intermédiaire|3|12 répétitions|TRICEP_EXT|Triceps (longue portion)|Sac tenu à deux mains derrière la tête, tends les bras vers le haut|Écarter les coudes sur les côtés|Sac plus léger|Un bras à la fois",
  "Planche triceps tenue|Débutant|3|30 secondes|PLANK|Triceps, gainage|Planche haute mains serrées, pousse le sol loin de toi sans bouger|Laisser tomber les hanches|Sur les genoux|Lever un pied",
  "Pompes lentes 4 secondes|Intermédiaire|3|8 répétitions|PUSHUP|Triceps, pectoraux|Descends en 4 secondes, remonte en 2, sans jamais poser la poitrine|Accélérer quand ça brûle|Descente en 2 secondes|Descente en 6 secondes",
  "Dips au sol jambes tendues|Débutant|3|15 répétitions|DIP|Triceps|Assis, mains derrière les fesses au sol, soulève les hanches en pliant les coudes|Pousser avec les jambes|Genoux pliés|Un pied levé",
 ]),
 ("Biceps", [
  "Curl serviette sous le pied|Débutant|4|12 par bras|CURL|Biceps|Serviette coincée sous le pied, tire vers l'épaule en résistant avec la jambe|Tirer sans résistance réelle|Résistance légère|Tirer très fort, descente lente",
  "Curl avec sac à dos|Débutant|4|12 répétitions|CURL|Biceps, avant-bras|Sac tenu par la poignée, monte vers les épaules sans balancer le buste|Balancer le dos pour aider|Sac plus léger|Descente en 4 secondes",
  "Tractions supination (chin-ups)|Intermédiaire|4|6 répétitions|PULLUP|Biceps, dos|Paumes vers toi, tire le menton au-dessus de la barre|Balancer les jambes|Pieds sur une chaise pour aider|Pause menton au-dessus de la barre",
  "Curl isométrique serviette|Débutant|3|30 secondes|CURL|Biceps|Bras plié à 90°, tire la serviette de toutes tes forces sans bouger|Retenir sa respiration|Effort à 50 %|Deux bras en même temps",
  "Curl marteau avec bouteilles|Débutant|3|12 répétitions|CURL|Biceps, avant-bras|Paumes face à face, monte les bouteilles sans tourner les poignets|Monter les coudes vers l'avant|Bouteilles légères|Alterner lentement",
  "Rowing inversé sous table|Intermédiaire|4|10 répétitions|ROW|Biceps, dos|Sous une table solide, corps droit, tire la poitrine vers le bord|Plier les hanches|Genoux pliés|Pieds surélevés",
  "Curl concentré avec sac|Intermédiaire|3|10 par bras|CURL|Biceps|Assis, coude appuyé sur la cuisse, monte le sac en serrant le biceps en haut|Bouger l'épaule|Sac plus léger|Pause de 2 s en haut",
  "Suspension active à la barre|Débutant|3|30 secondes|HANG|Biceps, poigne, dos|Suspendu à la barre, tire légèrement les épaules vers le bas sans plier les bras|Épaules collées aux oreilles|Pieds touchant le sol|Un bras en alternance",
  "Curl 21 (7+7+7)|Avancé|3|21 répétitions|CURL|Biceps|7 demi-répétitions en bas, 7 en haut, 7 complètes, sans pause|Aller trop vite|Sac plus léger|Deux séries d'affilée",
  "Tractions négatives lentes|Intermédiaire|3|5 répétitions|PULLUP|Biceps, dos|Monte avec une chaise, descends le plus lentement possible (5 secondes)|Laisser tomber le corps|Descente en 3 secondes|Descente en 8 secondes",
  "Curl porte-serviette à deux mains|Débutant|3|15 répétitions|CURL|Biceps|Serviette tendue entre les mains, un bras tire pendant que l'autre résiste|Résistance trop faible|Résistance modérée|Chaque répétition en 4 secondes",
 ]),
 ("Abdominaux", [
  "Crunchs classiques|Débutant|4|15 répétitions|CRUNCH|Grand droit|Décolle les épaules du sol en soufflant, mains près des oreilles sans tirer la nuque|Tirer la tête avec les mains|Petite amplitude|Pause de 2 s en haut",
  "Planche ventrale|Débutant|3|45 secondes|PLANK|Gainage complet|Avant-bras au sol, corps en ligne droite, serre les fesses et les abdos|Creuser ou lever les fesses|Sur les genoux|Lever un bras ou un pied",
  "Relevés de jambes|Intermédiaire|3|12 répétitions|LEGRAISE|Bas des abdominaux|Allongé, monte les jambes tendues puis descends sans toucher le sol|Cambrer le dos en descendant|Genoux pliés|Descente très lente",
  "Mountain climbers|Intermédiaire|3|40 secondes|MOUNTAIN|Abdominaux, cardio|En planche haute, ramène les genoux vers la poitrine en alternance rapide|Lever les fesses|Rythme lent|Rythme maximal",
  "Russian twists|Intermédiaire|3|20 rotations|TWIST|Obliques|Assis, buste incliné, tourne les épaules de gauche à droite|Tourner seulement les bras|Pieds au sol|Tenir un sac à dos",
  "Hollow body|Intermédiaire|3|30 secondes|HOLLOW|Gainage profond|Dos plaqué au sol, bras et jambes tendus décollés, corps en banane|Dos qui se décolle du sol|Genoux pliés, bras le long du corps|Balancer doucement (rocking)",
  "Dead bug|Débutant|3|10 par côté|DEADBUG|Gainage profond|Sur le dos, descends bras et jambe opposés sans décoller le bas du dos|Cambrer le dos|Descendre seulement les bras|Descente très lente",
  "Planche latérale|Débutant|3|30 secondes par côté|PLANK|Obliques, épaules|Sur un avant-bras, corps aligné, hanches hautes|Laisser tomber les hanches|Genou inférieur au sol|Lever la jambe du dessus",
  "Crunchs inversés|Intermédiaire|3|12 répétitions|CRUNCH|Bas des abdominaux|Genoux pliés, décolle les fesses du sol en enroulant le bassin|Balancer les jambes|Petite amplitude|Jambes tendues",
  "Bicycle crunch|Intermédiaire|3|20 répétitions|TWIST|Obliques, grand droit|Coude vers le genou opposé en alternance, jambe tendue de l'autre côté|Aller trop vite sans contrôler|Rythme lent|Pause à chaque touche",
  "Relevés de genoux suspendu|Avancé|3|10 répétitions|LEGRAISE|Abdominaux, poigne|Suspendu à la barre, monte les genoux vers la poitrine sans balancer|Balancer tout le corps|Pieds touchant une chaise|Jambes tendues",
 ]),
 ("Jambes", [
  "Squats classiques|Débutant|4|15 répétitions|SQUAT|Quadriceps, fessiers|Pieds largeur d'épaules, descends les hanches en arrière, poitrine fière|Genoux qui rentrent vers l'intérieur|Squats sur une chaise|Squats sautés",
  "Chaise contre le mur (wall sit)|Débutant|3|45 secondes|WALLSIT|Quadriceps, endurance|Dos au mur, cuisses parallèles au sol, tiens sans bouger|Mains sur les cuisses pour aider|Cuisses moins basses|Un pied levé",
  "Fentes avant|Débutant|3|10 par jambe|LUNGE|Quadriceps, fessiers|Grand pas en avant, descends le genou arrière vers le sol, buste droit|Genou avant qui dépasse beaucoup les orteils|Amplitude réduite|Sac à dos chargé",
  "Fentes marchées|Intermédiaire|3|20 pas|LUNGE|Jambes complètes|Enchaîne les fentes en avançant, sans te relever complètement entre chaque pas|Buste penché en avant|Fentes sur place|Sac à dos chargé",
  "Pont fessier|Débutant|4|15 répétitions|BRIDGE|Fessiers, ischio-jambiers|Allongé genoux pliés, monte les hanches en serrant les fesses, pause en haut|Pousser avec le bas du dos|Amplitude réduite|Une jambe tendue",
  "Hip thrust sur chaise|Intermédiaire|4|12 répétitions|BRIDGE|Fessiers|Épaules sur la chaise, monte les hanches jusqu'à aligner cuisses et buste|Cambrer le dos en haut|Pont fessier au sol|Sac sur les hanches",
  "Mollets debout|Débutant|4|20 répétitions|CALF|Mollets|Monte sur la pointe des pieds le plus haut possible, pause, descends lentement|Rebondir sans contrôler|Deux pieds au sol plat|Sur une marche, talons dans le vide",
  "Mollets une jambe|Intermédiaire|3|12 par jambe|CALF|Mollets, équilibre|Sur une marche, une jambe, monte et descends en amplitude complète|S'aider trop avec la main|Deux jambes|Sac à dos chargé",
  "Squat bulgare|Avancé|3|8 par jambe|LUNGE|Quadriceps, fessiers|Pied arrière sur une chaise, descends sur la jambe avant en contrôlant|Perdre l'équilibre et se rattraper|Amplitude réduite, main au mur|Sac à dos chargé",
  "Step-ups sur chaise|Intermédiaire|3|10 par jambe|STEPUP|Quadriceps, fessiers|Monte sur la chaise en poussant avec la jambe du haut, redescends lentement|Pousser avec la jambe du bas|Marche plus basse|Sac à dos chargé",
  "Squats sautés|Avancé|3|10 répétitions|SQUAT|Jambes, puissance|Descends en squat puis saute le plus haut possible, réception douce|Réceptionner genoux verrouillés|Squats rapides sans saut|Saut avec genoux vers la poitrine",
 ]),
 ("Cou", [
  "Flexion du cou avec serviette|Débutant|3|12 répétitions|NECK_FLEX|Fléchisseurs du cou|Serviette sur le front, pousse la tête en avant pendant que les mains résistent|Pousser trop fort d'un coup|Résistance légère|Résistance forte, lenteur",
  "Extension du cou avec serviette|Débutant|3|12 répétitions|NECK_EXT|Extenseurs du cou|Serviette derrière la tête, pousse en arrière contre la résistance des mains|Cambrer tout le dos|Résistance légère|Pause de 3 s en arrière",
  "Inclinaisons latérales résistées|Débutant|3|10 par côté|NECK_SIDE|Cou latéral|Main sur le côté de la tête, incline l'oreille vers l'épaule contre résistance|Lever l'épaule vers l'oreille|Résistance légère|Résistance forte",
  "Rentré de menton (chin tuck)|Débutant|3|15 répétitions|NECK_FLEX|Fléchisseurs profonds, posture|Recule le menton comme pour faire un double menton, tiens 3 secondes|Baisser la tête au lieu de reculer le menton|Assis dos au mur|Allongé, tête décollée",
  "Pont de cou assisté|Avancé|3|20 secondes|NECK_EXT|Cou complet|Allongé, mains au sol pour aider, soulève légèrement la tête et tiens|Mettre tout le poids sur la tête|Juste décoller la tête|Moins d'aide des mains",
  "Rotations lentes du cou|Débutant|2|8 par côté|NECK_SIDE|Mobilité du cou|Tourne lentement la tête à gauche puis à droite, sans forcer|Tourner vite ou forcer en fin d'amplitude|Amplitude réduite|Pause de 3 s de chaque côté",
  "Oui-non contrôlé|Débutant|2|10 répétitions|NECK_FLEX|Mobilité du cou|Hoche la tête lentement comme pour dire oui, puis non, en douceur|Mouvements brusques|Petite amplitude|Très lenteur (4 s par mouvement)",
  "Haussements d'épaules lents|Débutant|3|15 répétitions|SHRUG|Trapèzes, cou|Monte les épaules vers les oreilles, pause 2 s, redescends lentement|Rouler les épaules|Sans pause|Sacs dans les mains",
  "Isométrique front contre mur|Intermédiaire|3|30 secondes|NECK_FLEX|Fléchisseurs du cou|Front contre le mur (serviette pliée), pousse sans bouger à effort modéré|Effort maximal|Effort à 40 %|Effort à 70 %",
  "Isométrique arrière contre mur|Intermédiaire|3|30 secondes|NECK_EXT|Extenseurs du cou|Arrière de la tête contre le mur, pousse doucement sans bouger|Pousser avec le dos|Effort à 40 %|Effort à 70 %",
  "Superman (dos et nuque)|Intermédiaire|3|12 répétitions|SUPERMAN|Nuque, dos, fessiers|À plat ventre, décolle bras, poitrine et jambes, regard vers le sol|Lever la tête trop haut|Décoller seulement les bras|Pause de 3 s en haut",
 ]),
]

COACH_TIPS = [
 "Qualité avant quantité : une répétition propre vaut trois répétitions bâclées.",
 "Respire : souffle pendant l'effort, inspire pendant le retour.",
 "Contrôle la descente, c'est là que le muscle travaille le plus.",
 "Garde le corps gainé du début à la fin, comme une planche.",
 "Si ça brûle dans le muscle, c'est bon signe. Si ça pique dans l'articulation, on arrête.",
 "La régularité bat l'intensité : reviens demain, c'est ça le secret.",
 "Échauffe-toi 5 minutes, tes tendons te diront merci.",
]

def esc(s):
    return s.replace("\\", "\\\\").replace('"', '\\"')

out = []
out.append("package com.kryzo.coachfitness;")
out.append("")
out.append("/** Catalogue d'exercices généré par generate_exercises.py (77 exercices, 11 par groupe). */")
out.append("public final class Exercises {")
out.append("    public static final String[] GROUPS = {\"Pectoraux\",\"Épaules\",\"Triceps\",\"Biceps\",\"Abdominaux\",\"Jambes\",\"Cou\"};")
out.append("    public static final String[] LEVELS = {\"Débutant\",\"Intermédiaire\",\"Avancé\"};")
out.append("    public static final Exercise[] ALL = {")
idx = 0
for group, items in GROUPS:
    for line in items:
        name, level, sets, dose, anim, muscles, cue, mistake, easy, hard = line.split("|")
        steps = (f"1. Place-toi en position de départ, corps gainé et respiration calme.\\n"
                 f"2. {cue}.\\n"
                 f"3. Reviens lentement à la position de départ en gardant le contrôle.\\n"
                 f"4. Enchaîne les répétitions sans perdre la posture, puis repose-toi 60 à 90 secondes.")
        tip = COACH_TIPS[idx % len(COACH_TIPS)]
        out.append(
            '        new Exercise("%s","%s","%s",%s,"%s",Anim.%s,"%s","%s","%s","%s","%s","%s"),'
            % (esc(name), esc(group), esc(level), sets, esc(dose), anim, esc(muscles),
               steps, esc(mistake), esc(easy), esc(hard), esc(tip)))
        idx += 1
out.append("    };")
out.append("    private Exercises() {}")
out.append("}")

path = os.path.join(os.path.dirname(os.path.abspath(__file__)),
                    "src/com/kryzo/coachfitness/Exercises.java")
with open(path, "w", encoding="utf-8") as f:
    f.write("\n".join(out) + "\n")
print("exercices:", idx)
for group, items in GROUPS:
    print(group, len(items))
