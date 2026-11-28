.PHONY: deploy
deploy:
	minikube image build -t philosopher-service:1.0 ./philosopher-service
	minikube image build -t monitor-service:1.0 ../monitor-service

	kubectl apply -f k8s/
	kubectl rollout restart statefulset/philosopher
	kubectl rollout status statefulset/philosopher