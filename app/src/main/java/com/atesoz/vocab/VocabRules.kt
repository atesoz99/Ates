package com.atesoz.vocab

import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.InputStream

object VocabRules {
    fun validDocument(content:String):Boolean = runCatching {
        require(content.toByteArray(Charsets.UTF_8).size<=25*1024*1024)
        val json=JSONObject(content.removePrefix("\uFEFF"))
        json.optString("application")=="Vocab"&&json.optInt("version")==1&&json.optString("kind") in setOf("backup","sets","notes","collection")
    }.getOrDefault(false)
    fun safeFilename(value:String):String {
        val name=value.substringAfterLast('/').substringAfterLast('\\').replace(Regex("[\\p{Cntrl}]")," ").take(180).trim()
        return if(name.isNotBlank()&&(name.endsWith(".json")||name.endsWith(".vocab")))name else "Vocab-backup.json"
    }
    fun readBounded(input:InputStream,max:Int):ByteArray {
        val out=ByteArrayOutputStream();val buffer=ByteArray(8192)
        while(true){val n=input.read(buffer);if(n<0)break;require(out.size()+n<=max){"File too large"};out.write(buffer,0,n)}
        return out.toByteArray()
    }
}
