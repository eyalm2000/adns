package com.eyalm.adns.data.nextdns.resources

import com.google.gson.JsonParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class NextDnsResourceSortingTest {
    private val blocklists = listOf(
        NextDnsResourceItem(
            id = "z-list",
            name = "Zulu",
            entries = null,
            updatedOn = null,
            sourceIndex = 0,
        ),
        NextDnsResourceItem(
            id = "a-list",
            name = "Alpha",
            entries = 10,
            updatedOn = "2026-01-01T00:00:00Z",
            sourceIndex = 1,
        ),
        NextDnsResourceItem(
            id = "b-list",
            name = "Beta",
            entries = 30,
            updatedOn = "2026-02-01T00:00:00Z",
            sourceIndex = 2,
        ),
    )

    @Test
    fun `popularity preserves server order`() {
        assertEquals(
            listOf("z-list", "a-list", "b-list"),
            orderResourceItems(blocklists, "blocklists").map { it.id },
        )
    }

    @Test
    fun `entry and recent sorts keep missing metadata last`() {
        assertEquals(
            listOf("b-list", "a-list", "z-list"),
            orderResourceItems(
                blocklists,
                "blocklists",
                BlocklistSort.Entries,
            ).map { it.id },
        )
        assertEquals(
            listOf("b-list", "a-list", "z-list"),
            orderResourceItems(
                blocklists,
                "blocklists",
                BlocklistSort.Recent,
            ).map { it.id },
        )
    }

    @Test
    fun `server metadata is retained for blocklists`() {
        val blocklist = mapServerResourceItems(
            "blocklists",
            JsonParser.parseString(
                """[{"id":"sample","name":"Sample","website":"https://example.com","description":"Description","entries":42,"updatedOn":"2026-01-01T00:00:00Z"}]"""
            ).asJsonArray,
        ).single()
        assertEquals("https://example.com", blocklist.website)
        assertEquals("Description", blocklist.description)
        assertEquals(42, blocklist.entries)
        assertEquals("2026-01-01T00:00:00Z", blocklist.updatedOn)
        assertEquals(0, blocklist.sourceIndex)
    }

    @Test
    fun `resource filtering combines search with enabled-only state`() {
        val items = listOf(
            NextDnsResourceItem("alpha", "Alpha list", description = "Tracking"),
            NextDnsResourceItem("beta", "Beta list", description = "Security"),
            NextDnsResourceItem("gamma", "Gamma list", description = "Tracking"),
        )

        assertEquals(
            listOf("alpha"),
            filterResourceItems(
                items = items,
                query = "tracking",
                enabledOnly = true,
                memberships = mapOf(
                    "alpha" to ResourceMembership("alpha", active = true),
                    "beta" to ResourceMembership("beta", active = false),
                ),
            ).map { it.id },
        )
        assertEquals(
            listOf("beta"),
            filterResourceItems(
                items = items,
                query = "beta",
                enabledOnly = false,
                memberships = emptyMap(),
            ).map { it.id },
        )
    }
}
