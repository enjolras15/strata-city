package city.strata;

import java.text.Normalizer;

public final class ShuumatsuScript {
    public static final String LANGUAGE = "ja_gl";
    public static final String NAME = encode("しゅうまつもじ");

    private ShuumatsuScript() {}

    public static String encode(String text) {
        String normalized = Normalizer.normalize(text, Normalizer.Form.NFC);
        StringBuilder out = new StringBuilder(normalized.length());
        for (int i = 0; i < normalized.length(); i++) {
            char c = normalized.charAt(i);
            if (c >= 'ァ' && c <= 'ヶ') c -= 0x60;
            if (c >= 'ぁ' && c <= 'ゖ') c = (char) (0xeb00 + c - 'ぁ');
            else if (c == 'ー') c = '\ueb56';
            out.append(c);
        }
        return out.toString();
    }
}
