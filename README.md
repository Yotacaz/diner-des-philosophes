# diner-des-philosophes
Reprise du fameux problème du diner des philosophes. Du comportement naïf à l’exclusion mutuelle et à l’interblocage

## Tests d’intégration — superviseur naïf

Lancer les tests du `philosopher-service` naïf avec :

```sh
mvn -pl superviseur-naif/philosopher-service -am test
```

Le test d’intégration démarre le vrai `supervisor-service` sur un port HTTP aléatoire et synchronise deux boucles de philosophes pour qu’elles prennent chacune une fourchette, puis demandent celle déjà détenue par l’autre. Il vérifie que les deux réservations restent occupées, reproduisant ainsi l’interblocage sans démarrer Kafka ni Docker.
