#!/usr/bin/env bash
set -euo pipefail
if (( EUID != 0 )); then echo "Utiliser sudo bash k8s/jenkins-config.sh"; exit 1; fi
k() { runuser -u azmi -- /usr/local/bin/kubectl --context=minikube -n gestion "$@"; }
k apply -f "$(dirname "$0")/jenkins-access.yml"
ca=$(base64 -w0 /home/azmi/.minikube/ca.crt)
server=$(k config view --minify -o jsonpath='{.clusters[0].cluster.server}')
token=$(k create token jenkins-deploy --duration=8h)
runuser -u jenkins -- bash -c 'umask 077; cat > /var/lib/jenkins/gestion.config' <<EOF
apiVersion: v1
kind: Config
clusters:
- name: minikube
  cluster:
    server: $server
    certificate-authority-data: $ca
users:
- name: jenkins-deploy
  user:
    token: $token
contexts:
- name: minikube
  context:
    cluster: minikube
    namespace: gestion
    user: jenkins-deploy
current-context: minikube
EOF
