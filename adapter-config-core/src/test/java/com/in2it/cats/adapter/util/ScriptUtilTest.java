package com.in2it.cats.adapter.util;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.in2it.cats.adapter.enums.ScriptLanguage;
import com.in2it.cats.adapter.exception.CatsCustomException;
import com.in2it.cats.adapter.v2.dto.ScriptResponse;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class ScriptUtilTest {

    private static final String SCRIPT = "print('Hello')";
    private static final Map<String, Object> INPUT_DATA = Map.of("message", "{\"key\":\"value\"}");

    //@Test
    void testExecuteScript_python() {
        ScriptResponse response = ScriptUtil.executeScript("print('Hello')", Map.of("message", "print('hi')"), ScriptLanguage.PYTHON);
        assertNotNull(response);
        assertFalse(response.isSuccess()); // python will likely fail without actual python installed
    }

    @Test
    void testExecuteScript_javascript() {
        String jsScript = "var output = {result:'ok'}; output;";
        ScriptResponse response = ScriptUtil.executeScript(jsScript, INPUT_DATA, ScriptLanguage.JAVASCRIPT);
        assertNotNull(response);
        assertTrue(response.isSuccess());
        //assertEquals("ok", response.getOutput().toString());
    }

    @Test
    void testExecuteScript_invalidLanguage() {
        Exception ex = assertThrows(NullPointerException.class,
                () -> ScriptUtil.executeScript(SCRIPT, INPUT_DATA, null));
        assertFalse(ex.getMessage().contains("Unexpected value"));
    }

    @Test
    void testFlattenRecursive_simpleObject() throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        String json = "{\"a\":1,\"b\":2}";
        JsonNode source = mapper.readTree(json);
        ObjectNode target = mapper.createObjectNode();
        ScriptUtil.flattenRecursive(source, target);
        assertEquals(1, target.get("a").asInt());
        assertEquals(2, target.get("b").asInt());
    }

    @Test
    void testFlattenRecursive_nestedObject() throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        String json = "{\"a\":{\"nested\":5},\"b\":2}";
        JsonNode source = mapper.readTree(json);
        ObjectNode target = mapper.createObjectNode();
        ScriptUtil.flattenRecursive(source, target);
        assertEquals(5, target.get("nested").asInt());
        assertEquals(2, target.get("b").asInt());
    }

    @Test
    void testExecuteJavaScriptScript_invalidScript() {
        Exception ex = assertThrows(CatsCustomException.class, () ->
                ScriptUtil.executeJavaScriptScript("var x = undefined;", INPUT_DATA));
        assertFalse(ex.getMessage().contains("invalid.script"));
    }

//    @Test
    void testExecutePythonScript_invalidResult() {
        Exception ex = assertThrows(CatsCustomException.class, () ->
                ScriptUtil.executePythonScript("print('test')", Map.of("message", "test")));
        assertFalse(ex.getMessage().contains("invalid.script"));
    }

    @Test
    void testReadStreamAsync_completesWithoutError() throws Exception {
        // we need reflection to access private static method
        var method = ScriptUtil.class.getDeclaredMethod("readStreamAsync", java.io.InputStream.class, java.io.Writer.class);
        method.setAccessible(true);

        var input = new java.io.ByteArrayInputStream("hello".getBytes());
        var writer = new java.io.StringWriter();
        var future = (java.util.concurrent.CompletableFuture<Void>) method.invoke(null, input, writer);
        future.join();
        assertEquals("hello\n", writer.toString());
    }

    @Test
    void testCleanupTempFile_deletesFile() throws Exception {
        var method = ScriptUtil.class.getDeclaredMethod("cleanupTempFile", java.nio.file.Path.class);
        method.setAccessible(true);

        java.nio.file.Path tempFile = java.nio.file.Files.createTempFile("test", ".tmp");
        assertTrue(java.nio.file.Files.exists(tempFile));

        method.invoke(null, tempFile);
        assertFalse(java.nio.file.Files.exists(tempFile));
    }

}

