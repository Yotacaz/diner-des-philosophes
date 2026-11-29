
Ce module Maven contient les contrats et types du domaine partagés entre les différentes versions. Il ne dépend pas de Spring et ne contient pas de logique propre à un service.

`ForkTable` définit les opérations sur les fourchettes. `take` réserve atomiquement une fourchette individuelle ; `takeBoth` tente de réserver deux fourchettes et annule les réservations effectuées par cet appel si l'opération échoue. L'atomicité visible par les autres requêtes dépend de l'implémentation : la version naïve peut exposer un état intermédiaire, tandis que la version avec verrou devra rendre l'opération atomique.

Les tests de contrat réutilisables sont dans `common-test-support`. Chaque implémentation de `ForkTable` peut étendre cette suite et ajouter ses tests spécifiques.