# Coach Fitness Calisthenics 💪

![Coach Fitness](coach.jpg)

**Entraîne-toi • Progresse • Dépasse-toi !**

Application Android native de calisthenics (musculation au poids du corps), 100 % en français, 100 % hors ligne, sans compte et sans aucune permission. Design noir / bleu électrique avec animations motion design, et ton coach qui t'accompagne à chaque séance.

## 📱 Installer l'application

1. Va dans l'onglet **Releases** de ce dépôt.
2. Télécharge le fichier **Coach-Fitness-Calisthenics.apk** de la dernière version.
3. Ouvre le fichier sur ton téléphone Android et autorise l'installation depuis cette source si Android le demande.
4. Lance **Coach Fitness** et commence ta première séance !

> Android 7.0 (API 24) ou plus récent requis. L'APK pèse environ 233 Ko.

## 🏋️ 77 exercices, 7 groupes musculaires

| Groupe | Exercices |
|---|---|
| 🫁 Pectoraux (chest) | 11 |
| 🏔️ Épaules | 11 |
| 💪 Triceps | 11 |
| 🦾 Biceps | 11 |
| 🔥 Abdominaux | 11 |
| 🦵 Jambes (legs) | 11 |
| 🦒 Cou | 11 |

Chaque exercice comprend :

- une **démo animée** intégrée (personnage animé qui montre le mouvement), avec lecture / pause et réglage de la vitesse (×0,5 / ×1 / ×1,5) ;
- le niveau (débutant, intermédiaire, avancé), les séries et les répétitions ou le temps de tenue ;
- les étapes d'exécution, les muscles travaillés et l'erreur à éviter ;
- une variante facile et une variante difficile ;
- le conseil du coach 🧢.

Le matériel reste simple : une chaise, un mur, une serviette, un sac à dos, des bouteilles d'eau, et une barre de traction si tu en as une.

## ✨ Fonctions

- **Accueil** : ton coach en héros, compteurs animés, séance du jour, groupes musculaires, échauffement guidé.
- **Exercices** : recherche instantanée, filtres par groupe et par niveau, favoris ⭐.
- **Séance libre** : compose ta propre séance en ajoutant les exercices de ton choix.
- **Programmes prêts** : 10 programmes, dont **Force d'Acier**, le programme isométrique de 12 semaines (séances A, B et C, 3 fois par semaine, ~30 minutes, sans salle), Débutant corps entier, Push, Bras d'acier, Jambes d'acier, Abdos express, Cou et posture…
- **Planning hebdomadaire** avec la séance du jour mise en avant.
- **Séance guidée** : exercice par exercice avec démo animée, séries à cocher, minuteur de repos (60 / 90 s) et célébration en confettis à la fin 🎉.
- **Progression** : nombre de séances et de séries, série de jours d'affilée 🔥, graphique des 7 derniers jours et historique complet.
- **Animations motion design** partout : cartes en cascade, compteurs animés, transitions fluides.
- **Données locales** : tout est sauvegardé sur le téléphone (SharedPreferences). Aucun compte, aucun serveur, aucune permission.

## ⚠️ Sécurité santé

Une brûlure dans le muscle, c'est normal. Une **douleur dans une articulation**, ce n'est pas normal : arrête l'exercice. Échauffe-toi 5 minutes avant chaque séance. Si tu es blessé, malade ou si tu as un souci de santé, demande d'abord l'avis d'un médecin. Cette application donne des informations générales d'entraînement, pas un avis médical ni un programme personnalisé.

## 🛠️ Compiler depuis les sources

Le projet se compile sans Gradle, avec `aapt2 + javac + d8 + apksigner` :

```bash
./build.sh
```

Le script régénère le catalogue d'exercices (`generate_exercises.py` → `Exercises.java`), compile, signe et produit l'APK. Il attend un toolchain Android dans `../ultron-mobile/tools` (JDK + SDK) ; adapte la variable `TOOLS` dans `build.sh` à ton installation.

La clé de signature (`*.keystore`) et son mot de passe (`keystore.properties`) restent **locaux** et ne sont jamais publiés dans ce dépôt (voir `.gitignore`).

## 📂 Structure

```
AndroidManifest.xml
build.sh                  # script de compilation + signature
generate_exercises.py     # génère le catalogue de 77 exercices
coach.jpg                 # image du coach
assets/*.b64              # images encodées en base64 (décodées par build.sh)
res/drawable/             # icône de l'app + image du coach
src/com/kryzo/coachfitness/
  MainActivity.java       # interface, programmes, séance guidée, démos animées
  Exercises.java          # catalogue généré (77 exercices)
  Exercise.java           # modèle d'un exercice
  Anim.java               # types de mouvements animés
```

- Package : `com.kryzo.coachfitness`
- Version : 1.0 (versionCode 1)
- minSdk 24 · targetSdk 34

---

*NO PAIN NO GAIN — mais toujours sans douleur articulaire.* 🔥
