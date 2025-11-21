📚 **Réservation de cours** 📚

# Sujet

Ce kata est un challenge d'[architecture hexagonale](https://fr.wikipedia.org/wiki/Architecture_hexagonale) permettant de découvrir les bases
de [Kafka](https://fr.wikipedia.org/wiki/Apache_Kafka) autour du domaine de la réservation de cours en ligne.

## Modalités de réalisation

> Pour réaliser ce kata :
> - Tirez une branche depuis main
> - Réalisez vos développements sur cette branche
> - Quand vous êtes prêts à effectuer votre rendu, ouvrez une merge request vers main
>
>⚠️ Cette merge request sert de support à la revue de code, **NE LA MERGEZ PAS !**
>

## ⚠️ Attention : tout doit être testé (sinon ça ne pourra pas partir en prod (logique !)) ⚠️

### Feature 1 : La réservation de cours asynchrone

#### Contexte :

Notre appli web qui permet de réserver un cours en ligne fait un carton ! Trop même ! On observe des pics de charge sur notre application et nos
utilisateurs sont constamment bloqués sur l'application.  
Afin de pouvoir scaler et accepter encore plus de demandes de réservation sans impacter l'expérience utilisateur, nous pensons qu'il faut réserver les
cours de façon asynchrone.  
On pourra ainsi encaisser les pics de charge et nos utilisateurs ne fuiront pas sur une plateforme concurrente.

Notre business en 2 mots :

Un cours, c'est :

- un id
- un nom

Un étudiant, c'est (aussi) :

- un id
- un nom

Et une réservation, c'est évidemment :

- un id
- un id de cours
- un id d'étudiant

#### Solution :

En gros, nous aurons un topic nommé "course-booking" qui acceptera les messages avec le format suivant :

````json
{
    "id": "b3eae922-6d13-4e1f-b7e5-08092509caad",
    "courseId": "7995ac15-7bcc-4f77-a385-b281b78a8744",
    "studentId": "c72f7641-e4aa-4f0e-abb9-d940c998b469"
}
````

On commencera par le domaine pour s'assurer que tout fonctionne bien.

Ensuite, nous implémenterons un KafkaListener pour traiter les messages.

#### Critères d'acceptation :

````gherkin
Feature: Réservation de cours asynchrone via Kafka
    En tant que système de réservation de cours
    Je veux traiter les demandes de réservation de manière asynchrone

    Scenario: Traitement d'une réservation valide
        Given un message de réservation valide :
      """json
      {
        "id": "b3eae922-6d13-4e1f-b7e5-08092509caad",
        "courseId": "7995ac15-7bcc-4f77-a385-b281b78a8744",
        "studentId": "c72f7641-e4aa-4f0e-abb9-d940c998b469"
      }
      """
        And le cours "7995ac15-7bcc-4f77-a385-b281b78a8744" existe
        When le message est publié sur le topic "course-booking"
        Then une réservation est créée avec l'id "b3eae922-6d13-4e1f-b7e5-08092509caad"
        And la réservation est persistée dans le repository
        And un log de succès est généré avec l'id de réservation

    Scenario: Traitement d'une réservation invalide - le cours n'existe pas.
        Given un message de réservation valide :
      """json
      {
        "id": "b3eae922-6d13-4e1f-b7e5-08092509caad",
        "courseId": "ae3eb0ef-e563-414b-83ca-1543b4289391",
        "studentId": "c72f7641-e4aa-4f0e-abb9-d940c998b469"
      }
      """
        And le cours "ae3eb0ef-e563-414b-83ca-1543b4289391" n'existe pas
        When le message est publié sur le topic "course-booking"
        Then aucune réservation n'est créée
        And un log d'erreur indique "course {courseId} does not exist"
        And une exception est levée
````

__

### Feature 2 : Gestion des erreurs

#### Contexte :

Des petits malins s'amusent à nous spammer avec des demandes de réservation concernant des cours qui n'existent pas.  
Et vous avez sûrement remarqué (ou pas) que ça met en péril notre application.  
En effet, quand on reçoit ce genre de message, appelé une [poison pill](https://medium.com/lydtech-consulting/kafka-poison-pill-e146b87c1866),
le consommateur échoue encore et encore à consommer le message.
L'effet de bord est l'arrêt de notre application et ce n'est que le début des soucis :

- kafka rebalancing
- consommation de la poison pill par un autre consommateur → qui lui aussi sera arrêté
- et ainsi de suite... jusqu'à ce que toute notre application tombe.

#### Solution :

Pour éviter ça, il existe plusieurs solutions, mais la plus courante est d'envoyer les messages en DLT (Dead Letter Topic) (équivalent à DLQ (Dead
Letter Queue)).  
Cela nous permettra d'analyser après coup les messages qui ont posé problème, sans entraver le flux de notre application.

#### Critères d'acceptation :

````gherkin
Feature: Réservation de cours asynchrone via Kafka
    En tant que système de réservation de cours
    Je veux traiter les demandes de réservation de manière asynchrone

    Scenario: Traitement d'une réservation valide
        Given un message de réservation valide :
      """json
      {
        "id": "b3eae922-6d13-4e1f-b7e5-08092509caad",
        "courseId": "7995ac15-7bcc-4f77-a385-b281b78a8744",
        "studentId": "c72f7641-e4aa-4f0e-abb9-d940c998b469"
      }
      """
        And le cours "7995ac15-7bcc-4f77-a385-b281b78a8744" existe
        When le message est publié sur le topic "course-booking"
        Then une réservation est créée avec l'id "b3eae922-6d13-4e1f-b7e5-08092509caad"
        And la réservation est persistée dans le repository
        And un log de succès est généré avec l'id de réservation

    Scenario: Traitement d'une réservation invalide - le cours n'existe pas (poison pill).
        Given un message de réservation valide :
      """json
      {
        "id": "b3eae922-6d13-4e1f-b7e5-08092509caad",
        "courseId": "ae3eb0ef-e563-414b-83ca-1543b4289391",
        "studentId": "c72f7641-e4aa-4f0e-abb9-d940c998b469"
      }
      """
        And le cours "ae3eb0ef-e563-414b-83ca-1543b4289391" n'existe pas
        When le message est publié sur le topic "course-booking"
        Then aucune réservation n'est créée
        And un log d'erreur indique "course {courseId} does not exist"
        And une exception est levée
        And le message est envoyé dans le topic "course-booking.DLT"
        And on retrouve le nom du topic original dans les headers du message
        And on retrouve des informations sur l'exception dans les headers du message
````

__

### Feature 3 : le topic de réponse

#### Contexte :

Nos cours ont tellement de succès qu'on ne peut plus accepter tout le monde !  
Nous ajoutons une capacité max à chaque cours, et s'il n'y a plus de place, la réservation ne sera pas validée.  
Ce n'est pas une erreur à proprement parler, c'est juste une limitation. On ne peut donc pas utiliser notre mécanisme de gestion des erreurs.

#### Solution :

On va donc utiliser le pattern command/response (ou request/reply), la commande étant la demande de réservation, et la réponse un statut SUCCESS ou
FAILURE.

Nous allons créer un nouveau topic "course-booking-response", qui permettra au producer de savoir si sa demande a été validée ou non.

#### Critères d'acceptation :

````gherkin
Feature: Réservation de cours asynchrone via Kafka
    En tant que système de réservation de cours
    Je veux traiter les demandes de réservation de manière asynchrone

    Scenario: Traitement d'une réservation valide
        Given un message de réservation valide :
      """json
      {
        "id": "b3eae922-6d13-4e1f-b7e5-08092509caad",
        "courseId": "7995ac15-7bcc-4f77-a385-b281b78a8744",
        "studentId": "c72f7641-e4aa-4f0e-abb9-d940c998b469"
      }
      """
        And le cours "7995ac15-7bcc-4f77-a385-b281b78a8744" existe
        And le cours "7995ac15-7bcc-4f77-a385-b281b78a8744" a une capacité disponible de 2
        When le message est publié sur le topic "course-booking"
        Then une réservation est créée avec l'id "b3eae922-6d13-4e1f-b7e5-08092509caad"
        And la réservation est persistée dans le repository
        And un log de succès est généré avec l'id de réservation
        And un message est envoyé dans le topic "course-booking-response" avec le statut SUCCESS
        And la capacité restante du cours est maintenant de 1

    Scenario: Traitement d'une réservation invalide - le cours n'existe pas (poison pill).
        Given un message de réservation valide :
      """json
      {
        "id": "b3eae922-6d13-4e1f-b7e5-08092509caad",
        "courseId": "ae3eb0ef-e563-414b-83ca-1543b4289391",
        "studentId": "c72f7641-e4aa-4f0e-abb9-d940c998b469"
      }
      """
        And le cours "ae3eb0ef-e563-414b-83ca-1543b4289391" n'existe pas
        When le message est publié sur le topic "course-booking"
        Then aucune réservation n'est créée
        And un log d'erreur indique "course {courseId} does not exist"
        And une exception est levée
        And le message est envoyé dans le topic "course-booking.DLT"
        And on retrouve le nom du topic original dans les headers du message
        And on retrouve des informations sur l'exception dans les headers du message
        And Aucun message de réponse n'est envoyé dans le topic "course-booking-response"


    Scenario: Traitement d'une réservation invalide - le cours n'a plus de place.
        Given un message de réservation valide :
      """json
      {
        "id": "b3eae922-6d13-4e1f-b7e5-08092509caad",
        "courseId": "7995ac15-7bcc-4f77-a385-b281b78a8744",
        "studentId": "c72f7641-e4aa-4f0e-abb9-d940c998b469"
      }
      """
        And le cours "7995ac15-7bcc-4f77-a385-b281b78a8744" existe
        And le cours "7995ac15-7bcc-4f77-a385-b281b78a8744" a une capacité disponible de 0
        When le message est publié sur le topic "course-booking"
        Then aucune réservation n'est créée
        And un log d'erreur indique "course {courseId} is complete"
        And une exception est levée
        And un message est envoyé dans le topic "course-booking-response" avec le statut FAILURE

````

__

### Feature 4 : Let's go to production !

#### Contexte :

C'est le moment de déployer notre application !  
Il nous faut un "vrai" kafka ! Les tests c'est bien beau, mais on doit vérifier que ça fonctionne dans la vraie vie, et permettre à nos clients de
s'instruire !

#### Solution :

Heureusement, on maîtrise Docker et son petit cousin Docker Compose.  
Nous devons créer un fichier docker-compose.yml afin de lancer un kafka en local auquel notre application pourra se connecter.
Il faudra créer les topics dont nous avons besoin (c'est en général une mauvaise pratique de laisser notre application le faire au moment du
démarrage ou de la première publication si le topic n'existe pas).  
Il faudra aussi créer au moins un cours pour pouvoir tester notre application.

Une UI permettant de manipuler kafka nous permettra de publier facilement de messages pour que notre QA fasse des tests.

Il faudra enfin faire attention à la clé de message utilisée, nous nous devons d'être impartiaux et le premier à effectuer sa réservation doit voir sa
réservation traitée en premier. Lorsqu'on a une seule partition, aucun souci, par contre lorsqu'on en a plusieurs, on pourrait se retrouver avec des
choses étranges sur l'ordre de consommation des messages.

#### Critères d'acceptation :

````gherkin
Feature: Réservation de cours asynchrone via Kafka
    En tant que système de réservation de cours
    Je veux traiter les demandes de réservation de manière asynchrone
    Mais cette fois je veux les traiter en production, sur un vrai kafka !

    Scenario: Traitement d'une réservation valide
        Given un message de réservation valide :
      """json
      {
        "id": "b3eae922-6d13-4e1f-b7e5-08092509caad",
        "courseId": "7995ac15-7bcc-4f77-a385-b281b78a8744",
        "studentId": "c72f7641-e4aa-4f0e-abb9-d940c998b469"
      }
      """
        And le cours "7995ac15-7bcc-4f77-a385-b281b78a8744" existe
        And le cours "7995ac15-7bcc-4f77-a385-b281b78a8744" a une capacité disponible de 2
        When le message est publié sur le topic "course-booking"
        Then une réservation est créée avec l'id "b3eae922-6d13-4e1f-b7e5-08092509caad"
        And la réservation est persistée dans le repository
        And un log de succès est généré avec l'id de réservation
        And un message est envoyé dans le topic "course-booking-response" avec le statut SUCCESS
        And la capacité restante du cours est maintenant de 1

    Scenario: Traitement d'une réservation invalide - le cours n'existe pas (poison pill).
        Given un message de réservation valide :
      """json
      {
        "id": "b3eae922-6d13-4e1f-b7e5-08092509caad",
        "courseId": "ae3eb0ef-e563-414b-83ca-1543b4289391",
        "studentId": "c72f7641-e4aa-4f0e-abb9-d940c998b469"
      }
      """
        And le cours "ae3eb0ef-e563-414b-83ca-1543b4289391" n'existe pas
        When le message est publié sur le topic "course-booking"
        Then aucune réservation n'est créée
        And un log d'erreur indique "course {courseId} does not exist"
        And une exception est levée
        And le message est envoyé dans le topic "course-booking.DLT"
        And on retrouve le nom du topic original dans les headers du message
        And on retrouve des informations sur l'exception dans les headers du message
        And Aucun message de réponse n'est envoyé dans le topic "course-booking-response"


    Scenario: Traitement d'une réservation invalide - le cours n'a plus de place.
        Given un message de réservation valide :
      """json
      {
        "id": "b3eae922-6d13-4e1f-b7e5-08092509caad",
        "courseId": "7995ac15-7bcc-4f77-a385-b281b78a8744",
        "studentId": "c72f7641-e4aa-4f0e-abb9-d940c998b469"
      }
      """
        And le cours "7995ac15-7bcc-4f77-a385-b281b78a8744" existe
        And le cours "7995ac15-7bcc-4f77-a385-b281b78a8744" a une capacité disponible de 0
        When le message est publié sur le topic "course-booking"
        Then aucune réservation n'est créée
        And un log d'erreur indique "course {courseId} is complete"
        And une exception est levée
        And un message est envoyé dans le topic "course-booking-response" avec le statut FAILURE


    Scenario: Traitement de l'ordre de réservation
        Given un premier message de réservation valide :
      """json
      {
        "id": "b3eae922-6d13-4e1f-b7e5-08092509caad",
        "courseId": "7995ac15-7bcc-4f77-a385-b281b78a8744",
        "studentId": "c72f7641-e4aa-4f0e-abb9-d940c998b469"
      }
      """
        And un second message de réservation valide :
      """json
      {
        "id": "ea1c835a-bb82-4db8-ae6c-8a01bfa310cf",
        "courseId": "7995ac15-7bcc-4f77-a385-b281b78a8744",
        "studentId": "31b137d6-f0a6-4fd4-8cd8-cb77304d51e6"
      }
      """
        And le cours "7995ac15-7bcc-4f77-a385-b281b78a8744" existe
        And le cours "7995ac15-7bcc-4f77-a385-b281b78a8744" a une capacité disponible de 1
        When le premier message est publié sur le topic "course-booking"
        And le second message est publié sur le topic "course-booking"
        And le topic "course-booking" a 2 partitions
        Then une réservation est créée avec l'id "b3eae922-6d13-4e1f-b7e5-08092509caad"
        And la réservation est persistée dans le repository
        And un log de succès est généré avec l'id de réservation
        And un message concernant la première réservation est envoyé dans le topic "course-booking-response" avec le statut SUCCESS
        And la capacité restante du cours est maintenant de 0
        And un log d'erreur indique "course {courseId} is complete"
        And un message concernant la seconde réservation est envoyé dans le topic "course-booking-response" avec le statut FAILURE

````

## Bonne chance !

