package xyz.cocuylabs.nonno.apps

import xyz.cocuylabs.nonno.family.ApprovalCodes
import xyz.cocuylabs.nonno.family.PairingPayload
import xyz.cocuylabs.nonno.family.PairingRecord
import xyz.cocuylabs.nonno.family.PairingStore
import xyz.cocuylabs.nonno.family.PhoneRole
import xyz.cocuylabs.nonno.help.PinStore
import java.util.Locale
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class InstallOriginTest {
    @Test
    fun playAndSideloadStayDistinct() {
        assertEquals(InstallOrigin.PLAY_STORE, classifyInstall(PLAY_STORE_PACKAGE, PackageSourceKind.STORE))
        assertEquals(InstallOrigin.PLAY_STORE, classifyInstall(PLAY_STORE_PACKAGE, PackageSourceKind.UNKNOWN_API))
        assertEquals(
            InstallOrigin.DOWNLOADED_FILE,
            classifyInstall("com.android.chrome", PackageSourceKind.DOWNLOADED_FILE),
        )
        assertEquals(InstallOrigin.LOCAL_FILE, classifyInstall(null, PackageSourceKind.LOCAL_FILE))
        assertEquals(InstallOrigin.OTHER_APP, classifyInstall("com.facebook.katana", PackageSourceKind.UNSPECIFIED))
        assertEquals(InstallOrigin.UNKNOWN, classifyInstall(null, PackageSourceKind.UNKNOWN_API))
        assertEquals(InstallOrigin.UNKNOWN, classifyInstall("  ", PackageSourceKind.UNSPECIFIED))
    }
}

class AppWatchStateTest {
    @Test
    fun firstReadDoesNotQuarantineWhatIsAlreadyInstalled() {
        val next =
            reconcileApps(
                AppWatchState(),
                installed = setOf("com.android.vending", "xyz.cocuylabs.nonno"),
                selfPackage = "xyz.cocuylabs.nonno",
            )
        assertTrue(next.seeded)
        assertEquals(setOf("com.android.vending"), next.known)
        assertTrue(next.pending.isEmpty())
    }

    @Test
    fun reseedingAfterAnUpdateKeepsTheHelpersDecisions() {
        val old =
            AppWatchState(
                seeded = false,
                known = setOf("com.android.vending"),
                pending = setOf("com.cleaner", "com.gone"),
                approved = setOf("com.whatsapp"),
            )
        val next =
            reconcileApps(
                old,
                installed = setOf("com.android.vending", "com.cleaner", "com.whatsapp", "com.google.android.youtube"),
                selfPackage = "xyz.cocuylabs.nonno",
            )
        assertTrue(next.seeded)
        assertEquals(setOf("com.cleaner"), next.pending)
        assertEquals(setOf("com.whatsapp"), next.approved)
        assertTrue("com.google.android.youtube" in next.known)
    }

    @Test
    fun aLaterInstallWaitsForApprovalIncludingPlay() {
        val seeded = reconcileApps(AppWatchState(), setOf("com.android.dialer"), "xyz.cocuylabs.nonno")
        val next = reconcileApps(seeded, setOf("com.android.dialer", "com.android.vending"), "xyz.cocuylabs.nonno")
        assertEquals(setOf(PLAY_STORE_PACKAGE), next.pending)
        val approved = next.copy(pending = emptySet(), approved = setOf(PLAY_STORE_PACKAGE))
        val again = reconcileApps(approved, setOf("com.android.dialer", PLAY_STORE_PACKAGE), "xyz.cocuylabs.nonno")
        assertTrue(again.pending.isEmpty())
        assertEquals(setOf(PLAY_STORE_PACKAGE), again.approved)
    }

    @Test
    fun uninstallDropsTheAppFromTheQueue() {
        val waiting = AppWatchState(seeded = true, known = setOf("com.cleaner"), pending = setOf("com.cleaner"))
        val next = reconcileApps(waiting, installed = emptySet(), selfPackage = "xyz.cocuylabs.nonno")
        assertTrue(next.pending.isEmpty())
    }

    @Test
    fun aReinstalledAppWaitsForApprovalAgain() {
        val approved = AppWatchState(seeded = true, known = setOf("com.whatsapp"), approved = setOf("com.whatsapp"))
        val removed = reconcileApps(approved, installed = emptySet(), selfPackage = "xyz.cocuylabs.nonno")
        val back = reconcileApps(removed, installed = setOf("com.whatsapp"), selfPackage = "xyz.cocuylabs.nonno")
        assertEquals(setOf("com.whatsapp"), back.pending)
        assertTrue(back.approved.isEmpty())
    }
}

class AttemptGateTest {
    @Test
    fun fifthFailureLocksForOneMinute() {
        var gate = AttemptGate()
        repeat(4) { gate = gate.failed(nowMillis = 0) }
        assertFalse(gate.locked(0))
        gate = gate.failed(nowMillis = 1_000)
        assertTrue(gate.locked(1_000))
        assertFalse(gate.locked(61_000))
        assertEquals(gate, gate.failed(nowMillis = 1_000))
        assertEquals(AttemptGate(), gate.succeeded())
    }

    @Test
    fun eachLockDoublesTheWaitUpToHalfAnHour() {
        var gate = AttemptGate()
        var now = 0L
        val waits =
            (1..8).map {
                repeat(5) { gate = gate.failed(now) }
                val wait = gate.lockedUntilMillis - now
                now = gate.lockedUntilMillis
                wait / 60_000L
            }
        assertEquals(listOf(1L, 2L, 4L, 8L, 16L, 30L, 30L, 30L), waits)
    }
}

class StorageAmountTest {
    @Test
    fun formatsGigabytesAndNeverGoesNegative() {
        assertEquals("1.0", formatStorageAmount(1024L * 1024L * 1024L, Locale.US))
        assertEquals("0.0", formatStorageAmount(-1, Locale.US))
    }

    @Test
    fun underOneGigabyteIsAlmostFull() {
        assertEquals(true, StorageSnapshot(freeBytes = 900L * MEGABYTE, totalBytes = 16L * GIGABYTE).almostFull())
    }

    @Test
    fun underFivePercentIsAlmostFullOnABigPhone() {
        assertEquals(true, StorageSnapshot(freeBytes = 5L * GIGABYTE, totalBytes = 128L * GIGABYTE).almostFull())
        assertEquals(false, StorageSnapshot(freeBytes = 7L * GIGABYTE, totalBytes = 128L * GIGABYTE).almostFull())
    }

    @Test
    fun aSizeAndroidWouldNotGiveNeverWarns() {
        assertEquals(false, StorageSnapshot(freeBytes = 0L, totalBytes = 0L).almostFull())
        assertEquals(false, StorageSnapshot(freeBytes = -1L, totalBytes = 64L * GIGABYTE).almostFull())
    }

    private companion object {
        const val MEGABYTE = 1024L * 1024L
        const val GIGABYTE = 1024L * MEGABYTE
    }
}

class ApprovalAcceptanceTest {
    @Test
    fun pinOrHelperCodeWorksAndTheRecoveryCodeDoesNot() {
        val pin = FakePin(pin = "1234")
        val unpaired = FakePairing(record = null)
        assertTrue(acceptsApproval(pin, unpaired, "1234", nowMillis = 0))
        assertFalse(acceptsApproval(pin, unpaired, "12345678", nowMillis = 0))
        assertEquals(0, pin.recoveryChecks)

        val secret = PairingPayload.newSecret()
        val paired = FakePairing(PairingRecord(PhoneRole.HOME, secret, "+16502530000"))
        val code = ApprovalCodes.code(secret, nowMillis = 0)
        assertTrue(acceptsApproval(FakePin(pin = null), paired, code, nowMillis = 0))
        val wrong = if (code == "111111") "222222" else "111111"
        assertFalse(acceptsApproval(FakePin(pin = null), paired, wrong, nowMillis = 0))
    }
}

private class FakePin(
    private val pin: String?,
) : PinStore {
    var recoveryChecks: Int = 0

    override fun hasPin(): Boolean = pin != null

    override fun verifyPin(pin: String): Boolean = pin == this.pin

    override fun verifyRecovery(code: String): Boolean {
        recoveryChecks += 1
        return false
    }

    override fun save(
        pin: String,
        recoveryCode: String,
    ) = Unit

    override fun newRecoveryCode(): String = "00000000"
}

private class FakePairing(
    private val record: PairingRecord?,
) : PairingStore {
    override fun record(): PairingRecord? = record

    override fun save(record: PairingRecord) = Unit

    override fun clear() = Unit
}

class AllowAppTest {
    @Test
    fun turningAnAppOnRemovesItFromTheQueueAndTurningItOffDoesNotBringItBack() {
        val waiting = AppWatchState(seeded = true, known = setOf("com.game"), pending = setOf("com.game"))
        val allowed = allowApp(waiting, "com.game", allowed = true)
        assertTrue(allowed.pending.isEmpty())
        assertEquals(setOf("com.game"), allowed.approved)
        val hidden = allowApp(allowed, "com.game", allowed = false)
        assertTrue(hidden.pending.isEmpty())
        assertTrue(hidden.approved.isEmpty())
        assertEquals(setOf("com.game"), hidden.known)
    }

    @Test
    fun newAppsSortBeforeAllowedOnes() {
        val apps =
            listOf(
                listed("com.old", "Zebra", allowed = true),
                listed("com.new", "Alpha", allowed = false),
            )
        assertEquals(listOf("com.new", "com.old"), sortListedApps(apps).map { it.packageName })
    }

    private fun listed(
        packageName: String,
        label: String,
        allowed: Boolean,
    ) = ListedApp(
        packageName = packageName,
        label = label,
        origin = InstallOrigin.UNKNOWN,
        installerLabel = null,
        allowed = allowed,
        asksPin = false,
        factory = false,
    )
}

class UnknownSourcePackageTest {
    @Test
    fun picksTheInstalledAppAndSkipsAMissingOne() {
        val installed = setOf("com.facebook.lite", "com.android.documentsui")
        assertEquals("com.facebook.lite", unknownSourcePackage(UnknownSourceApp.FACEBOOK, installed))
        assertEquals("com.android.documentsui", unknownSourcePackage(UnknownSourceApp.FILES, installed))
        assertEquals(null, unknownSourcePackage(UnknownSourceApp.CHROME, installed))
    }
}
