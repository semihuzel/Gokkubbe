package com.gokkubbe

import com.gokkubbe.astro.*
import com.gokkubbe.data.Catalog
import org.junit.Assert.*
import org.junit.Test
import java.time.Instant

/** Hesap motorunu, tarihi bilinen gerçek gök olaylarıyla sınar. */
class AstronomyTest {
    private fun jd(iso: String) = Astronomy.julianDate(Instant.parse(iso).toEpochMilli())

    @Test fun `2020 buyuk kavusumunda Jupiter ve Saturn yan yanaydi`() {
        val t = jd("2020-12-21T18:00:00Z")
        val a = Astronomy.planet(Planet.JUPITER, t).direction.angleTo(Astronomy.planet(Planet.SATURN, t).direction)
        assertTrue("ayrıklık $a", a < 0.4)
    }

    @Test fun `2024 Nisan tutulmasinda Ay Gunesin onundeydi`() {
        val t = jd("2024-04-08T18:18:00Z")
        val a = Astronomy.sun(t).direction.angleTo(Astronomy.moon(t).direction)
        assertTrue("ayrıklık $a", a < 1.0)
        assertEquals("Yeni Ay", Astronomy.moonPhase(t).name)
    }

    @Test fun `2025 Eylul ay tutulmasinda dolunay vardi`() =
        assertEquals("Dolunay", Astronomy.moonPhase(jd("2025-09-07T18:12:00Z")).name)

    @Test fun `ekinoksta Gunes gok ekvatorundadir`() =
        assertEquals(0.0, Astronomy.altitude(Astronomy.sun(jd("2024-03-20T03:06:00Z")).direction), 0.25)

    @Test fun `2003te Mars rekor yakinliktaydi`() =
        assertEquals(0.3727, Astronomy.planet(Planet.MARS, jd("2003-08-27T10:00:00Z")).distanceAu, 0.002)

    @Test fun `Kutup Yildizi Bartinda hep kuzeyde ve enlem kadar yuksektedir`() {
        val polaris = Catalog.stars.first { it.id == "Polaris" }
        for (h in 0..23) {
            val lst = Astronomy.siderealTime(jd("2026-12-31T00:00:00Z") + h / 24.0, 32.34)
            val v = Astronomy.toHorizon(polaris.fixedDirection!!, lst, 41.63)
            assertEquals(41.63, Astronomy.altitude(v), 1.0)
        }
    }

    @Test fun `katalog tutarli`() {
        assertEquals(Catalog.stars.size, Catalog.stars.map { it.id }.toSet().size)
        Catalog.constellations.forEach { c ->
            c.lines.forEach { line ->
                line.zipWithNext { a, b ->
                    val d = Catalog.star(a).fixedDirection!!.angleTo(Catalog.star(b).fixedDirection!!)
                    assertTrue("${c.name}: $a-$b $d derece", d in 0.05..27.0)
                }
            }
        }
    }
}
