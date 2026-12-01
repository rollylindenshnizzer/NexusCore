package io.github.rollylindenshnizzer.nexuscore.internal.integration;

public final class NexusIntegrationImplementations {
    private static NexusFancyTabSectionsImplementation fancyTabSections;

    private NexusIntegrationImplementations() {
    }

    public static NexusFancyTabSectionsImplementation fancyTabSections() {
        return fancyTabSections;
    }

    public static void setFancyTabSections(NexusFancyTabSectionsImplementation implementation) {
        fancyTabSections = implementation;
    }
}
