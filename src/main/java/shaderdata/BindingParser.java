package shaderdata;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import shaderdata.source.SourceCatalog;

/** Reads lines like "rsFrost = biome Snowy Forest, Twilight Glacier | smooth 3". */
final class BindingParser {
    private static final Pattern LINE = Pattern.compile("([A-Za-z]\\w*)\\s*=\\s*([\\w.]+)\\s*([^|]*)(?:\\|(.*))?");
    private static final Pattern SMOOTH = Pattern.compile("smooth\\s+(\\d+(?:\\.\\d+)?)");
    private static final int MAX_BINDINGS = 256;

    private final SourceCatalog catalog;

    BindingParser(SourceCatalog catalog) {
        this.catalog = catalog;
    }

    List<Binding> parse(InputStream in) throws IOException {
        List<Binding> bindings = new ArrayList<>();
        BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
        int number = 0;
        for (String line = reader.readLine(); line != null && bindings.size() < MAX_BINDINGS; line = reader.readLine()) {
            number++;
            String text = line.replace("\uFEFF", "").replaceFirst("#.*", "").trim();
            if (text.isEmpty()) continue;
            try {
                bindings.add(parseLine(text));
            } catch (IllegalArgumentException e) {
                ShaderData.LOG.warn("data.txt line {} is skipped: {}", number, e.getMessage());
            }
        }
        return bindings;
    }

    private Binding parseLine(String text) {
        Matcher line = LINE.matcher(text);
        if (!line.matches()) throw new IllegalArgumentException("expected \"uniform = source arguments | modifier\"");
        String modifier = line.group(4) == null ? "" : line.group(4).trim();
        boolean since = modifier.equals("since");
        return new Binding(line.group(1), catalog.create(line.group(2), line.group(3).trim()), since ? 0F : smoothSeconds(modifier), since);
    }

    private static float smoothSeconds(String modifier) {
        if (modifier.isEmpty()) return 0F;
        Matcher smooth = SMOOTH.matcher(modifier);
        if (!smooth.matches()) throw new IllegalArgumentException("unknown modifier \"" + modifier + "\"");
        return Float.parseFloat(smooth.group(1));
    }
}
