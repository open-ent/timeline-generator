package net.atos.entng.timelinegenerator.security;

import org.junit.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.regex.*;
import java.util.stream.*;

import static org.junit.Assert.assertEquals;

/**
 * Une adresse qui porte @ResourceFilter sans @SecuredAction n'est PAS contrôlée : le filtre n'est jamais appelé.
 * Ce test échoue dès qu'une adresse est écrite ainsi.
 */
public class ControlesAppliquesTest {

    private static final Pattern FILTRE = Pattern.compile("@ResourceFilter\\((\\w+)\\.class\\)");

    @Test
    public void chaqueFiltreEstActif() throws IOException {
        final List<String> oublis = new ArrayList<>();
        final List<Path> sources;
        try (Stream<Path> fichiers = Files.walk(Paths.get("src/main/java"))) {
            sources = fichiers.filter(f -> f.toString().endsWith(".java")).collect(Collectors.toList());
        }
        for (Path source : sources) {
            final String code = new String(Files.readAllBytes(source), StandardCharsets.UTF_8)
                    .replaceAll("(?s)/\\*.*?\\*/", "").replaceAll("(?m)^\\s*//.*$", "");
            final Matcher filtre = FILTRE.matcher(code);
            while (filtre.find()) {
                // Annotations de la méthode : de la fin de la précédente jusqu'à « public ».
                final int debut = Math.max(code.lastIndexOf('}', filtre.start()), Math.max(code.lastIndexOf(';', filtre.start()), code.lastIndexOf('{', filtre.start())));
                final int fin = code.indexOf("public ", filtre.end());
                if (fin > 0 && !code.substring(debut + 1, fin).contains("@SecuredAction")) {
                    oublis.add(source.getFileName() + " : " + filtre.group(1));
                }
            }
        }
        assertEquals(Collections.emptyList(), oublis);
    }
}
