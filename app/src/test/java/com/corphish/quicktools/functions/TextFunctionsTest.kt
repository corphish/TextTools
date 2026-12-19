package com.corphish.quicktools.functions

import androidx.compose.ui.text.TextRange
import com.corphish.quicktools.data.FindOptions
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TextFunctionsTest {

    private val textFunctions = TextFunctions()

    @Test
    fun testCountText_Basic() {
        val text = "Hello world 123!"
        val result = textFunctions.countText(text)
        
        assertEquals(16, result.characterCount)
        assertEquals(10, result.letterCount) // "Hello world"
        assertEquals(3, result.digitCount)   // "123"
        assertEquals(2, result.spaceCount)   // 2 spaces
        assertEquals(1, result.symbolCount)  // "!"
        assertEquals(3, result.wordCount)    // "Hello", "world", "123!"
    }

    @Test
    fun testAdvancedExtractions() {
        val email = "support@example.com"
        val phone = "9876543210"
        val url = "https://google.com"
        val ipv4 = "192.168.1.1"
        val ipv6 = "2001:0db8:85a3:0000:0000:8a2e:0370:7334"
        val date = "2023-10-25"
        val time = "14:30"
        val money = "${'$'}10"
        val binary = "10101010"
        val hex = "0xABC"
        val json = "{\"a\":1}"

        val text = "Email: $email, Phone: $phone, URL: $url, IPv4: $ipv4, IPv6: $ipv6, Date: $date, Time: $time, Money: $money, Binary: $binary, Hex: $hex, JSON: $json"
        
        val result = textFunctions.countText(text)
        
        assertTrue(result.emails.contains(email))
        assertTrue(result.phoneNumbers.contains(phone))
        assertTrue(result.urls.contains(url))
        assertTrue(result.ipv4Addresses.contains(ipv4))
        assertTrue(result.ipv6Addresses.contains(ipv6))
        assertTrue(result.dates.contains(date))
        assertTrue(result.times.contains(time))
        assertTrue(result.currencies.contains(money))
        assertTrue(result.binaryTexts.contains(binary))
        assertTrue(result.hexTexts.contains(hex))
        assertTrue(result.jsonTexts.contains(json))
    }

    @Test
    fun testLongestIncreasingSubsequence() {
        assertEquals("abc", textFunctions.countText("azbxc").longestIncreasingSubsequence)
        assertEquals("023", textFunctions.countText("10293").longestIncreasingSubsequence)
        assertEquals("abcdef", textFunctions.countText("abcdef").longestIncreasingSubsequence)
    }

    @Test
    fun testRunLengthEncoding() {
        val result = textFunctions.countText("aaabbc")
        assertEquals("a3b2c1", result.runLengthEncoding)
    }

    @Test
    fun testLongestPalindrome() {
        assertEquals("racecar", textFunctions.countText("abcracecardef").longestPalindrome)
        assertEquals("noon", textFunctions.countText("afternoon").longestPalindrome)
    }

    @Test
    fun testCountText_WordFrequency() {
        val text = "apple banana apple orange banana apple"
        val result = textFunctions.countText(text)
        
        val freq = result.wordFrequency
        assertEquals(3, freq.size)
        assertEquals("apple" to 3, freq[0])
        assertEquals("banana" to 2, freq[1])
        assertEquals("orange" to 1, freq[2])
    }

    @Test
    fun testCountText_Empty() {
        val result = textFunctions.countText("")
        assertEquals(0, result.characterCount)
        assertEquals(0, result.wordCount)
        assertTrue(result.wordFrequency.isEmpty())
    }

    @Test
    fun testCountText_OnlySpaces() {
        val result = textFunctions.countText("   ")
        assertEquals(3, result.characterCount)
        assertEquals(3, result.spaceCount)
        assertEquals(0, result.wordCount)
        assertTrue(result.wordFrequency.isEmpty())
    }

    @Test
    fun testFindOccurrences() {
        val text = "hello world hello"
        
        // Match
        val res1 = textFunctions.findOccurrences(text, "hello", FindOptions())
        assertEquals(2, res1.size)
        assertEquals(TextRange(0, 5), res1[0])
        assertEquals(TextRange(12, 17), res1[1])

        // Case insensitive
        val res2 = textFunctions.findOccurrences(text, "HELLO", FindOptions(ignoreCase = true))
        assertEquals(2, res2.size)

        // Case sensitive
        val res3 = textFunctions.findOccurrences(text, "HELLO", FindOptions())
        assertEquals(0, res3.size)

        // No match
        val res4 = textFunctions.findOccurrences(text, "hi", FindOptions())
        assertEquals(0, res4.size)

        // Empty search
        val res5 = textFunctions.findOccurrences(text, "", FindOptions())
        assertEquals(0, res5.size)
    }

    @Test
    fun testFindOccurrences_TreatsSpecialCharactersLiterally() {
        val res = textFunctions.findOccurrences("a.b a+b axb", "a.b", FindOptions())
        assertEquals(listOf(TextRange(0, 3)), res)
    }

    @Test
    fun testFindOccurrences_DoesNotOverlap() {
        val res = textFunctions.findOccurrences("aaaa", "aa", FindOptions())
        assertEquals(listOf(TextRange(0, 2), TextRange(2, 4)), res)
    }

    @Test
    fun testReplaceAll() {
        assertEquals("hi world hi", textFunctions.replaceAll("hello world hello", "hello", "hi", FindOptions()))
        assertEquals("hi hi", textFunctions.replaceAll("Hello HELLO", "hello", "hi", FindOptions(ignoreCase = true)))
        assertEquals("Hello", textFunctions.replaceAll("Hello", "hello", "hi", FindOptions()))
    }

    @Test
    fun testReplaceAll_ReplacementIsLiteral() {
        assertEquals("cost \$1 \\n", textFunctions.replaceAll("cost X", "X", "\$1 \\n", FindOptions()))
    }

    @Test
    fun testReplaceAll_EmptyFindReturnsInput() {
        assertEquals("abc", textFunctions.replaceAll("abc", "", "x", FindOptions()))
    }

    @Test
    fun testFindOccurrences_Regex() {
        val regex = FindOptions(useRegex = true)
        val res = textFunctions.findOccurrences("a1 b22 c333", "\\d+", regex)
        assertEquals(listOf(TextRange(1, 2), TextRange(4, 6), TextRange(8, 11)), res)
    }

    @Test
    fun testFindOccurrences_RegexIgnoreCase() {
        val options = FindOptions(ignoreCase = true, useRegex = true)
        assertEquals(2, textFunctions.findOccurrences("Cat cAT", "c[a]t", options).size)
    }

    @Test
    fun testFindOccurrences_RegexIgnoresEmptyMatches() {
        val res = textFunctions.findOccurrences("baab", "a*", FindOptions(useRegex = true))
        assertEquals(listOf(TextRange(1, 3)), res)
    }

    @Test
    fun testFindOccurrences_InvalidRegexHasNoMatches() {
        assertTrue(textFunctions.findOccurrences("a(b", "(", FindOptions(useRegex = true)).isEmpty())
    }

    @Test
    fun testReplaceAll_RegexCaptureGroups() {
        val options = FindOptions(useRegex = true)
        assertEquals("2024-05-01", textFunctions.replaceAll("01/05/2024", "(\\d+)/(\\d+)/(\\d+)", "\$3-\$2-\$1", options))
    }

    @Test
    fun testReplaceAll_RegexNamedGroups() {
        val options = FindOptions(useRegex = true)
        assertEquals("b a", textFunctions.replaceAll("a b", "(?<x>\\w) (?<y>\\w)", "\${y} \${x}", options))
    }

    @Test
    fun testReplaceAll_RegexSkipsEmptyMatches() {
        assertEquals("bxb", textFunctions.replaceAll("baab", "a*", "x", FindOptions(useRegex = true)))
    }

    @Test
    fun testReplaceAll_InvalidInputsLeaveTextUnchanged() {
        val options = FindOptions(useRegex = true)
        assertEquals("a(b", textFunctions.replaceAll("a(b", "(", "x", options))
        assertEquals("ab", textFunctions.replaceAll("ab", "a", "\$2", options))
    }

    @Test
    fun testReplacementFor() {
        val options = FindOptions(useRegex = true)
        val text = "ab cd"
        assertEquals("ba", textFunctions.replacementFor(text, TextRange(0, 2), "(\\w)(\\w)", "\$2\$1", options))
        assertEquals("dc", textFunctions.replacementFor(text, TextRange(3, 5), "(\\w)(\\w)", "\$2\$1", options))
    }

    @Test
    fun testReplacementFor_LiteralIgnoresGroupSyntax() {
        assertEquals("\$1", textFunctions.replacementFor("a", TextRange(0, 1), "a", "\$1", FindOptions()))
    }

    @Test
    fun testReplacementFor_Mismatch() {
        val options = FindOptions()
        assertNull(textFunctions.replacementFor("hello", TextRange(1, 3), "hello", "x", options))
        assertNull(textFunctions.replacementFor("hello", TextRange(9, 12), "hello", "x", options))
        assertNull(textFunctions.replacementFor("hello", TextRange(0, 5), "", "x", options))
        assertNull(textFunctions.replacementFor("ab", TextRange(0, 2), "ab", "\$1", FindOptions(useRegex = true)))
    }

    @Test
    fun testReplaceOne() {
        val options = FindOptions()
        assertEquals("hi world hello", textFunctions.replaceOne("hello world hello", TextRange(0, 5), "hello", "hi", options))
        assertEquals("hello world hi", textFunctions.replaceOne("hello world hello", TextRange(12, 17), "hello", "hi", options))
    }

    @Test
    fun testReplaceOne_ExpandsCaptureGroups() {
        val options = FindOptions(useRegex = true)
        assertEquals("a1 2b", textFunctions.replaceOne("a1 b2", TextRange(3, 5), "(\\w)(\\d)", "\$2\$1", options))
    }

    @Test
    fun testReplaceOne_NoSuchMatch() {
        assertNull(textFunctions.replaceOne("hello", TextRange(1, 3), "hello", "x", FindOptions()))
    }

    @Test
    fun testValidatePattern() {
        val options = FindOptions(useRegex = true)
        assertTrue(textFunctions.validatePattern("abc", "b", "x", options).isValid)
        assertNotNull(textFunctions.validatePattern("abc", "(", "x", options).findError)
        assertNotNull(textFunctions.validatePattern("abc", "(b)", "\$2", options).replaceError)
        // No match to expand against
        assertTrue(textFunctions.validatePattern("abc", "z", "\$2", options).isValid)
        // Literal mode never errors
        assertTrue(textFunctions.validatePattern("abc", "(", "\$2", FindOptions()).isValid)
        assertTrue(textFunctions.validatePattern("abc", "", "x", options).isValid)
    }

    @Test
    fun testFindOccurrences_WholeWord() {
        val options = FindOptions(wholeWord = true)
        val res = textFunctions.findOccurrences("and sand andy, (and) and_x and", "and", options)
        assertEquals(listOf(TextRange(0, 3), TextRange(16, 19), TextRange(27, 30)), res)
    }

    @Test
    fun testFindOccurrences_WholeWordWithSymbolEdges() {
        val options = FindOptions(wholeWord = true)
        assertEquals(listOf(TextRange(4, 6)), textFunctions.findOccurrences("a\$5 \$5 x\$5", "\$5", options))
        assertEquals(2, textFunctions.findOccurrences("pay \$5, \$5.", "\$5", options).size)
    }

    @Test
    fun testFindOccurrences_WholeWordIgnoreCaseAndRegex() {
        val options = FindOptions(ignoreCase = true, wholeWord = true, useRegex = true)
        assertEquals(listOf(TextRange(0, 3), TextRange(4, 7)), textFunctions.findOccurrences("Cat cat cats", "c.t", options))
    }

    @Test
    fun testFindOccurrences_WholeWordRegexAlternation() {
        val options = FindOptions(wholeWord = true, useRegex = true)
        assertEquals(listOf(TextRange(0, 1), TextRange(2, 3)), textFunctions.findOccurrences("a b ab", "a|b", options))
    }

    @Test
    fun testReplaceAll_WholeWord() {
        assertEquals("x sand x", textFunctions.replaceAll("and sand and", "and", "x", FindOptions(wholeWord = true)))
    }

    @Test
    fun testValidatePattern_WholeWordDoesNotHideMalformedPattern() {
        val options = FindOptions(wholeWord = true, useRegex = true)
        assertNotNull(textFunctions.validatePattern("ab", "a)|(b", "x", options).findError)
    }

    @Test
    fun testChangeCase() {
        val text = "hello world"
        assertEquals("HELLO WORLD", textFunctions.changeCase(text, 0))
        assertEquals("hello world", textFunctions.changeCase(text, 1))
        
        // titleCase(text, true) -> Capitalizes first word only
        assertEquals("Hello world", textFunctions.changeCase(text, 2))
        
        // titleCase(text, false) -> Capitalizes all words
        assertEquals("Hello World", textFunctions.changeCase(text, 3))
        
        // randomCase
        val randomCased = textFunctions.changeCase(text, 4)
        assertEquals(text.length, randomCased.length)
        assertEquals(text.lowercase(), randomCased.lowercase())
        
        // default case
        assertEquals(text, textFunctions.changeCase(text, 10))
    }

    @Test
    fun testTitleCaseMultiline() {
        val multilineText = "hello world\nhi there"
        
        // first word only - should capitalize first word of EACH line
        assertEquals("Hello world\nHi there", textFunctions.changeCase(multilineText, 2))
        
        // all words - should capitalize all words of EACH line
        assertEquals("Hello World\nHi There", textFunctions.changeCase(multilineText, 3))
    }

    @Test
    fun testCustomWrap() {
        val text = "text"
        // even length wrap - splits in middle
        assertEquals("((text))", textFunctions.customWrap(text, "(())"))
        assertEquals("abtextcd", textFunctions.customWrap(text, "abcd"))
        assertEquals("atextb", textFunctions.customWrap(text, "ab"))
        
        // odd length wrap - wraps with full string on both sides
        assertEquals("***text***", textFunctions.customWrap(text, "***"))
        assertEquals("atexta", textFunctions.customWrap(text, "a"))
    }

    @Test
    fun testPresetWrap() {
        val text = "hello"
        assertEquals("'hello'", textFunctions.presetWrap(text, 0))
        assertEquals("\"hello\"", textFunctions.presetWrap(text, 1))
        assertEquals("(hello)", textFunctions.presetWrap(text, 2))
        assertEquals("{hello}", textFunctions.presetWrap(text, 3))
        assertEquals("[hello]", textFunctions.presetWrap(text, 4))
        assertEquals("hello", textFunctions.presetWrap(text, 5))
    }

    @Test
    fun testSortLines() {
        assertEquals("a\nb\nc", textFunctions.sortLines("c\na\nb"))
        assertEquals("1\n2\n3", textFunctions.sortLines("3\n1\n2"))
        assertEquals("", textFunctions.sortLines(""))
    }

    @Test
    fun testRepeatText() {
        assertEquals("abcabcabc", textFunctions.repeatText("abc", 3))
        assertEquals("", textFunctions.repeatText("abc", 0))
        assertEquals("", textFunctions.repeatText("", 5))
    }

    @Test
    fun testRemoveText() {
        val text = "hello world hello"
        // Mode 0: remove first
        assertEquals(" world hello", textFunctions.removeText(text, "hello", 0))
        
        // Mode 1: remove last
        assertEquals("hello world ", textFunctions.removeText(text, "olleh", 1))
        
        // Mode 2: remove all
        assertEquals(" world ", textFunctions.removeText(text, "hello", 2))
    }

    @Test
    fun testReverseText() {
        assertEquals("olleh", textFunctions.reverseText("hello"))
        assertEquals("12345", textFunctions.reverseText("54321"))
        assertEquals("", textFunctions.reverseText(""))
    }

    @Test
    fun testNumberLines() {
        assertEquals("1. line1\n2. line2", textFunctions.numberLines("line1\nline2"))
    }

    @Test
    fun testAddPrefixSuffix() {
        assertEquals("prehello", textFunctions.addPrefix("hello", "pre"))
        assertEquals("hellosuf", textFunctions.addSuffix("hello", "suf"))
    }

    @Test
    fun testReverseWords() {
        assertEquals("olleh dlrow", textFunctions.reverseWords("hello world"))
        assertEquals("a b c", textFunctions.reverseWords("a b c"))
    }

    @Test
    fun testReverseLines() {
        assertEquals("olleh\ndlrow", textFunctions.reverseLines("hello\nworld"))
    }

    @Test
    fun testRemoveWhiteSpaces() {
        assertEquals("helloworld", textFunctions.removeWhiteSpaces("hello world"))
        assertEquals("abc", textFunctions.removeWhiteSpaces(" a b c "))
    }

    @Test
    fun testRemoveLineBreaks() {
        assertEquals("helloworld", textFunctions.removeLineBreaks("hello\nworld"))
    }

    @Test
    fun testRemoveEmptyLines() {
        assertEquals("a\nb", textFunctions.removeEmptyLines("a\n\nb"))
        assertEquals("a\nb", textFunctions.removeEmptyLines("\na\n\nb\n"))
    }

    @Test
    fun testRemoveDuplicateWords() {
        val text = "hello hello world Hello"
        // ignoreCase = true
        assertEquals("hello world", textFunctions.removeDuplicateWords(text, true))
        // ignoreCase = false
        assertEquals("hello world Hello", textFunctions.removeDuplicateWords(text, false))
    }

    @Test
    fun testRemoveDuplicateLines() {
        val text = "line1\nline1\nline2\nLine1"
        // ignoreCase = true
        assertEquals("line1\nline2", textFunctions.removeDuplicateLines(text, true))
        // ignoreCase = false
        assertEquals("line1\nline2\nLine1", textFunctions.removeDuplicateLines(text, false))
    }

    @Test
    fun testUnicodeTransforms() {
        val text = "Abc 123"
        // Basic sanity checks: output should be different from input and not empty
        assertNotEquals(text, textFunctions.boldSerif(text))
        assertNotEquals(text, textFunctions.italicSerif(text))
        assertNotEquals(text, textFunctions.boldItalicSerif(text))
        assertNotEquals(text, textFunctions.boldSans(text))
        assertNotEquals(text, textFunctions.italicSans(text))
        assertNotEquals(text, textFunctions.boldItalicSans(text))
        assertNotEquals(text, textFunctions.shortStrikethrough(text))
        assertNotEquals(text, textFunctions.longStrikethrough(text))
        assertNotEquals(text, textFunctions.cursive(text))
        assertNotEquals(text, textFunctions.monospaceFont(text))
    }

    @Test
    fun testLineBreaks() {
        val text = "abcdef"
        assertEquals("abc\ndef", textFunctions.lineBreakByCharacter(text, 3))
        assertEquals(text, textFunctions.lineBreakByCharacter(text, 0))

        val words = "one two three"
        assertEquals("one two \nthree", textFunctions.lineBreakByWords(words, 2))
    }

    @Test
    fun testSqueeze() {
        val text = "abc\ndef"
        // maxCharsPerLine = 10
        assertEquals("abcdef", textFunctions.squeeze(text, 10))
        // maxCharsPerLine = 2
        assertEquals("ab\ncd\nef", textFunctions.squeeze(text, 2))
    }

    @Test
    fun testPrependAppendLines() {
        val text = "a\nb"
        assertEquals(">a\n>b", textFunctions.prependLines(text, ">"))
        assertEquals("a<\nb<", textFunctions.appendLines(text, "<"))
    }
}
