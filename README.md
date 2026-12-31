# Gökkubbe

Telefonu gökyüzüne çevirince o yöndeki yıldızları, takımyıldızları ve gezegenleri gösteren cep planetaryumu.
**Canlı önizleme:** https://semihuzel.github.io/Gokkubbe/

Kotlin ve Jetpack Compose ile yazıldı. İnternet izni istemez.

## Çalıştırma
1. Android Studio'da **Open** ile bu klasörü aç ve Gradle eşitlemesini bekle (ilk seferde internet gerekir).
2. Android 8.0 (API 26) veya üstü bir telefon ya da emülatör seçip **Run** düğmesine bas.
3. Emülatörde gökyüzünü fareyle sürükle. Telefonda **Telefonu tut** düğmesine basıp telefonu göğe çevir.

## Testler
`gradlew testDebugUnitTest`

## Klasörler
- `astro/` Yıldız zamanı, gezegen, Ay ve Güneş hesapları
- `data/` Yıldız ve takımyıldız kataloğu
- `ui/` Compose ekranları ve gökyüzü çizimi
- `docs/` Tarayıcıda çalışan sürüm (`dene.html`), tanıtım sayfası ve APK
- `SkyViewModel.kt` Uygulamanın durumu, zaman, kamera ve gözlem defteri

Not: Dokunulabilen yıldızlar gerçek konumlarındadır. Arka plandaki sönük noktalar ve kayan yıldızlar temsilidir.

Semih Uzel, 2026
