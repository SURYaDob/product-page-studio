package com.productpage.studio.validation;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class BlockValidator {
    private final ObjectMapper mapper = new ObjectMapper();
    private static final Set<String> TYPES = Set.of("comparisonTable", "imageCarousel", "threeStepGuide");

    public void validate(String contentJson) {
        JsonNode root;
        try {
            root = mapper.readTree(contentJson);
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid JSON content");
        }
        if (!root.isArray()) throw new IllegalArgumentException("Content must be an array of blocks");
        for (JsonNode block : root) {
            if (!block.isObject()) throw new IllegalArgumentException("Each block must be an object");
            if (!block.has("type") || !block.get("type").isTextual()) throw new IllegalArgumentException("Block missing type");
            String type = block.get("type").asText();
            if (!TYPES.contains(type)) throw new IllegalArgumentException("Unknown block type: " + type);
            if (!block.has("data") || !block.get("data").isObject()) throw new IllegalArgumentException("Block missing data");
            validateData(type, block.get("data"));
        }
    }

    private void validateData(String type, JsonNode data) {
        switch (type) {
            case "comparisonTable" -> {
                if (!data.has("title") || !data.get("title").isTextual()) throw new IllegalArgumentException("comparisonTable requires title");
                if (!data.has("rows") || !data.get("rows").isArray()) throw new IllegalArgumentException("comparisonTable requires rows array");
            }
            case "imageCarousel" -> {
                if (!data.has("images") || !data.get("images").isArray() || data.get("images").size() == 0)
                    throw new IllegalArgumentException("imageCarousel requires non-empty images array");
            }
            case "threeStepGuide" -> {
                if (!data.has("steps") || !data.get("steps").isArray() || data.get("steps").size() != 3)
                    throw new IllegalArgumentException("threeStepGuide requires exactly 3 steps");
            }
        }
    }

    public ObjectMapper mapper() { return mapper; }
}
