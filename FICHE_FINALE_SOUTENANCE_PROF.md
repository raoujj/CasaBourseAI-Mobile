# 🎓 FICHE FINALE DE SOUTENANCE & GUIDE TECHNIQUE COMPLET — CASABOURSE AI

**Projet :** CasaBourse AI  
**Module :** Développement Mobile Android Native (Java / XML)  
**Établissement :** EMSI (Groupe 4) — Année Universitaire 2026–2027  
**Enseignante :** Mme OUSSAHI Salma (`S.Oussahi@emsi.ma`)  
**Support de référence :** Chapitre 2 — Interface Utilisateur sous Android (Parts 1, ArrayAdapter, Menus & Dialogues)

---

## 📑 TABLE DES MATIÈRES

1. [Présentation du Projet & Architecture Tri-Module](#1-présentation-du-projet--architecture-tri-module)
2. [Alignement avec le Cours de Mme OUSSAHI Salma (Concepts Clés)](#2-alignement-avec-le-cours-de-mme-oussahi-salma-concepts-clés)
3. [Détail Exhaussif de Tous les Fichiers du Projet (Par Dossier)](#3-détail-exhaussif-de-tous-les-fichiers-du-projet-par-dossier)
4. [Les 7 Activités et la Navigation par Intent](#4-les-7-activités-et-la-navigation-par-intent)
5. [Adaptateurs (RecyclerView vs ListView & Spinner avec ArrayAdapter)](#5-adaptateurs-recyclerview-vs-listview--spinner-avec-arrayadapter)
6. [Menus (Options Menu & PopupMenu) et Boîtes de Dialogue (AlertDialog)](#6-menus-options-menu--popupmenu-et-boîtes-de-dialogue-alertdialog)
7. [Couche Réseau Retrofit & Absence de Données Fictives](#7-couche-réseau-retrofit--absence-de-données-fictives)
8. [F.A.Q. de Soutenance — Réponses aux Questions de l'Enseignante](#8-faq-de-soutenance--réponses-aux-questions-de-lenseignante)

---

## 1. PRÉSENTATION DU PROJET & ARCHITECTURE TRI-MODULE

### Intitulé et Domaine du Projet
**CasaBourse AI** est une application Android native consacrée à la consultation, l'analyse financière, la prédiction par Machine Learning et le trading simulé des actions cotées à la **Bourse de Casablanca**.

### Architecture d'Entreprise Tri-Module
L'application s'insère dans un système d'information complet en 3 couches :

```text
┌─────────────────────────────────────────────────────────────┐
│                 APPLICATION MOBILE ANDROID                   │
│                    (Java Native + XML)                      │
└──────────────────────────────┬──────────────────────────────┘
                               │ HTTPS / JSON (Retrofit 2)
                               ▼
┌─────────────────────────────────────────────────────────────┐
│                 BACKEND ASP.NET CORE (.NET 10)               │
│                      (API REST C#)                          │
└──────────────┬──────────────────────────────▲───────────────┘
               │                              │
               ▼                              │
┌──────────────────────────────┐  ┌───────────┴───────────────┐
│     BASE DE DONNÉES          │  │    DATA ENGINEERING &     │
│         MongoDB              │◄─┤   MACHINE LEARNING        │
└──────────────────────────────┘  │       (Python)            │
                                  └───────────────────────────┘
```

> ⚠️ **Règle absolue :** Android ne communique **JAMAIS** directement avec MongoDB ou Python. Toutes les requêtes transitent par l'API REST C# ASP.NET Core.

---

## 2. ALIGNEMENT AVEC LE COURS DE MME OUSSAHI SALMA (CONCEPTS CLÉS)

Conformément au support de cours *Chapitre 2 : Interface Utilisateur sous Android* de Mme OUSSAHI Salma :

1. **Les 4 Composants d'une Application Android (Slide 3)** :
   - **Activity** : Représente un écran de l'application avec une interface utilisateur.
   - **Service** : Traitement en arrière-plan sans interface.
   - **Broadcast Receiver** : Écouteur d'événements système/globaux.
   - **Content Provider** : Partage de données entre applications.
2. **Déclaration XML et Liaison Java (Slide 5-10)** :
   - Interface définie en XML (`res/layout/`).
   - Chargement de la vue dans Java avec `setContentView(R.layout.activity_name)`.
   - Récupération des composants graphiques avec `findViewById(R.id.id_name)`.
3. **Communication et Navigation avec Intent (Slide 15-20)** :
   - `Intent` explicite pour passer d'une `Activity` à une autre.
   - Transmission de données complexes avec `intent.putExtra("key", value)` et extraction par `getIntent().getStringExtra("key")`.
4. **Cycle de Vie d'une Activity (Slide 22-25)** :
   - Traceur de cycle de vie avec `Log.d` redéfinissant `onCreate()`, `onStart()`, `onResume()`, `onPause()`, `onStop()`, `onDestroy()` et `onSaveInstanceState()`.
5. **Gestion des Ressources (Slide 30-35)** :
   - Textes centralisés dans `strings.xml`.
   - Couleurs centralisées dans `colors.xml`.
   - Thème Material 3 défini dans `themes.xml`.
   - Dessinables vectoriels et formes XML dans `drawable/`.

---

## 3. DÉTAIL EXHAUSTIF DE TOUS LES FICHIERS DU PROJET (PAR DOSSIER)

### 📁 1. Paquetage Racine : `com.casabourse.mobile`

- **[`MainActivity.java`](file:///E:/AndroidStudioProjects/CasaBourseAI/app/src/main/java/com/casabourse/mobile/MainActivity.java)**
  - **Rôle :** Activité hôte principale avec `BottomNavigationView` et `Toolbar`.
  - **Méthodes clés :** `onCreate()`, `setupBottomNavigation()`, `onCreateOptionsMenu()`, `onOptionsItemSelected()`, `openStockDetails()`, `openPredictions()`.
  - **Explication :** Bascule entre les 5 Fragments principaux via `FragmentManager` et gère le menu d'options de la Toolbar.

---

### 📁 2. Paquetage Utilitaires : `com.casabourse.mobile.common`

- **[`Resource.java`](file:///E:/AndroidStudioProjects/CasaBourseAI/app/src/main/java/com/casabourse/mobile/common/Resource.java)**
  - **Rôle :** Wrapper générique réactif d'état de données (`Status` : `SUCCESS`, `ERROR`, `LOADING`).
  - **Explication :** Permet de notifier la vue si la donnée est en cours de chargement, réussie ou en erreur sans faire crasher l'application.
- **[`FormatUtils.java`](file:///E:/AndroidStudioProjects/CasaBourseAI/app/src/main/java/com/casabourse/mobile/common/FormatUtils.java)**
  - **Rôle :** Classe utilitaire de formatage statique.
  - **Méthodes :** `formatPrice()`, `formatChangePercent()`, `formatChangeAmount()`.

---

### 📁 3. Paquetage Modèles Métiers : `com.casabourse.mobile.data.model`

- **[`Instrument.java`](file:///E:/AndroidStudioProjects/CasaBourseAI/app/src/main/java/com/casabourse/mobile/data/model/Instrument.java)** : Modèle d'une action boursière (symbole, cours, variation, capitalisation, etc.).
- **[`NewsArticle.java`](file:///E:/AndroidStudioProjects/CasaBourseAI/app/src/main/java/com/casabourse/mobile/data/model/NewsArticle.java)** : Modèle d'un article d'actualité financière.
- **[`Prediction.java`](file:///E:/AndroidStudioProjects/CasaBourseAI/app/src/main/java/com/casabourse/mobile/data/model/Prediction.java)** : Modèle de prédiction algorithmique ML (signal, cible, horizon, modèle).
- **[`PortfolioSummary.java`](file:///E:/AndroidStudioProjects/CasaBourseAI/app/src/main/java/com/casabourse/mobile/data/model/PortfolioSummary.java)** : Modèle du bilan financier du portefeuille.
- **[`TradeOrder.java`](file:///E:/AndroidStudioProjects/CasaBourseAI/app/src/main/java/com/casabourse/mobile/data/model/TradeOrder.java)** : Modèle d'ordre de trading simulé avec montant `BigDecimal`.
- **[`Dividend.java`](file:///E:/AndroidStudioProjects/CasaBourseAI/app/src/main/java/com/casabourse/mobile/data/model/Dividend.java)** : Modèle du versement de dividende d'une action.

---

### 📁 4. Paquetage Réseau & DTOs : `com.casabourse.mobile.data.remote`

- **[`NetworkClient.java`](file:///E:/AndroidStudioProjects/CasaBourseAI/app/src/main/java/com/casabourse/mobile/data/remote/NetworkClient.java)** : Singleton configurant Retrofit 2, OkHttp 3, le `HttpLoggingInterceptor` et la BaseURL `http://10.0.2.2:5000/`.
- **[`ApiService.java`](file:///E:/AndroidStudioProjects/CasaBourseAI/app/src/main/java/com/casabourse/mobile/data/remote/ApiService.java)** : Interface Retrofit déclarant les 18 endpoints REST de l'API ASP.NET Core.
- **Dossier `dto/` (Data Transfer Objects Gson)** :
  - `InstrumentDto.java` : Liste d'actions.
  - `OverviewDto.java` : Aperçu général d'un instrument.
  - `PriceHistoryDto.java` : Points d'historique de cours.
  - `StatisticsDto.java` : Statistiques clés (Min, Max, Moyenne, StdDev, MA4, MA12, RSI14).
  - `PredictionDto.java` : Dernière prédiction ML.
  - `PredictionEvaluationDto.java` : Évaluation rétroactive du modèle.
  - `NewsDto.java` : Fil d'actualités.
  - `DividendDto.java` : Dividendes par année.
  - `PortfolioDto.java` : Solde du portefeuille.
  - `TradeOrderDto.java` : Requête et réponse d'ordre de trading.

---

### 📁 5. Paquetage Repositories : `com.casabourse.mobile.data.repository`

Les repositories exécutent les appels asynchrones Retrofit (`Call.enqueue()`) :
- **[`MarketRepository.java`](file:///E:/AndroidStudioProjects/CasaBourseAI/app/src/main/java/com/casabourse/mobile/data/repository/MarketRepository.java)** : Chargement des instruments (`getInstruments()`).
- **[`StockDetailsRepository.java`](file:///E:/AndroidStudioProjects/CasaBourseAI/app/src/main/java/com/casabourse/mobile/data/repository/StockDetailsRepository.java)** : Aperçu, historique des cours, statistiques et évaluations.
- **[`PredictionRepository.java`](file:///E:/AndroidStudioProjects/CasaBourseAI/app/src/main/java/com/casabourse/mobile/data/repository/PredictionRepository.java)** : Prédictions ML de la semaine cible.
- **[`NewsRepository.java`](file:///E:/AndroidStudioProjects/CasaBourseAI/app/src/main/java/com/casabourse/mobile/data/repository/NewsRepository.java)** : Flux et détails d'actualités.
- **[`FavoritesRepository.java`](file:///E:/AndroidStudioProjects/CasaBourseAI/app/src/main/java/com/casabourse/mobile/data/repository/FavoritesRepository.java)** : Gestion des favoris.
- **[`TradingRepository.java`](file:///E:/AndroidStudioProjects/CasaBourseAI/app/src/main/java/com/casabourse/mobile/data/repository/TradingRepository.java)** : Portefeuille, historique et soumission POST d'ordres.
- **[`DividendsRepository.java`](file:///E:/AndroidStudioProjects/CasaBourseAI/app/src/main/java/com/casabourse/mobile/data/repository/DividendsRepository.java)** : Dividendes distribués par année.

---

### 📁 6. Paquetage Interface Utilisateur (UI) & ViewModels : `com.casabourse.mobile.ui`

#### 🟢 Marchés (`ui/markets/`)
- **[`MarketsFragment.java`](file:///E:/AndroidStudioProjects/CasaBourseAI/app/src/main/java/com/casabourse/mobile/ui/markets/MarketsFragment.java)** : Onglet Marchés avec recherche (`EditText` + `TextWatcher`), chips de filtres et `SwipeRefreshLayout`.
- **[`MarketsViewModel.java`](file:///E:/AndroidStudioProjects/CasaBourseAI/app/src/main/java/com/casabourse/mobile/ui/markets/MarketsViewModel.java)** : ViewModel utilisant `MediatorLiveData` pour combiner recherche et filtres.
- **[`InstrumentAdapter.java`](file:///E:/AndroidStudioProjects/CasaBourseAI/app/src/main/java/com/casabourse/mobile/ui/markets/InstrumentAdapter.java)** : Adaptateur `RecyclerView.Adapter` gérant le **`PopupMenu`** sur le bouton d'overflow à 3 points.

#### 🔵 Fiche Action Détaillée (`ui/details/`)
- **[`StockDetailsActivity.java`](file:///E:/AndroidStudioProjects/CasaBourseAI/app/src/main/java/com/casabourse/mobile/ui/details/StockDetailsActivity.java)** : Activité native avec graphique **MPAndroidChart** (`LineChart`), traçabilité du cycle de vie (`Log.d`), cartes ML, évaluation et grille de statistiques.
- **[`StockDetailsViewModel.java`](file:///E:/AndroidStudioProjects/CasaBourseAI/app/src/main/java/com/casabourse/mobile/ui/details/StockDetailsViewModel.java)** : ViewModel utilisant `Transformations.switchMap` sur l'ID de l'action.
- **[`StockDetailsFragment.java`](file:///E:/AndroidStudioProjects/CasaBourseAI/app/src/main/java/com/casabourse/mobile/ui/details/StockDetailsFragment.java)** : Fragment réutilisable de détails.

#### 🟡 Prévisions IA (`ui/predictions/`)
- **[`PredictionsActivity.java`](file:///E:/AndroidStudioProjects/CasaBourseAI/app/src/main/java/com/casabourse/mobile/ui/predictions/PredictionsActivity.java)** : Écran des prévisions IA avec signal prédictif et avertissement de démonstration.
- **[`PredictionsViewModel.java`](file:///E:/AndroidStudioProjects/CasaBourseAI/app/src/main/java/com/casabourse/mobile/ui/predictions/PredictionsViewModel.java)** : ViewModel des prédictions.
- **[`PredictionsFragment.java`](file:///E:/AndroidStudioProjects/CasaBourseAI/app/src/main/java/com/casabourse/mobile/ui/predictions/PredictionsFragment.java)** : Fragment des prédictions.

#### 🔴 Favoris (`ui/favorites/`)
- **[`FavoritesFragment.java`](file:///E:/AndroidStudioProjects/CasaBourseAI/app/src/main/java/com/casabourse/mobile/ui/favorites/FavoritesFragment.java)** : Liste des favoris avec vue vide.
- **[`FavoritesViewModel.java`](file:///E:/AndroidStudioProjects/CasaBourseAI/app/src/main/java/com/casabourse/mobile/ui/favorites/FavoritesViewModel.java)** : ViewModel des favoris.

#### 🟣 Trading & Portefeuille (`ui/trading/`)
- **[`TradingFragment.java`](file:///E:/AndroidStudioProjects/CasaBourseAI/app/src/main/java/com/casabourse/mobile/ui/trading/TradingFragment.java)** : Portefeuille simulé avec `ActivityResultLauncher` pour rafraîchir les données après un ordre.
- **[`TradingViewModel.java`](file:///E:/AndroidStudioProjects/CasaBourseAI/app/src/main/java/com/casabourse/mobile/ui/trading/TradingViewModel.java)** : ViewModel du portefeuille.
- **[`TradeOrderActivity.java`](file:///E:/AndroidStudioProjects/CasaBourseAI/app/src/main/java/com/casabourse/mobile/ui/trading/TradeOrderActivity.java)** : Formulaire d'ordre de trading avec calcul décimal `BigDecimal`, confirmation `AlertDialog` et soumission POST au serveur C#.
- **[`TradingHistoryActivity.java`](file:///E:/AndroidStudioProjects/CasaBourseAI/app/src/main/java/com/casabourse/mobile/ui/trading/TradingHistoryActivity.java)** : Historique des transactions affiché sous forme de **`ListView`** avec un **`ArrayAdapter`** personnalisé (`TradeOrderAdapter`).

#### 📰 Actualités (`ui/news/`)
- **[`NewsFragment.java`](file:///E:/AndroidStudioProjects/CasaBourseAI/app/src/main/java/com/casabourse/mobile/ui/news/NewsFragment.java)** : Fil d'actualités.
- **[`NewsViewModel.java`](file:///E:/AndroidStudioProjects/CasaBourseAI/app/src/main/java/com/casabourse/mobile/ui/news/NewsViewModel.java)** : ViewModel des actualités.
- **[`NewsAdapter.java`](file:///E:/AndroidStudioProjects/CasaBourseAI/app/src/main/java/com/casabourse/mobile/ui/news/NewsAdapter.java)** : Adaptateur `RecyclerView`.
- **[`NewsDetailsActivity.java`](file:///E:/AndroidStudioProjects/CasaBourseAI/app/src/main/java/com/casabourse/mobile/ui/news/NewsDetailsActivity.java)** : Lecture d'article transmise par Intent extra (`articleId`).

#### ⚙️ Plus & Dividendes (`ui/settings/`)
- **[`MoreFragment.java`](file:///E:/AndroidStudioProjects/CasaBourseAI/app/src/main/java/com/casabourse/mobile/ui/settings/MoreFragment.java)** : Carte d'accès aux dividendes et architecture tri-module.
- **[`SettingsViewModel.java`](file:///E:/AndroidStudioProjects/CasaBourseAI/app/src/main/java/com/casabourse/mobile/ui/settings/SettingsViewModel.java)** : ViewModel du menu Plus.
- **[`DividendsActivity.java`](file:///E:/AndroidStudioProjects/CasaBourseAI/app/src/main/java/com/casabourse/mobile/ui/settings/DividendsActivity.java)** : Historique des dividendes avec un **`Spinner`** (Années) et une **`ListView`** avec un **`ArrayAdapter`** personnalisé (`DividendAdapter`).

---

## 4. LES 7 ACTIVITÉS ET LA NAVIGATION PAR INTENT

Conformément au support de cours (Slide 15-20), les 7 activités communiquent par des **Intents explicites** :

```java
// Exemple d'ouverture de StockDetailsActivity depuis MarketsFragment
Intent intent = new Intent(requireContext(), StockDetailsActivity.class);
intent.putExtra("instrumentId", instrument.getId());
intent.putExtra("symbol", instrument.getSymbol());
startActivity(intent);

// Récupération dans StockDetailsActivity
String instrumentId = getIntent().getStringExtra("instrumentId");
```

---

## 5. ADAPTATEURS (RECYCLERVIEW VS LISTVIEW & SPINNER AVEC ARRAYADAPTER)

Conformément aux cours de Mme OUSSAHI Salma (*Chapitre 2 - Partie ArrayAdapter*) :

### A. RecyclerView + RecyclerView.Adapter
Utilisé dans `MarketsFragment` et `NewsFragment`. Recycle les vues grâce au pattern `ViewHolder` pour garantir une haute performance.

### B. ListView + ArrayAdapter personnalisé
Conformément aux exemples du cours (*Partie ArrayAdapter*), nous avons étendu `ArrayAdapter<T>` dans `TradingHistoryActivity` et `DividendsActivity` :

```java
private static class DividendAdapter extends ArrayAdapter<DividendDto> {
    public DividendAdapter(@NonNull Context context, @NonNull List<DividendDto> objects) {
        super(context, 0, objects);
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        View itemView = convertView;
        if (itemView == null) {
            itemView = LayoutInflater.from(getContext()).inflate(R.layout.item_dividend, parent, false);
        }
        DividendDto dividend = getItem(position);
        if (dividend != null) {
            TextView tvName = itemView.findViewById(R.id.tv_div_symbol_name);
            tvName.setText(dividend.getName());
        }
        return itemView;
    }
}
```

### C. Spinner + ArrayAdapter
Utilisé dans `DividendsActivity` pour le choix de l'année d'exercice :
```java
ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, yearsList);
spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
spinnerYear.setAdapter(spinnerAdapter);
```

---

## 6. MENUS (OPTIONS MENU & POPUPMENU) ET BOÎTES DE DIALOGUE (ALERTDIALOG)

Conformément au cours (*Chapitre 2 - Partie Menus et Boîtes de Dialogue*) :

### A. Options Menu (`Toolbar`)
Déclaré dans `options_menu.xml` et géré dans `MainActivity` :
```java
@Override
public boolean onCreateOptionsMenu(Menu menu) {
    getMenuInflater().inflate(R.menu.options_menu, menu);
    return true;
}
```

### B. PopupMenu
Déclenché au clic sur le bouton à 3 points d'une carte d'action (`InstrumentAdapter`) :
```java
PopupMenu popup = new PopupMenu(context, view);
popup.inflate(R.menu.popup_instrument_menu);
popup.setOnMenuItemClickListener(item -> { ... });
popup.show();
```

### C. AlertDialog
Utilisé pour confirmer les ordres simulés dans `TradeOrderActivity` et afficher le récépissé dans `TradingHistoryActivity` :
```java
new AlertDialog.Builder(this)
    .setTitle("Confirmation de l'Ordre Simulé")
    .setMessage(message)
    .setPositiveButton("Confirmer", (dialog, which) -> { ... })
    .setNegativeButton("Annuler", null)
    .show();
```

---

## 7. COUCHE RÉSEAU RETROFIT & ABSENCE DE DONNÉES FICTIVES

Toutes les données financières proviennent des DTOs réseau renvoyés par l'API REST C#. Si le serveur C# n'est pas lancé, l'application affiche proprement :
- **LOADING** : Barre de progression.
- **ERROR** : *"Serveur indisponible : Problème de connexion réseau"* avec un bouton **"Réessayer"**.
- **EMPTY** : *"Aucune donnée disponible"*.

---

## 8. F.A.Q. DE SOUTENANCE — RÉPONSES AUX QUESTIONS DE L'ENSEIGNANTE

### Q1 : Pourquoi avoir choisi l'architecture MVVM plutôt que d'écrire le code directement dans les Activities ?
> **Réponse :** MVVM permet de séparer la logique métier de l'interface graphique. Les Activities et Fragments ne s'occupent que de l'affichage (Vues), tandis que le ViewModel conserve l'état des données indépendamment du cycle de vie de l'écran.

### Q2 : Pourquoi utiliser l'adresse IP `10.0.2.2` au lieu de `localhost` ?
> **Réponse :** L'émulateur Android fonctionne dans sa propre machine virtuelle (`127.0.0.1` est l'émulateur lui-même). Google a configuré `10.0.2.2` pour rediriger vers le `localhost` de la machine hôte exécutant l'API C# ASP.NET Core.

### Q3 : Pourquoi votre application n'utilise-t-elle pas de données codées en dur (mock data) ?
> **Réponse :** Pour garantir une application professionnelle et conforme aux normes de production, toutes les données proviennent de l'API REST C#. Si le serveur est hors ligne, l'application affiche un état réseau "Serveur indisponible" et propose un bouton "Réessayer".

### Q4 : Quelle est la différence entre `RecyclerView` et `ListView` dans votre projet ?
> **Réponse :** 
> - **RecyclerView** (Marchés et Actualités) recycle les vues grâce au pattern `ViewHolder` pour une grande fluidité.
> - **ListView** avec `ArrayAdapter` (Historique des ordres et Dividendes) est le composant Android classique pour manipuler directement des collections Java.

---

**Félicitations ! Vous avez une documentation parfaite et 100% alignée avec les cours de Mme OUSSAHI Salma pour votre soutenance ! 🚀**
