package com.example

import com.example.model.FacilityProfile
import com.example.model.GymMember
import com.example.model.GymSettings
import com.example.model.MembershipStatus
import com.example.model.MembershipTier
import com.example.model.StaffAccessRole
import com.example.model.StaffAccountStatus
import com.example.model.computeNextAutoMemberId
import com.example.model.computeNextSequentialMemberCode
import com.example.model.parseMajorCurrencyToCents
import com.example.ui.ApexViewModel
import com.example.ui.PlanFilter
import com.example.ui.RosterFilter
import com.example.ui.RosterSortOrder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun testCurrencyParsingToCents() {
        assertEquals(9900L, parseMajorCurrencyToCents("99"))
        assertEquals(125000L, parseMajorCurrencyToCents("1,250"))
        assertEquals(125050L, parseMajorCurrencyToCents("1,250.50"))
        assertEquals(0L, parseMajorCurrencyToCents("0"))
        assertNull(parseMajorCurrencyToCents(""))
        assertNull(parseMajorCurrencyToCents("-50"))
        assertNull(parseMajorCurrencyToCents("abc"))
    }

    @Test
    fun testNextSequentialMemberCodeCalculation() {
        val settings = GymSettings(
            startingMemberId = 1728L,
            nextMemberId = 1728L,
            memberIdPrefix = "EKTA"
        )
        // With no members
        val nextEmpty = computeNextSequentialMemberCode(settings, emptyList())
        assertEquals("EKTA1728", nextEmpty)

        // With existing member 1728
        val members = listOf(
            GymMember(id = "m1", memberCode = "EKTA1728", fullName = "Rahul Sharma")
        )
        val nextOne = computeNextSequentialMemberCode(settings, members)
        assertEquals("EKTA1729", nextOne)
    }

    @Test
    fun testNextAutoMemberIdFallback() {
        assertEquals("1728", computeNextAutoMemberId(emptyList()))
        val members = listOf(
            GymMember(id = "m1", memberCode = "1728"),
            GymMember(id = "m2", memberCode = "1730")
        )
        assertEquals("1731", computeNextAutoMemberId(members))
    }

    @Test
    fun testFacilityProfileAccessPermittedGate() {
        // Root Admin approved
        val adminApproved = FacilityProfile(
            userId = "admin_uid",
            activeRole = StaffAccessRole.ADMIN.name,
            status = StaffAccountStatus.APPROVED.name,
            isApproved = true
        )
        assertTrue(adminApproved.isAccessPermitted)

        // Staff Pending
        val staffPending = FacilityProfile(
            userId = "staff_uid",
            activeRole = StaffAccessRole.STAFF.name,
            status = StaffAccountStatus.PENDING.name,
            isApproved = false
        )
        assertFalse(staffPending.isAccessPermitted)

        // Staff Suspended
        val staffSuspended = FacilityProfile(
            userId = "staff_uid",
            activeRole = StaffAccessRole.STAFF.name,
            status = StaffAccountStatus.SUSPENDED.name,
            isApproved = true
        )
        assertFalse(staffSuspended.isAccessPermitted)

        // Staff Revoked
        val staffRevoked = FacilityProfile(
            userId = "staff_uid",
            activeRole = StaffAccessRole.STAFF.name,
            status = StaffAccountStatus.REVOKED.name,
            isApproved = false
        )
        assertFalse(staffRevoked.isAccessPermitted)

        // Staff Approved
        val staffApproved = FacilityProfile(
            userId = "staff_uid",
            activeRole = StaffAccessRole.STAFF.name,
            status = StaffAccountStatus.APPROVED.name,
            isApproved = true
        )
        assertTrue(staffApproved.isAccessPermitted)
    }

    @Test
    fun testStaffRolesAndStatusesParsing() {
        assertEquals(StaffAccessRole.ADMIN, StaffAccessRole.fromRaw("ADMIN"))
        assertEquals(StaffAccessRole.TRAINER, StaffAccessRole.fromRaw("TRAINER"))
        assertEquals(StaffAccessRole.STAFF, StaffAccessRole.fromRaw("STAFF"))
        assertEquals(StaffAccessRole.STAFF, StaffAccessRole.fromRaw("invalid_role"))

        assertEquals(StaffAccountStatus.APPROVED, StaffAccountStatus.fromRaw("APPROVED"))
        assertEquals(StaffAccountStatus.PENDING, StaffAccountStatus.fromRaw("PENDING"))
        assertEquals(StaffAccountStatus.SUSPENDED, StaffAccountStatus.fromRaw("SUSPENDED"))
        assertEquals(StaffAccountStatus.REVOKED, StaffAccountStatus.fromRaw("REVOKED"))
        assertEquals(StaffAccountStatus.PENDING, StaffAccountStatus.fromRaw("unknown_status"))
    }

    @Test
    fun testDashboardActiveAndExpiredCounts() {
        val members = listOf(
            GymMember(id = "1", fullName = "Active 1", status = MembershipStatus.ACTIVE.name, accessEnabled = true),
            GymMember(id = "2", fullName = "Active 2", status = MembershipStatus.ACTIVE.name, accessEnabled = true),
            GymMember(id = "3", fullName = "Expiring", status = MembershipStatus.EXPIRING.name, accessEnabled = true),
            GymMember(id = "4", fullName = "Expired 1", status = MembershipStatus.EXPIRED.name, accessEnabled = true),
            GymMember(id = "5", fullName = "Expired 2", status = MembershipStatus.EXPIRED.name, accessEnabled = false)
        )

        val totalActive = members.count { it.statusEnum == MembershipStatus.ACTIVE }
        val totalExpired = members.count { it.statusEnum == MembershipStatus.EXPIRED }

        assertEquals(2, totalActive)
        assertEquals(2, totalExpired)
    }

    @Test
    fun testMemberFilterAndSearch() {
        val members = listOf(
            GymMember(id = "1", memberCode = "1001", fullName = "Amit Kumar", phone = "9876543210", status = MembershipStatus.ACTIVE.name, tier = MembershipTier.BLACK_CARD.name),
            GymMember(id = "2", memberCode = "1002", fullName = "Pooja Sharma", phone = "9123456789", status = MembershipStatus.EXPIRED.name, tier = MembershipTier.FOUNDATION.name),
            GymMember(id = "3", memberCode = "1003", fullName = "Rohan Verma", phone = "9988776655", status = MembershipStatus.EXPIRING.name, tier = MembershipTier.PERFORMANCE.name),
            GymMember(id = "4", memberCode = "1004", fullName = "Suresh Patel", phone = "9000011111", status = MembershipStatus.ACTIVE.name, accessEnabled = false, tier = MembershipTier.FOUNDATION.name)
        )

        // Filter ACTIVE
        val activeOnly = ApexViewModel.filterMembers(members, "", RosterFilter.ACTIVE)
        assertEquals(1, activeOnly.size)
        assertEquals("Amit Kumar", activeOnly.first().fullName)

        // Filter EXPIRED
        val expiredOnly = ApexViewModel.filterMembers(members, "", RosterFilter.EXPIRED)
        assertEquals(1, expiredOnly.size)
        assertEquals("Pooja Sharma", expiredOnly.first().fullName)

        // Filter BLOCKED
        val blockedOnly = ApexViewModel.filterMembers(members, "", RosterFilter.BLOCKED)
        assertEquals(1, blockedOnly.size)
        assertEquals("Suresh Patel", blockedOnly.first().fullName)

        // Search by name
        val searchByName = ApexViewModel.filterMembers(members, "Pooja", RosterFilter.ALL)
        assertEquals(1, searchByName.size)
        assertEquals("Pooja Sharma", searchByName.first().fullName)

        // Search by phone
        val searchByPhone = ApexViewModel.filterMembers(members, "998877", RosterFilter.ALL)
        assertEquals(1, searchByPhone.size)
        assertEquals("Rohan Verma", searchByPhone.first().fullName)

        // Search by member ID only
        val searchByIdOnly = ApexViewModel.filterMembers(members, "1001", RosterFilter.ALL, memberIdOnly = true)
        assertEquals(1, searchByIdOnly.size)
        assertEquals("Amit Kumar", searchByIdOnly.first().fullName)

        // Plan filter
        val blackCardOnly = ApexViewModel.filterMembers(members, "", RosterFilter.ALL, planFilter = PlanFilter.BLACK_CARD)
        assertEquals(1, blackCardOnly.size)
        assertEquals("Amit Kumar", blackCardOnly.first().fullName)

        // Sorting by name A-Z
        val sortedAz = ApexViewModel.filterMembers(members, "", RosterFilter.ALL, sortOrder = RosterSortOrder.NAME_AZ)
        assertEquals("Amit Kumar", sortedAz[0].fullName)
        assertEquals("Pooja Sharma", sortedAz[1].fullName)
        assertEquals("Rohan Verma", sortedAz[2].fullName)
        assertEquals("Suresh Patel", sortedAz[3].fullName)
    }

    @Test
    fun testPhotoDataUriParsingAndSizeLimits() {
        val testBytes = byteArrayOf(1, 2, 3, 4, 5, 6, 7, 8)
        val base64 = java.util.Base64.getEncoder().encodeToString(testBytes)
        val dataUri = "data:image/jpeg;base64,$base64"

        // Verify data URI starts with prefix
        assertTrue(dataUri.startsWith("data:"))

        // Verify base64 extraction and decoding
        val extractedB64 = dataUri.substringAfter("base64,")
        val decoded = java.util.Base64.getDecoder().decode(extractedB64)
        assertEquals(testBytes.size, decoded.size)
        assertEquals(1.toByte(), decoded[0])

        // Verify that compact data URIs (< 30,000 characters) comfortably respect Firestore's 120,000 limit
        assertTrue(dataUri.length < 120000)
    }

    @Test
    fun testDuesTrackingAndEffectiveDays() {
        val activeMember = GymMember(
            id = "m_active",
            fullName = "Active Member",
            monthlyFeeCents = 4900L,
            daysRemaining = 25L,
            status = MembershipStatus.ACTIVE.name
        )
        assertEquals(0L, activeMember.dueAmountCents)
        assertEquals(0L, activeMember.upcomingDueCents)
        assertEquals(MembershipStatus.ACTIVE, activeMember.statusEnum)

        val expiringMember = GymMember(
            id = "m_expiring",
            fullName = "Expiring Member",
            monthlyFeeCents = 4900L,
            daysRemaining = 4L,
            status = MembershipStatus.EXPIRING.name
        )
        assertEquals(0L, expiringMember.dueAmountCents)
        assertEquals(4900L, expiringMember.upcomingDueCents)
        assertEquals(MembershipStatus.EXPIRING, expiringMember.statusEnum)

        val expiredMember = GymMember(
            id = "m_expired",
            fullName = "Expired Member",
            monthlyFeeCents = 6500L,
            daysRemaining = -3L,
            status = MembershipStatus.EXPIRED.name
        )
        assertEquals(6500L, expiredMember.dueAmountCents)
        assertEquals(MembershipStatus.EXPIRED, expiredMember.statusEnum)

        // Member whose status was stored as ACTIVE in DB but days have lapsed to negative
        val lapsedMember = GymMember(
            id = "m_lapsed",
            fullName = "Lapsed Member",
            monthlyFeeCents = 5500L,
            daysRemaining = -5L,
            status = MembershipStatus.ACTIVE.name
        )
        assertEquals(5500L, lapsedMember.dueAmountCents)
        assertEquals(MembershipStatus.EXPIRED, lapsedMember.statusEnum)
    }

    @Test
    fun testExistingMemberRegistrationFieldsAndDues() {
        val existingMember = GymMember(
            id = "legacy_01",
            memberCode = "EKTA-042",
            fullName = "Vikram Singh",
            phone = "+91 9876543210",
            address = "Sector 47, Chandigarh",
            gender = "Male",
            joiningDateFormatted = "15 Jan 2022",
            startDateStr = "01 Jan 2024",
            expiryDateStr = "31 Dec 2025",
            amountPaidCents = 300000L,
            pendingDueCents = 150000L,
            isExistingMember = true,
            monthlyFeeCents = 450000L
        )

        assertTrue(existingMember.isExistingMember)
        assertEquals("EKTA-042", existingMember.memberCode)
        assertEquals("Sector 47, Chandigarh", existingMember.address)
        assertEquals("15 Jan 2022", existingMember.joiningDateFormatted)
        assertEquals("01 Jan 2024", existingMember.startDateFormatted)
        assertEquals("31 Dec 2025", existingMember.expiryDateFormatted)
        assertEquals(150000L, existingMember.dueAmountCents)
        assertEquals(300000L, existingMember.amountPaidCents)
    }

    @Test
    fun testExistingMemberPastExpiryDateResolution() {
        val expiredLegacyMember = GymMember(
            id = "legacy_expired",
            memberCode = "105",
            fullName = "Anil Kapoor",
            phone = "+91 9811122233",
            joiningDateFormatted = "10 Mar 2020",
            startDateStr = "01 Jan 2023",
            expiryDateStr = "01 Apr 2023", // past date
            amountPaidCents = 100000L,
            pendingDueCents = 200000L,
            isExistingMember = true
        )

        assertTrue(expiredLegacyMember.effectiveDaysRemaining < 0L)
        assertEquals(MembershipStatus.EXPIRED, expiredLegacyMember.statusEnum)
        assertEquals(200000L, expiredLegacyMember.dueAmountCents)
    }

    @Test
    fun testOnHoldMembershipStatus() {
        val onHoldMember = GymMember(
            id = "legacy_on_hold",
            memberCode = "108",
            fullName = "Deepak Joshi",
            status = MembershipStatus.ON_HOLD.name,
            pendingDueCents = 50000L,
            accessEnabled = false
        )

        assertEquals(MembershipStatus.ON_HOLD, onHoldMember.statusEnum)
        assertEquals(50000L, onHoldMember.dueAmountCents)
        assertFalse(onHoldMember.accessEnabled)
    }

    @Test
    fun testOneTimeRegistrationFeeCalculations() {
        val gymSettings = GymSettings(oneTimeRegistrationFeeCents = 20000L) // ₹200
        assertEquals(20000L, gymSettings.oneTimeRegistrationFeeCents)

        // New member with ₹200 reg fee and ₹1,000 monthly fee
        val planFeeCents = 100000L // ₹1,000
        val regFeeCents = gymSettings.oneTimeRegistrationFeeCents // ₹200
        val totalPayableCents = regFeeCents + planFeeCents // ₹1,200

        // Partial payment: pays ₹700
        val amountPaidCents = 70000L
        val remainingBalanceCents = totalPayableCents - amountPaidCents // ₹500
        assertEquals(120000L, totalPayableCents)
        assertEquals(50000L, remainingBalanceCents)

        val newMember = GymMember(
            id = "new_01",
            memberCode = "EKTA1001",
            fullName = "Rohit Verma",
            registrationFeeCents = regFeeCents,
            registrationFeePaidCents = 20000L,
            registrationFeeStatus = "PAID",
            membershipFeeCents = planFeeCents,
            totalAmountPayableCents = totalPayableCents,
            totalAmountPaidCents = amountPaidCents,
            remainingBalanceCents = remainingBalanceCents,
            isExistingMember = false
        )

        assertTrue(newMember.isRegistrationFeeApplicable)
        assertEquals(20000L, newMember.registrationFeeCents)
        assertEquals("PAID", newMember.registrationFeeStatus)
        assertEquals(0L, newMember.registrationFeeRemainingCents)
        assertEquals(50000L, newMember.remainingBalanceCents)

        // Existing member is EXEMPT
        val existingMember = GymMember(
            id = "legacy_02",
            memberCode = "EKTA-001",
            fullName = "Sanjay Patel",
            registrationFeeCents = 0L,
            registrationFeeStatus = "EXEMPT",
            isExistingMember = true
        )
        assertFalse(existingMember.isRegistrationFeeApplicable)
        assertEquals("EXEMPT", existingMember.registrationFeeStatus)
        assertEquals(0L, existingMember.registrationFeeCents)
    }

    @Test
    fun testAiMembershipRenewalAgentCandidatesAndDeduplication() {
        val gymSettings = GymSettings(gymName = "EKTA 47 GYM", contactPhone = "+91 9876543210")
        val notificationSettings = com.example.model.NotificationSettings(
            whatsappEnabled = true,
            expiry7Days = true,
            expiry3Days = true,
            expiry1Day = true,
            expiry0Days = true,
            expiryPost3Days = true,
            aiPersonalizationEnabled = true
        )

        val candidate7d = GymMember(
            id = "m_7d",
            memberCode = "101",
            fullName = "Kavita Rao",
            phone = "+91 9999911111",
            daysRemaining = 6L,
            monthlyFeeCents = 150000L,
            status = MembershipStatus.EXPIRING.name,
            whatsappReminderConsent = true
        )

        val candidate1d = GymMember(
            id = "m_1d",
            memberCode = "102",
            fullName = "Manish Tiwari",
            phone = "+91 9999922222",
            daysRemaining = 1L,
            monthlyFeeCents = 120000L,
            status = MembershipStatus.EXPIRING.name,
            whatsappReminderConsent = true
        )

        val candidateExpired = GymMember(
            id = "m_exp",
            memberCode = "103",
            fullName = "Sunil Mehta",
            phone = "+91 9999933333",
            daysRemaining = -2L,
            monthlyFeeCents = 100000L,
            status = MembershipStatus.EXPIRED.name,
            whatsappReminderConsent = true
        )

        val members = listOf(candidate7d, candidate1d, candidateExpired)
        val candidates = com.example.model.evaluateReminderCandidates(members, gymSettings, notificationSettings)

        assertEquals(3, candidates.size)
        val stages = candidates.map { it.stage }
        assertTrue(stages.contains(com.example.model.ReminderStage.EXPIRY_7_DAYS))
        assertTrue(stages.contains(com.example.model.ReminderStage.EXPIRY_1_DAY))
        assertTrue(stages.contains(com.example.model.ReminderStage.EXPIRY_POST_3_DAYS))

        // Check personalized AI message generation
        val kavitaCandidate = candidates.first { it.member.id == "m_7d" }
        assertTrue(kavitaCandidate.messageText.contains("Kavita"))
        assertTrue(kavitaCandidate.messageText.contains("EKTA 47 GYM"))

        // Check deduplication: if lastReminderStage is already set for candidate1d's current stageEventKey
        val alreadySentEventKey = candidate1d.let {
            "${com.example.model.ReminderStage.EXPIRY_1_DAY.key}_${it.expiryDateFormatted}"
        }
        val candidate1dAlreadySent = candidate1d.copy(lastReminderStage = alreadySentEventKey)
        val candidatesAfterSend = com.example.model.evaluateReminderCandidates(
            listOf(candidate7d, candidate1dAlreadySent, candidateExpired),
            gymSettings,
            notificationSettings
        )
        // candidate1d should be skipped because reminder for this stage was already sent
        assertEquals(2, candidatesAfterSend.size)
        assertFalse(candidatesAfterSend.any { it.member.id == "m_1d" })
    }
}

