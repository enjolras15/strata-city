package city.strata;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class ScriptLanguageCheck {
    private static final String PACK = "/resourcepacks/shuumatsu/";
    private static final Pattern ARGUMENT = Pattern.compile("%%|%(?:(\\d+)\\$)?[sdf]");

    static void run() {
        JsonObject font = json(PACK + "assets/stratacity/font/shuumatsu.json");
        Set<Integer> glyphs = new HashSet<>();
        for (JsonElement row : font.getAsJsonArray("providers").get(0).getAsJsonObject().getAsJsonArray("chars")) {
            row.getAsString().chars().filter(c -> c != 0).forEach(c -> require(glyphs.add(c), "duplicate glyph"));
        }
        require(glyphs.size() == 85, "font inventory");
        require(ShuumatsuScript.encode("しゅうまつもじ").equals(json(PACK + "pack.mcmeta")
            .getAsJsonObject("language").getAsJsonObject("ja_gl").get("name").getAsString()), "language menu name");
        for (String namespace : new String[]{"minecraft", "stratacity"}) {
            String prefix = "assets/" + namespace + "/lang/";
            JsonObject english = json("/" + prefix + "en_us.json");
            JsonObject script = json(PACK + prefix + "ja_gl.json");
            require(script.keySet().equals(english.keySet()), "missing or stale keys in " + namespace);
            for (Map.Entry<String, JsonElement> entry : script.entrySet()) {
                String key = entry.getKey(), text = entry.getValue().getAsString();
                require(text.codePoints().noneMatch(c -> {
                    Character.UnicodeScript s = Character.UnicodeScript.of(c);
                    return s == Character.UnicodeScript.HAN || s == Character.UnicodeScript.KATAKANA
                        || s == Character.UnicodeScript.HIRAGANA || c == 'ー';
                }), "unconverted text in " + key);
                require(text.chars().filter(c -> c >= 0xeb00 && c <= 0xeb56).allMatch(glyphs::contains), "missing glyph in " + key);
                require(arguments(english.get(key).getAsString()).equals(arguments(text)), "format arguments in " + key);
                if (key.matches("(?:item|block)\\.minecraft\\.[^.]+")) {
                    require(text.length() <= 18, "long item name in " + key);
                }
            }
        }
        require(ShuumatsuScript.encode("パン").equals(ShuumatsuScript.encode("は\u309aん")), "kana search normalization");
        System.out.println("Script locale keys, format arguments, item lengths and bitmap coverage passed");
    }

    private static Set<Integer> arguments(String text) {
        Set<Integer> result = new HashSet<>();
        int next = 1;
        Matcher matcher = ARGUMENT.matcher(text);
        while (matcher.find()) {
            if (!matcher.group().equals("%%")) result.add(matcher.group(1) == null ? next++ : Integer.parseInt(matcher.group(1)));
        }
        return result;
    }

    private static JsonObject json(String path) {
        try (var in = Objects.requireNonNull(ScriptLanguageCheck.class.getResourceAsStream(path), path);
             var reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
            return JsonParser.parseReader(reader).getAsJsonObject();
        } catch (IOException e) {
            throw new AssertionError(path, e);
        }
    }

    private static void require(boolean pass, String message) {
        if (!pass) throw new AssertionError(message);
    }
}
