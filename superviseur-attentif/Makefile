.PHONY: deploy

MAKEFILE_DIR := $(abspath $(dir $(lastword $(MAKEFILE_LIST))))
PROJECT_ROOT := $(abspath $(MAKEFILE_DIR)/..)
DOCKERFILE := $(PROJECT_ROOT)/infra/Dockerfile
K8S_DIR := $(MAKEFILE_DIR)/k8s
SUPERVISOR_IMAGE := supervisor-service-attentif:1.0
PHILOSOPHER_IMAGE := philosopher-service-attentif:1.0

deploy:
	minikube image build --file "$(DOCKERFILE)" --build-opt=opt=build-arg:MODULE=superviseur-attentif/supervisor-service --tag $(SUPERVISOR_IMAGE) "$(PROJECT_ROOT)"
	minikube image build --file "$(DOCKERFILE)" --build-opt=opt=build-arg:MODULE=superviseur-attentif/philosopher-service --tag $(PHILOSOPHER_IMAGE) "$(PROJECT_ROOT)"
	minikube image load $(SUPERVISOR_IMAGE)
	minikube image load $(PHILOSOPHER_IMAGE)
	kubectl apply -f "$(K8S_DIR)"
	kubectl rollout restart deployment/supervisor-attentif
	kubectl rollout status deployment/supervisor-attentif --timeout=180s
	kubectl rollout restart statefulset/philosopher-attentif
	kubectl rollout status statefulset/philosopher-attentif --timeout=180s
