package com.kwazzar.lockruna.application.vault

import com.kwazzar.lockruna.domain.core.Result
import com.kwazzar.lockruna.domain.error.AppError
import com.kwazzar.lockruna.domain.vault.Clipboard

/** Login fields found in copied text; a blank field means the parser found nothing. */
data class ClipboardCredentials(val title: String, val username: String, val secret: String, val url: String)

/**
 * Reads the clipboard for the "paste" entry and splits copied login text into editor
 * fields. Understands labelled lines ("Login: ann", "Password: hunter2"), "user:pass",
 * a bare URL, and a plain block where the first line is the username and the last the
 * secret.
 */
class ReadClipboardCredentials(private val clipboard: Clipboard) {

    suspend operator fun invoke(): Result<ClipboardCredentials, AppError> {
        val text = when (val result = clipboard.readText()) {
            is Result.Success -> result.value
            is Result.Failure -> return result
        }
        val credentials = parseClipboardCredentials(text)
            ?: return Result.Failure(AppError.ClipboardEmpty)
        return Result.Success(credentials)
    }
}

private val LABEL = Regex(
    "^(login|username|email|user|password|pass|secret|url|website|site|link)\\s*[:=]\\s*(.+)$",
    RegexOption.IGNORE_CASE,
)
private val USER_PASS = Regex("^([^\\s:]+):(\\S+)$")
private val URL_LIKE = Regex(
    "^(https?://)?[a-z0-9-]+(\\.[a-z0-9-]+)+(/\\S*)?$",
    RegexOption.IGNORE_CASE,
)

internal fun parseClipboardCredentials(text: String): ClipboardCredentials? {
    val lines = text.lines().map { it.trim() }.filter { it.isNotEmpty() }
    if (lines.isEmpty()) return null

    val labelled = readLabelled(lines)
    val urlLine = labelled.plain.firstOrNull(URL_LIKE::matches).orEmpty()
    val url = labelled.url.ifEmpty { urlLine }
    val plain = if (urlLine.isEmpty()) labelled.plain else labelled.plain - urlLine
    val (username, secret) = readPlain(plain, labelled.username, labelled.secret)

    if (username.isEmpty() && secret.isEmpty() && url.isEmpty()) return null
    return ClipboardCredentials(
        title = titleOf(url, username),
        username = username,
        secret = secret,
        url = withScheme(url),
    )
}

/** Splits labelled lines from the rest; the first label of each kind wins. */
private fun readLabelled(lines: List<String>): Labelled {
    var username = ""
    var secret = ""
    var url = ""
    val plain = mutableListOf<String>()

    for (line in lines) {
        val match = LABEL.matchEntire(line)
        if (match == null) {
            plain += line
            continue
        }
        val value = match.groupValues[2].trim()
        when (match.groupValues[1].lowercase()) {
            "login", "username", "email", "user" -> if (username.isEmpty()) username = value
            "password", "pass", "secret" -> if (secret.isEmpty()) secret = value
            else -> if (url.isEmpty()) url = value
        }
    }
    return Labelled(username, secret, url, plain)
}

/** Fills what the labels left empty: one "user:pass" line, or a block of lines. */
private fun readPlain(plain: List<String>, user: String, pass: String): Pair<String, String> {
    var username = user
    var secret = pass

    if (plain.size == 1 && secret.isEmpty()) {
        val line = plain.single()
        val pair = USER_PASS.matchEntire(line)
        if (pair == null) {
            secret = line
        } else {
            if (username.isEmpty()) username = pair.groupValues[1]
            secret = pair.groupValues[2]
        }
    }
    if (plain.size >= 2) {
        if (username.isEmpty()) username = plain.first()
        if (secret.isEmpty()) secret = plain.last()
    }
    return username to secret
}

private fun titleOf(url: String, username: String): String = when {
    url.isNotEmpty() -> hostOf(url)
    username.isNotEmpty() -> username
    else -> ""
}

private fun withScheme(url: String): String =
    if (url.isEmpty() || url.startsWith("http://") || url.startsWith("https://")) url else "https://$url"

private fun hostOf(url: String): String = url.substringAfter("://", url).substringBefore('/').removePrefix("www.")

private data class Labelled(val username: String, val secret: String, val url: String, val plain: List<String>)
