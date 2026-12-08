# ⚠️ [ARŞİVLENMİŞ PROJE] ZenDaire (Legacy Version)

> **DİKKAT:** Bu depo, **ZenDaire** Minecraft eklentisinin **eski (legacy) bir sürümüne** aittir. Proje artık bu depo üzerinden geliştirilmemekte ve güncellenmemektedir. Sadece referans ve arşiv amaçlı tutulmaktadır.

---

## 📖 Proje Hakkında

**ZenDaire**, Minecraft sunucuları (Spigot/Paper) için geliştirilmiş, daire/alan kontrolü ve hayatta kalma mekaniklerine dayalı özel bir mini-oyun (minigame) eklentisidir. Oyuncuların belirli fazlar boyunca hayatta kalmaya çalıştığı, takım kurabildiği, oyun içi marketi kullanabildiği ve özel eşyalarla rekabet ettiği dinamik bir oyun deneyimi sunar.

## ✨ Öne Çıkan Özellikler (Bu Sürümde Yer Alanlar)

- **Çoklu Arena ve Faz Sistemi:** Bağımsız yönetilebilen oyun arenaları (`GameArena`), dinamik oyun durumları (`GameState`) ve aşamalı oyun fazları (`GamePhase`).
- **Takım ve Sohbet Sistemi:** Oyuncuların GUI üzerinden takım seçebilmesi (`GuiTeamSelect`) ve takıma özel sohbet kanalı (`/teamchat`).
- **Oyun İçi Market ve Özel Eşyalar:** Oyun esnasında kullanılabilen market menüsü (`GuiShop`), özel yetenekli eşyalar (`SpecialItemsListener`), zıplama rampaları (`JumpPadListener`) ve fırlatılabilir özel nesneler (kar topu, yumurta vb.).
- **Destek / İzleyici Sistemi:** Oyuncuların oyuna veya diğer oyunculara destek olabilmesini sağlayan etkileşimli GUI (`GuiSupport`).
- **Otomatik Harita Yenileme:** Şematik desteği (`SchematicUtil`) ile oyun bitiminde arenaların otomatik olarak sıfırlanması.
- **PlaceholderAPI Entegrasyonu:** Skor tabloları (Scoreboard) ve sohbet eklentileri için özel placeholder desteği (`PlaceholderIntegration`).
- **Tam Özelleştirilebilir Yapı:** Mesajlar (`lang.yml`), menüler (`menu.yml`), market (`shop.yml`), dünyalar (`worlds.yml`) ve genel ayarlar (`config.yml`) için ayrı yapılandırma dosyaları.

## 🛠️ Komutlar

- `/join` - Mevcut bir oyuna katılır veya arena seçim menüsünü açar.
- `/leave` - Bulunulan oyundan ayrılır.
- `/select` - Takım seçim menüsünü açar.
- `/shop` - Oyun içi market menüsünü açar.
- `/support` - Destek menüsünü açar.
- `/teamchat` - Takım sohbetini açar/kapatır veya takıma mesaj gönderir.
- `/admin` - Arena oluşturma, düzenleme ve yönetim komutları (Yetki gerektirir).

## 📁 Proje Mimarisi

```text
com.softepen.zenDaire
├── command/        # Oyuncu ve yönetici komutları
├── configuration/  # YAML yapılandırma yöneticileri
├── gui/            # Envanter tabanlı kullanıcı arayüzleri (Arena, Market, Takım, Destek)
├── integration/    # PlaceholderAPI vb. dış eklenti entegrasyonları
├── listener/       # Oyun içi olay dinleyicileri (Hasar, Eşya, Sohbet, Zıplama Rampası)
├── manager/        # Arena, Önbellek (Cache), Dünya ve Market yöneticileri
├── model/          # Veri modelleri (Arena, Takım, Faz, Eşya, Ganimet)
└── util/           # Renk, Şematik, Eşya ve Loglama yardımcı sınıfları
```

## ⚙️ Kurulum ve Derleme (Arşiv Referansı)

Bu proje **Apache Maven** kullanılarak yapılandırılmıştır.

1. Depoyu klonlayın:
   ```bash
   git clone https://github.com/kullaniciadi/ZenDaire.git
   ```
2. Maven ile derleyin:
   ```bash
   mvn clean package
   ```
3. `target/` klasörü altında oluşan `.jar` dosyasını sunucunuzun `plugins/` dizinine atın.

---

_Geliştirici: Softepen / Niuren\_ — Bu depo salt okunur (read-only) olarak arşivlenmiştir._
