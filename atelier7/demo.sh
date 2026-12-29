#!/usr/bin/env bash
set -euo pipefail
export PATH="$HOME/.local/bin:$PATH"
k() { kubectl --context=minikube -n default "$@"; }
set -x
docker --version
kubectl version --context=minikube
minikube status
k get nodes -o wide
k cluster-info
kubectl --context=minikube -n kube-system get pods -o wide
k describe node minikube
minikube ssh -- 'hostname; systemctl is-active kubelet; sudo crictl ps'
k run test-pod --image=nginx --restart=Never
trap 'k delete pod test-pod --ignore-not-found --timeout=60s' EXIT
k wait --for=condition=Ready pod/test-pod --timeout=180s || { k describe pod test-pod; exit 1; }
k get pods -o wide
k describe pod test-pod
k exec test-pod -- curl -fsS -o /dev/null -w 'nginx HTTP %{http_code}\n' http://localhost/
k delete pod test-pod
trap - EXIT
k get pods
