# SmartScan : assistant de révision

Mini-projet d'Informatique Embarquée, SSE, 2026/2027.

## Membre de l'équipe
- Samar Ben Kraiem (travail individuel)

## Problème adressé
Relire et recopier de longs documents de cours prend du temps. SmartScan scanne une page, extrait son texte et en propose un résumé.

## Fonctionnalités
- Scan d'une page par la caméra ou depuis la galerie
- Extraction du texte (alphabet latin)
- Résumé en français avec l'API Gemini
- Copie et partage du texte affiché
- Historique des 20 derniers résumés

## Architecture
| Fichier | Rôle |
|---|---|
| `MainActivity.kt` | Interface et actions de l'utilisateur |
| `Summarizer.kt` | Appel à l'API Gemini |
| `History.kt` | Sauvegarde locale (SharedPreferences) |

Flux : photo -> ML Kit Document Scanner -> ML Kit Text Recognition -> Gemini -> affichage et historique.

## Technologies
Kotlin, Android (vues XML), ML Kit, API Gemini.

## Compiler et exécuter
1. Cloner le dépôt et ouvrir le projet dans Android Studio.
2. Créer une clé API sur https://aistudio.google.com.
3. Ajouter dans `local.properties` : `GEMINI_API_KEY=votre_cle`
4. Synchroniser Gradle.
5. Brancher un téléphone Android (API 24 minimum, avec les services Google Play) et cliquer sur Run.

## Limites
- Une seule page par scan
- L'écriture arabe n'est pas reconnue
- Le résumé nécessite Internet ; le texte scanné est envoyé à Google
- La clé API est incluse dans l'application compilée : ne pas distribuer l'APK

## Perspectives
- Scan de plusieurs pages et import de PDF
- Génération de questions de révision
- Export du résumé en PDF
- Serveur intermédiaire pour protéger la clé API
