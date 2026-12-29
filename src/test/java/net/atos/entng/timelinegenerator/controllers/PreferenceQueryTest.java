package net.atos.entng.timelinegenerator.controllers;

import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Les requêtes au graphe doivent nommer leurs paramètres « $id » : ArcadeDB refuse « {id} »
 * (Deprecated syntax: legacy parameter), et l'appelant ne voit qu'un résultat vide.
 */
public class PreferenceQueryTest {

    @Test
    public void lesParametresUtilisentLaFormeAccepteeParArcadeDb() {
        final String[] requetes = { TimelineController.PREFERENCE_QUERY };
        for (final String requete : requetes) {
            assertFalse(requete, requete.matches("(?s).*\\{\\s*\\w+\\s*}.*"));
            assertTrue(requete, requete.contains("$"));
        }
    }
}
