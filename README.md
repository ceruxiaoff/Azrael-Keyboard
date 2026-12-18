# Azrael Keyboard

Projet de clavier Android Azrael.

## Compilation automatique de l'APK

Le dépôt contient un workflow GitHub Actions (`.github/workflows/build.yml`).

1. Ouvrir l'onglet **Actions** du dépôt GitHub.
2. Sélectionner **Build APK**.
3. Cliquer sur **Run workflow** (ou pousser une modification).
4. Une fois la compilation terminée, ouvrir l'exécution réussie.
5. Télécharger l'artefact **Azrael-Keyboard-APK**.

L'APK de débogage se trouve dans l'artefact sous `app-debug.apk`.

## Compilation locale

Prérequis : JDK 17 et Gradle 8.7 avec le SDK Android configuré.

```bash
gradle assembleDebug
```

Sortie : `app/build/outputs/apk/debug/app-debug.apk`.
