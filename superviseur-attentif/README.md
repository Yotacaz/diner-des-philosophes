# Superviseur attentif

Cette variante acquiert les deux fourchettes en une seule opération protégée par un verrou. Si l'une est déjà prise, la demande est refusée et aucune fourchette de la paire n'est réservée. Le superviseur ne laisse donc pas les philosophes détenir chacun une fourchette en attendant l'autre.

## API

Le service écoute sur le port `8080`. Les identifiants de fourchettes sont compris entre `0` et `supervisor.fork-count - 1` (5 par défaut).

| Opération | Requête | Résultat |
| --- | --- | --- |
| Vérifier une fourchette | `GET /api/forks/{forkId}/availability` | `200` avec `forkId` et `available` |
| Acquérir les deux | `POST /api/forks/take-both` avec `{"philosopherId":0,"firstForkId":0,"secondForkId":1}` | `204` si les deux sont prises, `409` si au moins une est occupée |
| Libérer une fourchette | `DELETE /api/forks/{forkId}/holder/{philosopherId}` | `204` si libérée, `409` si le philosophe n'en est pas propriétaire |

La vérification de disponibilité est une observation seulement; elle ne réserve rien. Les clients doivent appeler `take-both` pour acquérir une paire. L'API n'expose volontairement pas de route HTTP de réservation individuelle.

## Lancement local

Depuis ce dossier, lancer `docker compose up --build`. L'API est disponible sur `http://localhost:8082`. Pour Minikube, lancer `make deploy`; le service reste interne au cluster et peut être testé avec `kubectl port-forward service/supervisor-attentif 8082:8080`.
