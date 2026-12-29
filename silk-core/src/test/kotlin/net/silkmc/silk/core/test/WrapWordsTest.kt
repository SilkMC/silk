package net.silkmc.silk.core.test

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import net.silkmc.silk.core.text.wrapWords

class WrapWordsTest : FunSpec({
    test("wraps at spaces") {
        "the quick brown fox".wrapWords(10, true) shouldBe listOf("the quick", "brown fox")
    }

    test("cuts long words only if requested") {
        "a abcdefghij b".wrapWords(4, true) shouldBe listOf("a", "abcd", "efgh", "ij b")
        "a abcdefghij b".wrapWords(4, false) shouldBe listOf("a", "abcdefghij", "b")
    }

    test("keeps supplementary characters together when cutting long words") {
        "a😀bc".wrapWords(2, true) shouldBe listOf("a😀", "bc")
        "😀a".wrapWords(1, true) shouldBe listOf("😀", "a")
    }

    test("counts supplementary characters once when packing words") {
        "a 😀 b".wrapWords(3, false) shouldBe listOf("a 😀", "b")
    }

    test("empty string yields one empty line") {
        "".wrapWords(5, true) shouldBe listOf("")
    }
})