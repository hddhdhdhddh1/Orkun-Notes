# Orkun Notes Android

## Eklenen yerel bileşenler
- Android ana ekran widget'ı: dört son notu gösterir, dokunulduğunda uygulamayı açar.
- WidgetBridge Capacitor eklentisi, uygulama notları değiştikçe widget içeriğini yeniler.
- Google Drive `appDataFolder` yedekleme/geri yükleme eklentisi, OAuth 2.0 Authorization Code + PKCE kullanır.
- Ses kaydı web katmanında MediaRecorder ile durdurulana kadar sürer; 5 saniyelik parçalarla tamponlanır.
- JSON cihaz yedeği/geri yüklemesi notlar ve IndexedDB eklerini içerir.

## GitHub'a yükleme
ZIP içeriğini deponun kök dizinine çıkarın ve tüm dosyaları commit edin. Actions > APK olustur > Run workflow ile derleyin.

## Google Drive için ZORUNLU OAuth kurulumu
Google OAuth istemci kimliği olmadan Drive erişimi mümkün değildir. Bu nedenle gerçek kimlik bilgisi uydurulmamıştır.
1. Google Cloud Console'da proje açın ve Google Drive API'yi etkinleştirin.
2. Google Auth Platform / OAuth consent screen yapılandırmasını tamamlayın.
3. Android OAuth client oluşturun. Application ID: `com.orkun.notes`.
4. İlk derleme sonrası kullanılan debug imza anahtarının SHA-1 değerini Google Cloud Console'daki Android istemcisine ekleyin. Üretim imzası kullanacaksanız onun SHA-1 değerini de tanımlayın.
5. GitHub deposunda Settings > Secrets and variables > Actions > New repository secret:
   - Name: `GOOGLE_OAUTH_CLIENT_ID`
   - Value: Android OAuth client ID.
6. Workflow'u yeniden çalıştırın.

OAuth secret tanımlanmadan Drive butonları açık bir hata verir; bu beklenen durumdur. Google hesabı parolası uygulamaya yazılmaz.

## Bilinen teknik sınırlar
- Drive yedeklemesi JSON + Base64 ek dosyaları kullanır. Çok büyük ses/video arşivleri için resumable upload gerekir.
- Drive token yenileme otomasyonu bu başlangıç sürümünde yoktur; erişim token'ı geçersizleşirse yeniden Google bağlantısı gerekir.
- Android widget görünümü sistem başlatıcısının yerleşimine bağlıdır.
- Android Gradle Plugin / Capacitor 8 sürümleri zamanla değişebilir; Actions build çıktısı ile doğrulanmalıdır.
