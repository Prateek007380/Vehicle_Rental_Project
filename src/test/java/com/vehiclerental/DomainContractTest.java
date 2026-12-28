package com.vehiclerental;

import org.junit.jupiter.api.Test;

final class DomainContractTest {
    @Test void domainContracts() {
        DomainContractChecks.runAll();
    }
}
