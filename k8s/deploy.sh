#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
export PATH="$HOME/.local/bin:$PATH"
k() { kubectl --context=minikube -n gestion "$@"; }
kubectl --context=minikube create namespace gestion --dry-run=client -o yaml | kubectl --context=minikube apply -f -
if [[ -z "$(k get secret mysql-auth --ignore-not-found -o name)" ]]; then
  [[ -z "$(k get pvc mysql-data --ignore-not-found -o name)" ]] || { echo 'Restaurer le secret mysql-auth du volume existant.'; exit 1; }
  printf 'password=%s\nroot-password=%s\n' "$(openssl rand -hex 24)" "$(openssl rand -hex 24)" |
    k create secret generic mysql-auth --from-env-file=/dev/stdin
fi
k apply -f pvc.yaml -f service.yaml -f bd.yaml
docker image inspect azmi12/backend-app:latest >/dev/null
minikube -p minikube image load azmi12/backend-app:latest --daemon --overwrite
k rollout status deploy/mysql --timeout=240s
k apply -f deploy.yaml
k rollout status deploy/backend --timeout=180s
k get deploy,pods,svc,pvc
kubectl --context=minikube get pv
