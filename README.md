<div align="center">

# ☢️ GeoNTM

**Industrie nucléaire, satellites, missiles et radioactivité** pour Geoventure-MC (fork LGPL de NTM-Continuum).

![Version](https://img.shields.io/badge/Version-0.1.22-f59e0b?style=flat-square) ![Minecraft](https://img.shields.io/badge/Minecraft-1.20.1-brightgreen?style=flat-square) ![Forge](https://img.shields.io/badge/Forge-47.4.x-ea580c?style=flat-square) ![Licence](https://img.shields.io/badge/Licence-LGPL-38bdf8?style=flat-square)

[Site](https://geoventure.fr) · [Rejoindre](https://geoventure.fr/join) · [Wiki](https://geoventure.fr/guide) · [Discord](https://discord.gg/GYc4rpSfgy)

</div>

---

GeoNTM apporte à [Geoventure](https://geoventure.fr) une industrie nucléaire, des satellites, des missiles et une vraie radioactivité par zones. C'est un mod Forge 1.20.1 de la même famille que GeoMods, GeoWarfare, GeoCuisine et GeoDecor.

Il part de [NTM-Continuum](https://github.com/Warfactory-Official/NTM-Continuum) 1.0.6, lui-même issu de HBM's Nuclear Tech Mod, et le recentre sur nos besoins : moins de contenu, nos ressources, notre progression et nos interfaces.

> **État : en production (v0.1.22+).** Déployé sur le réseau [Geoventure](https://geoventure.fr) et intégré au modpack officiel du [Nexus Launcher](https://geoventure.fr/join), relié à `GeoMods` (protection de pays, radioactivité et combinaisons spatiales).

## Ce que nous visons

- **Satellites** : modules à fabriquer, lancement, satellites visibles en jeu, liés à la course à l'espace.
- **Missiles** : plusieurs types, soumis aux règles de guerre de Geoventure.
- **Radioactivité** : zones réelles, protection et décontamination.
- **Machines et réacteurs** : des chaînes complexes, débloquées par les âges, la R&D et les schémas.
- **Ressources maîtrisées** : les ressources Geoventure sur Terre, quelques ajouts, et des matières rares accessibles seulement par fusée.

## Documents

| Document | Contenu |
|---|---|
| [Plan de travail](docs/PLAN.md) | Étapes, architecture et règles du projet |
| [Périmètre](docs/PERIMETRE.md) | Ce qu'on garde, simplifie, remplace ou retire |
| [Détail du contenu](docs/perimetre/contenu.csv) | La décision pour chaque bloc et chaque objet |
| [Licences et crédits](NOTICE.md) | Origine du code et obligations |
| [README d'origine](docs/NTM-CONTINUUM-README.md) | Documentation de NTM-Continuum |

## Dépôts liés

- [GeoCore](https://github.com/Geoventure-MC/GeoCore) : bibliothèque commune, fork de Golem Core compatible Mohist.
- [geoMods](https://github.com/Geoventure-MC/geoMods) : mod principal de Geoventure.

## Construire

Java 17 ou plus. Les deux dépôts doivent être côte à côte :

```bash
git clone https://github.com/Geoventure-MC/GeoCore.git
git clone https://github.com/Geoventure-MC/GeoNTM.git
cd GeoCore && ./gradlew chiseledBuild
cd ../GeoNTM && ./gradlew :1.20.1-forge:build
```

Le jar se trouve dans `versions/1.20.1-forge/build/libs/`. La compilation est aussi lancée par GitHub Actions.

## Licence

LGPL-3.0, comme le projet d'origine. Voir [NOTICE.md](NOTICE.md).

## Attribution & licence

Adapté et maintenu par **Peterdu1109 — GeoVenture** (<https://geoventure.fr>) à partir de **HBM's Nuclear Tech Mod / NTM-Continuum (GPL-3.0)**.
La licence et les droits d'auteur d'origine (voir `LICENSE`) sont intégralement préservés. Voir [NOTICE.md](NOTICE.md).
