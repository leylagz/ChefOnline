# ChefOnline 2.0 — React frontend

## Mac-də işə salmaq
1. IntelliJ-də ChefOnline Java backend-i Run edin (port 8080, PostgreSQL port 5433).
2. Əvvəlki frontend Terminalında Ctrl+C basaraq köhnə Vite serverini dayandırın.
3. ZIP-i Downloads qovluğunda açın. Terminalda:

```bash
cd ~/Downloads/ChefOnlineFrontend2
npm install
npm run dev
```

4. http://localhost:5173 ünvanını açın. Mövcud hesabınızla giriş edin.

Vite `/api` sorğularını `http://127.0.0.1:8080` ünvanına ötürür; Java kodu, database və CORS dəyişiklikləri tələb olunmur. Bu konfiqurasiya lokal demo üçündür. Production deployment ayrıca server/proxy və HTTPS tələb edir.

## Funksiyalar
- Giriş və qeydiyyat, şifrə göstər/gizlət, qeydiyyatda şifrə təsdiqi.
- Real inventar CRUD, resept tarixçəsi, bişirmə tarixçəsi və statuslar.
- AZ/EN/TR/RU interfeysi; yeni Gemini reseptləri və AI rəyləri seçilmiş dilə uyğun sorğulanır.
- 1–20 porsiya, nutrition, çatışmayan ərzaqlar, bişirməyə başlama və şəkil göndərmə.
- USD demo balansı, köçürmə və əməliyyat tarixçəsi, admin təsdiqləri.
- Profil adı və şifrə dəyişməsi, çıxış, dark mode, lokal profil şəkli.
- ID-lər avtomatik idarə edilir; əl ilə ID yazılmır.

## Məhdudiyyətlər
- Yemək şəkilləri dekorativ AI illüstrasiyalarıdır, konkret reseptin və ya istifadəçinin bişirdiyi yeməyin real şəkli deyil.
- Profil şəkli və görünüş/dil seçimi brauzerdə saxlanılır. E-poçtla unudulmuş şifrə bərpası backend-də mövcud deyil; düymə bunu açıq bildirir.
- Köhnə resept və AI mətnləri tərcümə edilmir. Backend-in xəta mesajları orijinal dildə görünə bilər. Bildirişlər yüklənmiş bişirmə statusları əsasında göstərilir; push notification deyil.
- Balanslar və mükafatlar demo USD-dir, real bank ödənişi yoxdur.
- Backend-də resept üçün fərdi ərzaq seçimi parametri yoxdur; bütün yararlı inventar nəzərə alınır.
- Backend tarixçələri səhifələnir, daha çox düyməsi növbəti səhifəni gətirir.
- Şifrə dəyişdikdə frontend çıxış edir, lakin əvvəl buraxılmış JWT tokenləri backend-də müddəti bitənədək etibarlı ola bilər.

## Yoxlama
JavaScript/JSX sintaksisi TypeScript parser ilə yoxlanıb. Bu mühitdə npm registry DNS bağlantısı alınmadığı üçün npm build və canlı API testi aparılmayıb. Mac-də `npm install`, `npm run build`, `npm run dev` ilə yoxlayın.
