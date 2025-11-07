package com.example.cis4900.spring.template.service;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

final class ProductCategoryClassifier {

    private static final String CATEGORY_MISC = "Miscellaneous";
    private static final Map<String, String> KEYWORD_CATEGORY_MAP = buildKeywordMap();

    private ProductCategoryClassifier() {
        // Utility
    }

    static String classify(final String description) {
        if (description == null || description.isBlank()) {
            return CATEGORY_MISC;
        }

        return classifyNormalized(description.toLowerCase(Locale.US));
    }

    private static String classifyNormalized(final String normalizedDescription) {
        return KEYWORD_CATEGORY_MAP.entrySet().stream()
                .filter(entry -> normalizedDescription.contains(entry.getKey()))
                .map(Map.Entry::getValue)
                .findFirst()
                .orElse(CATEGORY_MISC);
    }

    private static Map<String, String> buildKeywordMap() {
        Map<String, String> map = new LinkedHashMap<>();

        addKeywords(map, "Home & Kitchen", "mug", "cup", "teapot", "kettle", "bowl", "plate", "saucer",
                "cutlery", "spoon", "fork", "knife", "napkin", "apron", "recipe");

        addKeywords(map, "Home & Decor", "candle", "lantern", "frame", "mirror", "clock", "cushion", "rug",
                "doormat", "plaque", "wall", "sign");
        addKeywords(map, "Lighting & Electrical", "light", "lampshade", "lamp");
        addKeywords(map, "Textiles & Linens", "pillow", "blanket", "throw", "towel");

        addKeywords(map, "Home Organization", "storage", "box", "crate", "basket", "drawer", "hanger");

        addKeywords(map, "Seasonal & Decor", "christmas", "xmas", "easter", "halloween");
        addKeywords(map, "Party Supplies", "party", "wedding", "birthday", "banner", "balloon");

        addKeywords(map, "Stationery & Gifts", "card", "notebook", "journal", "pencil", "pen", "eraser",
                "sharpener", "envelope", "stickers", "diary", "magnet", "poster");

        addKeywords(map, "Accessories", "bag", "purse", "wallet", "scarf", "hat", "glove", "sock", "belt",
                "umbrella", "keyring", "keychain");

        addKeywords(map, "Jewelry", "necklace", "bracelet", "ring", "earring", "brooch", "pendant");

        addKeywords(map, "Toys & Games", "toy", "game", "puzzle", "doll", "teddy");
        addKeywords(map, "Kids & Baby", "baby", "child", "nursery");

        addKeywords(map, "Garden & Outdoor", "garden", "plant", "flower", "seed", "planter", "bird", "outdoor",
                "wildlife");

        addKeywords(map, "Bath & Beauty", "soap", "lotion", "bath", "spa", "perfume", "cream");

        addKeywords(map, "Food & Beverage", "jam", "tea", "coffee", "chocolate", "snack");

        addKeywords(map, "DIY & Crafts", "craft", "kit", "sewing", "knit", "yarn", "fabric", "bead", "paint",
                "brush");

        addKeywords(map, "Travel & Luggage", "luggage", "suitcase", "passport", "travel");

        addKeywords(map, "Pets", "pet", "dog", "cat", "horse");

        addKeywords(map, "Sports & Outdoors", "sport", "yoga", "bike");

        addKeywords(map, "Electronics & Gadgets", "usb", "charger", "speaker", "radio");

        addKeywords(map, "Books & Media", "book", "magazine", "calendar");

        return map;
    }

    private static void addKeywords(final Map<String, String> map, final String category, final String... keywords) {
        for (String keyword : keywords) {
            map.put(keyword, category);
        }
    }
}

