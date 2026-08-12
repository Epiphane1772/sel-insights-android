package io.selconsulting.selinsights

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NavigationPolicyTest {
    @Test fun productionRoutesStayInsideApp() {
        assertTrue(NavigationPolicy.isInternal("https://selinsights.selconsulting.io/dashboard"))
        assertTrue(NavigationPolicy.isInternal("https://selinsights.selconsulting.io/sites/new"))
    }

    @Test fun lookalikeAndInsecureHostsAreRejected() {
        assertFalse(NavigationPolicy.isInternal("https://selinsights.selconsulting.io.attacker.test/login"))
        assertFalse(NavigationPolicy.isInternal("http://selinsights.selconsulting.io/login"))
    }

    @Test fun onlySafeExternalSchemesAreAllowed() {
        assertTrue(NavigationPolicy.mayOpenExternally("https://checkout.stripe.com/example"))
        assertTrue(NavigationPolicy.mayOpenExternally("mailto:support@selconsulting.io"))
        assertFalse(NavigationPolicy.mayOpenExternally("javascript:alert(1)"))
    }

    @Test fun destinationRoutesMatchProduction() {
        assertEquals("https://selinsights.selconsulting.io/dashboard", AppDestination.Dashboard.url)
        assertEquals("https://selinsights.selconsulting.io/account", AppDestination.Account.url)
    }
}
