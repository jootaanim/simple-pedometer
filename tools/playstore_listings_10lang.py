#!/usr/bin/env python3
"""초간단만보기 Play Store 등록 문구 10개 언어 생성기.

출력:
  /workspace/downloads/pedometer-store-v1.0.0/playstore_listings_10lang.json
  /workspace/downloads/pedometer-store-v1.0.0/playstore_listings_10lang.md
제한: 제목 30자, 간단한 설명 80자, 자세한 설명 4,000자, 출시 노트 500자.
"""
import json
import os

STORE = "/workspace/downloads/pedometer-store-v1.0.0"
OUT_JSON = os.path.join(STORE, "playstore_listings_10lang.json")
OUT_MD = os.path.join(STORE, "playstore_listings_10lang.md")
PKG = "com.jootaanim.pedometer"
VERSION = "1.0.0"
VERSION_CODE = 1
PRIVACY = "https://jootaanim.github.io/simple-pedometer/privacy-policy.html"
CONTACT = "https://jootaanim.github.io/simple-pedometer/contact.html"
EMAIL = "psdus0331@gmail.com"

KO_FULL = """로그인도, 전면광고도 없이 하루 걸음 수를 큰 숫자와 원형 목표 링 하나로 보여 주는 만보기무료어플, 초간단만보기입니다.

GPS 를 쓰지 않고 기기 내장 걸음 센서만 사용해 배터리를 아끼는 걸음수 측정기예요. 앱을 열면 오늘 걸음 수·거리·칼로리·걷기 시간이 한 화면에 바로 보입니다.

■ 오늘 걸음 수, 한눈에
• 큰 숫자와 원형 목표 링으로 오늘 걸음 수와 달성률을 보여 줘요
• 목표까지 남은 걸음 수를 알려 주고, 목표를 채우면 🎉 목표 달성 배지가 떠요
• 보폭(cm)과 체중(kg)을 넣으면 거리(km)·칼로리(kcal)·걷기 시간을 자동으로 계산해요

■ GPS 없이 배터리 절약
• 위치 권한과 GPS 를 전혀 사용하지 않아요
• 기기 내장 걸음 센서(TYPE_STEP_COUNTER)를 먼저 사용하고, 센서가 없는 기기는 가속도계 리듬 필터로 걸음을 세요
• 흔들기·차량 이동처럼 걷기가 아닌 움직임은 리듬 필터로 걸러 오측을 줄여요
• 걸음 민감도를 낮음·보통·높음으로 고를 수 있어요

■ 일별 · 주별 · 월별 기록 그래프
• 최근 7일(일별), 8주(주별), 6개월(월별) 걸음 수를 막대로 한눈에 봐요
• 기간 합계·평균·최고와 일일 목표선(점선)을 함께 보여 줘요
• 일일 목표는 3,000걸음부터 20,000걸음까지 언제든 바꿀 수 있어요

■ 목표 달성 배지
• 첫 걸음, 첫 목표 달성, 3일 연속, 7일 연속, 7일 기록, 누적 10만 걸음 배지
• 총 달성 일수와 연속 달성 일수를 알려 줘요

■ 홈 화면 위젯 · 상태 알림
• 4×1 홈 화면 위젯으로 오늘 걸음 수와 목표 달성률을 바로 봐요
• 설정에서 켜면 포그라운드 알림에 오늘 걸음 수를 계속 표시해요(끄면 알림 없이 동작)

■ CSV 내보내기 무료
• 모든 날짜의 걸음 기록을 CSV 파일로 무료로 내보내요
• 스프레드시트에서 열어 직접 분석할 수 있어요

■ 걷기운동어플로 가볍게
• 회원가입·로그인 없이 바로 시작, 전면광고 없이 하단 배너만
• 라이트·다크 테마, 10개 언어 지원(한국어·영어·일본어·중국어 번체·스페인어·포르투갈어(브라질)·독일어·프랑스어·인도네시아어·베트남어)

■ 개인정보와 저장
• 걸음 기록과 설정은 기기 안에만 저장되며 서버로 전송하지 않아요
• 화면 아래 Google AdMob 배너 광고가 표시되고, 설정에서 1회성 인앱 결제(₩2,900)로 광고를 영구히 없앨 수 있어요
• 걸음 수·거리·칼로리·걷기 시간은 참고용 추정치이며 의료적 진단·치료 목적으로 쓰이지 않아요
• 개인정보처리방침: """ + PRIVACY + """

문의: 운영자 psdus · """ + EMAIL + " · " + CONTACT

EN_FULL = """Simple Pedometer is a free step counter that shows today's steps with one big number and a circular goal ring — no login, no full-screen ads.

It counts steps with your phone's built-in step sensor and never uses GPS, so it saves battery. Open the app and today's steps, distance, calories and walking time are right there on one screen.

■ Today at a glance
• Big step count and a circular goal ring with your progress
• Shows how many steps remain to your goal, and a 🎉 goal badge when you reach it
• Distance (km), calories (kcal) and walking time are calculated from your stride length and weight

■ Battery saving without GPS
• No location permission, no GPS
• Uses the hardware step counter (TYPE_STEP_COUNTER) first; phones without one use an accelerometer rhythm filter
• The rhythm filter rejects shaking and gentle vehicle movement to reduce false steps
• Step sensitivity: low, normal or high

■ Daily, weekly and monthly charts
• Bar charts for the last 7 days, 8 weeks and 6 months
• Period total, average and best, plus a dashed daily-goal line
• Change your daily goal anytime from 3,000 to 20,000 steps

■ Goal badges
• First step, first goal, 3-day streak, 7-day streak, 7 days recorded, 100K total
• Total days achieved and current streak

■ Home screen widget & status notification
• 4×1 widget shows today's steps and goal progress
• Turn on the foreground notification to keep today's steps visible (works without it too)

■ Free CSV export
• Export every day's record to a CSV file for free and analyze it in a spreadsheet

■ Light and easy to start
• No sign-up, no login; only a small banner at the bottom
• Light & dark theme, 10 languages (Korean, English, Japanese, Traditional Chinese, Spanish, Portuguese (Brazil), German, French, Indonesian, Vietnamese)

■ Privacy & storage
• Step records and settings stay on your device only — nothing is sent to a server
• A Google AdMob banner is shown at the bottom; remove ads permanently with a one-time in-app purchase (₩2,900)
• Steps, distance, calories and walking time are reference estimates, not medical diagnosis or treatment
• Privacy policy: """ + PRIVACY + """

Contact: operator psdus · """ + EMAIL + " · " + CONTACT

JA_FULL = """ログインも全画面広告もなし。今日の歩数を大きな数字と円形の目標リングで見せる、無料の歩数計「シンプル万歩計」です。

GPS を使わず端末内蔵の歩数センサーだけを使うので電池にやさしい設計。アプリを開くと、今日の歩数・距離・カロリー・歩行時間が1画面で確認できます。

■ 今日の歩数をひと目で
• 大きな数字と円形の目標リングで、今日の歩数と達成率を表示
• 目標までの残り歩数を表示し、達成すると 🎉 目標達成バッジ
• 歩幅(cm)と体重(kg)から距離(km)・カロリー(kcal)・歩行時間を自動計算

■ GPSなしで省電力
• 位置情報の権限も GPS も使いません
• 端末の歩数センサー(TYPE_STEP_COUNTER)を優先し、ない端末は加速度センサーのリズムフィルターで計測
• 手を振る・車の移動など歩行以外の動きはリズムフィルターで抑え、誤カウントを減らします
• 歩数感度は「低・標準・高」から選択

■ 日別・週別・月別の記録グラフ
• 直近7日(日別)・8週(週別)・6か月(月別)の歩数を棒グラフで表示
• 期間の合計・平均・最高と、1日の目標ライン(点線)
• 1日の目標は3,000歩から20,000歩までいつでも変更可能

■ 目標達成バッジ
• 最初の一歩、初回目標達成、3日連続、7日連続、7日記録、累計10万歩
• 達成日数と連続達成日数を表示

■ ホーム画面ウィジェット・状態通知
• 4×1 ウィジェットで今日の歩数と目標達成率を表示
• 設定でオンにすると通知に今日の歩数を常時表示(オフでも計測は継続)

■ CSVエクスポート無料
• すべての日の記録を CSV ファイルとして無料で書き出せます

■ 気軽に始められるウォーキングアプリ
• 会員登録・ログイン不要、全画面広告なしで下部バナーのみ
• ライト・ダークテーマ、10言語対応(韓国語・英語・日本語・繁体字中国語・スペイン語・ポルトガル語(ブラジル)・ドイツ語・フランス語・インドネシア語・ベトナム語)

■ プライバシーと保存
• 歩数記録と設定は端末内にのみ保存し、サーバーへ送信しません
• 画面下部に Google AdMob のバナー広告が表示され、設定から1回限りのアプリ内購入(₩2,900)で広告を永久に削除できます
• 歩数・距離・カロリー・歩行時間は参考値であり、医療的な診断・治療目的ではありません
• プライバシーポリシー: """ + PRIVACY + """

お問い合わせ: 運営者 psdus · """ + EMAIL + " · " + CONTACT

ZH_FULL = """不須登入、沒有全螢幕廣告，用大大的數字與圓形目標環呈現今日步數的免費計步器「簡易計步器」。

完全不用 GPS，只使用手機內建的計步感應器，超省電。打開 App 就能在同一畫面看到今日步數、距離、卡路里與步行時間。

■ 今日步數一眼看懂
• 以大大的數字與圓形目標環顯示今日步數與達成率
• 顯示距離目標還差幾步，達成時出現 🎉 目標達成徽章
• 輸入步幅(cm)與體重(kg)，自動計算距離(km)、卡路里(kcal)、步行時間

■ 不需 GPS 超省電
• 不使用定位權限與 GPS
• 優先使用內建計步感應器(TYPE_STEP_COUNTER)，沒有感應器的裝置改用加速度計節奏濾波器
• 以節奏濾波器過濾搖晃、車輛移動等非步行動作，減少誤判
• 計步靈敏度可選低、普通、高

■ 每日・每週・每月紀錄圖表
• 以長條圖顯示最近 7 天(每日)、8 週(每週)、6 個月(每月)步數
• 顯示期間合計、平均、最高與每日目標虛線
• 每日目標可隨時在 3,000 到 20,000 步之間調整

■ 目標達成徽章
• 第一步、首次達成目標、連續 3 天、連續 7 天、記錄 7 天、累計 10 萬步
• 顯示達成天數與連續達成天數

■ 主畫面小工具與狀態通知
• 4×1 小工具直接顯示今日步數與目標達成率
• 在設定中開啟後，通知列會持續顯示今日步數(關閉也能計步)

■ 免費匯出 CSV
• 所有日期的紀錄都能免費匯出成 CSV 檔，可在試算表開啟分析

■ 輕鬆開始的健走 App
• 免註冊、免登入，沒有全螢幕廣告，只有底部橫幅
• 淺色・深色主題，支援 10 種語言(韓文、英文、日文、繁體中文、西班牙文、葡萄牙文(巴西)、德文、法文、印尼文、越南文)

■ 隱私與儲存
• 步數紀錄與設定只儲存在裝置內，不會傳送到伺服器
• 畫面下方顯示 Google AdMob 橫幅廣告，可於設定中透過一次性應用程式內購買(₩2,900)永久移除廣告
• 步數、距離、卡路里、步行時間僅供參考，不用於醫療診斷或治療
• 隱私權政策: """ + PRIVACY + """

聯絡: 營運者 psdus · """ + EMAIL + " · " + CONTACT

ES_FULL = """Podómetro Simple es un podómetro gratuito que muestra los pasos de hoy con un número grande y un anillo circular de meta: sin registro y sin anuncios a pantalla completa.

Cuenta los pasos con el sensor integrado del teléfono y no usa GPS, así que ahorra batería. Al abrir la app ves en una sola pantalla los pasos, la distancia, las calorías y el tiempo caminando.

■ Hoy de un vistazo
• Número grande de pasos y anillo circular con tu progreso
• Muestra cuántos pasos faltan para la meta y una insignia 🎉 al lograrla
• Distancia (km), calorías (kcal) y tiempo caminando calculados con tu zancada y peso

■ Ahorro de batería sin GPS
• Sin permiso de ubicación ni GPS
• Usa primero el contador de pasos del dispositivo (TYPE_STEP_COUNTER); si no existe, un filtro de ritmo con acelerómetro
• El filtro de ritmo descarta sacudidas y movimientos suaves de vehículo
• Sensibilidad de pasos: baja, normal o alta

■ Gráficas diaria, semanal y mensual
• Barras de los últimos 7 días, 8 semanas y 6 meses
• Total, promedio y máximo del periodo, con línea discontinua de meta diaria
• Cambia la meta diaria de 3.000 a 20.000 pasos cuando quieras

■ Insignias de meta
• Primer paso, primera meta, racha de 3 días, racha de 7 días, 7 días registrados, 100 mil pasos
• Días logrados y racha actual

■ Widget y notificación de estado
• Widget 4×1 con los pasos de hoy y el progreso de la meta
• Activa la notificación fija para ver los pasos de hoy siempre (funciona sin ella)

■ Exportar CSV gratis
• Exporta los registros de todos los días a CSV sin costo y analízalos en tu hoja de cálculo

■ Fácil de empezar
• Sin registro ni inicio de sesión; solo un anuncio de banner abajo
• Tema claro y oscuro, 10 idiomas (coreano, inglés, japonés, chino tradicional, español, portugués de Brasil, alemán, francés, indonesio, vietnamita)

■ Privacidad y almacenamiento
• Los registros y ajustes se guardan solo en tu dispositivo, nunca en un servidor
• Se muestra un banner de Google AdMob abajo; elimina los anuncios para siempre con una compra única (₩2,900)
• Pasos, distancia, calorías y tiempo son estimaciones de referencia, no diagnóstico ni tratamiento médico
• Política de privacidad: """ + PRIVACY + """

Contacto: operador psdus · """ + EMAIL + " · " + CONTACT

PT_FULL = """Pedômetro Simples é um pedômetro gratuito que mostra os passos de hoje com um número grande e um anel circular de meta — sem cadastro e sem anúncios em tela cheia.

Conta os passos com o sensor interno do aparelho e não usa GPS, então economiza bateria. Ao abrir o app, você vê em uma tela os passos, a distância, as calorias e o tempo caminhando.

■ Hoje em um olhar
• Número grande de passos e anel circular com o progresso
• Mostra quantos passos faltam para a meta e um selo 🎉 ao atingi-la
• Distância (km), calorias (kcal) e tempo caminhando calculados pelo passo e peso

■ Economia de bateria sem GPS
• Sem permissão de localização e sem GPS
• Usa primeiro o contador de passos do aparelho (TYPE_STEP_COUNTER); se não houver, um filtro de ritmo com acelerômetro
• O filtro de ritmo descarta sacudidas e movimentos leves de veículo
• Sensibilidade dos passos: baixa, normal ou alta

■ Gráficos diário, semanal e mensal
• Barras dos últimos 7 dias, 8 semanas e 6 meses
• Total, média e melhor do período, com linha tracejada da meta diária
• Altere a meta diária de 3.000 a 20.000 passos quando quiser

■ Selos de meta
• Primeiro passo, primeira meta, sequência de 3 dias, de 7 dias, 7 dias registrados, 100 mil passos
• Dias atingidos e sequência atual

■ Widget e notificação de status
• Widget 4×1 com os passos de hoje e o progresso da meta
• Ative a notificação fixa para manter os passos de hoje visíveis (funciona sem ela)

■ Exportar CSV grátis
• Exporte os registros de todos os dias em CSV sem custo e analise na planilha

■ Fácil de começar
• Sem cadastro nem login; apenas um banner na parte de baixo
• Tema claro e escuro, 10 idiomas (coreano, inglês, japonês, chinês tradicional, espanhol, português do Brasil, alemão, francês, indonésio, vietnamita)

■ Privacidade e armazenamento
• Registros e configurações ficam só no seu aparelho, nada é enviado a servidores
• Um banner do Google AdMob aparece na parte inferior; remova os anúncios para sempre com uma compra única (₩2,900)
• Passos, distância, calorias e tempo são estimativas de referência, não diagnóstico ou tratamento médico
• Política de privacidade: """ + PRIVACY + """

Contato: operador psdus · """ + EMAIL + " · " + CONTACT

DE_FULL = """Einfacher Schrittzähler ist ein kostenloser Schrittzähler, der die heutigen Schritte mit einer großen Zahl und einem runden Zielring zeigt – ohne Anmeldung und ohne Vollbildwerbung.

Er zählt mit dem eingebauten Schrittsensor des Telefons und nutzt kein GPS, schont also den Akku. Beim Öffnen der App siehst du Schritte, Distanz, Kalorien und Gehzeit auf einem Bildschirm.

■ Heute auf einen Blick
• Große Schrittnummer und runder Zielring mit deinem Fortschritt
• Zeigt die fehlenden Schritte bis zum Ziel und ein 🎉 Ziel-Abzeichen bei Erreichen
• Distanz (km), Kalorien (kcal) und Gehzeit aus Schrittlänge und Gewicht berechnet

■ Akku sparen ohne GPS
• Keine Standortberechtigung, kein GPS
• Nutzt zuerst den Schrittsensor (TYPE_STEP_COUNTER); ohne ihn einen Beschleunigungssensor-Rhythmusfilter
• Der Rhythmusfilter verwirft Schütteln und sanfte Fahrzeugbewegungen
• Schrittempfindlichkeit: niedrig, normal oder hoch

■ Tages-, Wochen- und Monatsdiagramme
• Balkendiagramme für die letzten 7 Tage, 8 Wochen und 6 Monate
• Summe, Durchschnitt und Bestwert des Zeitraums sowie gestrichelte Tagesziellinie
• Tagesziel jederzeit zwischen 3.000 und 20.000 Schritten änderbar

■ Ziel-Abzeichen
• Erster Schritt, erstes Ziel, 3 Tage in Folge, 7 Tage in Folge, 7 Tage erfasst, 100.000 Schritte
• Erreichte Tage und aktuelle Serie

■ Startbildschirm-Widget & Statusbenachrichtigung
• 4×1-Widget mit heutigen Schritten und Zielfortschritt
• Dauerbenachrichtigung einschalten, um die heutigen Schritte sichtbar zu halten (geht auch ohne)

■ CSV-Export kostenlos
• Alle Tageswerte kostenlos als CSV exportieren und in der Tabellenkalkulation auswerten

■ Leicht loslegen
• Keine Registrierung, kein Login; nur ein Banner unten
• Hell- und Dunkel-Design, 10 Sprachen (Koreanisch, Englisch, Japanisch, Traditionelles Chinesisch, Spanisch, Portugiesisch (Brasilien), Deutsch, Französisch, Indonesisch, Vietnamesisch)

■ Datenschutz & Speicherung
• Schrittaufzeichnungen und Einstellungen bleiben nur auf dem Gerät, nichts wird an Server gesendet
• Unten wird ein Google AdMob-Banner angezeigt; Werbung mit einmaligem Kauf (₩2,900) dauerhaft entfernen
• Schritte, Distanz, Kalorien und Gehzeit sind Schätzwerte zur Orientierung, keine medizinische Diagnose
• Datenschutzerklärung: """ + PRIVACY + """

Kontakt: Betreiber psdus · """ + EMAIL + " · " + CONTACT

FR_FULL = """Podomètre Simple est un podomètre gratuit qui affiche les pas du jour avec un grand nombre et un anneau d'objectif circulaire — sans inscription et sans publicité plein écran.

Il compte les pas avec le capteur intégré du téléphone et n'utilise pas le GPS, pour économiser la batterie. À l'ouverture, pas, distance, calories et temps de marche s'affichent sur un seul écran.

■ Aujourd'hui en un coup d'œil
• Grand nombre de pas et anneau circulaire de progression
• Indique les pas restants jusqu'à l'objectif et un badge 🎉 une fois atteint
• Distance (km), calories (kcal) et temps de marche calculés avec la longueur du pas et le poids

■ Économie de batterie sans GPS
• Aucune autorisation de localisation, pas de GPS
• Utilise d'abord le compteur de pas du téléphone (TYPE_STEP_COUNTER) ; sinon un filtre de rythme par accéléromètre
• Le filtre de rythme écarte les secousses et les mouvements doux en véhicule
• Sensibilité des pas : faible, normale ou élevée

■ Graphiques jour, semaine et mois
• Barres des 7 derniers jours, 8 semaines et 6 mois
• Total, moyenne et meilleur de la période, avec ligne pointillée d'objectif quotidien
• Objectif quotidien modifiable de 3 000 à 20 000 pas

■ Badges d'objectif
• Premier pas, premier objectif, série de 3 jours, série de 7 jours, 7 jours enregistrés, 100 000 pas
• Jours atteints et série actuelle

■ Widget et notification d'état
• Widget 4×1 avec les pas du jour et la progression
• Activez la notification permanente pour garder les pas du jour visibles (facultatif)

■ Export CSV gratuit
• Exportez tous les jours en CSV gratuitement et analysez-les dans un tableur

■ Simple à démarrer
• Sans inscription ni connexion ; seulement une bannière en bas
• Thème clair et sombre, 10 langues (coréen, anglais, japonais, chinois traditionnel, espagnol, portugais du Brésil, allemand, français, indonésien, vietnamien)

■ Confidentialité et stockage
• Les relevés et réglages restent uniquement sur l'appareil, rien n'est envoyé à un serveur
• Une bannière Google AdMob est affichée en bas ; supprimez les publicités définitivement par un achat unique (₩2,900)
• Pas, distance, calories et temps sont des estimations indicatives, pas un diagnostic médical
• Politique de confidentialité : """ + PRIVACY + """

Contact : exploitant psdus · """ + EMAIL + " · " + CONTACT

ID_FULL = """Penghitung Langkah Sederhana adalah pedometer gratis yang menampilkan langkah hari ini dengan angka besar dan cincin target melingkar — tanpa daftar dan tanpa iklan layar penuh.

Menghitung langkah memakai sensor langkah bawaan ponsel dan tidak memakai GPS, jadi hemat baterai. Saat aplikasi dibuka, langkah, jarak, kalori, dan waktu jalan langsung terlihat di satu layar.

■ Hari ini sekilas
• Angka langkah besar dan cincin target melingkar dengan progres
• Menampilkan sisa langkah menuju target dan lencana 🎉 saat tercapai
• Jarak (km), kalori (kcal), dan waktu jalan dihitung dari panjang langkah dan berat

■ Hemat baterai tanpa GPS
• Tanpa izin lokasi dan tanpa GPS
• Memakai sensor langkah perangkat (TYPE_STEP_COUNTER) lebih dulu; bila tidak ada, memakai filter ritme akselerometer
• Filter ritme menyaring goyangan dan gerakan kendaraan yang lembut
• Sensitivitas langkah: rendah, normal, atau tinggi

■ Grafik harian, mingguan, bulanan
• Diagram batang 7 hari, 8 minggu, dan 6 bulan terakhir
• Total, rata-rata, dan terbaik periode, dengan garis putus-putus target harian
• Target harian bisa diubah kapan saja dari 3.000 sampai 20.000 langkah

■ Lencana target
• Langkah pertama, target pertama, beruntun 3 hari, beruntun 7 hari, tercatat 7 hari, total 100 ribu langkah
• Jumlah hari tercapai dan beruntun saat ini

■ Widget layar utama & notifikasi status
• Widget 4×1 menampilkan langkah hari ini dan progres target
• Aktifkan notifikasi tetap agar langkah hari ini selalu terlihat (tetap berfungsi tanpanya)

■ Ekspor CSV gratis
• Ekspor catatan semua hari ke CSV secara gratis dan analisis di spreadsheet

■ Mudah dimulai
• Tanpa daftar dan login; hanya banner di bagian bawah
• Tema terang dan gelap, 10 bahasa (Korea, Inggris, Jepang, Mandarin Tradisional, Spanyol, Portugis Brasil, Jerman, Prancis, Indonesia, Vietnam)

■ Privasi & penyimpanan
• Catatan langkah dan pengaturan hanya tersimpan di perangkat, tidak dikirim ke server
• Spanduk Google AdMob tampil di bawah; hapus iklan selamanya dengan pembelian sekali bayar (₩2,900)
• Langkah, jarak, kalori, dan waktu jalan adalah perkiraan referensi, bukan diagnosis atau pengobatan medis
• Kebijakan privasi: """ + PRIVACY + """

Kontak: operator psdus · """ + EMAIL + " · " + CONTACT

VI_FULL = """Máy Đếm Bước Đơn Giản là ứng dụng đếm bước miễn phí, hiển thị số bước hôm nay bằng một con số lớn và vòng mục tiêu tròn — không cần đăng ký, không quảng cáo toàn màn hình.

Ứng dụng đếm bằng cảm biến bước sẵn có của điện thoại và không dùng GPS nên tiết kiệm pin. Khi mở ứng dụng, bạn thấy ngay số bước, quãng đường, calo và thời gian đi bộ trên cùng một màn hình.

■ Hôm nay trong nháy mắt
• Con số bước lớn và vòng mục tiêu tròn với tiến độ
• Hiển thị số bước còn lại tới mục tiêu và huy hiệu 🎉 khi đạt
• Quãng đường (km), calo (kcal) và thời gian đi bộ tính từ độ dài bước và cân nặng

■ Tiết kiệm pin không cần GPS
• Không xin quyền vị trí, không dùng GPS
• Ưu tiên cảm biến bước của máy (TYPE_STEP_COUNTER); máy không có sẽ dùng bộ lọc nhịp cảm biến gia tốc
• Bộ lọc nhịp loại bỏ động tác lắc và rung nhẹ khi ngồi xe để giảm đếm nhầm
• Độ nhạy bước: thấp, bình thường hoặc cao

■ Biểu đồ ngày, tuần, tháng
• Biểu đồ cột 7 ngày, 8 tuần và 6 tháng gần nhất
• Tổng, trung bình và cao nhất của kỳ, cùng đường nét đứt mục tiêu hằng ngày
• Đổi mục tiêu hằng ngày từ 3.000 đến 20.000 bước bất cứ lúc nào

■ Huy hiệu mục tiêu
• Bước đầu tiên, mục tiêu đầu tiên, chuỗi 3 ngày, chuỗi 7 ngày, ghi 7 ngày, tổng 100 nghìn bước
• Số ngày đạt và chuỗi hiện tại

■ Tiện ích màn hình chính & thông báo trạng thái
• Tiện ích 4×1 cho biết số bước hôm nay và tiến độ mục tiêu
• Bật thông báo thường trực để luôn thấy số bước hôm nay (tắt vẫn hoạt động)

■ Xuất CSV miễn phí
• Xuất toàn bộ ghi chép các ngày ra tệp CSV miễn phí và phân tích trên bảng tính

■ Dễ bắt đầu
• Không đăng ký, không đăng nhập; chỉ một biểu ngữ nhỏ ở cuối
• Giao diện sáng và tối, 10 ngôn ngữ (Hàn, Anh, Nhật, Trung phồn thể, Tây Ban Nha, Bồ Đào Nha (Brazil), Đức, Pháp, Indonesia, Việt)

■ Quyền riêng tư & lưu trữ
• Dữ liệu bước và cài đặt chỉ lưu trên thiết bị, không gửi lên máy chủ
• Biểu ngữ Google AdMob hiển thị ở cuối màn hình; mua một lần (₩2,900) để xóa quảng cáo vĩnh viễn
• Số bước, quãng đường, calo và thời gian chỉ là ước tính tham khảo, không dùng cho chẩn đoán hay điều trị y tế
• Chính sách quyền riêng tư: """ + PRIVACY + """

Liên hệ: người vận hành psdus · """ + EMAIL + " · " + CONTACT

LISTINGS = [
    {
        "locale": "ko-KR", "language": "ko",
        "title": "초간단만보기 - 만보기무료어플, 걸음수 측정기",
        "short_description": "로그인·전면광고 없이 GPS 없이 배터리 절약. 오늘 걸음·목표 링·기록 그래프·위젯 무료 만보기.",
        "full_description": KO_FULL,
        "release_notes": "v1.0.0 첫 출시 — 오늘 걸음 수 원형 목표 링, 거리·칼로리·걷기 시간, 일·주·월 기록 그래프, 목표 배지, 홈 화면 위젯, 포그라운드 알림, CSV 내보내기 무료, 광고 제거 인앱 결제, 10개 언어",
    },
    {
        "locale": "en-US", "language": "en",
        "title": "Simple Pedometer: Step Counter",
        "short_description": "Free step counter: no login, no full-screen ads. No GPS. Goal ring & widget.",
        "full_description": EN_FULL,
        "release_notes": "v1.0.0 first release — today's steps with a goal ring, distance/calories/walking time, daily-weekly-monthly charts, goal badges, home widget, foreground notification, free CSV export, remove-ads IAP, 10 languages",
    },
    {
        "locale": "ja-JP", "language": "ja",
        "title": "シンプル万歩計 - 歩数計・歩数カウンター",
        "short_description": "ログイン・全画面広告なし。GPSなしで省電力な無料万歩計。目標リング・記録グラフ・ウィジェット。",
        "full_description": JA_FULL,
        "release_notes": "v1.0.0 初回リリース — 今日の歩数と目標リング、距離・カロリー・歩行時間、日・週・月グラフ、目標バッジ、ホームウィジェット、常時通知、CSV書き出し無料、広告削除アプリ内課金、10言語対応",
    },
    {
        "locale": "zh-TW", "language": "zh-TW",
        "title": "簡易計步器 - 免費計步器・步數追蹤",
        "short_description": "免登入、無全螢幕廣告的免費計步器。不需GPS超省電，目標環、記錄圖表、主畫面小工具。",
        "full_description": ZH_FULL,
        "release_notes": "v1.0.0 首次推出 — 今日步數與圓形目標環、距離・卡路里・步行時間、每日/每週/每月圖表、目標徽章、主畫面小工具、常駐通知、免費匯出 CSV、移除廣告內購、支援 10 種語言",
    },
    {
        "locale": "es-ES", "language": "es",
        "title": "Podómetro Simple - Pasos",
        "short_description": "Podómetro gratis, sin anuncios a pantalla completa. Sin GPS. Anillo y widget.",
        "full_description": ES_FULL,
        "release_notes": "v1.0.0 primera versión — pasos de hoy con anillo de meta, distancia/calorías/tiempo, gráficas diaria-semanal-mensual, insignias, widget, notificación fija, exportar CSV gratis, compra para quitar anuncios, 10 idiomas",
    },
    {
        "locale": "pt-BR", "language": "pt-BR",
        "title": "Pedômetro Simples - Passos",
        "short_description": "Pedômetro grátis, sem anúncios em tela cheia. Sem GPS. Anel, gráficos, widget.",
        "full_description": PT_FULL,
        "release_notes": "v1.0.0 primeiro lançamento — passos de hoje com anel de meta, distância/calorias/tempo, gráficos diário-semanal-mensal, selos, widget, notificação fixa, exportar CSV grátis, compra para remover anúncios, 10 idiomas",
    },
    {
        "locale": "de-DE", "language": "de",
        "title": "Einfacher Schrittzähler",
        "short_description": "Kostenloser Schrittzähler, keine Anmeldung, keine Vollbildwerbung. Ohne GPS.",
        "full_description": DE_FULL,
        "release_notes": "v1.0.0 erste Version — heutige Schritte mit Zielring, Distanz/Kalorien/Gehzeit, Tages-/Wochen-/Monatsdiagramme, Ziel-Abzeichen, Widget, Dauerbenachrichtigung, CSV-Export kostenlos, Werbung entfernen als Kauf, 10 Sprachen",
    },
    {
        "locale": "fr-FR", "language": "fr",
        "title": "Podomètre Simple - Pas",
        "short_description": "Podomètre gratuit, sans inscription ni pub plein écran. Sans GPS. Anneau.",
        "full_description": FR_FULL,
        "release_notes": "v1.0.0 première version — pas du jour avec anneau d'objectif, distance/calories/temps, graphiques jour-semaine-mois, badges, widget, notification permanente, export CSV gratuit, achat sans pub, 10 langues",
    },
    {
        "locale": "id-ID", "language": "id",
        "title": "Penghitung Langkah Sederhana",
        "short_description": "Pedometer gratis tanpa daftar & iklan layar penuh. Tanpa GPS. Cincin target.",
        "full_description": ID_FULL,
        "release_notes": "v1.0.0 rilis pertama — langkah hari ini dengan cincin target, jarak/kalori/waktu jalan, grafik harian-mingguan-bulanan, lencana, widget, notifikasi tetap, ekspor CSV gratis, beli hapus iklan, 10 bahasa",
    },
    {
        "locale": "vi-VN", "language": "vi",
        "title": "Máy Đếm Bước Đơn Giản",
        "short_description": "Máy đếm bước miễn phí, không đăng ký, không quảng cáo toàn màn hình. Không GPS.",
        "full_description": VI_FULL,
        "release_notes": "v1.0.0 phát hành đầu tiên — bước hôm nay với vòng mục tiêu, quãng đường/calo/thời gian, biểu đồ ngày-tuần-tháng, huy hiệu, tiện ích, thông báo thường trực, xuất CSV miễn phí, mua xóa quảng cáo, 10 ngôn ngữ",
    },
]

LIMITS = {"title": 30, "short_description": 80, "full_description": 4000, "release_notes": 500}


def main():
    os.makedirs(STORE, exist_ok=True)
    errors = []
    for item in LISTINGS:
        for field, lim in LIMITS.items():
            n = len(item[field])
            if n > lim:
                errors.append(f"{item['locale']} {field} {n} > {lim}")
            if field in ("title", "short_description", "full_description") and n == 0:
                errors.append(f"{item['locale']} {field} empty")
    banned = ["토스", "toss", "피클", "pickle"]
    for item in LISTINGS:
        blob = json.dumps(item, ensure_ascii=False).lower()
        for b in banned:
            if b in blob:
                errors.append(f"{item['locale']} contains banned word: {b}")
    if errors:
        raise SystemExit("LISTING ERRORS:\n" + "\n".join(errors))

    doc = {
        "app": "초간단만보기 (Simple Pedometer)",
        "package": PKG,
        "version_name": VERSION,
        "version_code": VERSION_CODE,
        "generated_on": "2026-12-29",
        "primary_language": "ko-KR",
        "privacy_policy_url": PRIVACY,
        "contact_page_url": CONTACT,
        "contact_email": EMAIL,
        "limits": LIMITS,
        "supported_locales": [x["locale"] for x in LISTINGS],
        "listings": LISTINGS,
    }
    with open(OUT_JSON, "w", encoding="utf-8") as f:
        json.dump(doc, f, ensure_ascii=False, indent=2)
        f.write("\n")

    md = [f"# {doc['app']} — Play Store 문구 10개 언어 (v{VERSION}, {PKG})", ""]
    md.append(f"- 개인정보처리방침: {PRIVACY}")
    md.append(f"- 문의하기: {CONTACT} · 운영자 psdus · {EMAIL}")
    md.append("")
    for item in LISTINGS:
        md.append(f"## {item['locale']} (`{item['language']}`)")
        md.append(f"- **제목** ({len(item['title'])}/30): {item['title']}")
        md.append(f"- **간단한 설명** ({len(item['short_description'])}/80): {item['short_description']}")
        md.append(f"- **출시 노트** ({len(item['release_notes'])}/500): {item['release_notes']}")
        md.append(f"- **자세한 설명** ({len(item['full_description'])}/4000):")
        md.append("")
        md.append("```")
        md.append(item["full_description"])
        md.append("```")
        md.append("")
    with open(OUT_MD, "w", encoding="utf-8") as f:
        f.write("\n".join(md))

    print("wrote", OUT_JSON, OUT_MD)
    for item in LISTINGS:
        print(f"{item['locale']:6} title={len(item['title']):2} short={len(item['short_description']):2} "
              f"full={len(item['full_description']):4} notes={len(item['release_notes']):3}")


if __name__ == "__main__":
    main()
