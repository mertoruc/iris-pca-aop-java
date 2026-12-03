# Iris Veri Seti Üzerinde PCA Analizi ve AOP Tabanlı Performans İzleme

**Proje Ekibi:**
* **Ömer Kurç** - 1250505038
* **Muhammet Mert Oruç** - 1250505077

---

Bu proje, makine öğrenmesinde boyut indirgeme amacıyla kullanılan **Temel Bileşenler Analizi (PCA)** yöntemini **Iris veri seti** üzerinde uygular ve tüm uygulama sürecini **Aspect Oriented Programming (AOP)** yaklaşımıyla izler, doğrular, loglar ve performans açısından analiz eder.

## Projenin Amacı ve Kapsamı

### Iris Veri Seti ve PCA İşlemleri
* **Veri Seti Yükleme:** 150 gözlem ve 4 özellikten (`sepal length`, `sepal width`, `petal length`, `petal width`) oluşan Iris veri seti yüklenir; `setosa`, `versicolor` ve `virginica` sınıflarının dağılımı özetlenir.
* **Veri Ön İşleme:** Eksik (`NaN`) değer kontrolü ve sütun ortalaması ile doldurma işleminin ardından, özellikler arasındaki ölçek farkını ortadan kaldırmak için **Z-score standardizasyonu** uygulanır.
* **PCA Uygulaması:** Standartlaştırılmış veri matrisi üzerinden kovaryans matrisi oluşturulur. **Jacobi özdeğer ayrışması** algoritması ile özdeğer ve özvektörler hesaplanarak açıklanan varyans oranlarına göre sıralanır ve veri ilk $k$ temel bileşen üzerine projekte edilir.
* **Görselleştirme:** Elde edilen 2 boyutlu projeksiyon (PC1 vs PC2 dağılım grafiği) ve bileşenlerin açıkladığı varyans oranları (çubuk grafik), iki panelli **SVG** (`iris_pca_analiz.svg`) dosyası olarak oluşturulur.

### AOP (Aspect Oriented Programming) İşlemleri
Java Dynamic Proxy (`InvocationHandler`) kullanılarak servis çağrıları merkezi bir kesişen ilgi (cross-cutting concern) katmanından geçirilir:
* **Veri Doğrulama:** Metod çağrıları öncesinde veri seti boyutları, matris geçerliliği ve bileşen sayısı ($1 \le nComponents \le m$) kontrol edilir.
* **Zamanlama Ölçümü:** `System.nanoTime()` kullanılarak her metod çağrısının yürütme süresi milisaniye (ms) cinsinden ölçülür.
* **İşlem Adımlarının Loglanması:** Milisaniye hassasiyetli zaman damgasıyla metod başlangıç, doğrulama, bitiş ve hata kayıtları hem konsola hem de `aop_execution.log` dosyasına yazılır.
* **Hata Yönetimi:** Çalışma zamanında oluşan istisnalar yakalanarak `ERROR` seviyesinde loglanır ve performans tablosuna kaydedilir.
* **Performans Metriklerinin Toplanması:** Tüm metod çağrılarına ait süre (ms), bellek değişimi (KB) ve durum bilgileri tablo halinde raporlanır.

## Kurulum ve Çalıştırma

### Gereksinimler
* Java Development Kit (JDK) 11 veya üzeri

### Derleme ve Çalıştırma Komutları
```bash
javac -encoding UTF-8 IrisPcaAopApp.java
java -Dfile.encoding=UTF-8 IrisPcaAopApp
