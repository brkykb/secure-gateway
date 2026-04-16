# n8n Kurulum ve Kullanım Kılavuzu

Bu proje, dosya analiz sonuçlarını bildirmek için n8n kullanmaktadır. Otomasyonlarınızın kaybolmaması için Docker Compose ile kalıcı bir kurulum yapılmıştır.

## Başlatma

n8n'i arka planda başlatmak için proje dizininde şu komutu çalıştırın:

```bash
docker-compose up -d
```

## n8n Arayüzüne Erişim

n8n ayağa kalktıktan sonra tarayıcınızdan şu adrese gidebilirsiniz:
[http://localhost:5678](http://localhost:5678)

## Veri Kalıcılığı

Tüm workflow'larınız, credentials'larınız ve ayarlarınız projeniz içindeki `n8n_data` klasöründe saklanır. 
- Docker konteynerini silseniz bile bu klasör durduğu sürece verileriniz güvendedir.
- Farklı bir bilgisayara geçerken bu klasörü de projeyle birlikte taşımanız yeterlidir.

## Durdurma

n8n'i durdurmak için:

```bash
docker-compose stop
```

Konteyneri tamamen kaldırmak için (verileriniz `n8n_data` içinde kalmaya devam eder):

```bash
docker-compose down
```

## Webhook URL
Spring Boot uygulaması bildirimleri şu adrese gönderir:
`http://localhost:5678/webhook/dosya-durum`

Bu webhook'u n8n içinde "Webhook" node'u kullanarak dinleyebilirsiniz (HTTP Method: POST).
