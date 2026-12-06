# 📋 BILAN ET FEUILLE DE ROUTE D'INTÉGRATION — CASABOURSE AI

**Projet :** CasaBourse AI — Bourse de Casablanca & Machine Learning  
**Établissement :** EMSI (Groupe 4) — Année Universitaire 2026–2027  
**Enseignante :** Mme OUSSAHI Salma  
**Rapport ML de référence :** `Rapport_CasaBourse_ML_V1.pdf` (Pipeline PyCharm `ml_prediction`)  

---

## 1. Synthèse de l'Existant (Ce qui est Déjà Construit)

### 📱 A. Application Mobile Native Android (Java / XML Views)
1. **Architecture & Design Patterns** : MVVM (Model - View - ViewModel) + Repository Pattern + LiveData réactifs + Client HTTP Retrofit 2 + Gson Converter.
2. **7 Activités Android autonomes** :
   - `MainActivity` : Activité hôte avec `BottomNavigationView` (5 onglets : *Marchés*, *Actualités*, *Favoris*, *Trading*, *Plus*) et `Toolbar` avec `Options Menu`.
   - `StockDetailsActivity` : Fiche détaillée d'une action avec graphique interactif `LineChart` (MPAndroidChart), grille de statistiques boursières, cartes IA et traçabilité du cycle de vie (`Log.d`).
   - `PredictionsActivity` : Écran dédié aux prédictions ML hebdomadaires avec badge de signal prédictif et avertissement de démonstration.
   - `TradeOrderActivity` : Formulaire d'achat/vente simulé avec calcul décimal `BigDecimal`, validation de solde et confirmation par `AlertDialog`.
   - `TradingHistoryActivity` : Historique des ordres via **`ListView`** gérée par un **`ArrayAdapter`** personnalisé (`TradeOrderAdapter`) et récépissé `AlertDialog`.
   - `NewsDetailsActivity` : Lecture complète d'un article financier transmis via `Intent` extra (`articleId`).
   - `DividendsActivity` : Historique des dividendes avec un **`Spinner`** (**`ArrayAdapter<String>`**) sélectionnant l'année (2026..2023) actualisant une **`ListView`** alimentée par **`ArrayAdapter`** (`DividendAdapter`).
3. **Absence de Fake Data en dur** : Architecture configurée pour recevoir les DTOs réseau de l'API REST C#.

---

### 🤖 B. Pipeline Machine Learning PyCharm (`ml_prediction` — Rapport ML V1)
Conformément au rapport `Rapport_CasaBourse_ML_V1.pdf` :
1. **Dataset & Périodique** : 30 394 observations hebdomadaires sur 102 libellés d'actions de la Bourse de Casablanca (période 2018–2026).
2. **Feature Engineering (49 variables)** :
   - Retards temporels (Lags) de prix : 1, 2, 3, 4, 8 et 12 semaines.
   - Retards de volume : 1, 2 et 4 semaines.
   - Indicateurs : Moyennes mobiles MA4, MA12, RSI14, volatilité et variations relatives.
3. **Modélisation & Évaluation** :
   - 6 algorithmes entraînés et évalués sur 5-fold Walk-Forward chronological split : `HistGradientBoosting`, `XGBoost`, `Random Forest`, `Extra Trees`, `Ridge`, `SVR`.
   - Modèle champion retenu : **HistGradientBoosting** (Approche Rendement Reconstruit) obtenant une **MAE de 40.76 MAD** et un **$R^2$ de 0.98386**.
4. **Génération d'Inférence** :
   - Le pipeline a généré les **68 prédictions finales pour les actions éligibles** de la semaine cible à venir.

---

## 2. Tableau des Éléments Manquants & Feuille de Route (Roadmap)

Afin d'unifier le travail accompli sur le pipeline ML PyCharm, le backend C# ASP.NET Core et l'application Android, voici les éléments manquants à finaliser :

| N° | Composant / Domaine | Élément Manquant / Tâche à Réaliser | Description Détaillée | Priorité |
|---|---|---|---|---|
| **1** | **Ingestion ML $\rightarrow$ C#** | **Exportation et Sauvegarde des 68 Prédictions** | Exporter les 68 prédictions générées par `ml_prediction/run_pipeline.py` vers un fichier JSON structure ou directement dans la collection `predictions` de MongoDB. | **P1 (Haute)** |
| **2** | **API REST C# ASP.NET Core** | **Lancement du Serveur Web API C#** | Démarrer l'API C# ASP.NET Core sur `http://localhost:5000` (accessible via `http://10.0.2.2:5000` sur l'émulateur Android) reliée à MongoDB. | **P1 (Haute)** |
| **3** | **API REST C# ASP.NET Core** | **Exposition des Endpoints de Prédictions IA** | S'assurer que les endpoints C# `GET /api/v1/instruments/{id}/prediction` et `GET /api/v1/instruments/{id}/predictions/evaluations` renvoient les vraies valeurs prédites par le modèle HistGradientBoosting. | **P1 (Haute)** |
| **4** | **API REST C# ASP.NET Core** | **Persistance MongoDB du Trading Simulé** | Connecter les endpoints `POST /api/v1/trade-orders` et `GET /api/v1/portfolio` à MongoDB pour conserver les transactions réelles passées par l'utilisateur. | **P2 (Moyenne)** |
| **5** | **Application Android** | **Validation du Flux Réseau Live sur Émulateur** | Vérifier que les 18 endpoints Retrofit reçoivent les réponses JSON en direct du serveur C# sans erreur de connexion. | **P1 (Haute)** |
| **6** | **Base de Données MongoDB** | **Alimentation des Flux d'Actualités & Dividendes** | Insérer les articles d'actualités et le calendrier des dividendes Bourse de Casablanca dans les collections MongoDB `news` et `dividends`. | **P3 (Basse)** |

---

## 3. Architecture d'Intégration Fin-en-Fin (End-to-End Flow)

```text
┌───────────────────────────────────────────────────────────────────────────┐
│                   1. BACKEND PYTHON ML (`ml_prediction`)                  │
│    Entraînement HistGradientBoosting (49 features, 30k observations)      │
│    Fichier généré : `models/predictions_latest.json` (68 prédictions)    │
└─────────────────────────────────────┬─────────────────────────────────────┘
                                      │ Import automatique / Script Ingestion
                                      ▼
┌───────────────────────────────────────────────────────────────────────────┐
│                        2. BASE DE DONNÉES MONGODB                         │
│    Collections : `instruments`, `predictions`, `portfolio`, `trade_orders`│
└─────────────────────────────────────┬─────────────────────────────────────┘
                                      │ Driver C# MongoDB.Driver
                                      ▼
┌───────────────────────────────────────────────────────────────────────────┐
│                 3. BACKEND C# ASP.NET CORE (.NET 10 Web API)              │
│    Endpoints REST : `http://localhost:5000/api/v1/...`                    │
│    IP Émulateur : `http://10.0.2.2:5000/api/v1/...`                       │
└─────────────────────────────────────┬─────────────────────────────────────┘
                                      │ Retrofit 2 + OkHttp 3 + Gson
                                      ▼
┌───────────────────────────────────────────────────────────────────────────┐
│                    4. APPLICATION MOBILE ANDROID NATIVE                    │
│    7 Activities, MVVM, LiveData, ListView+ArrayAdapter, MPAndroidChart    │
└───────────────────────────────────────────────────────────────────────────┘
```

---

Ce document résume précisément l'avancement de votre projet et les étapes de connexion backend/ML/mobile restantes.
