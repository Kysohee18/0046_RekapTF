package id.ac.rekaptf.modeldata

import org.json.JSONObject

internal enum class Directory(val path: String) {
    Categories("categories"),
    Payers("payers"),
}

internal data class DirectoryEntry(val id: String, val name: String, val note: String) {
    constructor(json: JSONObject) : this(json.getString("id"), json.getString("name"), json.optString("note"))
}
