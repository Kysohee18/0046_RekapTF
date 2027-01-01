package id.ac.rekaptf.modeldata

import org.json.JSONObject

internal data class Wallet(
    val id: String,
    val name: String,
    val note: String = "",
    val isDefault: Boolean = false,
    val archived: Boolean = false,
) {
    constructor(json: JSONObject) : this(
        json.getString("id"), json.getString("name"), json.optionalText("note"),
        json.optBoolean("isDefault"), json.optBoolean("archived"),
    )
}

internal fun String.validField(limit: Int): Boolean =
    !contains('\u0000') && codePointCount(0, length) <= limit

internal fun List<Wallet>.receiver(previous: String, newEntry: Boolean): String =
    firstOrNull { it.id == previous && (!it.archived || !newEntry) }?.id
        ?: firstOrNull { it.isDefault && !it.archived }?.id.orEmpty()

internal fun List<Income>.forWallet(id: String): List<Income> =
    if (id.isEmpty()) this else filter { it.walletId == id }

internal fun List<Income>.exactTotal(): Number {
    var sum = 0L
    for (row in this) {
        if (row.amount > Long.MAX_VALUE - sum) {
            return fold(java.math.BigInteger.ZERO) { value, item -> value + item.amount.toBigInteger() }
        }
        sum += row.amount
    }
    return sum
}

internal fun validAmount(input: String, allowMissing: Boolean): Long? {
    if (input.isEmpty() && allowMissing) return 0L
    return rupiahDigits(input)?.toLongOrNull()?.takeIf { it > 0L }
}

private val rupiah = Regex("""(?i)(?:Rp\s*)?([0-9]+|[0-9]{1,3}(?:\.[0-9]{3})+)(?:,00)?""")

internal fun rupiahDigits(input: String): String? {
    if (input.isEmpty()) return ""
    if (input.length > 48) return null
    val digits = rupiah.matchEntire(input.trim())?.groupValues?.get(1)?.replace(".", "") ?: return null
    return digits.takeIf { it.length <= 19 && it.toLongOrNull() != null }
}

internal fun Recap.matches(request: DateRange, walletId: String): Boolean {
    if (range != request || !range.valid || count != items.size) return false
    var sum = 0L
    val ids = hashSetOf<String>()
    for (row in items) {
        if (row.id.isBlank() || !ids.add(row.id) || row.type != "income") return false
        if (row.amount <= 0 || row.amount > Long.MAX_VALUE - sum) return false
        if (row.paidOn !in range.from..range.to || parseDate(row.paidOn) == null) return false
        if (walletId.isNotEmpty() && row.walletId != walletId) return false
        sum += row.amount
    }
    return total == sum
}
