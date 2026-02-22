package com.in2it.cats.adapter.util;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.StringWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

import org.graalvm.polyglot.Context;
import org.graalvm.polyglot.Value;
import org.springframework.http.HttpStatus;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.in2it.cats.adapter.enums.ScriptLanguage;
import com.in2it.cats.adapter.exception.CatsCustomException;
import com.in2it.cats.adapter.v2.dto.ScriptResponse;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class ScriptUtil {

	private static ObjectMapper objectMapper= new ObjectMapper();

    public static ScriptResponse executeScript(String script, Map<String, Object> inputData, ScriptLanguage language) {
        Instant start = Instant.now();

            return switch (language) {
                case PYTHON -> executePythonScript(script, inputData);
                case JAVASCRIPT -> executeJavaScriptScript(script, inputData);
                default -> throw new IllegalArgumentException("Unexpected value: " + language);
            };

    }


    public static ScriptResponse executePythonScript(String script, Map<String, Object> inputData){
        Instant start = Instant.now();
        ObjectMapper objectMapper = new ObjectMapper();
        StringWriter error = new StringWriter();

        try {
            // Log start
            log.info("Python script execution started, script: {}, and payload: {}", script, inputData);
            String messagePayload = (String)inputData.get("message");
            String fullScript = "rawMessage = '''" + messagePayload.replace("'", "\\'") + "'''\n" + script;
            ProcessBuilder builder = new ProcessBuilder("python3", "-c", fullScript);
            builder.redirectErrorStream(true);
            Process process = builder.start();
             log.info(" start checking python script ........");
            try (OutputStream os = process.getOutputStream()) {
                os.write(messagePayload.getBytes(StandardCharsets.UTF_8));
                os.flush();
            }
            log.info(" stop checking python script .........");
            StringBuilder output = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    output.append(line).append("\n");
                }
            }

            int exitCode = process.waitFor(30, TimeUnit.SECONDS) ? process.exitValue() : -1;
//            int exitCode = process.waitFor();

            if (exitCode != 0) {
                String errMsg = "Python script failed with exit code: " + exitCode;
                log.error(errMsg);
                long executionTime = Duration.between(start, Instant.now()).toMillis();
                return new ScriptResponse(false, null, errMsg, executionTime);
            }

            String resultString = output.toString().trim();
            log.info("Python script execution completed, response: {}", resultString);

            if (resultString.isEmpty()) {
                throw  new CatsCustomException(new IllegalArgumentException("result object is empty"),HttpStatus.BAD_REQUEST.toString(),"invalid.script");
            }

            Map<String, Object> result = objectMapper.readValue(
                resultString,
                objectMapper.getTypeFactory().constructMapType(Map.class, String.class, Object.class)
            );

            long executionTime = Duration.between(start, Instant.now()).toMillis();
            return new ScriptResponse(true, result, "", executionTime);

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new CatsCustomException(e, HttpStatus.BAD_REQUEST.toString(), "invalid.script");
        } catch (Exception e) {
            throw new CatsCustomException(new IllegalArgumentException(e),
                    HttpStatus.BAD_REQUEST.toString(),"invalid.script");
        }

    }


    private static CompletableFuture<Void> readStreamAsync(InputStream inputStream, Writer writer) {
        return CompletableFuture.runAsync(() -> {
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    writer.write(line);
                    writer.write("\n");
                }
            } catch (IOException e) {
                throw new RuntimeException("Error reading stream", e);
            }
        });
    }

    // Helper method for file cleanup
    private static void cleanupTempFile(Path file) {
        if (file != null) {
            try {
                Files.deleteIfExists(file);
            } catch (IOException ignored) {
                // Log this in production
            }
        }
    }

    public static ScriptResponse executeJavaScriptScript(String script, Map<String, Object> inputData) {
        Instant start = Instant.now();
        try {
        Map<String, Object> resultMap = new HashMap<>();
        Context context = Context.newBuilder("js").allowAllAccess(true).build();
            Map<String, Object> map = objectMapper.readValue((String)inputData.get("message"), new TypeReference<Map<String, Object>>() {});
            context.getBindings("js").putMember("rawMessage",(Map<String,String>)map.get("message"));

        Value result = context.eval("js", script);
        if(result == null || result.toString().equalsIgnoreCase("undefined")){
            throw  new CatsCustomException(new IllegalArgumentException("Validate the provided script"),HttpStatus.BAD_REQUEST.toString(),"invalid.script");
        }else
        {
            Map<String, Object> jsMap = result.as(Map.class);
            resultMap.putAll(jsMap);
        }

            long executionTime = Duration.between(start, Instant.now()).toMillis();
            return new ScriptResponse(true, resultMap, null, executionTime);

        } catch (Exception e) {
            throw  new CatsCustomException(new IllegalArgumentException(e),HttpStatus.BAD_REQUEST.toString(),"invalid.script");
        }
    }
    
    
    public static void flattenRecursive(JsonNode source, ObjectNode target) {

        if (source.isObject()) {

            Iterator<Map.Entry<String, JsonNode>> fields = source.fields();
            
            while (fields.hasNext()) {

                Map.Entry<String, JsonNode> entry = fields.next();

                String key = entry.getKey();

                JsonNode value = entry.getValue();
     
                if (value.isObject()) flattenRecursive(value, target);                  
                else target.set(key, value);
            }

        }

    }
}
