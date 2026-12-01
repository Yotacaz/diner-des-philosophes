package fr.jee.supervisor_attentif.api;

public record TakeBothForksRequest(int philosopherId, int firstForkId, int secondForkId) {
}
