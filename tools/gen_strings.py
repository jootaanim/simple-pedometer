#!/usr/bin/env python3
"""초간단만보기 문자열 리소스 10개 언어 생성기.

기본(values/, 영어) + values-ko / ja / zh-rTW / es / pt-rBR / de / fr / in / vi.
실행: python3 tools/gen_strings.py
"""
import os

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RES = os.path.join(ROOT, "app", "src", "main", "res")

# Google AdMob 배너 광고 단위 (Simple Pedometer · banner_main, pub-4656291081553950) — 2026-12-29 발급.
ADMOB_BANNER_UNIT_ID = "ca-app-pub-4656291081553950/6160436707"
PRIVACY_URL = "https://jootaanim.github.io/simple-pedometer/privacy-policy.html"
CONTACT_URL = "https://jootaanim.github.io/simple-pedometer/contact.html"
VERSION_LABEL = "v1.0.0"
PACKAGE_NAME = "com.jootaanim.pedometer"

NON_TRANSLATABLE = [
    ("privacy_policy_url", PRIVACY_URL),
    ("contact_url", CONTACT_URL),
    ("admob_banner_unit_id", ADMOB_BANNER_UNIT_ID),
    ("app_version_label", VERSION_LABEL),
    ("operator_name", "psdus"),
    ("contact_email", "psdus0331@gmail.com"),
    ("app_package", PACKAGE_NAME),
]

HEADER = {
    "values": "English (default)",
    "values-ko": "한국어",
    "values-ja": "日本語",
    "values-zh-rTW": "繁體中文",
    "values-es": "Español",
    "values-pt-rBR": "Português (Brasil)",
    "values-de": "Deutsch",
    "values-fr": "Français",
    "values-in": "Bahasa Indonesia",
    "values-vi": "Tiếng Việt",
}

LANGS = [
    ("values", 0),          # en (default)
    ("values-ko", 1),
    ("values-ja", 2),
    ("values-zh-rTW", 3),
    ("values-es", 4),
    ("values-pt-rBR", 5),
    ("values-de", 6),
    ("values-fr", 7),
    ("values-in", 8),
    ("values-vi", 9),
]

# key: (en, ko, ja, zh-TW, es, pt-BR, de, fr, id, vi)
S = {}


def k(key, *tr):
    assert len(tr) == 10, key
    for t in tr:
        assert t.strip(), key
    S[key] = tr


k("app_name",
  "Simple Pedometer", "초간단만보기", "シンプル万歩計", "簡易計步器",
  "Podómetro Simple", "Pedômetro Simples", "Einfacher Schrittzähler",
  "Podomètre Simple", "Penghitung Langkah Sederhana", "Máy Đếm Bước Đơn Giản")

k("header_tagline",
  "No GPS, battery saving · banner ads only",
  "GPS 없이 배터리 절약 · 배너 광고만",
  "GPSなしで省電力・バナー広告のみ",
  "不需GPS超省電・只有橫幅廣告",
  "Sin GPS, ahorra batería · solo banner",
  "Sem GPS, economiza bateria · só banner",
  "Kein GPS, spart Akku · nur Banner",
  "Sans GPS, économe en batterie · bannière uniquement",
  "Tanpa GPS, hemat baterai · hanya banner",
  "Không GPS, tiết kiệm pin · chỉ quảng cáo banner")

# ── 하단 탭 ──
k("tab_today", "Today", "오늘", "今日", "今天", "Hoy", "Hoje", "Heute", "Aujourd'hui", "Hari ini", "Hôm nay")
k("tab_history", "History", "기록", "記録", "紀錄", "Historial", "Histórico", "Verlauf", "Historique", "Riwayat", "Lịch sử")
k("tab_settings", "Settings", "설정", "設定", "設定", "Ajustes", "Configurações", "Einstellungen", "Paramètres", "Pengaturan", "Cài đặt")

# ── 헤더 · 오늘 화면 ──
k("header_info_desc",
  "Contact & app info", "문의하기 · 앱 정보", "お問い合わせ・アプリ情報", "聯絡與應用程式資訊",
  "Contacto e información", "Contato e informações", "Kontakt & App-Info",
  "Contact et infos de l'app", "Kontak & info aplikasi", "Liên hệ & thông tin ứng dụng")
k("unit_steps_label", "steps", "걸음", "歩", "步", "pasos", "passos", "Schritte", "pas", "langkah", "bước")
k("goal_percent_label",
  "%1$d%% of goal", "목표의 %1$d%%", "目標の %1$d%%", "目標的 %1$d%%",
  "%1$d%% de la meta", "%1$d%% da meta", "%1$d%% des Ziels",
  "%1$d%% de l'objectif", "%1$d%% dari target", "%1$d%% mục tiêu")
k("today_goal_remaining",
  "%1$s steps to go", "목표까지 %1$s걸음 남았어요", "目標まであと %1$s 歩", "還差 %1$s 步",
  "Faltan %1$s pasos", "Faltam %1$s passos", "Noch %1$s Schritte",
  "Encore %1$s pas", "Kurang %1$s langkah", "Còn %1$s bước nữa")
k("today_goal_achieved_summary",
  "You reached your goal of %1$s steps!", "오늘 목표 %1$s걸음을 채웠어요!", "今日の目標 %1$s 歩を達成！", "已達成今日目標 %1$s 步！",
  "¡Cumpliste tu meta de %1$s pasos!", "Você atingiu sua meta de %1$s passos!", "Tagesziel von %1$s Schritten erreicht!",
  "Objectif de %1$s pas atteint !", "Target %1$s langkah tercapai!", "Đã đạt mục tiêu %1$s bước!")
k("today_goal_badge",
  "🎉 Goal reached", "🎉 목표 달성", "🎉 目標達成", "🎉 達成目標",
  "🎉 Meta lograda", "🎉 Meta atingida", "🎉 Ziel erreicht",
  "🎉 Objectif atteint", "🎉 Target tercapai", "🎉 Đạt mục tiêu")
k("stat_distance", "Distance", "거리", "距離", "距離", "Distancia", "Distância", "Distanz", "Distance", "Jarak", "Quãng đường")
k("stat_calories", "Calories", "칼로리", "カロリー", "卡路里", "Calorías", "Calorias", "Kalorien", "Calories", "Kalori", "Calo")
k("stat_walk_time",
  "Walking time", "걷기 시간", "歩行時間", "步行時間", "Tiempo caminando", "Tempo caminhando",
  "Gehzeit", "Temps de marche", "Waktu jalan", "Thời gian đi bộ")
k("format_kcal", "%1$d kcal", "%1$d kcal", "%1$d kcal", "%1$d kcal", "%1$d kcal", "%1$d kcal", "%1$d kcal", "%1$d kcal", "%1$d kcal", "%1$d kcal")
k("time_minutes", "%1$d min", "%1$d분", "%1$d分", "%1$d 分鐘", "%1$d min", "%1$d min", "%1$d Min.", "%1$d min", "%1$d mnt", "%1$d phút")
k("time_hours_minutes",
  "%1$dh %2$dm", "%1$d시간 %2$d분", "%1$d時間%2$d分", "%1$d 小時 %2$d 分鐘",
  "%1$d h %2$d min", "%1$d h %2$d min", "%1$d Std. %2$d Min.",
  "%1$dh %2$dmin", "%1$d jam %2$d mnt", "%1$d giờ %2$d phút")

k("sensor_status_waiting",
  "Allow activity permission to start counting",
  "권한을 허용하면 측정을 시작해요",
  "権限を許可すると計測を始めます",
  "允許權限後就會開始計步",
  "Permite el permiso de actividad para empezar",
  "Permita a permissão de atividade para começar",
  "Aktivitätsberechtigung erlauben, um zu starten",
  "Autorisez l'autorisation d'activité pour démarrer",
  "Izinkan akses aktivitas untuk mulai menghitung",
  "Cho phép quyền hoạt động để bắt đầu đếm")
k("sensor_status_measuring",
  "Measuring · no GPS, battery saving",
  "측정 중 · GPS 없이 배터리 절약",
  "計測中・GPSなしで省電力",
  "計步中・不需GPS超省電",
  "Midiendo · sin GPS, ahorra batería",
  "Medindo · sem GPS, economiza bateria",
  "Zählt · kein GPS, spart Akku",
  "En cours · sans GPS, économe",
  "Menghitung · tanpa GPS, hemat baterai",
  "Đang đếm · không GPS, tiết kiệm pin")
k("sensor_status_fallback",
  "Measuring with accelerometer rhythm filter",
  "가속도계 리듬 필터로 측정 중",
  "加速度センサーのリズムフィルターで計測中",
  "以加速度計節奏濾波器計步中",
  "Midiendo con filtro de ritmo del acelerómetro",
  "Medindo com filtro de ritmo do acelerômetro",
  "Zählt mit Beschleunigungssensor-Rhythmusfilter",
  "Mesure avec filtre de rythme de l'accéléromètre",
  "Menghitung dengan filter ritme akselerometer",
  "Đang đếm bằng bộ lọc nhịp cảm biến gia tốc")
k("sensor_status_none",
  "No step sensor found on this device",
  "이 기기에서 걸음 센서를 찾지 못했어요",
  "この端末に歩数センサーが見つかりません",
  "此裝置找不到計步感應器",
  "No se encontró sensor de pasos en este dispositivo",
  "Nenhum sensor de passos encontrado neste aparelho",
  "Kein Schrittsensor auf diesem Gerät gefunden",
  "Aucun capteur de pas trouvé sur cet appareil",
  "Sensor langkah tidak ditemukan di perangkat ini",
  "Không tìm thấy cảm biến bước trên thiết bị này")

# ── 권한 카드 ──
k("permission_title",
  "Allow activity permission to count steps",
  "걸음 수를 세려면 권한이 필요해요",
  "歩数を数えるには権限が必要です",
  "需要權限才能計算步數",
  "Se necesita permiso para contar pasos",
  "É necessária permissão para contar passos",
  "Berechtigung zum Zählen der Schritte nötig",
  "Autorisation requise pour compter les pas",
  "Izin diperlukan untuk menghitung langkah",
  "Cần quyền để đếm bước")
k("permission_desc",
  "The physical activity permission lets the app count your steps using the built-in sensor. Your data stays on this device.",
  "신체 활동 권한을 허용하면 기기 센서로 오늘 걸음 수를 자동으로 세요. 기록은 기기 안에만 저장돼요.",
  "身体活動の権限を許可すると、端末のセンサーで今日の歩数を自動で数えます。記録は端末内にのみ保存されます。",
  "允許身體活動權限後，會用裝置感應器自動計算今日步數。紀錄只儲存在裝置內。",
  "Con el permiso de actividad física, la app cuenta tus pasos con el sensor integrado. Tus datos se quedan en este dispositivo.",
  "Com a permissão de atividade física, o app conta seus passos com o sensor do aparelho. Seus dados ficam neste aparelho.",
  "Mit der Berechtigung für körperliche Aktivität zählt die App deine Schritte über den eingebauten Sensor. Deine Daten bleiben auf diesem Gerät.",
  "Avec l'autorisation d'activité physique, l'app compte vos pas grâce au capteur intégré. Vos données restent sur cet appareil.",
  "Dengan izin aktivitas fisik, aplikasi menghitung langkah Anda memakai sensor bawaan. Data tetap di perangkat ini.",
  "Với quyền hoạt động thể chất, ứng dụng đếm bước bằng cảm biến sẵn có. Dữ liệu chỉ lưu trên thiết bị này.")
k("permission_grant", "Allow", "권한 허용", "許可する", "允許", "Permitir", "Permitir", "Erlauben", "Autoriser", "Izinkan", "Cho phép")
k("permission_open_settings",
  "App settings", "설정에서 허용", "設定を開く", "開啟設定", "Ajustes de la app", "Configurações do app",
  "App-Einstellungen", "Paramètres de l'app", "Pengaturan aplikasi", "Cài đặt ứng dụng")
k("permission_granted_toast",
  "Activity permission granted — counting now.",
  "권한이 허용됐어요. 이제 걸음 수를 자동으로 세요.",
  "権限が許可されました。歩数の計測を始めます。",
  "已允許權限，開始計算步數。",
  "Permiso concedido. Ahora se cuentan tus pasos.",
  "Permissão concedida. Agora os passos são contados.",
  "Berechtigung erteilt — Schritte werden gezählt.",
  "Autorisation accordée — les pas sont comptés.",
  "Izin diberikan — sekarang menghitung langkah.",
  "Đã cấp quyền — bắt đầu đếm bước.")
k("permission_denied_toast",
  "Without permission, steps can't be counted.",
  "권한이 없으면 걸음 수를 셀 수 없어요.",
  "権限がないと歩数を数えられません。",
  "沒有權限就無法計算步數。",
  "Sin permiso no se pueden contar los pasos.",
  "Sem permissão não é possível contar os passos.",
  "Ohne Berechtigung können keine Schritte gezählt werden.",
  "Sans autorisation, impossible de compter les pas.",
  "Tanpa izin, langkah tidak bisa dihitung.",
  "Không có quyền thì không thể đếm bước.")
k("notice_estimate",
  "Steps, distance, calories and walking time are estimates for reference only — not for medical diagnosis or treatment.",
  "걸음 수·거리·칼로리·걷기 시간은 참고용 추정치이며, 의료적 진단·치료 목적으로 쓰이지 않아요.",
  "歩数・距離・カロリー・歩行時間は参考値の推定であり、医療的な診断・治療目的ではありません。",
  "步數、距離、卡路里、步行時間僅供參考，不作為醫療診斷或治療用途。",
  "Pasos, distancia, calorías y tiempo son estimaciones de referencia, no para diagnóstico ni tratamiento médico.",
  "Passos, distância, calorias e tempo são estimativas de referência, não para diagnóstico ou tratamento médico.",
  "Schritte, Distanz, Kalorien und Gehzeit sind Schätzwerte zur Orientierung – nicht für medizinische Diagnose oder Behandlung.",
  "Pas, distance, calories et temps de marche sont des estimations indicatives, pas pour un diagnostic ou un traitement médical.",
  "Langkah, jarak, kalori, dan waktu jalan hanyalah perkiraan referensi — bukan untuk diagnosis atau pengobatan medis.",
  "Số bước, quãng đường, calo và thời gian đi bộ chỉ là ước tính tham khảo — không dùng cho chẩn đoán hay điều trị y tế.")

# ── 기록 화면 ──
k("period_day", "Daily", "일별", "日別", "每日", "Diario", "Diário", "Täglich", "Par jour", "Harian", "Theo ngày")
k("period_week", "Weekly", "주별", "週別", "每週", "Semanal", "Semanal", "Wöchentlich", "Par semaine", "Mingguan", "Theo tuần")
k("period_month", "Monthly", "월별", "月別", "每月", "Mensual", "Mensal", "Monatlich", "Par mois", "Bulanan", "Theo tháng")
k("history_title_daily", "Last 7 days", "최근 7일 걸음 수", "直近7日の歩数", "近 7 天步數", "Últimos 7 días", "Últimos 7 dias", "Letzte 7 Tage", "7 derniers jours", "7 hari terakhir", "7 ngày qua")
k("history_title_weekly", "Last 8 weeks", "최근 8주 걸음 수", "直近8週の歩数", "近 8 週步數", "Últimas 8 semanas", "Últimas 8 semanas", "Letzte 8 Wochen", "8 dernières semaines", "8 minggu terakhir", "8 tuần qua")
k("history_title_monthly", "Last 6 months", "최근 6개월 걸음 수", "直近6か月の歩数", "近 6 個月步數", "Últimos 6 meses", "Últimos 6 meses", "Letzte 6 Monate", "6 derniers mois", "6 bulan terakhir", "6 tháng qua")
k("sum_total", "Total", "합계", "合計", "合計", "Total", "Total", "Gesamt", "Total", "Total", "Tổng")
k("sum_average", "Average", "평균", "平均", "平均", "Promedio", "Média", "Durchschnitt", "Moyenne", "Rata-rata", "Trung bình")
k("sum_best", "Best", "최고", "最高", "最高", "Mejor", "Melhor", "Bestwert", "Meilleur", "Terbaik", "Cao nhất")
k("chart_goal_line",
  "Dashed line: daily goal %1$s steps", "점선: 일일 목표 %1$s걸음", "点線：1日の目標 %1$s 歩", "虛線：每日目標 %1$s 步",
  "Línea discontinua: meta diaria de %1$s pasos", "Linha tracejada: meta diária de %1$s passos",
  "Gestrichelt: Tagesziel %1$s Schritte", "Pointillés : objectif quotidien de %1$s pas",
  "Garis putus-putus: target harian %1$s langkah", "Nét đứt: mục tiêu hằng ngày %1$s bước")
k("badges_title", "Goal badges", "목표 달성 배지", "目標達成バッジ", "目標達成徽章", "Insignias de meta", "Selos de meta", "Ziel-Abzeichen", "Badges d'objectif", "Lencana target", "Huy hiệu mục tiêu")
k("badges_summary",
  "%1$d days reached · %2$d-day streak", "총 %1$d일 달성 · 연속 %2$d일", "合計 %1$d 日達成・%2$d 日連続", "共達成 %1$d 天・連續 %2$d 天",
  "%1$d días logrados · racha de %2$d días", "%1$d dias atingidos · sequência de %2$d dias",
  "%1$d Tage erreicht · %2$d Tage in Folge", "%1$d jours atteints · série de %2$d jours",
  "%1$d hari tercapai · beruntun %2$d hari", "%1$d ngày đạt · chuỗi %2$d ngày")
k("badge_first_step", "First step", "첫 걸음", "最初の一歩", "第一步", "Primer paso", "Primeiro passo", "Erster Schritt", "Premier pas", "Langkah pertama", "Bước đầu tiên")
k("badge_goal_once", "First goal", "첫 목표 달성", "初回目標達成", "首次達成目標", "Primera meta", "Primeira meta", "Erstes Ziel", "Premier objectif", "Target pertama", "Mục tiêu đầu tiên")
k("badge_streak_3", "3-day streak", "3일 연속", "3日連続", "連續 3 天", "Racha de 3 días", "Sequência de 3 dias", "3 Tage in Folge", "Série de 3 jours", "Beruntun 3 hari", "Chuỗi 3 ngày")
k("badge_streak_7", "7-day streak", "7일 연속", "7日連続", "連續 7 天", "Racha de 7 días", "Sequência de 7 dias", "7 Tage in Folge", "Série de 7 jours", "Beruntun 7 hari", "Chuỗi 7 ngày")
k("badge_days_7", "7 days recorded", "7일 기록", "7日記録", "記錄 7 天", "7 días registrados", "7 dias registrados", "7 Tage erfasst", "7 jours enregistrés", "7 hari tercatat", "Ghi 7 ngày")
k("badge_total_100k", "100K total", "누적 10만 걸음", "累計10万歩", "累計 10 萬步", "100 mil pasos", "100 mil passos", "100.000 Schritte", "100 000 pas", "Total 100 ribu", "Tổng 100 nghìn bước")
k("goal_label", "Daily goal", "일일 목표", "1日の目標", "每日目標", "Meta diaria", "Meta diária", "Tagesziel", "Objectif quotidien", "Target harian", "Mục tiêu hằng ngày")
k("goal_change", "Change", "변경", "変更", "變更", "Cambiar", "Alterar", "Ändern", "Modifier", "Ubah", "Đổi")
k("goal_dialog_title", "Set daily goal", "일일 목표 설정", "1日の目標を設定", "設定每日目標", "Elegir meta diaria", "Definir meta diária", "Tagesziel festlegen", "Définir l'objectif quotidien", "Atur target harian", "Đặt mục tiêu hằng ngày")
k("goal_option", "%1$s steps", "%1$s걸음", "%1$s 歩", "%1$s 步", "%1$s pasos", "%1$s passos", "%1$s Schritte", "%1$s pas", "%1$s langkah", "%1$s bước")
k("goal_updated_toast",
  "Daily goal set to %1$s steps.", "일일 목표를 %1$s걸음으로 바꿨어요.", "1日の目標を %1$s 歩にしました。", "每日目標已設為 %1$s 步。",
  "Meta diaria fijada en %1$s pasos.", "Meta diária definida em %1$s passos.", "Tagesziel auf %1$s Schritte gesetzt.",
  "Objectif quotidien fixé à %1$s pas.", "Target harian diatur ke %1$s langkah.", "Đặt mục tiêu hằng ngày thành %1$s bước.")

# ── 설정 화면 ──
k("settings_section_measure", "Measurement", "측정", "計測", "計步", "Medición", "Medição", "Messung", "Mesure", "Pengukuran", "Đo đếm")
k("settings_foreground",
  "Keep counting with a foreground notification",
  "포그라운드 알림으로 계속 측정",
  "通知を表示して計測を続ける",
  "以常駐通知持續計步",
  "Seguir midiendo con notificación fija",
  "Continuar medindo com notificação fixa",
  "Mit Dauerbenachrichtigung weiterzählen",
  "Continuer avec une notification permanente",
  "Terus menghitung dengan notifikasi tetap",
  "Tiếp tục đếm với thông báo thường trực")
k("settings_foreground_desc",
  "Shows today's steps in the notification and keeps measuring while the app is closed.",
  "알림 창에 오늘 걸음 수를 보여 주고, 앱을 닫아도 측정을 이어가요.",
  "通知に今日の歩数を表示し、アプリを閉じても計測を続けます。",
  "在通知顯示今日步數，關閉 App 後仍持續計步。",
  "Muestra los pasos de hoy en la notificación y sigue midiendo al cerrar la app.",
  "Mostra os passos de hoje na notificação e continua medindo com o app fechado.",
  "Zeigt die heutigen Schritte in der Benachrichtigung und zählt weiter, wenn die App geschlossen ist.",
  "Affiche les pas du jour dans la notification et continue de mesurer app fermée.",
  "Menampilkan langkah hari ini di notifikasi dan terus menghitung saat aplikasi ditutup.",
  "Hiển thị số bước hôm nay trên thông báo và tiếp tục đếm khi đóng ứng dụng.")
k("settings_foreground_on_toast",
  "Showing today's steps in the notification.",
  "알림에 오늘 걸음 수를 표시해요.",
  "通知に今日の歩数を表示します。",
  "已在通知顯示今日步數。",
  "Mostrando los pasos de hoy en la notificación.",
  "Mostrando os passos de hoje na notificação.",
  "Heutige Schritte werden in der Benachrichtigung angezeigt.",
  "Les pas du jour s'affichent dans la notification.",
  "Menampilkan langkah hari ini di notifikasi.",
  "Đang hiển thị số bước hôm nay trên thông báo.")
k("settings_foreground_off_toast",
  "Foreground notification turned off. The sensor still counts steps.",
  "포그라운드 알림을 껐어요. 걸음 수는 센서가 계속 세요.",
  "通知表示をオフにしました。歩数はセンサーが引き続き数えます。",
  "已關閉常駐通知。感應器仍會繼續計算步數。",
  "Notificación fija desactivada. El sensor sigue contando pasos.",
  "Notificação fixa desligada. O sensor continua contando passos.",
  "Dauerbenachrichtigung aus. Der Sensor zählt weiter.",
  "Notification permanente désactivée. Le capteur continue de compter.",
  "Notifikasi tetap dimatikan. Sensor tetap menghitung langkah.",
  "Đã tắt thông báo thường trực. Cảm biến vẫn tiếp tục đếm bước.")
k("settings_sensitivity",
  "Step sensitivity", "걸음 민감도", "歩数感度", "計步靈敏度", "Sensibilidad de pasos", "Sensibilidade dos passos",
  "Schrittempfindlichkeit", "Sensibilité des pas", "Sensitivitas langkah", "Độ nhạy bước")
k("sensitivity_low",
  "Low — fewer false steps", "낮음 — 오측이 적어요", "低 — 誤検出が少ない", "低 — 誤判較少",
  "Baja — menos pasos falsos", "Baixa — menos passos falsos", "Niedrig — weniger Fehltritte",
  "Faible — moins de faux pas", "Rendah — lebih sedikit salah hitung", "Thấp — ít đếm nhầm hơn")
k("sensitivity_normal",
  "Normal — recommended", "보통 — 권장", "標準 — おすすめ", "普通 — 推薦",
  "Normal — recomendado", "Normal — recomendado", "Normal — empfohlen",
  "Normale — recommandé", "Normal — disarankan", "Bình thường — khuyến nghị")
k("sensitivity_high",
  "High — counts light steps", "높음 — 가벼운 걸음도 세요", "高 — 軽い歩行もカウント", "高 — 輕微步伐也計算",
  "Alta — cuenta pasos suaves", "Alta — conta passos leves", "Hoch — zählt auch leichte Schritte",
  "Élevée — compte les pas légers", "Tinggi — menghitung langkah ringan", "Cao — đếm cả bước nhẹ")
k("sensitivity_low_short", "Low", "낮음", "低", "低", "Baja", "Baixa", "Niedrig", "Faible", "Rendah", "Thấp")
k("sensitivity_normal_short", "Normal", "보통", "標準", "普通", "Normal", "Normal", "Normal", "Normale", "Normal", "Bình thường")
k("sensitivity_high_short", "High", "높음", "高", "高", "Alta", "Alta", "Hoch", "Élevée", "Tinggi", "Cao")
k("sensitivity_dialog_title",
  "Step sensitivity", "걸음 민감도 선택", "歩数感度を選択", "選擇計步靈敏度", "Elegir sensibilidad",
  "Escolher sensibilidade", "Schrittempfindlichkeit wählen", "Choisir la sensibilité",
  "Pilih sensitivitas langkah", "Chọn độ nhạy bước")
k("sensitivity_updated_toast",
  "Sensitivity updated.", "걸음 민감도를 바꿨어요.", "歩数感度を変更しました。", "已變更計步靈敏度。",
  "Sensibilidad actualizada.", "Sensibilidade atualizada.", "Empfindlichkeit geändert.",
  "Sensibilité mise à jour.", "Sensitivitas diperbarui.", "Đã cập nhật độ nhạy.")
k("settings_section_goal", "Goal & body", "목표 · 신체", "目標・身体", "目標與身體", "Meta y cuerpo", "Meta e corpo", "Ziel & Körper", "Objectif et corps", "Target & tubuh", "Mục tiêu & cơ thể")
k("settings_goal", "Daily goal", "일일 목표", "1日の目標", "每日目標", "Meta diaria", "Meta diária", "Tagesziel", "Objectif quotidien", "Target harian", "Mục tiêu hằng ngày")
k("settings_stride", "Stride length", "보폭", "歩幅", "步幅", "Longitud del paso", "Comprimento do passo", "Schrittlänge", "Longueur du pas", "Panjang langkah", "Độ dài bước")
k("settings_weight", "Weight", "체중", "体重", "體重", "Peso", "Peso", "Gewicht", "Poids", "Berat", "Cân nặng")
k("stride_value", "%1$d cm", "%1$d cm", "%1$d cm", "%1$d cm", "%1$d cm", "%1$d cm", "%1$d cm", "%1$d cm", "%1$d cm", "%1$d cm")
k("weight_value", "%1$d kg", "%1$d kg", "%1$d kg", "%1$d kg", "%1$d kg", "%1$d kg", "%1$d kg", "%1$d kg", "%1$d kg", "%1$d kg")
k("stride_dialog_title",
  "Choose stride length", "보폭 선택", "歩幅を選択", "選擇步幅", "Elegir longitud del paso",
  "Escolher comprimento do passo", "Schrittlänge wählen", "Choisir la longueur du pas",
  "Pilih panjang langkah", "Chọn độ dài bước")
k("weight_dialog_title",
  "Choose weight", "체중 선택", "体重を選択", "選擇體重", "Elegir peso",
  "Escolher peso", "Gewicht wählen", "Choisir le poids", "Pilih berat", "Chọn cân nặng")
k("stride_updated_toast",
  "Stride length set to %1$d cm.", "보폭을 %1$d cm로 바꿨어요.", "歩幅を %1$d cm にしました。", "步幅已設為 %1$d cm。",
  "Longitud del paso fijada en %1$d cm.", "Comprimento do passo definido em %1$d cm.",
  "Schrittlänge auf %1$d cm gesetzt.", "Longueur du pas fixée à %1$d cm.",
  "Panjang langkah diatur ke %1$d cm.", "Đặt độ dài bước thành %1$d cm.")
k("weight_updated_toast",
  "Weight set to %1$d kg.", "체중을 %1$d kg로 바꿨어요.", "体重を %1$d kg にしました。", "體重已設為 %1$d kg。",
  "Peso fijado en %1$d kg.", "Peso definido em %1$d kg.", "Gewicht auf %1$d kg gesetzt.",
  "Poids fixé à %1$d kg.", "Berat diatur ke %1$d kg.", "Đặt cân nặng thành %1$d kg.")
k("settings_section_display", "Display", "화면", "表示", "顯示", "Pantalla", "Tela", "Anzeige", "Affichage", "Tampilan", "Hiển thị")
k("settings_language", "App language", "앱 언어", "アプリの言語", "App 語言", "Idioma de la app", "Idioma do app", "App-Sprache", "Langue de l'app", "Bahasa aplikasi", "Ngôn ngữ ứng dụng")
k("settings_theme", "Theme", "테마", "テーマ", "主題", "Tema", "Tema", "Design", "Thème", "Tema", "Giao diện")
k("settings_language_system", "System default", "시스템 기본", "システムの既定", "系統預設", "Predeterminado del sistema", "Padrão do sistema", "Systemstandard", "Par défaut du système", "Bawaan sistem", "Mặc định hệ thống")
k("theme_system", "Follow system", "시스템 설정 따르기", "システムに合わせる", "跟隨系統", "Seguir el sistema", "Seguir o sistema", "System folgen", "Suivre le système", "Ikuti sistem", "Theo hệ thống")
k("theme_light", "Light", "라이트", "ライト", "淺色", "Claro", "Claro", "Hell", "Clair", "Terang", "Sáng")
k("theme_dark", "Dark", "다크", "ダーク", "深色", "Oscuro", "Escuro", "Dunkel", "Sombre", "Gelap", "Tối")
k("dialog_language_title",
  "Choose app language", "앱 언어 선택", "アプリの言語を選択", "選擇 App 語言", "Elegir idioma de la app",
  "Escolher idioma do app", "App-Sprache wählen", "Choisir la langue de l'app",
  "Pilih bahasa aplikasi", "Chọn ngôn ngữ ứng dụng")
k("dialog_theme_title",
  "Choose theme", "테마 선택", "テーマを選択", "選擇主題", "Elegir tema",
  "Escolher tema", "Design wählen", "Choisir le thème", "Pilih tema", "Chọn giao diện")
k("settings_section_data", "Data", "데이터", "データ", "資料", "Datos", "Dados", "Daten", "Données", "Data", "Dữ liệu")
k("settings_csv_export",
  "Export CSV (free)", "CSV 내보내기 (무료)", "CSVエクスポート（無料）", "匯出 CSV（免費）",
  "Exportar CSV (gratis)", "Exportar CSV (grátis)", "CSV exportieren (kostenlos)",
  "Exporter en CSV (gratuit)", "Ekspor CSV (gratis)", "Xuất CSV (miễn phí)")
k("settings_csv_value", "All days", "모든 날짜 기록", "すべての日", "所有日期", "Todos los días", "Todos os dias", "Alle Tage", "Tous les jours", "Semua hari", "Tất cả các ngày")
k("csv_export_success",
  "CSV saved: %1$s", "CSV를 저장했어요: %1$s", "CSV を保存しました: %1$s", "已儲存 CSV：%1$s",
  "CSV guardado: %1$s", "CSV salvo: %1$s", "CSV gespeichert: %1$s",
  "CSV enregistré : %1$s", "CSV disimpan: %1$s", "Đã lưu CSV: %1$s")
k("csv_export_failed",
  "Couldn't save the CSV.", "CSV를 저장하지 못했어요.", "CSV を保存できませんでした。", "無法儲存 CSV。",
  "No se pudo guardar el CSV.", "Não foi possível salvar o CSV.", "CSV konnte nicht gespeichert werden.",
  "Impossible d'enregistrer le CSV.", "Gagal menyimpan CSV.", "Không thể lưu CSV.")
k("settings_section_about", "About", "정보", "情報", "資訊", "Información", "Sobre", "Info", "À propos", "Tentang", "Thông tin")
k("settings_contact",
  "Contact & app info", "문의하기 · 앱 정보", "お問い合わせ・アプリ情報", "聯絡與應用程式資訊",
  "Contacto e información", "Contato e informações", "Kontakt & App-Info",
  "Contact et infos de l'app", "Kontak & info aplikasi", "Liên hệ & thông tin ứng dụng")
k("settings_privacy", "Privacy policy", "개인정보처리방침", "プライバシーポリシー", "隱私權政策", "Política de privacidad", "Política de privacidade", "Datenschutzerklärung", "Politique de confidentialité", "Kebijakan privasi", "Chính sách quyền riêng tư")
k("settings_version", "Version", "버전", "バージョン", "版本", "Versión", "Versão", "Version", "Version", "Versi", "Phiên bản")
k("settings_local_only",
  "Step records and settings are stored only on this device. No sign-up, no login.",
  "걸음 기록과 설정은 이 기기 안에만 저장돼요. 회원가입도 로그인도 없어요.",
  "歩数記録と設定はこの端末内にのみ保存されます。会員登録もログインも不要です。",
  "步數紀錄與設定只儲存在此裝置內。不需註冊，也不需登入。",
  "Los registros y ajustes se guardan solo en este dispositivo. Sin registro ni inicio de sesión.",
  "Registros e configurações ficam salvos só neste aparelho. Sem cadastro, sem login.",
  "Schrittaufzeichnungen und Einstellungen werden nur auf diesem Gerät gespeichert. Keine Anmeldung, kein Login.",
  "Les relevés et réglages sont stockés uniquement sur cet appareil. Sans inscription ni connexion.",
  "Catatan langkah dan pengaturan hanya tersimpan di perangkat ini. Tanpa daftar, tanpa login.",
  "Dữ liệu bước và cài đặt chỉ lưu trên thiết bị này. Không đăng ký, không đăng nhập.")
k("settings_admob_notice",
  "A Google AdMob banner is shown at the bottom of the screen. Ad ID may be used for personalized ads.",
  "화면 아래에는 Google AdMob 배너 광고가 표시돼요. 맞춤 광고에 광고 ID가 쓰일 수 있어요.",
  "画面下部に Google AdMob のバナー広告が表示されます。パーソナライズ広告に広告 ID が使われる場合があります。",
  "畫面下方會顯示 Google AdMob 橫幅廣告。個人化廣告可能使用廣告 ID。",
  "En la parte inferior se muestra un banner de Google AdMob. El ID de publicidad puede usarse para anuncios personalizados.",
  "Na parte inferior é exibido um banner do Google AdMob. O ID de publicidade pode ser usado para anúncios personalizados.",
  "Am unteren Bildschirmrand wird ein Google AdMob-Banner angezeigt. Die Werbe-ID kann für personalisierte Anzeigen verwendet werden.",
  "Une bannière Google AdMob s'affiche en bas de l'écran. L'ID publicitaire peut servir aux annonces personnalisées.",
  "Spanduk Google AdMob ditampilkan di bagian bawah layar. ID iklan dapat dipakai untuk iklan yang dipersonalisasi.",
  "Một biểu ngữ Google AdMob hiển thị ở cuối màn hình. ID quảng cáo có thể được dùng cho quảng cáo cá nhân hóa.")

# ── 버튼 · 문의하기 다이얼로그 ──
k("btn_cancel", "Cancel", "취소", "キャンセル", "取消", "Cancelar", "Cancelar", "Abbrechen", "Annuler", "Batal", "Hủy")
k("action_close", "Close", "닫기", "閉じる", "關閉", "Cerrar", "Fechar", "Schließen", "Fermer", "Tutup", "Đóng")
k("toast_open_failed", "Couldn't open the app.", "앱을 열지 못했어요.", "アプリを開けませんでした。", "無法開啟應用程式。", "No se pudo abrir la app.", "Não foi possível abrir o app.", "App konnte nicht geöffnet werden.", "Impossible d'ouvrir l'application.", "Gagal membuka aplikasi.", "Không thể mở ứng dụng.")
k("toast_cant_open_browser", "Couldn't open the browser.", "브라우저를 열지 못했어요.", "ブラウザを開けませんでした。", "無法開啟瀏覽器。", "No se pudo abrir el navegador.", "Não foi possível abrir o navegador.", "Browser konnte nicht geöffnet werden.", "Impossible d'ouvrir le navigateur.", "Gagal membuka browser.", "Không thể mở trình duyệt.")
k("contact_title",
  "Contact & app info", "문의하기 · 앱 정보", "お問い合わせ・アプリ情報", "聯絡與應用程式資訊",
  "Contacto e información", "Contato e informações", "Kontakt & App-Info",
  "Contact et infos", "Kontak & info aplikasi", "Liên hệ & thông tin")
k("contact_operator_label", "Operator", "운영자", "運営者", "營運者", "Operador", "Operador", "Betreiber", "Exploitant", "Operator", "Người vận hành")
k("contact_email_label", "Email", "이메일", "メール", "電子郵件", "Correo", "E-mail", "E-Mail", "E-mail", "Email", "Email")
k("contact_mail", "Send email", "메일 보내기", "メールを送る", "傳送郵件", "Enviar correo", "Enviar e-mail", "E-Mail senden", "Envoyer un e-mail", "Kirim email", "Gửi email")
k("contact_copy_email", "Copy email", "이메일 복사", "メールをコピー", "複製電子郵件", "Copiar correo", "Copiar e-mail", "E-Mail kopieren", "Copier l'e-mail", "Salin email", "Sao chép email")
k("contact_email_copied", "Email copied.", "이메일을 복사했어요.", "メールをコピーしました。", "已複製電子郵件。", "Correo copiado.", "E-mail copiado.", "E-Mail kopiert.", "E-mail copié.", "Email disalin.", "Đã sao chép email.")
k("contact_page", "Open contact page", "문의 페이지 열기", "お問い合わせページを開く", "開啟聯絡頁面", "Abrir página de contacto", "Abrir página de contato", "Kontaktseite öffnen", "Ouvrir la page de contact", "Buka halaman kontak", "Mở trang liên hệ")
k("privacy_policy", "Privacy policy", "개인정보처리방침", "プライバシーポリシー", "隱私權政策", "Política de privacidad", "Política de privacidade", "Datenschutzerklärung", "Politique de confidentialité", "Kebijakan privasi", "Chính sách quyền riêng tư")

# ── 홈 화면 위젯 ──
k("widget_label",
  "Simple Pedometer widget", "초간단만보기 위젯", "シンプル万歩計ウィジェット", "簡易計步器小工具",
  "Widget Podómetro Simple", "Widget Pedômetro Simples", "Schrittzähler-Widget",
  "Widget Podomètre Simple", "Widget Penghitung Langkah", "Tiện ích Máy Đếm Bước")
k("widget_description",
  "Today's steps on your home screen", "홈 화면에서 오늘 걸음 수를 바로 봐요", "ホーム画面で今日の歩数をすぐ確認", "在主畫面直接查看今日步數",
  "Pasos de hoy en tu pantalla de inicio", "Passos de hoje na tela inicial", "Heutige Schritte direkt auf dem Startbildschirm",
  "Les pas du jour sur votre écran d'accueil", "Langkah hari ini di layar utama", "Số bước hôm nay ngay trên màn hình chính")
k("widget_today_label", "Today's steps", "오늘 걸음", "今日の歩数", "今日步數", "Pasos de hoy", "Passos de hoje", "Heutige Schritte", "Pas du jour", "Langkah hari ini", "Bước hôm nay")
k("widget_goal_summary",
  "Goal %1$s · %2$d%%", "목표 %1$s · %2$d%%", "目標 %1$s・%2$d%%", "目標 %1$s・%2$d%%",
  "Meta %1$s · %2$d%%", "Meta %1$s · %2$d%%", "Ziel %1$s · %2$d%%",
  "Objectif %1$s · %2$d%%", "Target %1$s · %2$d%%", "Mục tiêu %1$s · %2$d%%")
k("widget_goal_reached",
  "Goal %1$s reached!", "목표 %1$s 달성!", "目標 %1$s 達成！", "已達目標 %1$s！",
  "¡Meta %1$s lograda!", "Meta %1$s atingida!", "Ziel %1$s erreicht!",
  "Objectif %1$s atteint !", "Target %1$s tercapai!", "Đã đạt mục tiêu %1$s!")

# ── 포그라운드 알림 ──
k("notification_channel_name", "Step counting", "걸음 측정", "歩数計測", "計步", "Conteo de pasos", "Contagem de passos", "Schrittzählung", "Comptage des pas", "Penghitungan langkah", "Đếm bước")
k("notification_channel_desc",
  "Shows today's steps while measuring", "측정 중 오늘 걸음 수를 표시해요", "計測中の今日の歩数を表示します", "計步時顯示今日步數",
  "Muestra los pasos de hoy mientras mide", "Mostra os passos de hoje durante a medição", "Zeigt beim Zählen die heutigen Schritte",
  "Affiche les pas du jour pendant la mesure", "Menampilkan langkah hari ini saat menghitung", "Hiển thị số bước hôm nay khi đang đếm")
k("notification_title",
  "Simple Pedometer is counting", "초간단만보기 측정 중", "シンプル万歩計 計測中", "簡易計步器 計步中",
  "Podómetro Simple midiendo", "Pedômetro Simples medindo", "Schrittzähler zählt",
  "Podomètre Simple en marche", "Penghitung Langkah menghitung", "Máy Đếm Bước đang đếm")
k("notification_text",
  "Today %1$s steps · %2$d%% of goal", "오늘 %1$s걸음 · 목표 %2$d%%", "今日 %1$s 歩・目標 %2$d%%", "今日 %1$s 步・目標 %2$d%%",
  "Hoy %1$s pasos · %2$d%% de la meta", "Hoje %1$s passos · %2$d%% da meta", "Heute %1$s Schritte · %2$d%% des Ziels",
  "Aujourd'hui %1$s pas · %2$d%% de l'objectif", "Hari ini %1$s langkah · %2$d%% target", "Hôm nay %1$s bước · %2$d%% mục tiêu")
k("notification_text_goal",
  "Today %1$s steps · goal reached!", "오늘 %1$s걸음 · 목표 달성!", "今日 %1$s 歩・目標達成！", "今日 %1$s 步・達成目標！",
  "Hoy %1$s pasos · ¡meta lograda!", "Hoje %1$s passos · meta atingida!", "Heute %1$s Schritte · Ziel erreicht!",
  "Aujourd'hui %1$s pas · objectif atteint !", "Hari ini %1$s langkah · target tercapai!", "Hôm nay %1$s bước · đạt mục tiêu!")

# ── 광고 제거 (인앱 결제, remove_ads) ──
k("remove_ads_title",
  "Remove ads", "광고 제거", "広告を削除", "移除廣告", "Quitar anuncios",
  "Remover anúncios", "Werbung entfernen", "Supprimer les publicités", "Hapus iklan", "Xóa quảng cáo")
k("remove_ads_sub",
  "One purchase removes ads permanently for this Google account. If you reinstall the app, use Restore purchase to bring it back.",
  "한 번 결제하면 이 Google 계정에서 광고가 영구히 사라져요. 앱을 다시 설치해도 구매 복원으로 되살릴 수 있어요.",
  "1回の購入で、この Google アカウントの広告が永久に表示されなくなります。アプリを再インストールしても「購入を復元」で戻せます。",
  "購買一次後，這個 Google 帳號將永久不再顯示廣告。重新安裝 App 後，也可以用「恢復購買」找回。",
  "Con una sola compra, los anuncios desaparecen para siempre en esta cuenta de Google. Si reinstalas la app, puedes recuperarla con Restaurar compra.",
  "Uma única compra remove os anúncios permanentemente nesta conta do Google. Se reinstalar o app, use Restaurar compra para recuperá-la.",
  "Ein einmaliger Kauf entfernt die Werbung für dieses Google-Konto dauerhaft. Nach einer Neuinstallation kannst du sie mit „Kauf wiederherstellen“ zurückholen.",
  "Un seul achat supprime définitivement les publicités pour ce compte Google. Si vous réinstallez l'application, utilisez « Restaurer l'achat » pour le récupérer.",
  "Sekali beli, iklan hilang permanen untuk akun Google ini. Jika memasang ulang aplikasi, gunakan Pulihkan pembelian untuk mengembalikannya.",
  "Chỉ cần mua một lần, quảng cáo sẽ biến mất vĩnh viễn trên tài khoản Google này. Nếu cài lại ứng dụng, hãy dùng Khôi phục giao dịch để lấy lại.")
k("remove_ads_button",
  "Remove ads · %1$s", "광고 제거 · %1$s", "広告を削除 · %1$s", "移除廣告 · %1$s", "Quitar anuncios · %1$s",
  "Remover anúncios · %1$s", "Werbung entfernen · %1$s", "Supprimer les publicités · %1$s", "Hapus iklan · %1$s", "Xóa quảng cáo · %1$s")
k("remove_ads_done_badge",
  "Ads removed ✓", "광고 제거 완료 ✓", "広告削除済み ✓", "已移除廣告 ✓", "Anuncios quitados ✓",
  "Anúncios removidos ✓", "Werbung entfernt ✓", "Publicités supprimées ✓", "Iklan dihapus ✓", "Đã xóa quảng cáo ✓")
k("remove_ads_done_sub",
  "Ads are no longer shown.", "광고가 더 이상 표시되지 않아요.", "広告は表示されなくなりました。", "不再顯示廣告。", "Los anuncios ya no se muestran.",
  "Os anúncios não são mais exibidos.", "Es wird keine Werbung mehr angezeigt.", "Les publicités ne sont plus affichées.", "Iklan tidak lagi ditampilkan.", "Quảng cáo không còn hiển thị nữa.")
k("remove_ads_restore",
  "Restore purchase", "구매 복원", "購入を復元", "恢復購買", "Restaurar compra",
  "Restaurar compra", "Kauf wiederherstellen", "Restaurer l'achat", "Pulihkan pembelian", "Khôi phục giao dịch")
k("remove_ads_play_note",
  "Payment is processed through Google Play.", "결제는 Google Play 스토어를 통해 진행돼요.", "お支払いは Google Play で処理されます。", "付款由 Google Play 處理。", "El pago se procesa a través de Google Play.",
  "O pagamento é processado pelo Google Play.", "Die Zahlung wird über Google Play abgewickelt.", "Le paiement est traité par Google Play.", "Pembayaran diproses melalui Google Play.", "Thanh toán được xử lý qua Google Play.")
k("remove_ads_status_connecting",
  "Connecting to Google Play…", "Google Play 스토어에 연결하는 중…", "Google Play に接続中…", "正在連線至 Google Play…", "Conectando con Google Play…",
  "Conectando ao Google Play…", "Verbindung zu Google Play wird hergestellt…", "Connexion à Google Play…", "Menghubungkan ke Google Play…", "Đang kết nối với Google Play…")
k("remove_ads_status_connected",
  "Connected to Google Play.", "Google Play 스토어에 연결됐어요.", "Google Play に接続しました。", "已連線至 Google Play。", "Conectado a Google Play.",
  "Conectado ao Google Play.", "Mit Google Play verbunden.", "Connecté à Google Play.", "Terhubung ke Google Play.", "Đã kết nối với Google Play.")
k("remove_ads_status_unavailable",
  "Google Play is not available right now. Please try again shortly.", "Google Play 스토어에 연결할 수 없어요. 잠시 후 다시 시도해 주세요.", "現在 Google Play に接続できません。しばらくしてからもう一度お試しください。", "目前無法連線至 Google Play，請稍後再試。", "Google Play no está disponible ahora mismo. Inténtalo de nuevo en unos instantes.",
  "O Google Play não está disponível no momento. Tente novamente em instantes.", "Google Play ist gerade nicht verfügbar. Bitte versuche es in Kürze erneut.", "Google Play n'est pas disponible pour le moment. Réessayez dans un instant.", "Google Play tidak tersedia saat ini. Coba lagi sebentar lagi.", "Google Play hiện không khả dụng. Vui lòng thử lại sau giây lát.")
k("remove_ads_status_product_unavailable",
  "The remove-ads item could not be loaded. Please try again shortly.", "지금은 광고 제거 상품을 불러올 수 없어요. 잠시 후 다시 시도해 주세요.", "現在、広告削除アイテムを読み込めません。しばらくしてからもう一度お試しください。", "目前無法載入移除廣告商品，請稍後再試。", "No se pudo cargar el artículo de quitar anuncios. Inténtalo de nuevo en unos instantes.",
  "Não foi possível carregar o item de remover anúncios. Tente novamente em instantes.", "Das Werbung-entfernen-Produkt konnte nicht geladen werden. Bitte versuche es in Kürze erneut.", "Impossible de charger l'article Supprimer les publicités. Réessayez dans un instant.", "Item hapus iklan tidak dapat dimuat. Coba lagi sebentar lagi.", "Không thể tải mục xóa quảng cáo. Vui lòng thử lại sau giây lát.")
k("remove_ads_status_purchasing",
  "Opening the payment screen…", "결제 화면을 여는 중…", "お支払い画面を開いています…", "正在開啟付款畫面…", "Abriendo la pantalla de pago…",
  "Abrindo a tela de pagamento…", "Zahlungsbildschirm wird geöffnet…", "Ouverture de l'écran de paiement…", "Membuka layar pembayaran…", "Đang mở màn hình thanh toán…")
k("remove_ads_status_pending",
  "Your payment is pending approval. Ads will disappear once approved.", "결제를 승인하고 있어요. 승인되면 광고가 자동으로 사라져요.", "購入を承認中です。承認されると広告が自動で消えます。", "正在等待付款核准，核准後廣告會自動消失。", "El pago está pendiente de aprobación. Los anuncios desaparecerán cuando se apruebe.",
  "O pagamento está aguardando aprovação. Os anúncios sumirão quando for aprovado.", "Deine Zahlung wartet auf die Freigabe. Sobald sie freigegeben ist, verschwindet die Werbung.", "Le paiement est en attente de validation. Les publicités disparaîtront une fois validé.", "Pembayaran menunggu persetujuan. Iklan akan hilang setelah disetujui.", "Giao dịch đang chờ phê duyệt. Quảng cáo sẽ biến mất khi được duyệt.")
k("remove_ads_status_purchased",
  "Ads removed.", "광고 제거가 완료됐어요.", "広告の削除が完了しました。", "已移除廣告。", "Anuncios quitados.",
  "Anúncios removidos.", "Werbung entfernt.", "Publicités supprimées.", "Iklan dihapus.", "Đã xóa quảng cáo.")
k("remove_ads_status_restored",
  "Purchase restored.", "기존 구매를 복원했어요.", "以前の購入を復元しました。", "已恢復先前的購買。", "Compra restaurada.",
  "Compra restaurada.", "Kauf wiederhergestellt.", "Achat restauré.", "Pembelian dipulihkan.", "Đã khôi phục giao dịch.")
k("remove_ads_status_restore_empty",
  "No purchase to restore was found.", "복원할 구매 내역이 없어요.", "復元できる購入履歴がありません。", "沒有可恢復的購買紀錄。", "No se encontró ninguna compra para restaurar.",
  "Nenhuma compra para restaurar foi encontrada.", "Kein Kauf zum Wiederherstellen gefunden.", "Aucun achat à restaurer n'a été trouvé.", "Tidak ada pembelian untuk dipulihkan.", "Không tìm thấy giao dịch nào để khôi phục.")
k("remove_ads_status_canceled",
  "Purchase canceled.", "결제가 취소됐어요.", "購入がキャンセルされました。", "已取消購買。", "Compra cancelada.",
  "Compra cancelada.", "Kauf abgebrochen.", "Achat annulé.", "Pembelian dibatalkan.", "Đã hủy giao dịch.")
k("remove_ads_status_failed",
  "The purchase could not be completed. Please try again shortly.", "결제를 완료하지 못했어요. 잠시 후 다시 시도해 주세요.", "購入を完了できませんでした。しばらくしてからもう一度お試しください。", "無法完成購買，請稍後再試。", "No se pudo completar la compra. Inténtalo de nuevo en unos instantes.",
  "Não foi possível concluir a compra. Tente novamente em instantes.", "Der Kauf konnte nicht abgeschlossen werden. Bitte versuche es in Kürze erneut.", "L'achat n'a pas pu être finalisé. Réessayez dans un instant.", "Pembelian tidak dapat diselesaikan. Coba lagi sebentar lagi.", "Không thể hoàn tất giao dịch. Vui lòng thử lại sau giây lát.")
k("remove_ads_status_already_owned",
  "You already own this item. Loading your purchase…", "이미 구매한 상품이에요. 구매 내역을 불러오는 중…", "すでに購入済みの商品です。購入履歴を読み込んでいます…", "您已經購買此商品，正在載入購買紀錄…", "Ya tienes este artículo. Cargando tu compra…",
  "Você já possui este item. Carregando sua compra…", "Du besitzt diesen Artikel bereits. Dein Kauf wird geladen…", "Vous possédez déjà cet article. Chargement de votre achat…", "Anda sudah memiliki item ini. Memuat pembelian…", "Bạn đã sở hữu mục này. Đang tải giao dịch…")


def esc(s: str) -> str:
    return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")


def android_escape(s: str) -> str:
    out = s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
    out = out.replace("'", "\\'")
    out = out.replace('"', '\\"')
    return out


def main():
    keys = list(S.keys())
    for folder, idx in LANGS:
        d = os.path.join(RES, folder)
        os.makedirs(d, exist_ok=True)
        lines = ['<?xml version="1.0" encoding="utf-8"?>',
                 f"<!-- {HEADER[folder]} -->",
                 "<resources>"]
        if folder == "values":
            for name, value in NON_TRANSLATABLE:
                lines.append(f'    <string name="{name}" translatable="false">{esc(value)}</string>')
        for key in keys:
            lines.append(f'    <string name="{key}">{android_escape(S[key][idx])}</string>')
        lines.append("</resources>")
        with open(os.path.join(d, "strings.xml"), "w", encoding="utf-8") as f:
            f.write("\n".join(lines) + "\n")
        print(f"wrote {folder}/strings.xml ({len(keys)} keys + {len(NON_TRANSLATABLE) if folder == 'values' else 0} fixed)")

    dbg = os.path.join(ROOT, "app", "src", "debug", "res", "values")
    os.makedirs(dbg, exist_ok=True)
    with open(os.path.join(dbg, "strings.xml"), "w", encoding="utf-8") as f:
        f.write('<?xml version="1.0" encoding="utf-8"?>\n<resources>\n'
                '    <!-- 디버그 빌드 전용 Google 공식 테스트 배너 광고 단위 ID -->\n'
                '    <string name="admob_banner_unit_id" translatable="false">'
                'ca-app-pub-3940256099942544/6300978111</string>\n</resources>\n')
    print("wrote debug/res/values/strings.xml")

    xd = os.path.join(RES, "xml")
    os.makedirs(xd, exist_ok=True)
    tags = ["en", "ko", "ja", "zh-TW", "es", "pt-BR", "de", "fr", "id", "vi"]
    body = "\n".join(f'    <locale android:name="{t}" />' for t in tags)
    with open(os.path.join(xd, "locales_config.xml"), "w", encoding="utf-8") as f:
        f.write('<?xml version="1.0" encoding="utf-8"?>\n'
                '<locale-config xmlns:android="http://schemas.android.com/apk/res/android">\n'
                + body + "\n</locale-config>\n")
    print("wrote xml/locales_config.xml")


if __name__ == "__main__":
    main()
