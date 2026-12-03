package me.eren.azbounty.service;

import net.milkbowl.vault.economy.Economy;
import net.milkbowl.vault.economy.EconomyResponse;
import net.milkbowl.vault.economy.EconomyResponse.ResponseType;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EconomySupportTest {

    private static Economy fakeEconomy(ResponseType depositType) {
        return (Economy) Proxy.newProxyInstance(Economy.class.getClassLoader(),
                new Class<?>[]{Economy.class}, (proxy, method, args) -> switch (method.getName()) {
                    case "isEnabled" -> true;
                    case "getName" -> "Fake";
                    case "hasBankSupport" -> false;
                    case "fractionalDigits" -> -1;
                    case "format" -> args == null ? "" : "$" + args[0];
                    case "currencyNameSingular" -> "dollar";
                    case "currencyNamePlural" -> "dollars";
                    case "hasAccount" -> true;
                    case "has" -> true;
                    case "getBalance" -> 12.5;
                    case "depositPlayer" -> new EconomyResponse(0.0, 12.5, depositType,
                            depositType == ResponseType.SUCCESS ? null : "fake failure");
                    case "withdrawPlayer" -> new EconomyResponse(0.0, 12.5, ResponseType.SUCCESS, null);
                    default -> {
                        Class<?> rt = method.getReturnType();
                        if (rt == boolean.class) yield true;
                        if (rt == double.class) yield 0.0;
                        if (rt == int.class) yield 0;
                        if (rt == String.class) yield "";
                        yield null;
                    }
                });
    }

    @Test
    void payToDepositsAndReportsSuccess() {
        EconomySupport es = new EconomySupport(fakeEconomy(ResponseType.SUCCESS));
        assertTrue(es.isAvailable());
        assertEquals("Fake", es.name());
        assertEquals(12.5, es.balance(null));
        assertTrue(es.has(null, 1.0));
        assertTrue(es.payTo(null, 3.0));
    }

    @Test
    void failedDepositReturnsFalse() {
        EconomySupport es = new EconomySupport(fakeEconomy(ResponseType.FAILURE));
        assertTrue(es.isAvailable());
        assertFalse(es.payTo(null, 3.0));
    }

    @Test
    void nullEconomyIsUnavailable() {
        EconomySupport es = new EconomySupport(null);
        assertFalse(es.isAvailable());
        assertEquals(0.0, es.balance(null));
        assertFalse(es.has(null, 1.0));
        assertFalse(es.payTo(null, 1.0));
    }
}
