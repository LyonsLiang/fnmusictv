package cn.fnnas.fnmusictv.data

import org.w3c.dom.Element
import org.w3c.dom.Node
import org.xml.sax.InputSource
import java.io.StringReader
import javax.xml.parsers.DocumentBuilderFactory
import kotlin.math.roundToLong

/**
 * Apple Music 风格的 TTML 逐字歌词解析。
 *
 * 支持：
 * - `<p begin end>` 行时间，`<span begin end>` 词/字时间；
 * - Apple TTML 的 `x-translation`（译文）、`x-bg` / `x-roman`（背景/罗马音，
 *   这些内容不参与正文和逐字时间）；
 * - `<iTunesMetadata><translations>` 里按 `for="Lxx"` 对齐、`itunes:key="Lxx"`
 *   的译文（优先 zh-Hans）；和原文完全相同的“译文”不返回，避免电视上重复一行；
 * - `<p ttm:agent="v1">`（或外层 `<div>` 继承）保留演唱者 id，供对唱左右对齐；
 * - 时间写法 `15.531`、`1:09.454`、`00:01:09.454`；
 * - 词与词之间属于 `<p>` 直接文本节点的空格会保留下来，供逐词分组使用。
 *
 * 解析结果直接复用 [LyricLine] / [LyricWord]，后面的逐字填充、Bounce 辉光和
 * 行滚动不需要知道歌词来自 YRC、KRC 还是 TTML。
 *
 * 说明：TTML 里只有词/句时间时，一行会被当成一个词级 syllable；只有 Apple
 * 提供的 span 粒度是词级时才会逐词，不能凭空恢复出每个汉字的独立时间。
 */
internal object TtmlLyricsParser {
    private val SPECIAL_ROLES = setOf("x-bg", "x-roman", "x-translation")
    private const val MAX_INPUT_LENGTH = 2_000_000
    private const val MAX_LINES = 5_000
    private const val MAX_SEGMENTS_PER_LINE = 512
    private val TTML_ROOT = Regex("""<(?:[a-z0-9_-]+:)?tt(?:\s|>)""", RegexOption.IGNORE_CASE)

    fun looksLikeTtml(raw: String): Boolean {
        val trimmed = raw.trimStart('\uFEFF', ' ', '\n', '\r', '\t')
        if (!trimmed.startsWith("<")) return false
        return TTML_ROOT.containsMatchIn(trimmed.take(4096))
    }

    fun parse(raw: String): List<LyricLine> {
        if (!looksLikeTtml(raw)) {
            Diag.i(
                "ttml parse skip: not TTML chars=${raw.length} " +
                    "prefix=${raw.take(48).replace("\n", "\\n")}"
            )
            return emptyList()
        }
        // 和 fnOS 音乐 Web 端的 TTML 解析一致：拒绝 DOCTYPE，避免实体扩展；限制输入体积。
        if (raw.length > MAX_INPUT_LENGTH || raw.contains("<!DOCTYPE", ignoreCase = true)) {
            Diag.w(
                "ttml parse reject: chars=${raw.length} max=$MAX_INPUT_LENGTH " +
                    "doctype=${raw.contains("<!DOCTYPE", ignoreCase = true)}"
            )
            return emptyList()
        }
        val document = try {
            val factory = DocumentBuilderFactory.newInstance().apply {
                isNamespaceAware = true
                isExpandEntityReferences = false
                runCatching { setFeature("http://apache.org/xml/features/disallow-doctype-decl", true) }
                runCatching { setFeature("http://xml.org/sax/features/external-general-entities", false) }
                runCatching { setFeature("http://xml.org/sax/features/external-parameter-entities", false) }
                runCatching { setXIncludeAware(false) }
            }
            factory.newDocumentBuilder().parse(InputSource(StringReader(raw)))
        } catch (t: Throwable) {
            Diag.w(
                "ttml parse XML failed ${t.javaClass.simpleName}: ${t.message} " +
                    "chars=${raw.length}",
                t,
            )
            return emptyList()
        }
        val root = document.documentElement
        if (root == null) {
            Diag.w("ttml parse no root element")
            return emptyList()
        }
        if (localName(root) != "tt") {
            Diag.w("ttml parse unexpected root=${localName(root)}")
            return emptyList()
        }
        val body = descendants(root, "body").firstOrNull()
        if (body == null) {
            Diag.w("ttml parse no body element")
            return emptyList()
        }
        val paragraphs = descendants(body, "p")
        if (paragraphs.isEmpty() || paragraphs.size > MAX_LINES) {
            Diag.w(
                "ttml parse bad paragraphs=${paragraphs.size} max=$MAX_LINES"
            )
            return emptyList()
        }
        val metadataTranslations = parseMetadataTranslations(root)
        val agentTypes = parseAgentTypes(root)
        val result = paragraphs.mapNotNull { parseParagraph(it, metadataTranslations, agentTypes) }
            .sortedBy(LyricLine::timeMs)
        Diag.i(
            "ttml parse ok paragraphs=${paragraphs.size} lines=${result.size} " +
                "wordedLines=${result.count { it.words.isNotEmpty() }} " +
                "translatedLines=${result.count { !it.translation.isNullOrBlank() }} " +
                "agents=${agentTypes.size} metadataTranslations=${metadataTranslations.size}"
        )
        if (result.isEmpty()) {
            Diag.w(
                "ttml parse produced zero lines paragraphs=${paragraphs.size} " +
                    "firstP=${paragraphs.firstOrNull()?.textContent?.take(80)?.replace("\n", "\\n")}"
            )
        }
        return result
    }

    private fun parseParagraph(
        p: Element,
        metadataTranslations: Map<String, String>,
        agentTypes: Map<String, String>,
    ): LyricLine? {
        val pBegin = parseTimestamp(attribute(p, "begin"))
        val pEnd = parseTimestamp(attribute(p, "end"))
            ?: parseTimestamp(attribute(p, "dur"))?.let { duration -> pBegin?.let { it + duration } }
        if (pBegin != null && pEnd != null && pEnd < pBegin) return null

        val agent = inheritedAttribute(p, "agent")?.trim()?.takeIf(String::isNotEmpty)
        val agentType = agent?.let(agentTypes::get)
        val key = attribute(p, "key")?.trim()?.takeIf(String::isNotEmpty)
        val inlineTranslation = descendants(p, "span")
            .firstOrNull { role(it) == "x-translation" }
            ?.let { normalize(it.textContent.orEmpty()) }
            ?.takeIf(String::isNotBlank)

        val words = ArrayList<MutableWord>()
        var hasUntimedNonWhitespace = false
        var tooManySegments = false

        fun appendText(text: String, active: MutableWord?) {
            val normalized = normalizeWhitespace(text)
            if (normalized.isEmpty()) return
            if (active != null) {
                active.text.append(normalized)
            } else {
                if (normalized.isNotBlank()) hasUntimedNonWhitespace = true
                if (words.isNotEmpty()) {
                    // p 里两个 span 之间的空格属于前一个词，groupIntoWords() 用它断词。
                    words.last().text.append(normalized)
                }
            }
        }

        fun walk(node: Node, active: MutableWord?, inSpecialRole: Boolean) {
            when (node.nodeType) {
                Node.TEXT_NODE, Node.CDATA_SECTION_NODE -> {
                    if (!inSpecialRole) appendText(node.nodeValue.orEmpty(), active)
                }
                Node.ELEMENT_NODE -> {
                    val element = node as Element
                    val special = inSpecialRole || role(element) in SPECIAL_ROLES
                    val isTopLevelTimedSpan = active == null &&
                        !special &&
                        localName(element) == "span" &&
                        attribute(element, "begin") != null &&
                        attribute(element, "end") != null
                    if (isTopLevelTimedSpan) {
                        val start = parseTimestamp(attribute(element, "begin"))
                        val end = parseTimestamp(attribute(element, "end"))
                        if (start == null || end == null || end < start) {
                            // 时间坏掉的 span 不能参与逐字，整行退回行级更安全。
                            hasUntimedNonWhitespace = true
                            var child = element.firstChild
                            while (child != null) {
                                walk(child, active, special)
                                child = child.nextSibling
                            }
                        } else {
                            if (words.size >= MAX_SEGMENTS_PER_LINE) {
                                tooManySegments = true
                            } else {
                                val word = MutableWord(start, end)
                                words.add(word)
                                var child = element.firstChild
                                while (child != null) {
                                    walk(child, word, special)
                                    child = child.nextSibling
                                }
                            }
                        }
                    } else {
                        var child = element.firstChild
                        while (child != null) {
                            walk(child, active, special)
                            child = child.nextSibling
                        }
                    }
                }
            }
        }

        var child = p.firstChild
        while (child != null) {
            walk(child, null, false)
            child = child.nextSibling
        }

        val fullText = normalize(collectText(p))
        if (fullText.isEmpty()) return null
        val translation = (inlineTranslation ?: key?.let(metadataTranslations::get))
            ?.takeIf { it.isNotBlank() && it != fullText }
        val lineStart = pBegin ?: words.firstOrNull()?.startMs ?: return null
        val durationMs = if (pEnd != null && pEnd >= lineStart) pEnd - lineStart else 0L

        val invalidSegments = tooManySegments ||
            words.any { word ->
                word.endMs < word.startMs ||
                    (pBegin != null && word.startMs < pBegin) ||
                    (pEnd != null && word.endMs > pEnd)
            } ||
            words.zipWithNext().any { (left, right) -> right.startMs < left.startMs }

        if (words.isEmpty() || hasUntimedNonWhitespace || invalidSegments) {
            return LyricLine(
                timeMs = lineStart,
                text = fullText,
                durationMs = durationMs,
                translation = translation,
                agent = agent,
                agentType = agentType,
            )
        }

        // 去掉整行首尾空白；词间的空格保留，后面 groupIntoWords() 要靠它。
        words.forEach { word ->
            val normalized = normalizeWhitespace(word.text.toString())
            word.text.setLength(0)
            word.text.append(normalized)
        }
        words.first().text.trimStartInPlace()
        words.last().text.trimEndInPlace()
        val wordList = words.mapNotNull { word ->
            word.text.toString().takeIf(String::isNotBlank)?.let {
                LyricWord(startMs = word.startMs, endMs = word.endMs, text = it)
            }
        }
        if (wordList.isEmpty()) {
            return LyricLine(
                timeMs = lineStart,
                text = fullText,
                durationMs = durationMs,
                translation = translation,
                agent = agent,
                agentType = agentType,
            )
        }
        val wordedText = wordList.joinToString("") { it.text }
        // span 边界和整行文本对不上（例如 span 外还有正文）时退回行级，避免错字或丢字。
        if (normalize(wordedText) != fullText) {
            return LyricLine(
                timeMs = lineStart,
                text = fullText,
                durationMs = durationMs,
                translation = translation,
                agent = agent,
                agentType = agentType,
            )
        }
        return LyricLine(
            timeMs = lineStart,
            text = wordedText,
            words = wordList,
            durationMs = durationMs,
            translation = translation,
            agent = agent,
            agentType = agentType,
        )
    }

    /**
     * 读取 Apple TTML 的 `<iTunesMetadata><translations>`。
     *
     * 优先选择 `zh-Hans`；没有时选第一个与文档语言不同的译文，再不行选第一条。
     * 返回 `for` → 文本。这里只保存一种语言的译文，和当前单译文模型保持一致。
     */
    private fun parseMetadataTranslations(root: Element): Map<String, String> {
        val translations = descendants(root, "translation")
        if (translations.isEmpty()) return emptyMap()
        val rootLang = attribute(root, "lang")?.lowercase()
        val chosen = translations.firstOrNull {
            attribute(it, "lang").equals("zh-Hans", ignoreCase = true)
        } ?: translations.firstOrNull {
            val lang = attribute(it, "lang")?.lowercase()
            lang != null && lang != rootLang
        } ?: translations.firstOrNull() ?: return emptyMap()

        val result = HashMap<String, String>()
        descendants(chosen, "text").forEach { text ->
            val forKey = attribute(text, "for")?.trim()?.takeIf(String::isNotEmpty)
                ?: return@forEach
            val value = normalize(text.textContent.orEmpty())
            if (value.isNotEmpty()) result[forKey] = value
        }
        return result
    }

    /** `<ttm:agent xml:id="v3" type="group"/>` → `v3` → `group`。 */
    private fun parseAgentTypes(root: Element): Map<String, String> {
        val result = HashMap<String, String>()
        descendants(root, "agent").forEach { agent ->
            val id = attribute(agent, "id")?.trim()?.takeIf(String::isNotEmpty) ?: return@forEach
            val type = attribute(agent, "type")?.trim()?.lowercase()?.takeIf(String::isNotEmpty)
                ?: return@forEach
            result[id] = type
        }
        return result
    }

    private class MutableWord(val startMs: Long, val endMs: Long) {
        val text = StringBuilder()
    }

    private fun StringBuilder.trimStartInPlace() {
        var index = 0
        while (index < length && this[index].isWhitespace()) index++
        if (index > 0) delete(0, index)
    }

    private fun StringBuilder.trimEndInPlace() {
        var end = length
        while (end > 0 && this[end - 1].isWhitespace()) end--
        if (end < length) setLength(end)
    }

    /** 收集正文文本；x-bg / x-roman / x-translation 不进入正文。 */
    private fun collectText(node: Node): String {
        return when (node.nodeType) {
            Node.TEXT_NODE, Node.CDATA_SECTION_NODE -> node.nodeValue.orEmpty()
            Node.ELEMENT_NODE -> {
                val element = node as Element
                if (role(element) in SPECIAL_ROLES) {
                    ""
                } else {
                    buildString {
                        var child = element.firstChild
                        while (child != null) {
                            append(collectText(child))
                            child = child.nextSibling
                        }
                    }
                }
            }
            else -> ""
        }
    }

    private fun descendants(root: Element, name: String): List<Element> {
        val result = ArrayList<Element>()
        fun walk(node: Element) {
            var child = node.firstChild
            while (child != null) {
                if (child is Element) {
                    if (localName(child) == name) result.add(child)
                    walk(child)
                }
                child = child.nextSibling
            }
        }
        walk(root)
        return result
    }

    private fun localName(element: Element): String =
        (element.localName ?: element.tagName.substringAfter(':')).lowercase()

    private fun attribute(element: Element, name: String): String? {
        val attributes = element.attributes ?: return null
        for (index in 0 until attributes.length) {
            val attribute = attributes.item(index)
            val local = attribute.localName ?: attribute.nodeName.substringAfter(':')
            if (local.equals(name, ignoreCase = true)) return attribute.nodeValue
        }
        return null
    }

    /** 先读元素自身，再逐层向上，支持 `ttm:agent` 写在 `<div>` 上。 */
    private fun inheritedAttribute(element: Element, name: String): String? {
        var current: Node? = element
        while (current != null) {
            if (current is Element) {
                attribute(current, name)?.let { return it }
            }
            current = current.parentNode
        }
        return null
    }

    private fun role(element: Element): String? = attribute(element, "role")

    private fun normalizeWhitespace(value: String): String =
        value.replace(Regex("\\s+"), " ")

    private fun normalize(value: String): String = normalizeWhitespace(value).trim()

    private fun parseTimestamp(value: String?): Long? {
        if (value.isNullOrBlank()) return null
        val text = value.trim()
        val unit = Regex("""^(\d+(?:\.\d+)?)(ms|s)$""", RegexOption.IGNORE_CASE).matchEntire(text)
        if (unit != null) {
            val number = unit.groupValues[1].toDoubleOrNull() ?: return null
            return if (unit.groupValues[2].equals("ms", ignoreCase = true)) {
                number.roundToLong()
            } else {
                (number * 1_000.0).roundToLong()
            }
        }
        if (!Regex("""^\d+(?::\d+){0,2}(?:\.\d+)?$""").matches(text)) return null
        val parts = text.split(':').map { it.toDoubleOrNull() ?: return null }
        if (parts.size > 1 && parts.drop(1).any { it >= 60.0 }) return null
        var seconds = 0.0
        for (part in parts) seconds = seconds * 60.0 + part
        return (seconds * 1_000.0).roundToLong()
    }
}
