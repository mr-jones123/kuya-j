package ph.bettergov.kuyaj.kb

/** The values records state, found the same way by the answer card and by the answer check. */
object Values {
    val MONEY = Regex("""(?:PHP|Php|₱)\s?\d[\d,]*(?:\.\d{2})?""")
    // Short codes (911, 1455, 8888, 1-6565) and landlines/mobiles like (02) 8523-8231 or 0939 150 2880.
    val PHONE = Regex("""\(0\d{1,2}\)\s?\d{3,4}[- ]?\d{4}|\b09\d{2}[- ]?\d{3}[- ]?\d{4}\b|\b1-\d{4}\b|\b\d{3,4}\b""")
    val ISO_DATE = Regex("""\b(20\d{2})-(\d{2})-(\d{2})\b""")
}
