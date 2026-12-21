# Acamay Music — Android başlangıç projesi

Bu proje telefon hafızasındaki ses dosyalarını listeleyen, Media3 ile oynatan ve Android Auto'nun MediaLibraryService üzerinden medya kitaplığına bağlanmasını hedefleyen Kotlin başlangıç uygulamasıdır.

## Telefonla APK oluşturma

1. Bu ZIP'i açın.
2. GitHub hesabınızda `AcamayMusic` adında yeni bir depo oluşturun.
3. ZIP içindeki dosyaları depo köküne yükleyin (klasörün içindeki dosyalar doğrudan kökte olmalı).
4. GitHub deposunda **Actions** sekmesini açın.
5. `Build Acamay Music APK` iş akışını seçip **Run workflow** çalıştırın.
6. İşlem tamamlanınca çalışmanın altındaki **Artifacts** bölümünden `Acamay-Music-debug` dosyasını indirin.
7. ZIP içindeki `app-debug.apk` dosyasını telefona kurun.

## Önemli notlar

- Bu kaynak paketi ilk geliştirme iskeletidir; burada APK derlenmiş veya gerçek cihazda test edilmiş değildir.
- Android Auto'da görünürlük, cihaz/araç uyumluluğu ve Google'ın araç uygulaması kalite koşullarına uygun test gerektirir. Android Auto'nun araç ekranı uygulamayı onaylamadan görünürlük garanti edilemez.
- Android Auto entegrasyonu `MediaLibraryService`/`MediaLibrarySession` temelindedir. Telefon uygulaması ve medya kütüphanesi ilk sürüm kapsamındadır.
- İlk sürümde yalnızca cihazın ortak medya koleksiyonundaki müzikler listelenir. Bazı klasörlerdeki dosyalar Android tarafından müzik olarak tanınmayabilir.
- Paket debug imzalıdır. Dağıtım için ayrıca güvenli release imzası gerekir.
- `targetSdk` ve bağımlılık sürümleri yayın öncesi güncel Android gereksinimlerine göre gözden geçirilmelidir.
