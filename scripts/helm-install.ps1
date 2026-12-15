param([string]$Env="dev")
helm upgrade --install video-platform deploy/helm/video-platform 
  --values deploy/helm/video-platform/values/$Env.yaml 
  -n video-platform --create-namespace
kubectl get pods -n video-platform -w
