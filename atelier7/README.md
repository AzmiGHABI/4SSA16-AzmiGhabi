# Atelier 7 · Architecture Kubernetes avec Minikube

## Relancer après un redémarrage

Ouvrir Docker Desktop, attendre le démarrage du moteur puis ouvrir Ubuntu 22.04 dans WSL. Exécuter les commandes depuis le compte azmi.

```bash
cd /mnt/c/Users/user/Desktop/devops/DevOps-AppGestionDesProjets/atelier7
export PATH="$HOME/.local/bin:$PATH"
docker start mysql sonarqube azmighabi-prometheus azmighabi-grafana frontend-app
sudo systemctl start jenkins
docker start backend-app
bash start.sh
bash demo.sh
```

Si tout tourne déjà, les deux premières lignes puis `bash demo.sh` suffisent. Le script supprime uniquement le pod qu'il vient de créer. Si un pod nommé test-pod existe déjà, sa création échoue et il reste intact.

## Démonstration manuelle

Dans le même terminal, vérifier que le contexte est bien minikube avant de lancer les commandes.

```bash
kubectl config use-context minikube
minikube status
kubectl get nodes -o wide
kubectl cluster-info
kubectl get pods -n kube-system -o wide
kubectl describe node minikube
minikube ssh
# Dans le nœud
hostname
systemctl is-active kubelet
sudo crictl ps
exit
```

- Le pilote Docker héberge le nœud dans un conteneur. Le profil demande 2 CPU, 2 048 Mo de RAM et 20 Go de disque. Avec ce pilote, le stockage dépend de Docker Desktop.
- Le rôle affiché est control-plane. La colonne NODE du pod Nginx montre que ce même nœud exécute aussi les applications.
- Dans Conditions, Ready=True indique que le nœud est prêt. Capacity indique les ressources totales et Allocatable la part disponible pour les pods après les réservations système.
- Dans kube-system, identifier kube-apiserver, etcd, kube-scheduler et kube-controller-manager. CoreDNS assure la résolution de noms. Le kubelet est un service du nœud, visible via SSH.

```bash
kubectl run test-pod --image=nginx --restart=Never
kubectl wait --for=condition=Ready pod/test-pod --timeout=180s
kubectl get pods -o wide
kubectl describe pod test-pod
kubectl exec test-pod -- curl -I http://localhost/
kubectl delete pod test-pod
kubectl get pods
```

Dans Events, suivre Scheduled, Pulling, Pulled, Created et Started. L’API reçoit la demande et enregistre l’état dans etcd. Le scheduler choisit le nœud. PodScheduled=True confirme l’affectation. Le kubelet demande au runtime de démarrer Nginx. Le test HTTP s’exécute dans le pod, sans ouvrir de port sur Windows.

Le controller-manager exécute les contrôleurs de réconciliation. Ce pod autonome ne dépend d’aucun Deployment ou ReplicaSet pour le recréer après suppression. Never concerne le redémarrage du conteneur dans ce pod.

## Lien avec le projet

Jenkins construit Angular et Spring Boot et lance l’analyse SonarQube du backend. Les conteneurs applicatifs et MySQL restent sous Docker. Compose définit Prometheus et Grafana. Prometheus interroge http://backend-app:8080/actuator/prometheus sur le réseau Docker. Depuis Windows, vérifier http://localhost:8081/actuator/health.

Minikube convient aux exercices locaux et aux tests rapides. Pour valider la tolérance aux pannes, choisir plusieurs nœuds sur des machines distinctes avec un plan de contrôle redondant. Un nœud unique concentre tous les rôles et sa perte interrompt le cluster.
