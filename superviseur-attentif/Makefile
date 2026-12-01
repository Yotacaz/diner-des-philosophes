.PHONY: deploy

PROJECT_ROOT := $(abspath ..)
DOCKERFILE := $(PROJECT_ROOT)/infra/Dockerfile
IMAGE := supervisor-service-attentif:1.0

deploy:
	minikube image build --file "$(DOCKERFILE)" --build-opt=opt=build-arg:MODULE=superviseur-attentif/supervisor-service --tag $(IMAGE) "$(PROJECT_ROOT)"
	kubectl apply -f k8s/
	kubectl rollout restart deployment/supervisor-attentif
	kubectl rollout status deployment/supervisor-attentif --timeout=180s
