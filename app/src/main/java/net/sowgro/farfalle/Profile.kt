package net.sowgro.farfalle

data class Profile(
    var name: String,
    var history: List<String>,
    var bookmarks: List<String>,
    var settings: Settings
)