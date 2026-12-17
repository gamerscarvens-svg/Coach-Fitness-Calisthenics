package com.kryzo.coachfitness;

import android.animation.ValueAnimator;
import android.app.Activity;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.Set;

/**
 * Coach Fitness Calisthenics — application Android native, 100 % hors ligne.
 * 77 exercices au poids du corps, démos animées, programmes, séance guidée
 * et suivi de progression local. Aucun compte, aucune permission.
 */
public class MainActivity extends Activity {

    // Palette noir / bleu électrique, assortie à l'image du coach.
    static final int BG = 0xFF070B14;
    static final int CARD = 0xFF101A2E;
    static final int CARD2 = 0xFF16233D;
    static final int BLUE = 0xFF1E7BFF;
    static final int CYAN = 0xFF35C4FF;
    static final int TEXT = 0xFFFFFFFF;
    static final int MUTED = 0xFF9FB3D1;
    static final int GOLD = 0xFFFFC93C;
    static final int GREEN = 0xFF2ED573;
    static final int RED = 0xFFFF5A5A;

    static final String[] GROUP_ICONS = {"🫁", "🏔️", "💪", "🦾", "🔥", "🦵", "🦒"};
    static final String[] COACH_PHRASES = {
        "Entraîne-toi • Progresse • Dépasse-toi !",
        "NO PAIN NO GAIN — mais toujours sans douleur articulaire.",
        "La régularité bat l'intensité. On revient demain !",
        "Une répétition propre vaut trois répétitions bâclées.",
        "Tu es plus fort que tes excuses. Allez, on y va !",
        "Petit pas chaque jour, grande transformation en 12 semaines."
    };

    SharedPreferences prefs;
    FrameLayout content;
    LinearLayout navBar;
    String currentTab = "accueil";

    // État exercices
    String filterGroup = "Tous";
    String filterLevel = "Tous";
    boolean filterFav = false;
    String searchQuery = "";

    // Séance guidée
    List<Exercise> sessionQueue = new ArrayList<>();
    String sessionName = "";
    int sessionIndex = 0;
    int sessionSetsDone = 0;
    long sessionStartMs = 0;
    boolean[] setChecks = new boolean[0];

    static final class Program {
        final String name, desc, meta;
        final String[] exerciseNames;
        Program(String n, String d, String m, String[] e) {
            name = n; desc = d; meta = m; exerciseNames = e;
        }
    }

    static final Program[] PROGRAMS = {
        new Program("Force d'Acier — Séance A (haut du corps)",
            "Programme isométrique 12 semaines : tiens chaque position en forçant, sans bouger. Semaines 1-4 : 20-30 s à effort 6/10. Semaines 5-8 : 30-45 s à 7-8/10. Semaines 9-11 : 4 séries à 8-9/10. Semaine 12 : reteste tes temps du premier jour.",
            "12 semaines · 3 séances/sem · ~30 min",
            new String[]{"Suspension active à la barre", "Pompes tenues (isométrique)",
                "Poussée contre le mur (isométrique)", "Curl isométrique serviette", "Planche ventrale"}),
        new Program("Force d'Acier — Séance B (jambes et gainage)",
            "Deuxième séance du programme isométrique 12 semaines, centrée sur les jambes et le gainage. Même progression que la séance A : on ajoute 5 secondes quand toutes les séries passent sans douleur le lendemain.",
            "12 semaines · 3 séances/sem · ~30 min",
            new String[]{"Chaise contre le mur (wall sit)", "Fentes avant", "Mollets debout",
                "Pont fessier", "Hollow body"}),
        new Program("Force d'Acier — Séance C (corps entier)",
            "Troisième séance du programme isométrique 12 semaines : tout le corps en positions tenues. C'est la séance qui relie le haut et le bas du corps.",
            "12 semaines · 3 séances/sem · ~30 min",
            new String[]{"Suspension active à la barre", "Chaise contre le mur (wall sit)",
                "Pompes tenues (isométrique)", "Fentes avant", "Planche latérale"}),
        new Program("Débutant corps entier",
            "Tu commences de zéro ? Cette séance douce travaille tout le corps sans matériel. Fais-la 3 fois par semaine en laissant un jour de repos entre chaque séance.",
            "Débutant · ~25 min · sans matériel",
            new String[]{"Squats classiques", "Pompes sur les genoux", "Pont fessier",
                "Dips au sol jambes tendues", "Dead bug", "Rentré de menton (chin tuck)"}),
        new Program("Push — pectoraux, épaules, triceps",
            "La séance « pousser » complète : poitrine, épaules et triceps enchaînés pour un haut du corps puissant.",
            "Intermédiaire · ~35 min",
            new String[]{"Pompes classiques", "Pompes déclinées (pieds sur chaise)", "Pompes pike",
                "Dips sur chaise", "Pompes diamant", "Élévations latérales avec bouteilles"}),
        new Program("Bras d'acier — biceps et triceps",
            "Biceps et triceps en alternance pour des bras complets, avec seulement une serviette et un sac à dos.",
            "Tous niveaux · ~30 min",
            new String[]{"Curl serviette sous le pied", "Dips sur chaise", "Curl avec sac à dos",
                "Extensions triceps au mur", "Curl marteau avec bouteilles", "Pompes serrées"}),
        new Program("Jambes d'acier",
            "Quadriceps, fessiers et mollets : la séance jambes complète au poids du corps, sans salle.",
            "Intermédiaire · ~35 min",
            new String[]{"Squats classiques", "Fentes marchées", "Hip thrust sur chaise",
                "Step-ups sur chaise", "Mollets une jambe", "Chaise contre le mur (wall sit)"}),
        new Program("Abdos express 10 minutes",
            "Six exercices d'abdominaux enchaînés, repos courts. Parfait en fin de séance ou les jours de repos actif.",
            "Tous niveaux · ~10 min",
            new String[]{"Crunchs classiques", "Mountain climbers", "Russian twists",
                "Relevés de jambes", "Planche ventrale", "Bicycle crunch"}),
        new Program("Cou et posture",
            "Renforce ton cou et redresse ta posture en douceur. Idéal si tu passes beaucoup de temps sur ton téléphone.",
            "Débutant · ~15 min · en douceur",
            new String[]{"Rentré de menton (chin tuck)", "Flexion du cou avec serviette",
                "Extension du cou avec serviette", "Inclinaisons latérales résistées",
                "Haussements d'épaules lents", "Superman (dos et nuque)"}),
        new Program("Haut du corps complet",
            "Pectoraux, épaules, biceps et triceps dans une seule séance équilibrée, à faire 2 fois par semaine.",
            "Intermédiaire · ~40 min",
            new String[]{"Pompes classiques", "Tractions supination (chin-ups)", "Pompes pike",
                "Curl avec sac à dos", "Dips sur chaise", "Planche tape-épaule"})
    };

    // Planning hebdomadaire : index du programme ou -1 = repos.
    static final String[] WEEK_DAYS = {"Lundi", "Mardi", "Mercredi", "Jeudi", "Vendredi", "Samedi", "Dimanche"};
    static final int[] WEEK_PLAN = {0, -1, 1, -1, 2, 7, -1};
    static final String[] WEEK_LABELS = {
        "Force d'Acier A", "Repos / marche", "Force d'Acier B", "Repos / mobilité",
        "Force d'Acier C", "Abdos express (optionnel)", "Repos complet"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = getSharedPreferences("coach_fitness", MODE_PRIVATE);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BG);
        content = new FrameLayout(this);
        root.addView(content, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        navBar = new LinearLayout(this);
        navBar.setOrientation(LinearLayout.HORIZONTAL);
        navBar.setBackgroundColor(0xFF0B1220);
        navBar.setPadding(dp(6), dp(6), dp(6), dp(10));
        root.addView(navBar);
        setContentView(root);
        buildNav();
        showHome();
    }

    @Override
    public void onBackPressed() {
        if (!"accueil".equals(currentTab)) {
            showHome();
        } else {
            super.onBackPressed();
        }
    }

    // ---------- Navigation ----------

    void buildNav() {
        navBar.removeAllViews();
        String[][] tabs = {
            {"accueil", "🏠\nAccueil"}, {"exercices", "🏋️\nExercices"},
            {"programmes", "📅\nProgrammes"}, {"progres", "📈\nProgrès"}};
        for (final String[] tab : tabs) {
            Button b = new Button(this);
            b.setText(tab[1]);
            b.setTextSize(12);
            b.setAllCaps(false);
            boolean active = tab[0].equals(currentTab);
            b.setTextColor(active ? TEXT : MUTED);
            b.setBackground(roundRect(active ? BLUE : Color.TRANSPARENT, 14));
            b.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    if ("accueil".equals(tab[0])) showHome();
                    else if ("exercices".equals(tab[0])) showExercises();
                    else if ("programmes".equals(tab[0])) showPrograms();
                    else showProgress();
                }
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            lp.setMargins(dp(3), 0, dp(3), 0);
            navBar.addView(b, lp);
        }
    }

    void setScreen(String tab, View view) {
        currentTab = tab;
        content.removeAllViews();
        view.setAlpha(0f);
        view.setTranslationY(dp(18));
        content.addView(view);
        view.animate().alpha(1f).translationY(0).setDuration(320)
            .setInterpolator(new DecelerateInterpolator()).start();
        buildNav();
    }

    ScrollView scrollPage(LinearLayout page) {
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(16), dp(16), dp(16), dp(28));
        ScrollView sv = new ScrollView(this);
        sv.setBackgroundColor(BG);
        sv.addView(page);
        return sv;
    }

    // ---------- Accueil ----------

    void showHome() {
        LinearLayout page = new LinearLayout(this);
        // Héros coach
        FrameLayout hero = new FrameLayout(this);
        ImageView img = new ImageView(this);
        img.setImageResource(R.drawable.coach);
        img.setScaleType(ImageView.ScaleType.CENTER_CROP);
        hero.addView(img, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(340)));
        LinearLayout heroText = new LinearLayout(this);
        heroText.setOrientation(LinearLayout.VERTICAL);
        heroText.setPadding(dp(16), dp(14), dp(16), dp(14));
        heroText.setBackground(gradient(0x00000000, 0xE6070B14));
        TextView title = tv("Coach Fitness", 30, TEXT, true);
        TextView sub = tv("Calisthenics · Entraîne-toi • Progresse • Dépasse-toi", 14, CYAN, true);
        TextView phrase = tv("« " + COACH_PHRASES[new Random().nextInt(COACH_PHRASES.length)] + " »",
            13, 0xFFDCE9FF, false);
        heroText.addView(title);
        heroText.addView(sub);
        heroText.addView(phrase);
        FrameLayout.LayoutParams hlp = new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
            Gravity.BOTTOM);
        hero.addView(heroText, hlp);
        hero.setBackground(roundRect(CARD, 20));
        hero.setClipToOutline(true);
        page.addView(hero);
        cascade(hero, 0);

        // Compteurs animés
        LinearLayout counters = new LinearLayout(this);
        counters.setOrientation(LinearLayout.HORIZONTAL);
        counters.setPadding(0, dp(14), 0, 0);
        counters.addView(counterCard(totalSessions(), "séances"), weightLp());
        counters.addView(counterCard(streakDays(), "jours d'affilée"), weightLp());
        counters.addView(counterCard(Exercises.ALL.length, "exercices"), weightLp());
        page.addView(counters);
        cascade(counters, 1);

        // Séance du jour
        int todayIdx = (Calendar.getInstance().get(Calendar.DAY_OF_WEEK) + 5) % 7;
        LinearLayout today = card();
        today.addView(tv("📅 Séance du jour — " + WEEK_DAYS[todayIdx], 18, TEXT, true));
        int planIdx = WEEK_PLAN[todayIdx];
        if (planIdx >= 0) {
            final Program p = PROGRAMS[planIdx];
            today.addView(tv(p.name + "\n" + p.meta, 14, MUTED, false));
            Button start = primaryBtn("▶  Commencer la séance");
            start.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { startSession(p.name, resolve(p)); }
            });
            today.addView(start);
        } else {
            today.addView(tv(WEEK_LABELS[todayIdx] + ". Récupère, marche, hydrate-toi : "
                + "c'est pendant le repos que les muscles se construisent.", 14, MUTED, false));
            Button opt = primaryBtn("Séance optionnelle : Abdos express");
            opt.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    startSession(PROGRAMS[7].name, resolve(PROGRAMS[7]));
                }
            });
            today.addView(opt);
        }
        page.addView(today);
        cascade(today, 2);

        // Groupes musculaires
        page.addView(sectionTitle("Groupes musculaires"));
        for (int i = 0; i < Exercises.GROUPS.length; i += 2) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.addView(groupCard(i), weightLp());
            if (i + 1 < Exercises.GROUPS.length) row.addView(groupCard(i + 1), weightLp());
            else row.addView(new View(this), weightLp());
            page.addView(row);
            cascade(row, 3 + i / 2);
        }

        // Échauffement + sécurité
        LinearLayout warm = card();
        warm.addView(tv("🔥 Échauffement (5 minutes, toujours !)", 17, TEXT, true));
        warm.addView(tv("Marche sur place 1 min · cercles d'épaules et de hanches · "
            + "10 squats faciles · 10 pompes contre le mur · rotations douces du cou.", 14, MUTED, false));
        page.addView(warm);
        cascade(warm, 8);

        LinearLayout safety = card();
        safety.setBackground(roundRectStroke(0xFF2A1414, RED, 18));
        safety.addView(tv("⚠️ Sécurité santé", 17, RED, true));
        safety.addView(tv("Une brûlure dans le muscle, c'est normal. Une douleur dans une "
            + "articulation, ce n'est pas normal : arrête l'exercice. Si tu es blessé, malade "
            + "ou si tu as un souci de santé, demande d'abord l'avis d'un médecin. "
            + "Cette app donne des informations générales, pas un avis médical.", 14, 0xFFFFD9D9, false));
        page.addView(safety);
        cascade(safety, 9);

        setScreen("accueil", scrollPage(page));
    }

    View counterCard(final int value, String label) {
        LinearLayout c = card();
        final TextView num = tv("0", 26, CYAN, true);
        num.setGravity(Gravity.CENTER);
        TextView lab = tv(label, 12, MUTED, false);
        lab.setGravity(Gravity.CENTER);
        c.addView(num);
        c.addView(lab);
        ValueAnimator anim = ValueAnimator.ofInt(0, value);
        anim.setDuration(900);
        anim.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            @Override public void onAnimationUpdate(ValueAnimator a) {
                num.setText(String.valueOf(a.getAnimatedValue()));
            }
        });
        anim.start();
        return c;
    }

    View groupCard(final int i) {
        LinearLayout c = card();
        c.addView(tv(GROUP_ICONS[i], 30, TEXT, false));
        c.addView(tv(Exercises.GROUPS[i], 17, TEXT, true));
        c.addView(tv(countGroup(Exercises.GROUPS[i]) + " exercices", 13, MUTED, false));
        c.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                filterGroup = Exercises.GROUPS[i];
                filterFav = false;
                showExercises();
            }
        });
        return c;
    }

    int countGroup(String group) {
        int n = 0;
        for (Exercise e : Exercises.ALL) if (e.group.equals(group)) n++;
        return n;
    }

    // ---------- Exercices ----------

    void showExercises() {
        LinearLayout page = new LinearLayout(this);
        page.addView(tv("Exercices", 28, TEXT, true));
        page.addView(tv(Exercises.ALL.length + " exercices au poids du corps, avec démo animée.",
            14, MUTED, false));

        EditText search = new EditText(this);
        search.setHint("🔍 Rechercher un exercice…");
        search.setHintTextColor(MUTED);
        search.setTextColor(TEXT);
        search.setText(searchQuery);
        search.setBackground(roundRect(CARD, 14));
        search.setPadding(dp(14), dp(12), dp(14), dp(12));
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        slp.setMargins(0, dp(12), 0, dp(4));
        page.addView(search, slp);

        final LinearLayout listBox = new LinearLayout(this);
        listBox.setOrientation(LinearLayout.VERTICAL);

        // Filtres groupes
        page.addView(chipRow(new String[]{"Tous", "Pectoraux", "Épaules", "Triceps", "Biceps",
            "Abdominaux", "Jambes", "Cou"}, filterGroup, new ChipListener() {
            @Override public void onChip(String value) {
                filterGroup = value; filterFav = false; showExercises();
            }
        }));
        // Filtres niveau + favoris
        LinearLayout row2 = new LinearLayout(this);
        row2.setOrientation(LinearLayout.HORIZONTAL);
        row2.addView(chipRow(new String[]{"Tous", "Débutant", "Intermédiaire", "Avancé"},
            filterLevel, new ChipListener() {
                @Override public void onChip(String value) {
                    filterLevel = value; showExercises();
                }
            }));
        Button favBtn = chip("⭐ Favoris", filterFav);
        favBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { filterFav = !filterFav; showExercises(); }
        });
        row2.addView(favBtn);
        page.addView(row2);

        // Séance libre
        final List<String> free = freeList();
        if (!free.isEmpty()) {
            LinearLayout freeCard = card();
            freeCard.setBackground(roundRectStroke(CARD2, GOLD, 18));
            freeCard.addView(tv("⭐ Ma séance libre (" + free.size() + " exercices)", 17, GOLD, true));
            StringBuilder sb = new StringBuilder();
            for (String n : free) sb.append("• ").append(n).append("\n");
            freeCard.addView(tv(sb.toString().trim(), 13, MUTED, false));
            LinearLayout btns = new LinearLayout(this);
            btns.setOrientation(LinearLayout.HORIZONTAL);
            Button launch = primaryBtn("▶ Lancer");
            launch.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    List<Exercise> q = new ArrayList<>();
                    for (String n : freeList()) {
                        Exercise e = byName(n);
                        if (e != null) q.add(e);
                    }
                    startSession("Ma séance libre", q);
                }
            });
            Button clear = ghostBtn("Tout effacer");
            clear.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    prefs.edit().remove("free_list").apply();
                    showExercises();
                }
            });
            btns.addView(launch, weightLp());
            btns.addView(clear, weightLp());
            freeCard.addView(btns);
            page.addView(freeCard);
        }

        page.addView(listBox);
        fillExerciseList(listBox);

        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) {
                searchQuery = s.toString();
                fillExerciseList(listBox);
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        setScreen("exercices", scrollPage(page));
    }

    void fillExerciseList(LinearLayout listBox) {
        listBox.removeAllViews();
        Set<String> favs = favorites();
        int shown = 0;
        for (final Exercise e : Exercises.ALL) {
            if (!"Tous".equals(filterGroup) && !e.group.equals(filterGroup)) continue;
            if (!"Tous".equals(filterLevel) && !e.level.equals(filterLevel)) continue;
            if (filterFav && !favs.contains(e.name)) continue;
            if (!searchQuery.trim().isEmpty()
                && !e.name.toLowerCase(Locale.FRENCH)
                    .contains(searchQuery.trim().toLowerCase(Locale.FRENCH))
                && !e.group.toLowerCase(Locale.FRENCH)
                    .contains(searchQuery.trim().toLowerCase(Locale.FRENCH))) continue;
            LinearLayout c = card();
            LinearLayout top = new LinearLayout(this);
            top.setOrientation(LinearLayout.HORIZONTAL);
            TextView name = tv((favs.contains(e.name) ? "⭐ " : "") + e.name, 17, TEXT, true);
            top.addView(name, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            top.addView(badge(e.level, levelColor(e.level)));
            c.addView(top);
            c.addView(tv(e.group + " · " + e.sets + " séries × " + e.dose, 13, CYAN, false));
            c.addView(tv("Muscles : " + e.muscles, 13, MUTED, false));
            c.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { showExerciseDetail(e); }
            });
            listBox.addView(c);
            cascade(c, Math.min(shown, 10));
            shown++;
        }
        if (shown == 0) {
            TextView empty = tv("Aucun exercice trouvé. Essaie un autre mot ou enlève les filtres.",
                15, MUTED, false);
            empty.setPadding(0, dp(24), 0, 0);
            listBox.addView(empty);
        }
    }

    interface ChipListener { void onChip(String value); }

    View chipRow(String[] values, String selected, final ChipListener listener) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(0, dp(8), 0, dp(2));
        for (final String v : values) {
            Button b = chip(v, v.equals(selected));
            b.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View view) { listener.onChip(v); }
            });
            row.addView(b);
        }
        HorizontalScrollView hsv = new HorizontalScrollView(this);
        hsv.setHorizontalScrollBarEnabled(false);
        hsv.addView(row);
        return hsv;
    }

    Button chip(String text, boolean active) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextSize(13);
        b.setAllCaps(false);
        b.setTextColor(active ? TEXT : MUTED);
        b.setBackground(roundRect(active ? BLUE : CARD, 20));
        b.setPadding(dp(14), dp(6), dp(14), dp(6));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 0, dp(8), 0);
        b.setLayoutParams(lp);
        return b;
    }

    int levelColor(String level) {
        if ("Débutant".equals(level)) return GREEN;
        if ("Intermédiaire".equals(level)) return GOLD;
        return RED;
    }

    TextView badge(String text, int color) {
        TextView t = tv(text, 11, 0xFF07101F, true);
        t.setBackground(roundRect(color, 12));
        t.setPadding(dp(9), dp(3), dp(9), dp(3));
        return t;
    }

    // ---------- Détail exercice ----------

    void showExerciseDetail(final Exercise e) {
        LinearLayout page = new LinearLayout(this);
        Button back = ghostBtn("← Retour aux exercices");
        back.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { showExercises(); }
        });
        page.addView(back);
        page.addView(tv(e.name, 27, TEXT, true));
        LinearLayout badges = new LinearLayout(this);
        badges.setOrientation(LinearLayout.HORIZONTAL);
        badges.setPadding(0, dp(6), 0, dp(6));
        badges.addView(badge(e.group, CYAN));
        TextView sp = tv("  ", 12, TEXT, false);
        badges.addView(sp);
        badges.addView(badge(e.level, levelColor(e.level)));
        page.addView(badges);
        page.addView(tv(e.sets + " séries × " + e.dose + " · repos 60 à 90 s entre les séries",
            15, CYAN, true));

        // Démo animée
        LinearLayout demoCard = card();
        demoCard.addView(tv("🎬 Démo du coach", 17, TEXT, true));
        final DemoView demo = new DemoView(this, e.anim);
        demoCard.addView(demo, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(260)));
        LinearLayout controls = new LinearLayout(this);
        controls.setOrientation(LinearLayout.HORIZONTAL);
        final Button playBtn = primaryBtn("⏸ Pause");
        playBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                demo.playing = !demo.playing;
                playBtn.setText(demo.playing ? "⏸ Pause" : "▶ Lecture");
            }
        });
        final Button speedBtn = ghostBtn("Vitesse ×1");
        speedBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                if (demo.speed < 0.75f) { demo.speed = 1f; speedBtn.setText("Vitesse ×1"); }
                else if (demo.speed < 1.25f) { demo.speed = 1.5f; speedBtn.setText("Vitesse ×1,5"); }
                else { demo.speed = 0.5f; speedBtn.setText("Vitesse ×0,5"); }
            }
        });
        controls.addView(playBtn, weightLp());
        controls.addView(speedBtn, weightLp());
        demoCard.addView(controls);
        page.addView(demoCard);

        page.addView(infoCard("📋 Comment faire", e.steps));
        page.addView(infoCard("🎯 Muscles travaillés", e.muscles));
        page.addView(infoCard("🚫 Erreur à éviter", e.mistake));
        page.addView(infoCard("🌱 Variante facile", e.easy));
        page.addView(infoCard("🔥 Variante difficile", e.hard));

        LinearLayout coach = card();
        coach.setBackground(roundRectStroke(CARD2, BLUE, 18));
        coach.addView(tv("🧢 Le conseil du coach", 17, CYAN, true));
        coach.addView(tv(e.coachTip, 15, TEXT, false));
        page.addView(coach);

        LinearLayout actions = new LinearLayout(this);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        final boolean isFav = favorites().contains(e.name);
        Button fav = ghostBtn(isFav ? "⭐ Favori" : "☆ Favori");
        fav.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                toggleFavorite(e.name);
                showExerciseDetail(e);
            }
        });
        Button addFree = ghostBtn("➕ Séance libre");
        addFree.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                List<String> free = freeList();
                if (!free.contains(e.name)) {
                    free.add(e.name);
                    saveFreeList(free);
                    toast(e.name + " ajouté à ta séance libre ⭐");
                } else {
                    toast("Déjà dans ta séance libre");
                }
            }
        });
        actions.addView(fav, weightLp());
        actions.addView(addFree, weightLp());
        page.addView(actions);

        Button launch = primaryBtn("▶  Faire cet exercice en séance guidée");
        launch.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                List<Exercise> q = new ArrayList<>();
                q.add(e);
                startSession(e.name, q);
            }
        });
        page.addView(launch);

        setScreen("exercices", scrollPage(page));
    }

    View infoCard(String title, String body) {
        LinearLayout c = card();
        c.addView(tv(title, 16, TEXT, true));
        c.addView(tv(body, 14, MUTED, false));
        return c;
    }

    // ---------- Programmes ----------

    void showPrograms() {
        LinearLayout page = new LinearLayout(this);
        page.addView(tv("Programmes", 28, TEXT, true));
        page.addView(tv("Des séances prêtes à lancer, guidées par ton coach.", 14, MUTED, false));

        // Planning hebdomadaire
        page.addView(sectionTitle("📅 Planning de la semaine"));
        int todayIdx = (Calendar.getInstance().get(Calendar.DAY_OF_WEEK) + 5) % 7;
        LinearLayout plan = card();
        for (int i = 0; i < 7; i++) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setPadding(dp(10), dp(8), dp(10), dp(8));
            if (i == todayIdx) row.setBackground(roundRect(BLUE, 12));
            TextView day = tv(WEEK_DAYS[i], 14, TEXT, true);
            row.addView(day, new LinearLayout.LayoutParams(dp(96),
                ViewGroup.LayoutParams.WRAP_CONTENT));
            row.addView(tv(WEEK_LABELS[i] + (i == todayIdx ? "  ← aujourd'hui" : ""),
                14, i == todayIdx ? TEXT : MUTED, i == todayIdx));
            plan.addView(row);
        }
        page.addView(plan);

        page.addView(sectionTitle("🏆 Programmes prêts"));
        for (int i = 0; i < PROGRAMS.length; i++) {
            final Program p = PROGRAMS[i];
            LinearLayout c = card();
            c.addView(tv(p.name, 18, TEXT, true));
            c.addView(tv(p.meta, 13, CYAN, true));
            c.addView(tv(p.desc, 14, MUTED, false));
            StringBuilder sb = new StringBuilder();
            for (String n : p.exerciseNames) sb.append("• ").append(n).append("\n");
            c.addView(tv(sb.toString().trim(), 13, 0xFFDCE9FF, false));
            Button launch = primaryBtn("▶  Lancer la séance");
            launch.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { startSession(p.name, resolve(p)); }
            });
            c.addView(launch);
            page.addView(c);
            cascade(c, Math.min(i, 8));
        }
        setScreen("programmes", scrollPage(page));
    }

    List<Exercise> resolve(Program p) {
        List<Exercise> q = new ArrayList<>();
        for (String n : p.exerciseNames) {
            Exercise e = byName(n);
            if (e != null) q.add(e);
        }
        return q;
    }

    Exercise byName(String name) {
        for (Exercise e : Exercises.ALL) if (e.name.equals(name)) return e;
        return null;
    }

    // ---------- Séance guidée ----------

    void startSession(String name, List<Exercise> queue) {
        if (queue == null || queue.isEmpty()) {
            toast("Aucun exercice dans cette séance");
            return;
        }
        sessionName = name;
        sessionQueue = queue;
        sessionIndex = 0;
        sessionSetsDone = 0;
        sessionStartMs = System.currentTimeMillis();
        showGuidedStep();
    }

    void showGuidedStep() {
        final Exercise e = sessionQueue.get(sessionIndex);
        setChecks = new boolean[e.sets];
        LinearLayout page = new LinearLayout(this);
        page.addView(tv(sessionName, 15, MUTED, true));
        page.addView(tv("Exercice " + (sessionIndex + 1) + " / " + sessionQueue.size(),
            13, CYAN, true));
        ProgressBar progress = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        progress.setMax(sessionQueue.size());
        progress.setProgress(sessionIndex);
        page.addView(progress);
        page.addView(tv(e.name, 26, TEXT, true));
        page.addView(tv(e.sets + " séries × " + e.dose, 16, CYAN, true));

        LinearLayout demoCard = card();
        final DemoView demo = new DemoView(this, e.anim);
        demoCard.addView(demo, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(240)));
        final Button playBtn = ghostBtn("⏸ Pause la démo");
        playBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                demo.playing = !demo.playing;
                playBtn.setText(demo.playing ? "⏸ Pause la démo" : "▶ Lecture de la démo");
            }
        });
        demoCard.addView(playBtn);
        page.addView(demoCard);

        page.addView(infoCard("📋 Rappel technique", e.steps));
        LinearLayout coach = card();
        coach.setBackground(roundRectStroke(CARD2, BLUE, 18));
        coach.addView(tv("🧢 Coach : " + e.coachTip, 14, TEXT, false));
        page.addView(coach);

        // Séries à cocher
        page.addView(sectionTitle("Coche tes séries terminées"));
        final LinearLayout setsRow = new LinearLayout(this);
        setsRow.setOrientation(LinearLayout.HORIZONTAL);
        for (int i = 0; i < e.sets; i++) {
            final int idx = i;
            final Button b = new Button(this);
            b.setText("Série " + (i + 1));
            b.setAllCaps(false);
            b.setTextSize(14);
            b.setTextColor(MUTED);
            b.setBackground(roundRect(CARD, 14));
            b.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    setChecks[idx] = !setChecks[idx];
                    b.setText((setChecks[idx] ? "✓ " : "") + "Série " + (idx + 1));
                    b.setTextColor(setChecks[idx] ? TEXT : MUTED);
                    b.setBackground(roundRect(setChecks[idx] ? GREEN : CARD, 14));
                }
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            lp.setMargins(dp(3), 0, dp(3), 0);
            setsRow.addView(b, lp);
        }
        page.addView(setsRow);

        // Minuteur de repos
        LinearLayout restCard = card();
        restCard.addView(tv("⏱️ Minuteur de repos", 16, TEXT, true));
        final TextView restText = tv("Prêt quand tu l'es.", 20, CYAN, true);
        restCard.addView(restText);
        final ProgressBar restBar = new ProgressBar(this, null,
            android.R.attr.progressBarStyleHorizontal);
        restBar.setMax(90);
        restBar.setProgress(0);
        restCard.addView(restBar);
        LinearLayout restBtns = new LinearLayout(this);
        restBtns.setOrientation(LinearLayout.HORIZONTAL);
        final Handler handler = new Handler();
        final int[] remaining = {0};
        final Runnable[] ticker = new Runnable[1];
        ticker[0] = new Runnable() {
            @Override public void run() {
                if (remaining[0] > 0) {
                    restText.setText("Repos : " + remaining[0] + " s");
                    restBar.setProgress(90 - remaining[0]);
                    remaining[0]--;
                    handler.postDelayed(this, 1000);
                } else {
                    restText.setText("🔔 Repos terminé, on repart !");
                    restBar.setProgress(90);
                }
            }
        };
        for (final int secs : new int[]{60, 90}) {
            Button rb = ghostBtn(secs + " s");
            rb.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    handler.removeCallbacks(ticker[0]);
                    remaining[0] = secs;
                    restBar.setMax(secs);
                    ticker[0].run();
                }
            });
            restBtns.addView(rb, weightLp());
        }
        Button stopRest = ghostBtn("Arrêter");
        stopRest.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                handler.removeCallbacks(ticker[0]);
                restText.setText("Repos arrêté.");
                restBar.setProgress(0);
            }
        });
        restBtns.addView(stopRest, weightLp());
        restCard.addView(restBtns);
        page.addView(restCard);

        // Navigation séance
        LinearLayout nav = new LinearLayout(this);
        nav.setOrientation(LinearLayout.HORIZONTAL);
        if (sessionIndex > 0) {
            Button prev = ghostBtn("← Précédent");
            prev.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    handler.removeCallbacks(ticker[0]);
                    sessionIndex--;
                    showGuidedStep();
                }
            });
            nav.addView(prev, weightLp());
        }
        final boolean last = sessionIndex == sessionQueue.size() - 1;
        Button next = primaryBtn(last ? "🏁 Terminer la séance" : "Exercice suivant →");
        next.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                handler.removeCallbacks(ticker[0]);
                int checked = 0;
                for (boolean c : setChecks) if (c) checked++;
                sessionSetsDone += checked;
                if (last) {
                    finishSession();
                } else {
                    sessionIndex++;
                    showGuidedStep();
                }
            }
        });
        nav.addView(next, weightLp());
        page.addView(nav);

        Button quit = ghostBtn("Quitter la séance sans enregistrer");
        quit.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                handler.removeCallbacks(ticker[0]);
                showPrograms();
            }
        });
        page.addView(quit);

        setScreen("programmes", scrollPage(page));
    }

    void finishSession() {
        long minutes = Math.max(1, (System.currentTimeMillis() - sessionStartMs) / 60000);
        String date = new SimpleDateFormat("yyyy-MM-dd", Locale.FRENCH).format(new Date());
        String entry = date + "|" + sessionName.replace("|", "-") + "|"
            + sessionSetsDone + "|" + minutes;
        String history = prefs.getString("history", "");
        prefs.edit().putString("history",
            history.isEmpty() ? entry : entry + "\n" + history).apply();

        LinearLayout page = new LinearLayout(this);
        FrameLayout stage = new FrameLayout(this);
        stage.addView(new ConfettiView(this), new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(300)));
        LinearLayout center = new LinearLayout(this);
        center.setOrientation(LinearLayout.VERTICAL);
        center.setGravity(Gravity.CENTER);
        TextView trophy = tv("🏆", 64, TEXT, false);
        trophy.setGravity(Gravity.CENTER);
        TextView bravo = tv("Séance terminée, champion !", 26, TEXT, true);
        bravo.setGravity(Gravity.CENTER);
        TextView stats = tv(sessionName + "\n" + sessionQueue.size() + " exercices · "
            + sessionSetsDone + " séries cochées · " + minutes + " min", 15, MUTED, false);
        stats.setGravity(Gravity.CENTER);
        center.addView(trophy);
        center.addView(bravo);
        center.addView(stats);
        stage.addView(center, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(300)));
        page.addView(stage);

        LinearLayout coach = card();
        coach.setBackground(roundRectStroke(CARD2, GOLD, 18));
        coach.addView(tv("🧢 Le coach est fier de toi", 17, GOLD, true));
        coach.addView(tv("« " + COACH_PHRASES[new Random().nextInt(COACH_PHRASES.length)]
            + " »\nPense à boire de l'eau, manger des protéines et bien dormir : "
            + "c'est là que la force se construit.", 15, TEXT, false));
        page.addView(coach);

        Button home = primaryBtn("Retour à l'accueil");
        home.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { showHome(); }
        });
        page.addView(home);
        Button progress = ghostBtn("Voir ma progression");
        progress.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { showProgress(); }
        });
        page.addView(progress);

        setScreen("programmes", scrollPage(page));
    }

    // ---------- Progrès ----------

    void showProgress() {
        LinearLayout page = new LinearLayout(this);
        page.addView(tv("Ma progression", 28, TEXT, true));
        page.addView(tv("Tout est sauvegardé sur ton téléphone, sans compte.", 14, MUTED, false));

        LinearLayout counters = new LinearLayout(this);
        counters.setOrientation(LinearLayout.HORIZONTAL);
        counters.setPadding(0, dp(12), 0, 0);
        counters.addView(counterCard(totalSessions(), "séances"), weightLp());
        counters.addView(counterCard(totalSets(), "séries"), weightLp());
        counters.addView(counterCard(streakDays(), "jours d'affilée"), weightLp());
        page.addView(counters);

        LinearLayout chartCard = card();
        chartCard.addView(tv("📊 Séances des 7 derniers jours", 17, TEXT, true));
        chartCard.addView(new WeekChartView(this, last7Days()),
            new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(170)));
        page.addView(chartCard);

        page.addView(sectionTitle("🗂️ Historique des séances"));
        List<String[]> history = historyEntries();
        if (history.isEmpty()) {
            LinearLayout empty = card();
            empty.addView(tv("Aucune séance pour l'instant.", 16, TEXT, true));
            empty.addView(tv("Lance ta première séance depuis l'accueil ou les programmes : "
                + "ton historique, ta série de jours et ton graphique se rempliront ici.",
                14, MUTED, false));
            page.addView(empty);
        } else {
            for (int i = 0; i < Math.min(history.size(), 30); i++) {
                String[] h = history.get(i);
                LinearLayout c = card();
                c.addView(tv(h[1], 16, TEXT, true));
                c.addView(tv(prettyDate(h[0]) + " · " + h[2] + " séries · " + h[3] + " min",
                    13, MUTED, false));
                page.addView(c);
                cascade(c, Math.min(i, 8));
            }
        }

        LinearLayout favCard = card();
        favCard.addView(tv("⭐ Exercices favoris : " + favorites().size(), 16, TEXT, true));
        favCard.addView(tv("Retrouve-les dans l'onglet Exercices avec le filtre « Favoris ».",
            13, MUTED, false));
        page.addView(favCard);

        setScreen("progres", scrollPage(page));
    }

    String prettyDate(String iso) {
        try {
            Date d = new SimpleDateFormat("yyyy-MM-dd", Locale.FRENCH).parse(iso);
            return new SimpleDateFormat("EEEE d MMMM yyyy", Locale.FRENCH).format(d);
        } catch (Exception ex) {
            return iso;
        }
    }

    // ---------- Données locales ----------

    Set<String> favorites() {
        return new HashSet<>(prefs.getStringSet("favorites", new HashSet<String>()));
    }

    void toggleFavorite(String name) {
        Set<String> favs = favorites();
        if (favs.contains(name)) favs.remove(name); else favs.add(name);
        prefs.edit().putStringSet("favorites", favs).apply();
    }

    List<String> freeList() {
        List<String> list = new ArrayList<>();
        String raw = prefs.getString("free_list", "");
        if (!raw.isEmpty()) {
            for (String n : raw.split("\n")) if (!n.trim().isEmpty()) list.add(n);
        }
        return list;
    }

    void saveFreeList(List<String> list) {
        StringBuilder sb = new StringBuilder();
        for (String n : list) {
            if (sb.length() > 0) sb.append("\n");
            sb.append(n);
        }
        prefs.edit().putString("free_list", sb.toString()).apply();
    }

    List<String[]> historyEntries() {
        List<String[]> list = new ArrayList<>();
        String raw = prefs.getString("history", "");
        if (!raw.isEmpty()) {
            for (String line : raw.split("\n")) {
                String[] parts = line.split("\\|");
                if (parts.length == 4) list.add(parts);
            }
        }
        return list;
    }

    int totalSessions() { return historyEntries().size(); }

    int totalSets() {
        int n = 0;
        for (String[] h : historyEntries()) {
            try { n += Integer.parseInt(h[2]); } catch (NumberFormatException ignored) {}
        }
        return n;
    }

    int streakDays() {
        Set<String> days = new HashSet<>();
        for (String[] h : historyEntries()) days.add(h[0]);
        SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd", Locale.FRENCH);
        Calendar cal = Calendar.getInstance();
        if (!days.contains(fmt.format(cal.getTime()))) {
            cal.add(Calendar.DAY_OF_YEAR, -1);
            if (!days.contains(fmt.format(cal.getTime()))) return 0;
        }
        int streak = 0;
        while (days.contains(fmt.format(cal.getTime()))) {
            streak++;
            cal.add(Calendar.DAY_OF_YEAR, -1);
        }
        return streak;
    }

    int[] last7Days() {
        int[] counts = new int[7];
        SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd", Locale.FRENCH);
        List<String[]> history = historyEntries();
        for (int i = 0; i < 7; i++) {
            Calendar cal = Calendar.getInstance();
            cal.add(Calendar.DAY_OF_YEAR, i - 6);
            String day = fmt.format(cal.getTime());
            for (String[] h : history) if (h[0].equals(day)) counts[i]++;
        }
        return counts;
    }

    // ---------- Petits utilitaires d'interface ----------

    int dp(int v) { return Math.round(v * getResources().getDisplayMetrics().density); }

    TextView tv(String text, int sizeSp, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(text);
        t.setTextSize(sizeSp);
        t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setLineSpacing(0, 1.15f);
        t.setPadding(0, dp(2), 0, dp(2));
        return t;
    }

    TextView sectionTitle(String text) {
        TextView t = tv(text, 19, TEXT, true);
        t.setPadding(0, dp(18), 0, dp(6));
        return t;
    }

    LinearLayout card() {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setBackground(roundRect(CARD, 18));
        c.setPadding(dp(16), dp(14), dp(16), dp(14));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(dp(4), dp(6), dp(4), dp(6));
        c.setLayoutParams(lp);
        return c;
    }

    LinearLayout.LayoutParams weightLp() {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0,
            ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        lp.setMargins(dp(4), dp(6), dp(4), dp(6));
        return lp;
    }

    Button primaryBtn(String text) {
        Button b = new Button(this);
        b.setText(text);
        b.setAllCaps(false);
        b.setTextSize(16);
        b.setTypeface(Typeface.DEFAULT_BOLD);
        b.setTextColor(TEXT);
        b.setBackground(gradient(BLUE, 0xFF0B4FD6));
        b.setPadding(dp(16), dp(12), dp(16), dp(12));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, dp(10), 0, dp(4));
        b.setLayoutParams(lp);
        return b;
    }

    Button ghostBtn(String text) {
        Button b = new Button(this);
        b.setText(text);
        b.setAllCaps(false);
        b.setTextSize(14);
        b.setTextColor(CYAN);
        b.setBackground(roundRectStroke(CARD, BLUE, 14));
        b.setPadding(dp(12), dp(10), dp(12), dp(10));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(dp(3), dp(8), dp(3), dp(4));
        b.setLayoutParams(lp);
        return b;
    }

    GradientDrawable roundRect(int color, int radiusDp) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(dp(radiusDp));
        return g;
    }

    GradientDrawable roundRectStroke(int color, int stroke, int radiusDp) {
        GradientDrawable g = roundRect(color, radiusDp);
        g.setStroke(dp(1), stroke);
        return g;
    }

    GradientDrawable gradient(int top, int bottom) {
        GradientDrawable g = new GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM, new int[]{top, bottom});
        g.setCornerRadius(dp(16));
        return g;
    }

    void cascade(View v, int index) {
        v.setAlpha(0f);
        v.setTranslationY(dp(26));
        v.animate().alpha(1f).translationY(0)
            .setStartDelay(index * 55L).setDuration(420)
            .setInterpolator(new DecelerateInterpolator()).start();
    }

    void toast(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
    }

    // ---------- Graphique 7 jours ----------

    final class WeekChartView extends View {
        private final int[] counts;
        WeekChartView(android.content.Context ctx, int[] counts) {
            super(ctx);
            this.counts = counts;
        }
        @Override protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            Paint bar = new Paint(Paint.ANTI_ALIAS_FLAG);
            Paint label = new Paint(Paint.ANTI_ALIAS_FLAG);
            label.setColor(MUTED);
            label.setTextSize(dp(11));
            label.setTextAlign(Paint.Align.CENTER);
            int max = 1;
            for (int c : counts) max = Math.max(max, c);
            float w = getWidth();
            float h = getHeight();
            float slot = w / 7f;
            String[] days = {"-6j", "-5j", "-4j", "-3j", "-2j", "hier", "auj."};
            for (int i = 0; i < 7; i++) {
                float barH = (h - dp(46)) * counts[i] / (float) max;
                if (counts[i] == 0) barH = dp(4);
                bar.setColor(i == 6 ? CYAN : BLUE);
                float left = slot * i + slot * 0.22f;
                float right = slot * i + slot * 0.78f;
                float bottom = h - dp(24);
                canvas.drawRoundRect(left, bottom - barH, right, bottom, dp(6), dp(6), bar);
                label.setColor(TEXT);
                canvas.drawText(String.valueOf(counts[i]), slot * i + slot / 2f,
                    bottom - barH - dp(6), label);
                label.setColor(MUTED);
                canvas.drawText(days[i], slot * i + slot / 2f, h - dp(6), label);
            }
        }
    }

    // ---------- Confettis de fin de séance ----------

    final class ConfettiView extends View {
        private final float[] x = new float[90];
        private final float[] y = new float[90];
        private final float[] speed = new float[90];
        private final int[] colors = new int[90];
        private final Handler handler = new Handler();
        private boolean running = true;

        ConfettiView(android.content.Context ctx) {
            super(ctx);
            Random r = new Random();
            int[] palette = {BLUE, CYAN, GOLD, GREEN, 0xFFFF7AC6, TEXT};
            for (int i = 0; i < 90; i++) {
                x[i] = r.nextFloat();
                y[i] = r.nextFloat() * -1f;
                speed[i] = 0.004f + r.nextFloat() * 0.01f;
                colors[i] = palette[r.nextInt(palette.length)];
            }
            handler.postDelayed(new Runnable() {
                @Override public void run() {
                    if (!running) return;
                    for (int i = 0; i < 90; i++) {
                        y[i] += speed[i];
                        if (y[i] > 1.05f) y[i] = -0.05f;
                    }
                    invalidate();
                    handler.postDelayed(this, 24);
                }
            }, 24);
        }

        @Override protected void onDetachedFromWindow() {
            running = false;
            super.onDetachedFromWindow();
        }

        @Override protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
            for (int i = 0; i < 90; i++) {
                p.setColor(colors[i]);
                float cx = x[i] * getWidth();
                float cy = y[i] * getHeight();
                canvas.save();
                canvas.rotate((y[i] * 540f + i * 37) % 360, cx, cy);
                canvas.drawRect(cx - dp(4), cy - dp(2), cx + dp(4), cy + dp(2), p);
                canvas.restore();
            }
        }
    }

    // ---------- Démo animée : personnage bâton sur Canvas ----------
    // Points : 0 tête, 1 épaule, 2 coude, 3 main, 4 coude2, 5 main2,
    //          6 hanche, 7 genou, 8 pied, 9 genou2, 10 pied2 (coordonnées 0-100).

    final class DemoView extends View {
        final Anim anim;
        boolean playing = true;
        float speed = 1f;
        private float phase = 0f;
        private long lastMs = 0;
        private boolean alive = true;
        private final Handler handler = new Handler();

        DemoView(android.content.Context ctx, Anim anim) {
            super(ctx);
            this.anim = anim;
            handler.postDelayed(new Runnable() {
                @Override public void run() {
                    if (!alive) return;
                    long now = System.currentTimeMillis();
                    if (playing && lastMs > 0) {
                        phase += (now - lastMs) * speed / 2600f;
                        if (phase > 1f) phase -= 1f;
                        invalidate();
                    }
                    lastMs = now;
                    handler.postDelayed(this, 24);
                }
            }, 24);
        }

        @Override protected void onDetachedFromWindow() {
            alive = false;
            super.onDetachedFromWindow();
        }

        float[] P(float... v) { return v; }

        float[] mod(float[] base, float... triples) {
            float[] r = base.clone();
            for (int i = 0; i + 2 < triples.length; i += 3) {
                int idx = (int) triples[i];
                r[idx * 2] = triples[i + 1];
                r[idx * 2 + 1] = triples[i + 2];
            }
            return r;
        }

        float[] standing() {
            return P(50,16, 50,29, 41,44, 41,59, 59,44, 59,59,
                     50,54, 44,71, 44,88, 56,71, 56,88);
        }
        float[] plank() {
            return P(24,44, 33,47, 33,63, 33,79, 39,63, 39,79,
                     60,52, 75,61, 88,70, 77,65, 90,74);
        }
        float[] supine() {
            return P(18,76, 27,78, 34,86, 42,86, 30,84, 38,88,
                     52,80, 68,80, 84,80, 68,84, 84,84);
        }
        float[] prone() {
            return P(20,72, 29,74, 36,82, 44,82, 32,80, 40,84,
                     54,76, 70,78, 86,78, 70,82, 86,82);
        }
        float[] hang() {
            return P(50,26, 50,36, 44,22, 44,10, 56,22, 56,10,
                     50,58, 46,74, 46,89, 54,74, 54,89);
        }

        float[][] posePair() {
            float[] a, b;
            switch (anim) {
                case PUSHUP:
                    a = plank();
                    b = mod(plank(), 0,24,58, 1,33,60, 2,24,70, 4,30,70, 6,60,64, 7,75,72, 9,77,76);
                    break;
                case PLANK:
                    a = plank();
                    b = mod(plank(), 0,24,47, 1,33,50, 6,60,55);
                    break;
                case DIP:
                    a = P(48,26, 48,38, 38,50, 36,64, 54,50, 54,64,
                          52,58, 66,68, 68,88, 72,68, 74,88);
                    b = mod(a, 0,48,38, 1,48,50, 2,34,52, 4,58,52, 6,52,72, 7,66,78, 9,72,78);
                    break;
                case FLY:
                    a = P(50,34, 50,46, 36,58, 28,72, 64,58, 72,72,
                          50,64, 44,76, 40,88, 56,76, 60,88);
                    b = mod(a, 2,38,50, 3,44,64, 4,62,50, 5,56,64, 0,50,40, 1,50,52, 6,50,68);
                    break;
                case PRESS:
                    a = mod(standing(), 2,36,36, 3,38,26, 4,64,36, 5,62,26);
                    b = mod(standing(), 2,40,18, 3,42,6, 4,60,18, 5,58,6);
                    break;
                case PRESS_WALL:
                    a = P(38,24, 44,36, 58,44, 74,44, 58,50, 74,50,
                          36,58, 32,73, 28,88, 40,73, 38,88);
                    b = mod(a, 0,44,26, 1,50,38, 2,62,40, 4,62,54, 6,42,58);
                    break;
                case LATERAL:
                    a = standing();
                    b = mod(standing(), 2,32,34, 3,18,30, 4,68,34, 5,82,30);
                    break;
                case FRONT_RAISE:
                    a = mod(standing(), 2,44,44, 3,44,59, 4,56,44, 5,56,59);
                    b = mod(standing(), 2,36,34, 3,24,32, 4,40,36, 5,28,34);
                    break;
                case PIKE:
                    a = P(30,58, 38,52, 38,68, 38,84, 44,68, 44,84,
                          62,30, 72,56, 80,84, 76,56, 84,84);
                    b = mod(a, 0,32,70, 1,40,62, 2,30,72, 4,36,72);
                    break;
                case HANDSTAND:
                    a = P(50,74, 50,62, 44,76, 44,89, 56,76, 56,89,
                          50,40, 47,24, 47,9, 53,24, 53,9);
                    b = mod(a, 0,50,80, 1,50,68, 2,38,76, 4,62,76, 6,50,46, 7,47,30, 9,53,30);
                    break;
                case TRICEP_EXT:
                    a = P(24,58, 33,60, 33,74, 24,80, 39,74, 30,80,
                          60,64, 75,72, 88,80, 77,76, 90,84);
                    b = plank();
                    break;
                case KICKBACK:
                    a = P(30,34, 40,42, 48,56, 44,70, 52,56, 48,72,
                          62,52, 66,70, 64,88, 74,70, 76,88);
                    b = mod(a, 3,62,52, 5,66,54);
                    break;
                case CURL:
                    a = standing();
                    b = mod(standing(), 3,44,38, 5,56,38);
                    break;
                case PULLUP:
                    a = hang();
                    b = mod(hang(), 0,50,14, 1,50,24, 2,36,16, 4,64,16,
                            6,50,46, 7,46,62, 8,46,77, 9,54,62, 10,54,77);
                    break;
                case HANG:
                    a = hang();
                    b = mod(hang(), 0,50,23, 1,50,33, 6,50,55, 7,46,71, 8,46,86, 9,54,71, 10,54,86);
                    break;
                case ROW:
                    a = P(26,52, 35,55, 38,68, 42,80, 42,68, 46,80,
                          62,62, 76,72, 88,84, 78,76, 90,88);
                    b = mod(a, 0,26,42, 1,35,45, 2,30,56, 3,42,62, 4,36,56, 5,46,62, 6,62,58);
                    break;
                case CRUNCH:
                    a = mod(supine(), 2,22,70, 3,18,62, 4,26,72, 5,22,64,
                            7,64,66, 8,76,80, 9,66,70, 10,78,84);
                    b = mod(a, 0,26,62, 1,34,66, 2,30,58, 3,26,50, 4,34,60, 5,30,52);
                    break;
                case LEGRAISE:
                    a = supine();
                    b = mod(supine(), 7,58,62, 8,60,40, 9,62,64, 10,64,42);
                    break;
                case TWIST:
                    a = P(50,26, 50,38, 36,48, 26,58, 64,48, 74,58,
                          50,62, 38,74, 34,88, 62,74, 66,88);
                    b = mod(a, 2,58,46, 3,72,52, 4,66,50, 5,78,58, 0,53,26, 1,53,38);
                    break;
                case MOUNTAIN:
                    a = mod(plank(), 7,58,68, 8,52,80);
                    b = mod(plank(), 9,60,70, 10,54,82);
                    break;
                case HOLLOW:
                    a = P(16,66, 26,72, 14,58, 6,46, 20,62, 12,50,
                          52,80, 68,70, 84,58, 68,74, 84,62);
                    b = mod(a, 0,16,70, 7,68,74, 8,84,64, 9,68,78, 10,84,68);
                    break;
                case DEADBUG:
                    a = P(18,76, 27,78, 27,62, 27,48, 33,62, 33,48,
                          52,80, 58,64, 70,62, 62,66, 74,64);
                    b = mod(a, 2,18,66, 3,8,60, 9,68,78, 10,84,80);
                    break;
                case SQUAT:
                    a = standing();
                    b = P(50,34, 50,46, 40,52, 30,50, 60,52, 70,50,
                          50,66, 38,72, 40,88, 62,72, 60,88);
                    break;
                case LUNGE:
                    a = standing();
                    b = P(48,30, 48,42, 40,56, 40,70, 56,56, 56,70,
                          48,62, 36,70, 32,88, 64,74, 76,86);
                    break;
                case WALLSIT:
                    a = P(34,26, 34,38, 30,52, 30,66, 40,52, 42,66,
                          36,58, 56,58, 56,88, 62,58, 62,88);
                    b = mod(a, 0,34,30, 1,34,42, 6,36,62, 7,56,62, 9,62,62);
                    break;
                case CALF:
                    a = standing();
                    b = mod(standing(), 0,50,11, 1,50,24, 6,50,49, 7,44,66, 8,42,86,
                            9,56,66, 10,58,86, 2,41,39, 3,41,54, 4,59,39, 5,59,54);
                    break;
                case BRIDGE:
                    a = mod(supine(), 7,62,64, 8,66,80, 9,66,68, 10,70,84);
                    b = mod(a, 6,52,62, 7,62,58);
                    break;
                case STEPUP:
                    a = P(42,24, 42,36, 34,50, 34,64, 50,50, 50,64,
                          42,58, 56,62, 62,74, 40,74, 38,88);
                    b = P(54,14, 54,26, 46,40, 46,54, 62,40, 62,54,
                          54,48, 62,60, 64,74, 58,64, 56,80);
                    break;
                case BEAR:
                    a = P(26,52, 35,54, 35,70, 35,86, 41,70, 41,86,
                          62,52, 68,68, 62,86, 74,68, 68,86);
                    b = mod(a, 3,27,84, 10,76,84, 0,26,49, 6,62,49);
                    break;
                case NECK_FLEX:
                    a = standing();
                    b = mod(standing(), 0,57,19);
                    break;
                case NECK_EXT:
                    a = standing();
                    b = mod(standing(), 0,43,14);
                    break;
                case NECK_SIDE:
                    a = mod(standing(), 0,43,18);
                    b = mod(standing(), 0,57,18);
                    break;
                case SHRUG:
                    a = standing();
                    b = mod(standing(), 1,50,24, 2,41,38, 3,41,52, 4,59,38, 5,59,52, 0,50,14);
                    break;
                case SUPERMAN:
                    a = prone();
                    b = mod(prone(), 0,18,60, 1,28,64, 2,20,54, 3,10,46, 4,24,58, 5,14,50,
                            7,70,68, 8,86,60, 9,70,72, 10,86,64);
                    break;
                default:
                    a = standing();
                    b = mod(standing(), 2,32,34, 3,18,30, 4,68,34, 5,82,30);
                    break;
            }
            return new float[][]{a, b};
        }

        @Override protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float w = getWidth(), h = getHeight();
            Paint bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            bgPaint.setColor(CARD2);
            canvas.drawRoundRect(0, 0, w, h, dp(16), dp(16), bgPaint);

            // Grille de points discrète (effet motion design)
            Paint dot = new Paint(Paint.ANTI_ALIAS_FLAG);
            dot.setColor(0xFF1E3358);
            for (float gx = dp(18); gx < w; gx += dp(26)) {
                for (float gy = dp(18); gy < h; gy += dp(26)) {
                    canvas.drawCircle(gx, gy, dp(2), dot);
                }
            }

            float scale = Math.min(w, h) / 100f;
            float ox = (w - 100f * scale) / 2f;
            float oy = (h - 100f * scale) / 2f;

            // Sol
            Paint ground = new Paint(Paint.ANTI_ALIAS_FLAG);
            ground.setColor(BLUE);
            ground.setStrokeWidth(dp(3));
            ground.setStrokeCap(Paint.Cap.ROUND);
            canvas.drawLine(ox + 6 * scale, oy + 90 * scale,
                ox + 94 * scale, oy + 90 * scale, ground);

            // Accessoires selon le mouvement
            Paint prop = new Paint(Paint.ANTI_ALIAS_FLAG);
            prop.setColor(GOLD);
            prop.setStrokeWidth(dp(5));
            prop.setStrokeCap(Paint.Cap.ROUND);
            if (anim == Anim.PULLUP || anim == Anim.HANG) {
                canvas.drawLine(ox + 22 * scale, oy + 10 * scale,
                    ox + 78 * scale, oy + 10 * scale, prop);
            } else if (anim == Anim.WALLSIT) {
                canvas.drawLine(ox + 28 * scale, oy + 12 * scale,
                    ox + 28 * scale, oy + 90 * scale, prop);
            } else if (anim == Anim.PRESS_WALL) {
                canvas.drawLine(ox + 76 * scale, oy + 8 * scale,
                    ox + 76 * scale, oy + 90 * scale, prop);
            } else if (anim == Anim.DIP) {
                canvas.drawLine(ox + 26 * scale, oy + 64 * scale,
                    ox + 62 * scale, oy + 64 * scale, prop);
                canvas.drawLine(ox + 30 * scale, oy + 64 * scale,
                    ox + 30 * scale, oy + 90 * scale, prop);
            } else if (anim == Anim.STEPUP) {
                prop.setStyle(Paint.Style.FILL);
                canvas.drawRect(ox + 56 * scale, oy + 74 * scale,
                    ox + 84 * scale, oy + 90 * scale, prop);
            } else if (anim == Anim.ROW) {
                canvas.drawLine(ox + 30 * scale, oy + 62 * scale,
                    ox + 72 * scale, oy + 62 * scale, prop);
                canvas.drawLine(ox + 68 * scale, oy + 62 * scale,
                    ox + 68 * scale, oy + 90 * scale, prop);
            }

            // Interpolation douce aller-retour entre les deux poses
            float t = (float) ((Math.sin(phase * Math.PI * 2 - Math.PI / 2) + 1) / 2);
            float[][] poses = posePair();
            float[] pts = new float[22];
            for (int i = 0; i < 22; i++) {
                pts[i] = poses[0][i] + (poses[1][i] - poses[0][i]) * t;
            }

            // Ombre au sol
            Paint shadow = new Paint(Paint.ANTI_ALIAS_FLAG);
            shadow.setColor(0x55000000);
            canvas.drawOval(ox + 28 * scale, oy + 88 * scale,
                ox + 72 * scale, oy + 93 * scale, shadow);

            Paint limbFar = limbPaint(0xFF5B7FB8, dp(6));
            Paint limb = limbPaint(TEXT, dp(7));
            Paint torso = limbPaint(BLUE, dp(11));

            // Membres éloignés, puis torse, puis membres proches
            drawLimb(canvas, pts, 1, 4, 5, ox, oy, scale, limbFar);
            drawLimb(canvas, pts, 6, 9, 10, ox, oy, scale, limbFar);
            canvas.drawLine(px(pts, 1, ox, scale), py(pts, 1, oy, scale),
                px(pts, 6, ox, scale), py(pts, 6, oy, scale), torso);
            drawLimb(canvas, pts, 6, 7, 8, ox, oy, scale, limb);
            drawLimb(canvas, pts, 1, 2, 3, ox, oy, scale, limb);

            // Tête du coach
            Paint head = new Paint(Paint.ANTI_ALIAS_FLAG);
            head.setColor(0xFFF2C094);
            canvas.drawCircle(px(pts, 0, ox, scale), py(pts, 0, oy, scale), 7.5f * scale, head);
            Paint cap = new Paint(Paint.ANTI_ALIAS_FLAG);
            cap.setColor(BLUE);
            canvas.drawArc(px(pts, 0, ox, scale) - 7.5f * scale,
                py(pts, 0, oy, scale) - 7.5f * scale,
                px(pts, 0, ox, scale) + 7.5f * scale,
                py(pts, 0, oy, scale) + 7.5f * scale, 180, 180, true, cap);

            // Articulations
            Paint joint = new Paint(Paint.ANTI_ALIAS_FLAG);
            joint.setColor(CYAN);
            int[] joints = {1, 2, 3, 6, 7, 8};
            for (int j : joints) {
                canvas.drawCircle(px(pts, j, ox, scale), py(pts, j, oy, scale), dp(3), joint);
            }
        }

        Paint limbPaint(int color, float width) {
            Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
            p.setColor(color);
            p.setStrokeWidth(width);
            p.setStrokeCap(Paint.Cap.ROUND);
            p.setStrokeJoin(Paint.Join.ROUND);
            return p;
        }

        float px(float[] pts, int i, float ox, float scale) { return ox + pts[i * 2] * scale; }
        float py(float[] pts, int i, float oy, float scale) { return oy + pts[i * 2 + 1] * scale; }

        void drawLimb(Canvas canvas, float[] pts, int from, int mid, int end,
                      float ox, float oy, float scale, Paint paint) {
            canvas.drawLine(px(pts, from, ox, scale), py(pts, from, oy, scale),
                px(pts, mid, ox, scale), py(pts, mid, oy, scale), paint);
            canvas.drawLine(px(pts, mid, ox, scale), py(pts, mid, oy, scale),
                px(pts, end, ox, scale), py(pts, end, oy, scale), paint);
        }
    }
}
