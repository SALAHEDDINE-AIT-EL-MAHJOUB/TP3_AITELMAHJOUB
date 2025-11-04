package ma.emsi.aitelmahjoub.tp3_aitelmahjoub.resources;


import java.util.List;

public record InfosTouristiques(
        String ville_ou_pays,
        List<String> endroits_a_visiter,
        String prix_moyen_repas
) {}
