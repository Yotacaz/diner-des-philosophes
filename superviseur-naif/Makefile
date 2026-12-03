.PHONY: deploy

PROJECT_ROOT := $(abspath ..)
DOCKERFILE := infra/Dockerfile
IMAGE := supervisor-service:2.0

deploy:
	minikube image build --file "$(DOCKERFILE)" --build-opt=opt=build-arg:MODULE=superviseur-naif/supervisor-service --build-opt=opt=build-arg:JAR_PATTERN=*-exec.jar --tag $(IMAGE) "$(PROJECT_ROOT)"
	kubectl apply -f k8s/
# 	kubectl apply -f "$(PROJECT_ROOT)/infra/k8s"
	kubectl rollout restart deployment/supervisor
	kubectl rollout status deployment/supervisor --timeout=180s
# kubectl rollout status statefulset/philosopher --timeout=180s
# kubectl rollout restart statefulset/philosopher