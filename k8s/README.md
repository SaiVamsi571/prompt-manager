# Kubernetes Deployment Guide

This guide explains how to spin up the 2-node Kubernetes cluster using Minikube and deploy the Prompt Manager application.

## 1. Start the Kubernetes Cluster

Since you have Docker Desktop and Minikube installed, you can create a 2-node cluster using the following command:

```bash
minikube start --nodes 2 --driver=docker
```

Enable the metrics server addon. This is required for the Horizontal Pod Autoscaler (HPA) to work properly for the frontend:
```bash
minikube addons enable metrics-server
```

## 2. Deploy the Application

We have separated the application into `frontend` and `backend` namespaces. Run the following commands to apply all the manifests:

```bash
# 1. Create Namespaces
kubectl apply -f k8s/namespaces.yaml

# 2. Apply Backend ConfigMaps and Secrets
kubectl apply -f k8s/backend/config-secrets.yaml

# 3. Deploy Database and Messaging (Postgres and RabbitMQ)
kubectl apply -f k8s/backend/postgres.yaml
kubectl apply -f k8s/backend/rabbitmq.yaml

# 4. Deploy Backend Microservices
kubectl apply -f k8s/backend/services.yaml

# 5. Deploy Frontend and HPA
kubectl apply -f k8s/frontend/frontend.yaml
```

## 3. Verify the Deployment

Check the nodes:
```bash
kubectl get nodes
```

Check pods across namespaces:
```bash
kubectl get pods -n backend
kubectl get pods -n frontend
```

Check the HPA status for the frontend:
```bash
kubectl get hpa -n frontend
```

## 4. Accessing the Application

### Frontend (External Access)
The frontend is exposed as a LoadBalancer. To access it via Minikube, run:
```bash
minikube service frontend-service -n frontend
```
This command will provide a URL and open it in your default browser.

### Backend (Internal Access)
Backend services are deployed using `ClusterIP`, making them accessible only within the cluster. The frontend can communicate with backend services via their internal DNS names (e.g., `http://api-gateway.backend.svc.cluster.local:8081` assuming you set up an API Gateway, or directly to individual services like `http://auth-service.backend.svc.cluster.local:8080`).

## 5. Clean up

To avoid any additional compute overhead, you can stop and delete the Minikube cluster:
```bash
minikube stop
minikube delete
```
