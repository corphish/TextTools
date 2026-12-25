package com.corphish.quicktools.data

/**
 * Constants.
 */
object Constants {
    // Phone number regular expression
    const val PHONE_NUMBER_REGEX = "^\\s*(?:\\+?(\\d{1,3}))?[-. (]*(\\d{3})[-. )]*(\\d{3})[-. ]*(\\d{4})(?: *x(\\d+))?\\s*\$"
    val COUNTRY_CODE_REGEX = "^\\+\\d{1,3}\$".toRegex()

    // Remove these special characters from the phone number
    val PHONE_NUMBER_SPECIAL_CHARACTERS = listOf(" ", "-", "(", ")")

    // URLs
    const val SOURCE_LINK = "https://github.com/corphish/TextTools/"
    const val CONTRIBUTORS_LINK = "${SOURCE_LINK}blob/main/CONTRIBUTORS.md"
    const val RELEASES_PAGE_LINK = "${SOURCE_LINK}releases"
    const val GITHUB_SPONSORS_LINK = "https://github.com/sponsors/corphish"
    const val PAYPAL_LINK = "https://www.paypal.com/paypalme/corphish"
    const val WHATSAPP_API_LINK = "https://wa.me/"

    // Intent to force copy instead of applying
    const val INTENT_FORCE_COPY = "force_copy"

    // Hue (degrees, Float) passed to screens opened from within the app, so they keep the
    // launching screen's colors instead of picking a new random hue
    const val INTENT_HUE = "hue"
}