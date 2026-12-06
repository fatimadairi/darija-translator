# Darija Translator

Service web REST (Jakarta RESTful Web Services) qui traduit un texte vers la **Darija marocaine** grâce à un LLM (Google Gemini), avec plusieurs clients : extension Chrome, client PHP, client Python et application mobile React Native.

## Architecture

| Dossier | Contenu |
|---------|---------|
| `translator-service/` | Service REST Java 21 (Jersey + Grizzly embarqué), Basic Auth, appel à Gemini |
| `chrome-extension/` | Extension Chrome Manifest V3 (side panel, menu clic droit) |
| `client-python/` | Client en ligne de commande |
| `client-php/` | Client web (formulaire) |
| `mobile-app/` | Application React Native (Expo) |
| `docs/` | Diagrammes UML (classes, déploiement, séquence) |

## API

`POST /api/translate` (authentification Basic)

Requête :
```json
{"text": "Hello, how are you?", "sourceLang": "English"}
```

Réponse :
```json
{"original": "Hello, how are you?", "sourceLang": "English", "translation": "..."}
```

Codes : `200` OK, `400` texte vide, `401` identifiants invalides, `502` erreur du LLM.
`GET /api/hello` est public.

## Lancer le serveur

Prérequis : Java 21, Maven 3.9+, une clé API Gemini (https://aistudio.google.com/app/apikey).

```bash
cd translator-service
export GEMINI_API_KEY="votre_clé"
export GEMINI_MODEL="gemini-3.5-flash"   # optionnel
export API_USER="admin"                   # optionnel
export API_PASSWORD="un_mot_de_passe"     # optionnel
mvn compile exec:java
```

Le serveur écoute sur `http://localhost:8080/api/`.

## Test rapide

```bash
curl -u admin:MOT_DE_PASSE -X POST http://localhost:8080/api/translate \
  -H "Content-Type: application/json" \
  -d '{"text": "Good morning", "sourceLang": "English"}'
```

## Clients

- **Extension Chrome** : `chrome://extensions` > Mode développeur > Charger l'extension non empaquetée > dossier `chrome-extension`. Sélectionner un texte, clic droit, « Traduire en Darija ». Renseigner le mot de passe dans « Paramètres du serveur ».
- **Python** : `cd client-python && pip install requests && python translate_client.py "Hello"`
- **PHP** : `cd client-php && API_PASSWORD=... php -S localhost:8000`
- **Mobile** : `cd mobile-app && npm install && npx expo start` (adapter l'IP du PC dans `App.js`)

## Sécurité et limites

- La clé Gemini et le mot de passe sont lus dans des variables d'environnement, jamais dans le code.
- Basic Auth n'est **pas du chiffrement** (Base64) : en production, il faut du HTTPS.
- CORS est ouvert (`*`) pour faciliter les tests : à restreindre en production.
- La qualité de la Darija dépend du modèle, et la latence de Gemini peut varier.
- Le sujet cite la *Jakarta Authentication Specification* : l'authentification est ici implémentée avec un filtre Jakarta REST (`ContainerRequestFilter`), adapté à un conteneur embarqué.
- La lecture à voix haute (text-to-speech) a été testée avec l'API TTS de Gemini, mais n'est pas incluse dans la version finale : Chrome sous Linux n'expose pas de voix arabe, et la voix Gemini lit de l'arabe standard, pas de la Darija.

## Diagrammes

Voir `docs/` : `class-diagram`, `deployment-diagram`, `sequence-diagram` (sources `.puml` et images `.png`).

## Auteure

DAIRI Fatima, Master JEE.