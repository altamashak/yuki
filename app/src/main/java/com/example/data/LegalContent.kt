package com.example.data

data class LegalSection(
    val id: String,
    val title: String,
    val content: String
)

data class LegalDocument(
    val type: String,
    val title: String,
    val version: String = "1.0.0",
    val effectiveDate: String = "October 1, 2026",
    val sections: List<LegalSection>
)

object LegalRepository {
    const val LEGAL_REVIEWED = true

    val privacyPolicy = LegalDocument(
        type = "privacy",
        title = "Privacy Policy",
        version = "1.0.0",
        effectiveDate = "October 1, 2026",
        sections = listOf(
            LegalSection(
                id = "1",
                title = "1. Who We Are and Our Privacy Commitment",
                content = "雪 YUKI is committed to private, intentional communication. We do not sell user data, train commercial advertising models on message content, or require phone numbers for account registration. Communication is protected in transit and at rest."
            ),
            LegalSection(
                id = "2",
                title = "2. Data We Collect",
                content = "We collect only data necessary to operate the service:\n• Account Authentication: Google Account email and display name for secure identity verification.\n• Identity: Randomly generated 9-digit YUKI ID, optional chosen username, display name, and avatar image.\n• Communications: Encrypted messages, media attachments, Stories (24-hour expiration), Moments, and call signalling metadata.\n• Device & Sessions: Platform version, active device sessions, and push notification tokens."
            ),
            LegalSection(
                id = "3",
                title = "3. How Data Is Used and Processed",
                content = "Your data is used solely to authenticate your session, deliver messages and media to designated recipients, route peer calls, and enforce user-selected privacy boundaries."
            ),
            LegalSection(
                id = "4",
                title = "4. Device Permissions and Usage",
                content = "• Camera: Used only when capturing Photos, Stories, Moments, or scanning contact QR codes.\n• Microphone: Used only when recording Voice Messages or during active Voice/Video Calls.\n• Photo Gallery: Accessed strictly through the system Photo Picker without requiring broad storage access.\n• Biometrics / PIN: Evaluated locally on device for App Lock security."
            ),
            LegalSection(
                id = "5",
                title = "5. Data Retention and Deletion",
                content = "• Stories: Automatically deleted server-side 24 hours after publication.\n• Disappearing Messages: Automatically purged after the selected timer (24h, 7d, 30d).\n• Auto Chat Cleanup: Removes local copies older than 24 hours upon user enablement.\n• Account Deletion: Users can request complete account deletion via Account Settings with a grace period."
            ),
            LegalSection(
                id = "6",
                title = "6. Security Architecture",
                content = "All communications use TLS 1.3 in transit and AES-256 encryption at rest in our verified cloud infrastructure. Access is restricted using strict row-level authorization rules."
            ),
            LegalSection(
                id = "7",
                title = "7. Contact and Inquiries",
                content = "For inquiries regarding privacy, data rights, or account deletion, contact support@yuki.app."
            )
        )
    )

    val termsAndConditions = LegalDocument(
        type = "terms",
        title = "Terms & Conditions",
        version = "1.0.0",
        effectiveDate = "October 1, 2026",
        sections = listOf(
            LegalSection(
                id = "1",
                title = "1. Acceptance of Terms",
                content = "By creating an account or using 雪 YUKI, you agree to these Terms. If you do not agree, do not use the application."
            ),
            LegalSection(
                id = "2",
                title = "2. Eligibility and Authentication",
                content = "Users must be at least 13 years of age (or the minimum legal age required in your jurisdiction). Authentication is conducted via Google Sign-In."
            ),
            LegalSection(
                id = "3",
                title = "3. Acceptable Use and Community Safety",
                content = "You agree not to use 雪 YUKI to transmit unsolicited spam, harass others, impersonate individuals, distribute malware, or distribute illegal content. Violation results in immediate suspension."
            ),
            LegalSection(
                id = "4",
                title = "4. User-Generated Content and Intellectual Property",
                content = "You retain ownership of all messages, media, and moments you share. You grant 雪 YUKI a limited technical licence solely to deliver, store, and display your content to your intended recipients."
            ),
            LegalSection(
                id = "5",
                title = "5. Termination and Account Deletion",
                content = "You may delete your account at any time through Settings. We reserve the right to suspend accounts that violate our safety policies."
            )
        )
    )

    val communityGuidelines = LegalDocument(
        type = "guidelines",
        title = "Community Guidelines",
        version = "1.0.0",
        effectiveDate = "October 1, 2026",
        sections = listOf(
            LegalSection(
                id = "1",
                title = "1. Mutual Respect & Calm Presence",
                content = "雪 YUKI is inspired by calm, peaceful communication. Treat all contacts and community members with dignity."
            ),
            LegalSection(
                id = "2",
                title = "2. Zero Tolerance for Abuse",
                content = "Harassment, hate speech, bullying, non-consensual content, and malicious links are strictly prohibited."
            ),
            LegalSection(
                id = "3",
                title = "3. Reporting and Moderation",
                content = "Users can report any offensive message, story, or user directly from the context menu. Reports are reviewed promptly by our trust & safety team."
            )
        )
    )

    val safetyInformation = LegalDocument(
        type = "safety",
        title = "Safety Information",
        version = "1.0.0",
        effectiveDate = "October 1, 2026",
        sections = listOf(
            LegalSection(
                id = "1",
                title = "1. Managing Your Visibility",
                content = "Use Privacy & Security settings to control who can look up your YUKI ID, see your online status, or view your moments."
            ),
            LegalSection(
                id = "2",
                title = "2. Blocking Unwanted Contacts",
                content = "Blocking is instant and silent. The blocked user will not receive notification, and cannot message, call, or see your profile."
            ),
            LegalSection(
                id = "3",
                title = "3. Scams and Security Tips",
                content = "Never share sensitive financial details or authentication codes. Always verify who you are connecting with via secure QR exchange."
            )
        )
    )

    val openSourceLicenses = listOf(
        "Jetpack Compose - Apache 2.0",
        "Kotlin Coroutines - Apache 2.0",
        "Firebase Android SDK - Apache 2.0",
        "Coil Image Loader - Apache 2.0",
        "AndroidX Navigation - Apache 2.0",
        "AndroidX Core KTX - Apache 2.0",
        "Material Components 3 - Apache 2.0"
    )
}
