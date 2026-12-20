package ru.playwright.forge.listener;

public interface FailureArtifactProvider {

    default FailureArtifacts collectFailureArtifacts() {
        return FailureArtifacts.empty();
    }
}
