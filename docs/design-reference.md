# KLAR design reference notes

Source inspected: https://github.com/MetrolistGroup/Metrolist

Metrolist describes itself as a Material Design YouTube Music client and explicitly uses Material 3 Expressive design. Its Compose code uses expressive Material 3 themes, dynamic/seeded color schemes, surfaceContainer tonal hierarchy, large rounded shapes, floating navigation, expressive motion, and adaptive navigation patterns. Relevant source paths include:

- `shared/src/commonMain/kotlin/com/metrolist/shared/ui/theme/CommonTheme.kt`
- `shared/src/commonMain/kotlin/com/metrolist/shared/ui/theme/Shapes.kt`
- `shared/src/commonMain/kotlin/com/metrolist/shared/ui/navigation/FloatingNavigationBar.kt`
- `shared/src/commonMain/kotlin/com/metrolist/shared/ui/navigation/AdaptiveNavigationScaffold.kt`
- `shared/src/commonMain/kotlin/com/metrolist/shared/ui/design/expressive/components/ExpressiveMiniPlayer.kt`

KLAR applies the design language without copying source code: large tonal surfaces, 18–32dp rounded corners, floating pill navigation, material surface hierarchy, and restrained transitions.

Product correction requested by the user: KLAR is a German-learning companion, not a generic private AI companion or alter ego. It should teach like a friendly German-speaking friend. Learning should mix story-based context, DW Nicos Weg-style structured progression, Easy German-style conversational language, Language Transfer-style explanations, Anki/frequency vocabulary recall, and Seedlang-style contextual practice. Personalization should select the next useful method from the learner’s level, interests, conversations, mistakes, and pace.
