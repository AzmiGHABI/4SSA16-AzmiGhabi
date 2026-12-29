# Gestion de projets sur Minikube

Les deux jobs conservent le déploiement Docker et déploient aussi dans Minikube. Le backend gère Spring Boot et MySQL avec son propre volume. Le frontend gère deux répliques Angular avec Nginx. Chaque job importe sa propre image numérotée.

Pour voir Angular dans Minikube, lancer `kubectl --context=minikube -n gestion port-forward svc/frontend 4201:80` et ouvrir http://localhost:4201. Le navigateur appelle /api, que Nginx transmet à backend.gestion.svc.cluster.local:8080. Sous Docker, Nginx utilise backend-app:8080.

## Jenkins sous Ubuntu WSL

Le namespace gestion et le Secret mysql-auth doivent exister. Sur un cluster neuf, utiliser une fois deploy.sh ci-dessous pour les créer. Sur cette machine, le propriétaire de Minikube est azmi et le compte Jenkins est jenkins. Depuis la racine du dépôt, renouveler l’accès après 8 heures ou si le port de Minikube change.

```bash
sudo bash k8s/jenkins-config.sh
```

Le fichier privé /var/lib/jenkins/gestion.config reste hors du dépôt. Le rôle est limité au namespace gestion. Le stage Deploy Kubernetes importe azmi12/backend-app avec le numéro Jenkins dans containerd, applique les manifestes et attend les deux déploiements. Le stage Test Kubernetes vérifie la santé de Spring Boot et de MySQL et la réponse JSON de /entreprise/all via le service Kubernetes. Une erreur arrête le pipeline.

## Initialisation manuelle depuis la racine du dépôt dans Ubuntu WSL

Démarrer Minikube avec le pilote Docker. Vérifier que Docker Desktop contient azmi12/backend-app:latest, image privée produite par Jenkins. Si elle manque, se connecter à Docker Hub avec docker login puis lancer docker pull azmi12/backend-app:latest.

```bash
bash k8s/deploy.sh
kubectl --context=minikube -n gestion get deploy,pods,svc,pvc
kubectl --context=minikube get pv
kubectl --context=minikube -n gestion port-forward svc/backend 8082:8080
```

Ouvrir http://localhost:8082/actuator/health et http://localhost:8082/entreprise/all. Garder le terminal ouvert. Une liste vide est normale sur une nouvelle base.

- pvc.yaml demande 1 Gio. La StorageClass standard provisionne le PV. Vérifier Bound.
- bd.yaml monte le volume dans /var/lib/mysql. Le script crée une seule fois les mots de passe dans un Secret local au cluster. Conserver ce Secret avec le volume.
- service.yaml fournit les adresses internes mysql:3306 et backend:8080.
- deploy.yaml lance Spring Boot avec l’image chargée depuis Docker Desktop. La sonde vérifie Actuator. Après un changement d’image sous le même tag, relancer le script puis exécuter `kubectl --context=minikube -n gestion rollout restart deployment/backend`.
- Dans le Dashboard, choisir gestion pour voir les pods et services, puis Cluster pour les volumes persistants.

## Vérifier le webhook lors du push

Avant le push, vérifier dans GitHub → Settings → Webhooks que le webhook est actif, reçoit les événements push et pointe vers l’adresse HTTPS publique de Jenkins suivie de /github-webhook/. Une adresse localhost reste inaccessible depuis GitHub.

Après le push, vérifier Recent Deliveries, l’événement push, la branche refs/heads/main, le SHA et le code HTTP 2xx. Dans les deux jobs Jenkins, comparer le commit et lire la cause du build. Un démarrage par interrogation périodique du dépôt ne valide pas le webhook.
