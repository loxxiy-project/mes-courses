# Mes courses sèche

Appli Android perso : liste de courses de la semaine, recettes du jour avec grammages et valeurs nutritionnelles, et stock qui passe d'une semaine à l'autre.

- `app/` : l'appli Android. Elle affiche `app/src/main/assets/index.html` et lit les données de `data/` sur GitHub.
- `data/current.json` : la semaine en cours. `data/week-AAAA-MM-JJ.json` : le plan d'une semaine. `data/stock.json` : le stock.
- Chaque modification de `app/` reconstruit l'APK (onglet Actions), qui est publié dans **Releases**.
- Les données de `data/` changent chaque semaine sans reconstruire l'APK : l'appli les recharge à chaque ouverture.
