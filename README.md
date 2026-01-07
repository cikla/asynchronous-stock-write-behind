# ⚡ Asynchronous Stock Write-Behind (Flash Sale Demo)

[🇬🇧 Switch to English](README_EN.md)

Bu proje, yüksek yoğunluklu trafik altındaki stok yönetimi (Flash Sale / Şok Satış) senaryolarında **Geleneksel Veritabanı Kilitleme (Pessimistic Locking)** ile **Redis Atomik Operasyonları** arasındaki performans farkını göstermek için hazırlanmış bir demo uygulamasıdır. Ayrıca karşılaştırma için **Optimistic Locking** yöntemi de eklenmiştir.

## 🎯 Amaç

Bir e-ticaret sitesinde binlerce kullanıcının aynı anda tek bir ürünü almaya çalıştığı senaryolarda:
1.  **DB Locking (Kötü Yöntem):** Veritabanında satır kilitleme yapıldığında sistemin nasıl tıkandığını ve yanıt sürelerinin uzadığını göstermek.
2.  **Optimistic Locking (Çakışmalı Yöntem):** Kilitleme olmadan ancak versiyon kontrolü ile yapılan işlemlerde, yüksek trafik altında kullanıcıların çoğunun "Hata" aldığını göstermek.
3.  **Redis (İyi Yöntem):** Redis'in tek iş parçacıklı (single-threaded) yapısını ve atomik `DECR` komutunu kullanarak, kilitleme olmadan yüksek hızlı ve sorunsuz stok yönetimini kanıtlamak.

## 🏗️ Mimari

Proje Spring Boot üzerinde üç farklı yaklaşım sunar:

*   **Pessimistic Lock (`/api/sale/db/{id}`)**: PostgreSQL üzerinde `SELECT ... FOR UPDATE` kullanarak veri tutarlılığını sağlar ancak dar boğaz yaratır. Herkesi sıraya dizer.
*   **Optimistic Lock (`/api/sale/optimistic/{id}`)**: `@Version` kullanarak veritabanı seviyesinde çakışma kontrolü yapar. Hızlıdır ancak aynı anda gelenlerden sadece 1'i başarılı olur, diğerleri hata (409 Conflict) alır.
*   **Redis Atomic (`/api/sale/redis/{id}`)**: Redis üzerinde stok sayısını tutar ve bellekte atomik işlem yapar. Son derece hızlı ve hatasızdır.

## 🚀 Kurulum ve Çalıştırma

Bu projeyi yerel bilgisayarınızda çalıştırmak için **Docker**, **Java 17+** ve **Maven** gereklidir.

### 1. Altyapıyı Başlatın
PostgreSQL ve Redis'i Docker ile ayağa kaldırın:
```bash
docker-compose up -d
```

### 2. Uygulamayı Başlatın
```bash
./mvnw spring-boot:run
# veya Maven yüklü ise:
mvn spring-boot:run
```
Uygulama `http://localhost:8080` adresinden çalışacaktır.
Başlangıçta veritabanına ve Redis'e **"iPhone 15" (ID: 1)** ürünü **100 adet** stokla eklenir.

## 🧪 Nasıl Test Edilir?

Demo içerisinde yerleşik bir görsel pano (Dashboard) ve yük testi aracı bulunur.

### 1. Dashboard (Görsel Takip)
Tarayıcınızda `http://localhost:8080` adresine gidin. Anlık stok durumunu buradan izleyebilirsiniz.

### 2. Yük Testi (Load Test)
Proje kök dizininde bulunan basit Java yük testi aracını kullanarak sistemi zorlayabilirsiniz.

Önce derleyin:
```bash
javac LoadTester.java
```

**Senaryo 1: Veritabanı Kilitleme (Yavaş)**
Veritabanı üzerinden 1000 istek gönderin:
```bash
java LoadTester db
```
*   **Beklenen Sonuç:** Yavaş işlem süreleri, düşük saniye başına istek (RPS), Dashboard'da yavaş stok düşüşü.

**Senaryo 2: Optimistic Lock (Bol Hatalı)**
Uygulamayı yeniden başlatın ve Optimistic yöntemini deneyin:
```bash
java LoadTester optimistic
```
*   **Beklenen Sonuç:** Pessimistic'ten daha hızlıdır ancak isteklerin %90+'ı **"Failed"** olarak işaretlenir.

**Senaryo 3: Redis (Hızlı ve Hatasız)**
Uygulamayı yeniden başlatın (stokları sıfırlamak için) ve Redis üzerinden 1000 istek gönderin:
```bash
java LoadTester redis
```
*   **Beklenen Sonuç:** Anında yanıt, çok yüksek RPS, Dashboard'da anlık stok bitişi.

## 📝 Teknik Detaylar

| Özellik | DB (Pessimistic) | DB (Optimistic) | Redis (Atomic) |
|---------|------------------|-----------------|----------------|
| **Teknoloji** | PostgreSQL | PostgreSQL | Redis |
| **Mekanizma** | Row Lock | Versioning | Atomic Decrement |
| **Concurrency** | Düşük (Sıra) | Yüksek (Çakışma) | Yüksek (Non-blocking) |
| **Hata Riski** | Timeout | **409 Conflict** | Yok |
| **Performans** | ~90 Req/Sec | ~200 Req/Sec | ~600+ Req/Sec |

---
