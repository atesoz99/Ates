package com.atesoz.vocab
import org.junit.Assert.*
import org.junit.Test
import java.io.ByteArrayInputStream
class VocabRulesTest {
 @Test fun acceptsCrossPlatformUnicodeDocuments(){for(kind in listOf("backup","sets","notes","collection"))assertTrue(VocabRules.validDocument("\uFEFF{\"application\":\"Vocab\",\"version\":1,\"kind\":\"$kind\",\"text\":\"die Katze · öğrenci · café\"}"))}
 @Test fun rejectsOtherAppsAndUnknownSchemas(){assertFalse(VocabRules.validDocument("{\"application\":\"Hesap\",\"version\":1,\"kind\":\"backup\"}"));assertFalse(VocabRules.validDocument("{\"application\":\"Vocab\",\"version\":2,\"kind\":\"backup\"}"));assertFalse(VocabRules.validDocument("{\"application\":\"Vocab\",\"version\":1,\"kind\":\"unknown\"}"));assertFalse(VocabRules.validDocument("not JSON"))}
 @Test fun stripsPathsButPreservesVocabExtension(){assertEquals("Deutsch.vocab",VocabRules.safeFilename("../../Deutsch.vocab"));assertEquals("Notes.vocab",VocabRules.safeFilename("C:\\temp\\Notes.vocab"));assertEquals("Vocab-backup.json",VocabRules.safeFilename("bad.exe"))}
 @Test fun readLimitDoesNotTruncateValidFiles(){val bytes="öğrenci".toByteArray();assertArrayEquals(bytes,VocabRules.readBounded(ByteArrayInputStream(bytes),bytes.size));try{VocabRules.readBounded(ByteArrayInputStream(bytes),bytes.size-1);fail("Accepted too much data")}catch(_:IllegalArgumentException){}}
}
