# 📖 DOCUMENTATION DÉTAILLÉE DE TOUS LES FICHIERS ET DOSSIERS DU PROJET

**Projet :** CasaBourse AI  
**Package applicatif :** `com.casabourse.mobile`  
**Architecture :** Android Java Natif, Views XML, MVVM, Repository Pattern, Retrofit 2  
**Établissement :** EMSI (Groupe 4) — 2026–2027  
**Enseignante :** Mme OUSSAHI Salma  

---

Ce document détaille **absolument chaque dossier et chaque fichier du projet**, son rôle dans l'architecture logicielle, les classes qu'il contient, ses méthodes principales et ses interactions avec le reste du système.

---

## 📁 1. PAQUETAGE RACINE : `com.casabourse.mobile`

### 📄 `MainActivity.java`
- **Rôle :** Activité principale (Single Activity Architecture avec BottomNavigation).
- **Rôle architectural :** Sert de conteneur d'affichage pour les 5 Fragments principaux (*Marchés*, *Actualités*, *Favoris*, *Trading*, *Plus*).
- **Fonctionnalités & Méthodes :**
  - `onCreate(Bundle)` : Active le mode Edge-to-Edge (`EdgeToEdge.enable()`), configure la `Toolbar` principale et initialise le premier Fragment (`MarketsFragment`).
  - `setupBottomNavigation()` : Écoute les clics sur la `BottomNavigationView` et bascule entre les Fragments via `FragmentManager` et `FragmentTransaction.replace()`.
  - `onCreateOptionsMenu(Menu)` & `onOptionsItemSelected(MenuItem)` : Gonfle et gère le menu d'options de la Toolbar (`options_menu.xml`) :
    - *Actualiser les données* : Rafraîchit les données du Fragment actif.
    - *À propos* : Ouvre une boîte de dialogue `AlertDialog` décrivant le projet universitaire.
  - `openStockDetails(Instrument)` & `openPredictions(String)` : Méthodes d'aide pour lancer les activités secondaires via `Intent`.

---

## 📁 2. PAQUETAGE UTILITAIRES : `com.casabourse.mobile.common`

### 📄 `Resource.java`
- **Rôle :** Wrapper générique réactif pour la gestion des états de données.
- **Pourquoi il existe :** Permet au Repository d'informer la Vue et le ViewModel de l'état d'une requête réseau (Chargement, Succès, Erreur).
- **Structure :**
  - Enum `Status` : `SUCCESS`, `ERROR`, `LOADING`.
  - Attributs : `status`, `data` (de type générique `T`), `message` (chaîne d'erreur).
  - Méthodes statiques : `Resource.success(data)`, `Resource.error(msg, data)`, `Resource.loading(data)`.

### 📄 `FormatUtils.java`
- **Rôle :** Classe utilitaire statique pour le formatage monétaire et numérique.
- **Méthodes :**
  - `formatPrice(double price, String currency)` : Formate un prix à deux décimales avec devise (ex: `512.00 MAD`).
  - `formatChangePercent(double percent)` : Formate un pourcentage avec signe $+$/$-$ (ex: `+1.58%` ou `-0.65%`).
  - `formatChangeAmount(double amount, String currency)` : Formate une variation en montant monétaire.

---

## 📁 3. PAQUETAGE OBJETS MÉTIER : `com.casabourse.mobile.data.model`

Ces classes représentent les modèles de données manipulés par l'interface utilisateur.

### 📄 `Instrument.java`
- **Rôle :** Représente une action cotée à la Bourse de Casablanca.
- **Attributs :** `id`, `name`, `symbol`, `lastPrice`, `changePercent`, `currency`, `lastUpdated`, `isFavorite`, `openPrice`, `highPrice`, `lowPrice`, `volume`, `marketCap`.
- **Méthodes clés :** `isPositive()` (retourne vrai si la variation $\ge 0$), `getChangeAmount()`.

### 📄 `NewsArticle.java`
- **Rôle :** Représente un article d'actualité financière.
- **Attributs :** `id`, `title`, `source`, `timestamp`, `snippet`, `category`.

### 📄 `Prediction.java`
- **Rôle :** Représente les prévisions algorithmiques générées par le modèle ML Python.
- **Attributs :** `instrumentId`, `symbol`, `name`, `currentPrice`, `targetPrice`, `confidenceScore`, `signal` (*ACHAT FORT*, *VENTE*, etc.), `timeHorizon`, `rationale`, `modelVersion`.

### 📄 `PortfolioSummary.java`
- **Rôle :** Représente le bilan du portefeuille de trading simulé.
- **Attributs :** `totalValue`, `investedValue`, `cashBalance`, `dailyPnl`, `dailyPnlPercent`, `currency`.

### 📄 `TradeOrder.java`
- **Rôle :** Représente une transaction boursière simulée (Achat/Vente).
- **Attributs :** `id`, `instrumentId`, `symbol`, `name`, `orderType` (*ACHAT*/*VENTE*), `quantity`, `price`, `totalAmount` (`BigDecimal`), `timestamp`.

### 📄 `Dividend.java`
- **Rôle :** Représente la distribution d'un dividende par une société.
- **Attributs :** `id`, `instrumentId`, `symbol`, `name`, `amountPerShare`, `year`, `detachmentDate`, `paymentDate`.

---

## 📁 4. PAQUETAGE COUCHE RÉSEAU & DTO : `com.casabourse.mobile.data.remote`

### 📄 `NetworkClient.java`
- **Rôle :** Singleton de configuration de Retrofit 2 et OkHttp 3.
- **Fonctionnement :**
  - Définit la `baseUrl` sur `http://10.0.2.2:5000/` (passerelle vers le serveur ASP.NET Core exécuté sur le PC hôte depuis l'émulateur Android).
  - Configure un `HttpLoggingInterceptor` (niveau `BODY`) pour afficher les requêtes et réponses JSON dans la console Logcat.
  - Initialise `Retrofit` avec `GsonConverterFactory`.
  - Fournit l'instance de l'interface `ApiService`.

### 📄 `ApiService.java`
- **Rôle :** Interface Retrofit définissant l'ensemble des 18 endpoints REST du contrat avec le backend C# ASP.NET Core (.NET 10).
- **Endpoints clés :**
  - `GET api/v1/health` : Test de santé de l'API.
  - `GET api/v1/instruments` : Récupération de la liste des actions.
  - `GET api/v1/instruments/{id}/overview` : Aperçu général d'un instrument.
  - `GET api/v1/instruments/{id}/prices?frequency=WEEKLY` : Historique des cours hebdomadaires.
  - `GET api/v1/instruments/{id}/statistics?frequency=WEEKLY` : Statistiques financières calculées.
  - `GET api/v1/instruments/{id}/predictions/latest` : Dernière prédiction ML.
  - `GET api/v1/instruments/{id}/predictions/evaluations` : Évaluations du modèle.
  - `GET api/v1/news` & `GET api/v1/news/{id}` : Actualités financières.
  - `GET api/v1/dividends?year={year}` : Dividendes par année.
  - `GET/POST/DELETE api/v1/favorites` : Gestion des favoris.
  - `GET api/v1/portfolio` & `POST api/v1/trade-orders` : Portefeuille et soumission d'ordres.

### 📁 Sous-dossier `dto/` (Data Transfer Objects Gson)
Ces classes reçoivent directement la structure JSON renvoyée par le serveur C# :
- **`InstrumentDto.java`** : Mapping JSON de la liste des actions.
- **`OverviewDto.java`** : Mapping JSON de l'aperçu d'un instrument.
- **`PriceHistoryDto.java`** : Mapping JSON d'un point d'historique de cours (`date`, `lastPrice`, `volumeMad`).
- **`StatisticsDto.java`** : Mapping JSON des indicateurs boursiers (`minimum`, `maximum`, `mean`, `standardDeviation`, `movingAverage4`, `movingAverage12`, `rsi14`, etc.).
- **`PredictionDto.java`** : Mapping JSON de la prédiction (`predictedPrice`, `targetWeek`, `modelName`, `modelVersion`).
- **`PredictionEvaluationDto.java`** : Mapping JSON de l'évaluation rétroactive (`predictedPrice`, `actualPrice`, `absolutePercentageError`).
- **`NewsDto.java`** : Mapping JSON des articles d'actualité.
- **`DividendDto.java`** : Mapping JSON des dividendes.
- **`PortfolioDto.java`** : Mapping JSON du solde et bilan portefeuille.
- **`TradeOrderDto.java`** : Mapping JSON d'un ordre de trading (utilisé aussi comme Body de requête `POST`).

---

## 📁 5. PAQUETAGE REPOSITORIES : `com.casabourse.mobile.data.repository`

Les repositories exécutent les appels asynchrones Retrofit (`Call.enqueue()`) et convertissent les DTOs réseau en modèles métiers ou en objets `Resource<T>` exposés via `LiveData`.

- **`MarketRepository.java`** : Gère la récupération de la liste des instruments (`getInstruments()`) et la modification des favoris via Retrofit.
- **`StockDetailsRepository.java`** : Gère la récupération asynchrone de l'aperçu (`getOverview()`), de l'historique des cours (`getPriceHistory()`), des statistiques (`getStatistics()`) et des évaluations (`getPredictionEvaluations()`).
- **`PredictionRepository.java`** : Gère les appels à l'endpoint de prédiction ML (`getLatestPrediction()`).
- **`NewsRepository.java`** : Gère le chargement de la liste des actualités (`getNews()`) et d'un article spécifique (`getNewsById()`).
- **`FavoritesRepository.java`** : Gère la récupération (`getFavorites()`) et la bascule (`toggleFavorite()`) des favoris utilisateur.
- **`TradingRepository.java`** : Gère la récupération du portefeuille (`getPortfolio()`), la liste des ordres (`getTradeOrders()`) et la soumission d'un nouvel ordre (`submitTradeOrder()`).
- **`DividendsRepository.java`** : Gère le filtrage des dividendes par année (`getDividendsByYear()`).

---

## 📁 6. PAQUETAGE INTERFACE ET VIEWMODELS : `com.casabourse.mobile.ui`

### 📁 `ui/markets/` (Onglet Marchés — F1)
- **`MarketsFragment.java`** : Fragment affichant la liste des actions, la barre de recherche (`EditText` + `TextWatcher`), les chips de filtres (*Tous*, *Hausse*, *Baisse*), le composant `SwipeRefreshLayout` et la gestion des états (Loading, Empty, Error avec bouton Réessayer).
- **`MarketsViewModel.java`** : ViewModel conservant les LiveData de recherche (`searchQuery`) et de filtrage (`currentFilter`). Il combine les sources de données avec `MediatorLiveData`.
- **`InstrumentAdapter.java`** : Adaptateur `RecyclerView.Adapter` construisant les cartes d'actions. Intègre un **`PopupMenu`** déclenché lors du clic sur l'icône à 3 points.

### 📁 `ui/details/` (Fiche Détaillée — F2)
- **`StockDetailsActivity.java`** : Activité native affichant les détails d'une action.
  - **Démonstrateur du cycle de vie** : Logue chaque étape dans Logcat (`Log.d("StockDetailsActivity", ...)`).
  - **Graphique interactif** : Utilise `MPAndroidChart` (`LineChart`) pour afficher la courbe bleue des prix avec marqueur interactif.
  - Affiche les cartes d'en-tête, de prévisions ML, d'évaluation du modèle et la grille de statistiques clés.
- **`StockDetailsViewModel.java`** : ViewModel utilisant `Transformations.switchMap` sur l'identifiant `instrumentId` pour charger simultanément l'aperçu, l'historique, les statistiques et les prédictions depuis le repository.
- **`StockDetailsFragment.java`** : Fragment réutilisable de présentation des détails.

### 📁 `ui/predictions/` (Prévisions IA — F3)
- **`PredictionsActivity.java`** : Activité affichant les détails de la prédiction algorithmique pour une semaine cible avec le signal (*HAUSSE* / *BAISSE*), le cours prédit, la date et les mentions d'avertissement.
- **`PredictionsViewModel.java`** : ViewModel observant `PredictionRepository` et `StockDetailsRepository`.
- **`PredictionsFragment.java`** : Fragment réutilisable d'affichage des prédictions.

### 📁 `ui/favorites/` (Favoris — F4)
- **`FavoritesFragment.java`** : Fragment affichant la liste des instruments marqués en favoris avec gestion d'état vide (*"Aucune valeur favorite enregistrée"*).
- **`FavoritesViewModel.java`** : ViewModel transformant les `InstrumentDto` de l'API en objets `Instrument`.

### 📁 `ui/trading/` (Portefeuille et Ordres — F5, F6, F7)
- **`TradingFragment.java`** : Onglet principal du portefeuille simulé. Affiche le bilan financier et propose deux boutons : *"Passer un ordre"* et *"Historique"*. Utilise `ActivityResultLauncher` pour rafraîchir le portefeuille dès qu'un ordre est exécuté.
- **`TradingViewModel.java`** : ViewModel transformant `PortfolioDto` en `PortfolioSummary`.
- **`TradeOrderActivity.java`** : Activité de formulaire d'ordre d'achat/vente (F6).
  - Calcule le montant total en temps réel avec `BigDecimal`.
  - Valide la quantité ($> 0$).
  - Affiche une `AlertDialog` de confirmation.
  - Transmet l'ordre au serveur C# via `TradingRepository.submitTradeOrder()`.
- **`TradingHistoryActivity.java`** : Activité affichant l'historique des transactions (F7).
  - Utilise une **`ListView`** et un **`ArrayAdapter`** personnalisé (`TradeOrderAdapter`).
  - Un clic sur une ligne ouvre une `AlertDialog` avec le récépissé de transaction.

### 📁 `ui/news/` (Actualités — F8)
- **`NewsFragment.java`** : Onglet affichant le fil des actualités financières avec `RecyclerView` et `NewsAdapter`.
- **`NewsViewModel.java`** : ViewModel chargeant la liste via `NewsRepository`.
- **`NewsAdapter.java`** : Adaptateur `RecyclerView` gérant le clic vers l'article.
- **`NewsDetailsActivity.java`** : Activité de lecture complète d'une actualité transmise par Intent extra (`articleId`).

### 📁 `ui/settings/` (Plus & Dividendes — F9)
- **`MoreFragment.java`** : Onglet Plus présentant la carte d'accès aux dividendes et la description de l'architecture tri-module.
- **`SettingsViewModel.java`** : ViewModel pour l'onglet Plus.
- **`DividendsActivity.java`** : Activité affichant les dividendes distribués par année (F9).
  - Utilise un **`Spinner`** avec un `ArrayAdapter<String>` pour la sélection de l'année (2026, 2025, 2024, 2023).
  - Utilise une **`ListView`** avec un `DividendAdapter` (`ArrayAdapter`) qui se met à jour immédiatement au changement d'année.

---

## 📁 7. FICHIERS DE RESSOURCES ET MANIFESTE (`app/src/main/res/`)

### 📄 `AndroidManifest.xml`
- **Rôle :** Déclaration de configuration de l'application Android.
- **Éléments clés :**
  - Permissions réseau : `<uses-permission android:name="android.permission.INTERNET" />` et `ACCESS_NETWORK_STATE`.
  - Support HTTP local : `android:usesCleartextTraffic="true"` (permet la communication HTTP avec `10.0.2.2`).
  - Déclaration des 7 activités avec leurs titres et activités parentes (`android:parentActivityName`).

### 📁 `res/layout/` (Fichiers de disposition XML)
- **`activity_main.xml`** : Structure principale avec `Toolbar`, conteneur `FragmentContainerView` et `BottomNavigationView`.
- **`activity_stock_details.xml`** : Layout complet de la fiche action avec graphique `LineChart` (MPAndroidChart), carte ML, carte d'évaluation et grille de statistiques.
- **`activity_predictions.xml`** : Layout des prévisions IA avec cartes de signaux.
- **`activity_trade_order.xml`** : Formulaire d'ordre de trading avec champs de saisie et total calculé.
- **`activity_trading_history.xml`** : Layout avec composant `ListView` pour l'historique.
- **`activity_news_details.xml`** : Layout de lecture d'une actualité.
- **`activity_dividends.xml`** : Layout avec composant `Spinner` et composant `ListView`.
- **`fragment_markets.xml`**, **`fragment_news.xml`**, **`fragment_favorites.xml`**, **`fragment_trading.xml`**, **`fragment_more.xml`** : Layouts des 5 onglets principaux.
- **`item_instrument.xml`**, **`item_news.xml`**, **`item_trade_order.xml`**, **`item_dividend.xml`** : Disposition des lignes/cartes pour les adaptateurs.

### 📁 `res/menu/`
- **`bottom_nav_menu.xml`** : Définition des 5 onglets de la navigation inférieure (*Marchés*, *Actualités*, *Favoris*, *Trading*, *Plus*).
- **`options_menu.xml`** : Menu de la Toolbar (*Actualiser*, *À propos*).
- **`popup_instrument_menu.xml`** : Menu contextuel PopupMenu (*Voir les détails*, *Ajouter/Retirer des favoris*).

### 📁 `res/values/`
- **`colors.xml`** : Charte graphique sombre financière (`#0B0F19`, `#171C30`, `#192541`, `#4361EE`, `#00C896`, `#F43F5E`, `#F8FAFC`, `#94A3B8`).
- **`strings.xml`** : Centralisation de l'intégralité des textes de l'application en français.
- **`themes.xml`** : Définition du thème applicatif basé sur `Theme.Material3.Dark.NoActionBar`.

---

Ce document vous donne une vision absolue et exhaustive de la structure de votre application pour votre présentation ! 🚀
