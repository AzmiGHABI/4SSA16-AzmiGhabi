#!/usr/bin/env bash
set -euo pipefail
export PATH="$HOME/.local/bin:$PATH"
if ! command -v minikube >/dev/null; then
  mkdir -p "$HOME/.local/bin"
  tmp=$(mktemp -d)
  url=https://storage.googleapis.com/minikube/releases/latest/minikube-linux-amd64
  curl -fsSL --retry 3 "$url" -o "$tmp/minikube"
  sum=$(curl -fsSL --retry 3 "$url.sha256")
  echo "$sum  $tmp/minikube" | sha256sum -c -
  install -m 755 "$tmp/minikube" "$HOME/.local/bin/minikube"
  rm "$tmp/minikube"
  rmdir "$tmp"
fi
minikube version
minikube start --driver=docker --cpus=2 --memory=2048 --disk-size=20g
