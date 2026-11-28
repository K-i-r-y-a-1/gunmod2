Как собрать:
1. Скачай официальный Forge MDK для 1.21.11: https://files.minecraftforge.net/
2. Распакуй MDK, УДАЛИ из него src/main/java/* и src/main/resources/META-INF/mods.toml
3. Скопируй папку src из этого архива поверх (pack.mcmeta из MDK оставь)
4. В gradle.properties MDK: mod_id=gunmod, mod_group_id=com.example.gunmod
5. ./gradlew build  ->  build/libs/*.jar в папку mods
