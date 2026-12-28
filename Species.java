package com.ruhdas;

import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;

public enum Species {
    KOZKUYRUK("kozkuyruk", "Közkuyruk", Element.ATES, null, 34, 12, 10, 0.8F, 1.0F, 0xEC702E, 0xFFE6B6, true, "Kuyruğunda kor", "taşıyan tilki",
            0, null, 0, 25, false, "plains savanna savanna_plateau desert badlands sunflower_plains",
            new Move("Pençe", Element.NORMAL, 40, 100, Move.Kind.MELEE),
            new Move("Kor Püskürt", Element.ATES, 55, 100, Move.Kind.BREATH),
            new Move("Alev Topu", Element.ATES, 70, 85, Move.Kind.PROJECTILE),
            new Move("Ateş Çemberi", Element.ATES, 60, 90, Move.Kind.BURST)),
    DALGACIK("dalgacik", "Dalgacık", Element.SU, Element.BUZ, 38, 10, 11, 0.8F, 0.8F, 0x60C0EC, 0xFF80AC, true, "Neşeli bir su", "semenderi",
            0, null, 0, 25, true, "beach swamp mangrove_swamp plains river",
            new Move("Su Fışkırt", Element.SU, 55, 95, Move.Kind.BREATH),
            new Move("Köpük Topu", Element.SU, 50, 100, Move.Kind.PROJECTILE),
            new Move("Buz Kırağı", Element.BUZ, 70, 85, Move.Kind.PROJECTILE),
            new Move("Şifalı Dalga", Element.SU, 0, 100, Move.Kind.HEAL)),
    YOSUNSIRT("yosunsirt", "Yosunsırt", Element.DOGA, Element.TOPRAK, 42, 10, 13, 0.9F, 0.9F, 0x92CC68, 0x92683C, true, "Sırtında bahçe", "taşıyan kaplumbağa",
            0, null, 0, 25, false, "forest swamp jungle plains",
            new Move("Kabuk Darbesi", Element.NORMAL, 45, 100, Move.Kind.MELEE),
            new Move("Yaprak Yeli", Element.DOGA, 55, 95, Move.Kind.BREATH),
            new Move("Kök Patlaması", Element.TOPRAK, 70, 85, Move.Kind.BURST),
            new Move("Fotosentez", Element.DOGA, 0, 100, Move.Kind.HEAL)),
    AYAZDIS("ayazdis", "Ayazdiş", Element.BUZ, null, 34, 12, 10, 0.8F, 1.1F, 0xD4EAFC, 0x709ED6, false, "Buz dişli", "yavru kurt",
            0, null, 0, 30, false, "snowy_plains snowy_taiga ice_spikes grove taiga",
            new Move("Isırık", Element.NORMAL, 45, 100, Move.Kind.MELEE),
            new Move("Ayaz Nefesi", Element.BUZ, 55, 95, Move.Kind.BREATH),
            new Move("Buz Mızrağı", Element.BUZ, 70, 85, Move.Kind.PROJECTILE),
            new Move("Tipi", Element.BUZ, 62, 90, Move.Kind.BURST)),
    SIMSEKKULAK("simsekkulak", "Şimşekkulak", Element.ELEKTRIK, null, 30, 13, 9, 0.7F, 1.1F, 0xFFD638, 0x50DCFF, false, "Kulakları", "yıldırım çeker",
            0, null, 0, 30, false, "plains sunflower_plains meadow flower_forest",
            new Move("Zıpla Tekme", Element.NORMAL, 40, 100, Move.Kind.MELEE),
            new Move("Kıvılcım", Element.ELEKTRIK, 50, 100, Move.Kind.PROJECTILE),
            new Move("Yıldırım", Element.ELEKTRIK, 80, 75, Move.Kind.BOLT),
            new Move("Statik Dalga", Element.ELEKTRIK, 60, 90, Move.Kind.BURST)),
    KAYABOYNUZ("kayaboynuz", "Kayaboynuz", Element.TOPRAK, null, 44, 11, 14, 1.0F, 1.1F, 0xB09678, 0xFF7828, false, "Kaya zırhlı", "inatçı koç",
            0, null, 0, 30, false, "stony_peaks windswept_hills badlands meadow",
            new Move("Boynuz Vur", Element.TOPRAK, 55, 100, Move.Kind.MELEE),
            new Move("Kaya Fırlat", Element.TOPRAK, 65, 90, Move.Kind.PROJECTILE),
            new Move("Deprem", Element.TOPRAK, 80, 75, Move.Kind.BURST),
            new Move("Taş Kabuk", Element.TOPRAK, 0, 100, Move.Kind.HEAL)),
    BULUTKANAT("bulutkanat", "Bulutkanat", Element.HAVA, Element.ISIK, 32, 12, 10, 0.8F, 1.2F, 0xECF1FF, 0xFFC832, false, "Haleli bulut", "baykuşu",
            0, null, 0, 30, false, "meadow windswept_hills cherry_grove plains",
            new Move("Kanat Vur", Element.HAVA, 45, 100, Move.Kind.MELEE),
            new Move("Rüzgâr Kesiği", Element.HAVA, 55, 95, Move.Kind.PROJECTILE),
            new Move("Hortum", Element.HAVA, 70, 85, Move.Kind.BURST),
            new Move("Gün Işığı", Element.ISIK, 65, 90, Move.Kind.BOLT)),
    GOLGEPATI("golgepati", "Gölgepati", Element.GOLGE, null, 32, 13, 9, 0.7F, 0.9F, 0x563E80, 0xEC5AFF, false, "Gecede parlayan", "sinsi kedi",
            0, null, 0, 30, false, "dark_forest taiga old_growth_spruce_taiga swamp",
            new Move("Gölge Pençe", Element.GOLGE, 55, 100, Move.Kind.MELEE),
            new Move("Karanlık Küre", Element.GOLGE, 65, 90, Move.Kind.PROJECTILE),
            new Move("Kâbus", Element.GOLGE, 78, 80, Move.Kind.BURST),
            new Move("Sinsi Atılış", Element.NORMAL, 40, 100, Move.Kind.MELEE)),
    ISIKBOYNUZ("isikboynuz", "Işıkboynuz", Element.ISIK, Element.DOGA, 36, 11, 11, 0.8F, 1.6F, 0xF0CE98, 0xFFE878, false, "Boynuzu ışık", "saçan geyik",
            0, null, 0, 30, false, "flower_forest cherry_grove birch_forest forest",
            new Move("Boynuz Işını", Element.ISIK, 60, 95, Move.Kind.BREATH),
            new Move("Yıldız Tozu", Element.ISIK, 55, 100, Move.Kind.PROJECTILE),
            new Move("Çiçek Dansı", Element.DOGA, 60, 90, Move.Kind.BURST),
            new Move("Şifa Işığı", Element.ISIK, 0, 100, Move.Kind.HEAL)),
    KIZILPUL("kizilpul", "Kızılpul", Element.ATES, Element.ELEKTRIK, 36, 13, 11, 0.9F, 1.1F, 0xDC382E, 0xFFD41E, false, "Şimşek kuyruklu", "yavru ejder",
            0, null, 0, 30, false, "badlands savanna windswept_savanna desert",
            new Move("Ejder Nefesi", Element.ATES, 65, 90, Move.Kind.BREATH),
            new Move("Şimşek Kuyruk", Element.ELEKTRIK, 55, 100, Move.Kind.MELEE),
            new Move("Alev Küresi", Element.ATES, 70, 85, Move.Kind.PROJECTILE),
            new Move("Gök Gürültüsü", Element.ELEKTRIK, 80, 75, Move.Kind.BOLT)),
    KOZCUCE("kozcuce", "Közcüce", Element.ATES, Element.TOPRAK, 34, 11, 10, 0.75F, 1.5F, 0xFF6A2A, 0x8AB961, false, "Lav çekirdekli", "minik cüce",
            1, "magmadev", 16, 60, false, "badlands desert savanna eroded_badlands stony_peaks",
            new Move("Kor Tokadı", Element.ATES, 45, 100, Move.Kind.MELEE),
            new Move("Çakıl Atışı", Element.TOPRAK, 45, 100, Move.Kind.PROJECTILE),
            new Move("Küçük Alev", Element.ATES, 50, 95, Move.Kind.BREATH),
            new Move("İnatçı Zıplayış", Element.NORMAL, 40, 100, Move.Kind.MELEE)),
    MAGMADEV("magmadev", "Magmadev", Element.ATES, Element.TOPRAK, 48, 14, 13, 1.12F, 2.25F, 0xFF6A2A, 0x8AB961, false, "Ağır kaya", "kollu dev",
            2, "volkanlord", 36, 14, false, "badlands desert savanna eroded_badlands stony_peaks",
            new Move("Magma Yumruğu", Element.ATES, 70, 95, Move.Kind.MELEE),
            new Move("Bazalt Güllesi", Element.TOPRAK, 70, 90, Move.Kind.PROJECTILE),
            new Move("Lav Seli", Element.ATES, 72, 85, Move.Kind.BREATH),
            new Move("Yer Sarsan", Element.TOPRAK, 68, 90, Move.Kind.BURST)),
    VOLKANLORD("volkanlord", "Volkanlord", Element.ATES, Element.TOPRAK, 64, 18, 17, 1.38F, 2.8F, 0xFF6A2A, 0x8AB961, false, "Volkan bacalı", "efendi",
            3, null, 0, 3, false, "badlands desert savanna eroded_badlands stony_peaks",
            new Move("Volkan Gazabı", Element.ATES, 95, 80, Move.Kind.BURST),
            new Move("Obsidyen Çekiç", Element.TOPRAK, 90, 90, Move.Kind.MELEE),
            new Move("Püsküren Krater", Element.ATES, 85, 85, Move.Kind.BOLT),
            new Move("Kül Yağmuru", Element.TOPRAK, 75, 90, Move.Kind.BURST)),
    BUHARRUH("buharruh", "Buharruh", Element.ATES, Element.SU, 34, 11, 10, 0.75F, 1.54F, 0xFF6A2A, 0x0C91CC, false, "Bacalı buhar", "ruhu",
            1, "kaynargoz", 16, 60, true, "badlands desert savanna swamp beach",
            new Move("Buhar Üfle", Element.ATES, 45, 100, Move.Kind.BREATH),
            new Move("Sıcak Damla", Element.SU, 45, 100, Move.Kind.PROJECTILE),
            new Move("Kaynar Tokat", Element.SU, 40, 100, Move.Kind.MELEE),
            new Move("Buhar Perdesi", Element.SU, 0, 100, Move.Kind.HEAL)),
    KAYNARGOZ("kaynargoz", "Kaynargöz", Element.ATES, Element.SU, 48, 14, 13, 1.0F, 2.0F, 0xFF6A2A, 0x0C91CC, false, "Kıvrımlı su", "yılanı",
            2, "gayzerejder", 36, 14, true, "badlands desert savanna swamp beach",
            new Move("Kaynar Jet", Element.SU, 68, 90, Move.Kind.BREATH),
            new Move("Kızgın Göz", Element.ATES, 70, 90, Move.Kind.BOLT),
            new Move("Yılan Sarışı", Element.NORMAL, 55, 100, Move.Kind.MELEE),
            new Move("Buhar Patlaması", Element.ATES, 72, 85, Move.Kind.BURST)),
    GAYZEREJDER("gayzerejder", "Gayzerejder", Element.ATES, Element.SU, 64, 18, 17, 1.0F, 2.19F, 0xFF6A2A, 0x0C91CC, false, "Gayzer püsküren", "ejder",
            3, null, 0, 3, true, "badlands desert savanna swamp beach",
            new Move("Gayzer Kükreyişi", Element.SU, 90, 85, Move.Kind.BURST),
            new Move("Ejder Buharı", Element.ATES, 88, 90, Move.Kind.BREATH),
            new Move("Kaynar Kanat", Element.SU, 80, 95, Move.Kind.MELEE),
            new Move("Gök Gayzeri", Element.SU, 95, 75, Move.Kind.BOLT)),
    KIVILCIMPERISI("kivilcimperisi", "Kıvılcımperisi", Element.ATES, Element.ELEKTRIK, 34, 11, 10, 0.62F, 1.78F, 0xFF6A2A, 0xCCEE00, false, "Parlak enerji", "perisi",
            1, "plazmakanat", 16, 60, false, "plains savanna sunflower_plains windswept_savanna meadow",
            new Move("Peri Kıvılcımı", Element.ELEKTRIK, 45, 100, Move.Kind.PROJECTILE),
            new Move("Minik Çakım", Element.ELEKTRIK, 55, 90, Move.Kind.BOLT),
            new Move("Işıltı Tozu", Element.ATES, 45, 100, Move.Kind.BREATH),
            new Move("Neşe Parıltısı", Element.ELEKTRIK, 0, 100, Move.Kind.HEAL)),
    PLAZMAKANAT("plazmakanat", "Plazmakanat", Element.ATES, Element.ELEKTRIK, 48, 14, 13, 0.6F, 2.0F, 0xFF6A2A, 0xCCEE00, false, "Alev kanatlı", "kuş",
            2, "gunesanka", 36, 14, false, "plains savanna sunflower_plains windswept_savanna meadow",
            new Move("Plazma Kanadı", Element.ELEKTRIK, 68, 95, Move.Kind.MELEE),
            new Move("Plazma Oku", Element.ELEKTRIK, 70, 90, Move.Kind.PROJECTILE),
            new Move("Kor Tüyleri", Element.ATES, 65, 95, Move.Kind.BREATH),
            new Move("Elektron Girdabı", Element.ELEKTRIK, 72, 85, Move.Kind.BURST)),
    GUNESANKA("gunesanka", "Güneşanka", Element.ATES, Element.ELEKTRIK, 64, 18, 17, 0.62F, 2.56F, 0xFF6A2A, 0xCCEE00, false, "Güneş haleli", "anka",
            3, null, 0, 3, false, "plains savanna sunflower_plains windswept_savanna meadow",
            new Move("Güneş Patlaması", Element.ATES, 95, 80, Move.Kind.BURST),
            new Move("Anka Dalışı", Element.ATES, 90, 90, Move.Kind.MELEE),
            new Move("Hâle Yıldırımı", Element.ELEKTRIK, 92, 80, Move.Kind.BOLT),
            new Move("Küllerinden Doğuş", Element.ATES, 0, 100, Move.Kind.HEAL)),
    CIGDAMLASI("cigdamlasi", "Çiğdamlası", Element.SU, Element.DOGA, 34, 11, 10, 0.75F, 1.44F, 0x3FA2FF, 0x6CF866, false, "Yapraklı", "damla",
            1, "mercanzirh", 16, 60, true, "swamp river beach mangrove_swamp forest ocean lukewarm_ocean",
            new Move("Damla Fiskesi", Element.SU, 42, 100, Move.Kind.PROJECTILE),
            new Move("Yaprak Tokadı", Element.DOGA, 45, 100, Move.Kind.MELEE),
            new Move("Çiğ Serpintisi", Element.SU, 50, 100, Move.Kind.BREATH),
            new Move("Taze Filiz", Element.DOGA, 0, 100, Move.Kind.HEAL)),
    MERCANZIRH("mercanzirh", "Mercanzırh", Element.SU, Element.DOGA, 48, 14, 13, 1.25F, 1.31F, 0x3FA2FF, 0x6CF866, false, "Sırtı mercan", "kaplumbağa",
            2, "derinleviathan", 36, 14, true, "swamp river beach mangrove_swamp forest ocean lukewarm_ocean",
            new Move("Mercan Dikeni", Element.DOGA, 68, 95, Move.Kind.PROJECTILE),
            new Move("Gelgit Darbesi", Element.SU, 70, 90, Move.Kind.MELEE),
            new Move("Resif Patlaması", Element.DOGA, 72, 85, Move.Kind.BURST),
            new Move("Mercan Zırhı", Element.SU, 0, 100, Move.Kind.HEAL)),
    DERINLEVIATHAN("derinleviathan", "Derinleviathan", Element.SU, Element.DOGA, 64, 18, 17, 1.0F, 1.91F, 0x3FA2FF, 0x6CF866, false, "Derinlerin", "canavarı",
            3, null, 0, 3, true, "swamp river beach mangrove_swamp forest ocean lukewarm_ocean",
            new Move("Uçurum Çenesi", Element.SU, 90, 90, Move.Kind.MELEE),
            new Move("Derin Akıntı", Element.SU, 88, 90, Move.Kind.BREATH),
            new Move("Abis Girdabı", Element.SU, 95, 80, Move.Kind.BURST),
            new Move("Yosun Emişi", Element.DOGA, 70, 90, Move.Kind.DRAIN)),
    SISGEZGIN("sisgezgin", "Sisgezgin", Element.SU, Element.HAVA, 34, 11, 10, 0.75F, 1.54F, 0x3FA2FF, 0x8CEBCC, false, "Yarı saydam", "sis ruhu",
            1, "bulutserap", 16, 60, true, "river beach meadow windswept_hills ocean stony_shore",
            new Move("Sis Püskürt", Element.SU, 45, 100, Move.Kind.BREATH),
            new Move("Nem Topu", Element.SU, 45, 100, Move.Kind.PROJECTILE),
            new Move("Serin Esinti", Element.HAVA, 42, 100, Move.Kind.PROJECTILE),
            new Move("Puslu Uyku", Element.HAVA, 0, 100, Move.Kind.HEAL)),
    BULUTSERAP("bulutserap", "Bulutserap", Element.SU, Element.HAVA, 48, 14, 13, 0.62F, 1.69F, 0x3FA2FF, 0x8CEBCC, false, "Kanatlı bulut", "kurdu",
            2, "firtinaruhu", 36, 14, true, "river beach meadow windswept_hills ocean stony_shore",
            new Move("Bulut Pençesi", Element.HAVA, 65, 100, Move.Kind.MELEE),
            new Move("Serap Tüyleri", Element.HAVA, 68, 95, Move.Kind.PROJECTILE),
            new Move("Yağmur Dansı", Element.SU, 65, 95, Move.Kind.BURST),
            new Move("Yumuşak Yastık", Element.HAVA, 0, 100, Move.Kind.HEAL)),
    FIRTINARUHU("firtinaruhu", "Fırtınaruhu", Element.SU, Element.HAVA, 64, 18, 17, 1.25F, 2.38F, 0x3FA2FF, 0x8CEBCC, false, "Hortum gövdeli", "fırtına",
            3, null, 0, 3, true, "river beach meadow windswept_hills ocean stony_shore",
            new Move("Kasırga Yumruğu", Element.HAVA, 90, 90, Move.Kind.MELEE),
            new Move("Sağanak", Element.SU, 85, 95, Move.Kind.BURST),
            new Move("Tayfun Gözü", Element.HAVA, 95, 80, Move.Kind.BURST),
            new Move("Fırtına Yayı", Element.HAVA, 88, 85, Move.Kind.BOLT)),
    BUZKRISTAL("buzkristal", "Buzkristal", Element.BUZ, Element.TOPRAK, 34, 11, 10, 0.62F, 1.88F, 0x9BE8F9, 0x8AB961, false, "Sivri buz", "prizması",
            1, "buzulgolem", 16, 60, false, "snowy_plains snowy_taiga ice_spikes grove snowy_slopes frozen_peaks jagged_peaks",
            new Move("Buz Kıymığı", Element.BUZ, 45, 100, Move.Kind.PROJECTILE),
            new Move("Soğuk Işıltı", Element.BUZ, 45, 100, Move.Kind.BREATH),
            new Move("Kristal Tos", Element.TOPRAK, 45, 100, Move.Kind.MELEE),
            new Move("Don Kalkanı", Element.BUZ, 0, 100, Move.Kind.HEAL)),
    BUZULGOLEM("buzulgolem", "Buzulgolem", Element.BUZ, Element.TOPRAK, 48, 14, 13, 1.12F, 2.38F, 0x9BE8F9, 0x8AB961, false, "Köşeli buzul", "golemi",
            2, "kuzeytirani", 36, 14, false, "snowy_plains snowy_taiga ice_spikes grove snowy_slopes frozen_peaks jagged_peaks",
            new Move("Buzul Yumruğu", Element.BUZ, 70, 95, Move.Kind.MELEE),
            new Move("Donmuş Kaya", Element.TOPRAK, 70, 90, Move.Kind.PROJECTILE),
            new Move("Sarkıt Yağmuru", Element.BUZ, 72, 85, Move.Kind.BURST),
            new Move("Kırağı Soluğu", Element.BUZ, 66, 95, Move.Kind.BREATH)),
    KUZEYTIRANI("kuzeytirani", "Kuzeytiranı", Element.BUZ, Element.TOPRAK, 64, 18, 17, 1.38F, 2.06F, 0x9BE8F9, 0x8AB961, false, "Fildişli dev", "canavar",
            3, null, 0, 3, false, "snowy_plains snowy_taiga ice_spikes grove snowy_slopes frozen_peaks jagged_peaks",
            new Move("Dev Dişler", Element.BUZ, 90, 90, Move.Kind.MELEE),
            new Move("Kutup Kıyameti", Element.BUZ, 95, 80, Move.Kind.BURST),
            new Move("Çığ", Element.TOPRAK, 90, 85, Move.Kind.BURST),
            new Move("Tiran Kükremesi", Element.BUZ, 85, 95, Move.Kind.BREATH)),
    LAVBOCEGI("lavbocegi", "Lavböceği", Element.ATES, Element.TOPRAK, 48, 14, 13, 1.0F, 1.5F, 0xFF6A2A, 0x8AB961, false, "Lav damarlı", "böcek",
            0, null, 0, 30, false, "badlands desert savanna wooded_badlands",
            new Move("Kızgın Boynuz", Element.ATES, 60, 100, Move.Kind.MELEE),
            new Move("Lav Tükürüğü", Element.ATES, 55, 100, Move.Kind.BREATH),
            new Move("Kabuk Yuvarlama", Element.TOPRAK, 55, 100, Move.Kind.MELEE),
            new Move("Magma Kabarcığı", Element.ATES, 68, 85, Move.Kind.PROJECTILE)),
    KRISTALDENIZ("kristaldeniz", "Kristaldeniz", Element.SU, Element.BUZ, 48, 14, 13, 1.0F, 2.28F, 0x3FA2FF, 0xA8DBCA, false, "Kristal", "denizanası",
            0, null, 0, 30, true, "beach ocean deep_ocean warm_ocean lukewarm_ocean river",
            new Move("Dokunaç Çarpması", Element.SU, 55, 100, Move.Kind.MELEE),
            new Move("Kristal Işını", Element.BUZ, 65, 90, Move.Kind.BOLT),
            new Move("Derin Kabarcık", Element.SU, 58, 100, Move.Kind.PROJECTILE),
            new Move("Emici Kollar", Element.SU, 55, 95, Move.Kind.DRAIN)),
    SARMASIKKURBAGA("sarmasikkurbaga", "Sarmaşıkkurbağa", Element.DOGA, null, 48, 14, 13, 1.0F, 1.19F, 0x5FCB55, 0x6CF866, false, "Çiçekli", "kurbağa",
            0, null, 0, 30, false, "jungle sparse_jungle swamp mangrove_swamp forest flower_forest",
            new Move("Dil Şaklatma", Element.NORMAL, 55, 100, Move.Kind.MELEE),
            new Move("Sarmaşık Kement", Element.DOGA, 62, 95, Move.Kind.PROJECTILE),
            new Move("Polen Bulutu", Element.DOGA, 60, 90, Move.Kind.BURST),
            new Move("Bataklık Otu", Element.DOGA, 45, 100, Move.Kind.DRAIN)),
    BUZPENGUEN("buzpenguen", "Buzpenguen", Element.BUZ, null, 48, 14, 13, 0.75F, 1.88F, 0x9BE8F9, 0xA8DBCA, false, "Buz taçlı", "penguen",
            0, null, 0, 30, true, "snowy_plains snowy_beach frozen_river frozen_ocean ice_spikes",
            new Move("Göbek Kayışı", Element.BUZ, 55, 100, Move.Kind.MELEE),
            new Move("Kartopu Yağmuru", Element.BUZ, 58, 95, Move.Kind.PROJECTILE),
            new Move("Penguen Girdabı", Element.BUZ, 65, 85, Move.Kind.BURST),
            new Move("Buz Banyosu", Element.BUZ, 0, 100, Move.Kind.HEAL)),
    FIRTINADOGAN("firtinadogan", "Fırtınadoğan", Element.HAVA, Element.ELEKTRIK, 48, 14, 13, 0.88F, 1.94F, 0xBFD8FF, 0xCCEE00, false, "Şimşek tüylü", "doğan",
            0, null, 0, 30, false, "windswept_hills windswept_gravelly_hills meadow plains stony_peaks",
            new Move("Pike Dalışı", Element.HAVA, 65, 100, Move.Kind.MELEE),
            new Move("Şimşek Tüy", Element.ELEKTRIK, 65, 95, Move.Kind.PROJECTILE),
            new Move("Gök Yırtığı", Element.ELEKTRIK, 78, 80, Move.Kind.BOLT),
            new Move("Rüzgâr Çığlığı", Element.HAVA, 60, 95, Move.Kind.BREATH)),
    OBSIDYENBOYNUZ("obsidyenboynuz", "Obsidyenboynuz", Element.TOPRAK, Element.GOLGE, 48, 14, 13, 1.12F, 1.44F, 0xB98A52, 0xA86FD6, false, "Obsidyen", "gergedan",
            0, null, 0, 30, false, "stony_peaks windswept_gravelly_hills badlands dark_forest",
            new Move("Obsidyen Tosu", Element.TOPRAK, 70, 90, Move.Kind.MELEE),
            new Move("Boşluk Kristali", Element.GOLGE, 68, 90, Move.Kind.PROJECTILE),
            new Move("Kara Sarsıntı", Element.TOPRAK, 72, 85, Move.Kind.BURST),
            new Move("Gece Zırhı", Element.GOLGE, 0, 100, Move.Kind.HEAL)),
    PRIZMAKELEBEK("prizmakelebek", "Prizmakelebek", Element.ISIK, Element.HAVA, 48, 14, 13, 1.0F, 2.12F, 0xFFF0A0, 0x8CEBCC, false, "Gökkuşağı", "kelebek",
            0, null, 0, 30, false, "flower_forest meadow cherry_grove sunflower_plains birch_forest",
            new Move("Prizma Işını", Element.ISIK, 65, 95, Move.Kind.BREATH),
            new Move("Gökkuşağı Tozu", Element.ISIK, 60, 100, Move.Kind.BURST),
            new Move("Kanat Yelpazesi", Element.HAVA, 55, 100, Move.Kind.PROJECTILE),
            new Move("Nektar Emme", Element.DOGA, 50, 100, Move.Kind.DRAIN)),
    BOSLUKORUMCEGI("boslukorumcegi", "Boşlukörümceği", Element.GOLGE, null, 48, 14, 13, 1.0F, 1.5F, 0x9B5CE5, 0xA86FD6, false, "Boşluk", "örümceği",
            0, null, 0, 30, false, "dark_forest old_growth_spruce_taiga old_growth_pine_taiga swamp",
            new Move("Zehirli Kıskaç", Element.GOLGE, 60, 100, Move.Kind.MELEE),
            new Move("Boşluk Ağı", Element.GOLGE, 55, 95, Move.Kind.PROJECTILE),
            new Move("Sekiz Göz", Element.GOLGE, 68, 85, Move.Kind.BURST),
            new Move("Öz Emme", Element.GOLGE, 55, 90, Move.Kind.DRAIN)),
    GUNESASLANI("gunesaslani", "Güneşaslanı", Element.ISIK, Element.ATES, 48, 14, 13, 0.75F, 1.81F, 0xFFF0A0, 0xCC5919, false, "Güneş yeleli", "aslan",
            0, null, 0, 30, false, "savanna savanna_plateau sunflower_plains desert",
            new Move("Güneş Pençesi", Element.ISIK, 65, 100, Move.Kind.MELEE),
            new Move("Yele Alevi", Element.ATES, 68, 90, Move.Kind.BREATH),
            new Move("Aslan Kükreyişi", Element.NORMAL, 65, 95, Move.Kind.BURST),
            new Move("Şafak Oku", Element.ISIK, 72, 85, Move.Kind.BOLT)),
    MAGMAKOPEKBALIGI("magmakopekbaligi", "Magmaköpekbalığı", Element.ATES, Element.SU, 48, 14, 13, 0.75F, 1.72F, 0xFF6A2A, 0x0C91CC, false, "Magma derili", "köpekbalığı",
            0, null, 0, 30, true, "beach ocean warm_ocean badlands",
            new Move("Köpek Dişi", Element.NORMAL, 62, 100, Move.Kind.MELEE),
            new Move("Lav Dalgası", Element.ATES, 68, 90, Move.Kind.BREATH),
            new Move("Kaynar Girdap", Element.SU, 65, 90, Move.Kind.BURST),
            new Move("Kan Kokusu", Element.ATES, 55, 95, Move.Kind.DRAIN));

    public final String id, title;
    public final Element primary, secondary;
    public final int baseHp, attack, defense;
    public final float width, height;
    public final int egg1, egg2;
    public final boolean starter;
    public final String line1, line2;
    /** 0 = no evolution line, otherwise 1 to 3. */
    public final int stage;
    public final String evolvesTo;
    public final int evolveLevel, weight;
    public final boolean water;
    private final String biomes;
    public final Move[] moves;

    Species(String id, String title, Element primary, Element secondary, int baseHp, int attack, int defense,
            float width, float height, int egg1, int egg2, boolean starter, String line1, String line2,
            int stage, String evolvesTo, int evolveLevel, int weight, boolean water, String biomes, Move... moves) {
        this.id = id; this.title = title; this.primary = primary; this.secondary = secondary;
        this.baseHp = baseHp; this.attack = attack; this.defense = defense;
        this.width = width; this.height = height; this.egg1 = egg1; this.egg2 = egg2;
        this.starter = starter; this.line1 = line1; this.line2 = line2; this.stage = stage;
        this.evolvesTo = evolvesTo; this.evolveLevel = evolveLevel; this.weight = weight; this.water = water;
        this.biomes = " " + biomes + " "; this.moves = moves;
    }

    public float maxHp(int level) {
        return baseHp + level * 3;
    }

    public boolean livesIn(String biome) {
        return biomes.contains(" " + biome + " ");
    }

    /** Wild level: later evolution stages are stronger. */
    public int randomLevel(RandomSource random) {
        switch (stage) {
            case 1: return 3 + random.nextInt(10);
            case 2: return 18 + random.nextInt(12);
            case 3: return 38 + random.nextInt(10);
            default: return 5 + random.nextInt(14);
        }
    }

    public EntityType<RuhEntity> type() {
        return RuhdasMod.TYPES.get(ordinal()).get();
    }

    public static Species byId(String id) {
        for (Species s : values()) {
            if (s.id.equals(id)) {
                return s;
            }
        }
        return KOZKUYRUK;
    }
}
