.PHONY: deploy

PROJECT_ROOT := $(abspath ..)
DOCKERFILE := $(PROJECT_ROOT)/infra/Dockerfile

deploy:
	minikube image build --file "$(DOCKERFILE)" --build-opt=build-arg=MODULE=philosophes-gates/philosopher-service --tag philosopher-service:1.0 "$(PROJECT_ROOT)"
	minikube image build --file "$(DOCKERFILE)" --build-opt=build-arg=MODULE=monitor-service --tag monitor-service:1.0 "$(PROJECT_ROOT)"

	kubectl apply -f ../infra/k8s/kafka-de.yaml
	kubectl rollout status statefulset/broker --timeout=180s
	kubectl apply -f ../infra/k8s/monitor-de.yaml
	kubectl apply -f k8s/
	kubectl rollout restart deployment/monitor
	kubectl rollout restart statefulset/philosopher
	kubectl rollout status deployment/monitor --timeout=180s
	kubectl rollout status statefulset/philosopher --timeout=180s