// features/home/mocks.ts — sahibi Yusuf
// VITE_USE_MOCKS=true iken api.ts'in döndüreceği sahte veriler (ana sayfa vitrini için çeşitli ürünler).
import type { ListingSummary } from '../../shared/contracts';

const base = (r: [number, string, number, string, string, string, boolean, string, string, string, number, number, number, ListingSummary['displayStatus']], i: number): ListingSummary => ({
  id: r[0], sellerId: 2 + (i % 3), sellerCompanyName: r[9], title: r[1],
  diameterMm: r[2], steelGrade: r[3], lengthType: r[4], materialCondition: r[5],
  hasMillCertificate: r[6], city: r[7], district: r[8],
  unitPriceTry: r[10], minOrderTon: r[11], availableTon: r[12],
  displayStatus: r[13], coverPhotoUrl: null, publishedAt: new Date(Date.now() - (i + 2) * 86_400_000).toISOString(),
});

export const mockLatestListings: ListingSummary[] = ([
  [1001, 'Ø16 B500C fazla demir — Bornova şantiyesi', 16, 'B500C', 'STANDARD_12M', 'SURPLUS_CLEAN', true, 'İzmir', 'Bornova', 'Demirçelik A.Ş.', 21500, 2, 10, 'AVAILABLE'],
  [1002, 'Ø12 B420C yeni, kullanılmamış', 12, 'B420C', 'STANDARD_12M', 'NEW_UNUSED', true, 'İzmir', 'Karşıyaka', 'Demirçelik A.Ş.', 20800, 1, 6.5, 'AVAILABLE'],
  [1003, 'Ø20 B500C depo fazlası', 20, 'B500C', 'STANDARD_12M', 'SURPLUS_CLEAN', true, 'Manisa', 'Yunusemre', 'Anadolu Yapı Ltd.', 21200, 5, 18, 'AVAILABLE'],
  [1004, 'Ø8 kesilmiş parçalar, hafif pas', 8, 'B420C', 'CUT_PIECES', 'LIGHT_SURFACE_RUST', false, 'Manisa', 'Şehzadeler', 'Anadolu Yapı Ltd.', 15900, 0.5, 3, 'AVAILABLE'],
  [1005, 'Ø10 B500C proje artığı', 10, 'B500C', 'STANDARD_12M', 'SURPLUS_CLEAN', true, 'İstanbul', 'Tuzla', 'Marmara İnşaat', 21000, 1, 8, 'AVAILABLE'],
  [1006, 'Ø25 B500C büyük miktar', 25, 'B500C', 'STANDARD_12M', 'NEW_UNUSED', true, 'İstanbul', 'Pendik', 'Marmara İnşaat', 21800, 5, 40, 'AVAILABLE'],
  [1007, 'Ø14 bükülmüş/kesilmiş demir', 14, 'B420C', 'CUT_PIECES', 'BENT_OR_CUT', false, 'İzmir', 'Buca', 'Demirçelik A.Ş.', 14500, 0.5, 2.5, 'AVAILABLE'],
  [1008, 'Ø18 B500C temiz stok', 18, 'B500C', 'STANDARD_12M', 'SURPLUS_CLEAN', true, 'Ankara', 'Sincan', 'Başkent Yapı', 21300, 2, 12, 'AVAILABLE'],
  [1009, 'Ø32 B500C kolon demiri', 32, 'B500C', 'STANDARD_12M', 'NEW_UNUSED', true, 'Bursa', 'Nilüfer', 'Uludağ İnşaat', 22400, 5, 25, 'AVAILABLE'],
  [1010, 'Ø22 B420C şantiye fazlası', 22, 'B420C', 'STANDARD_12M', 'SURPLUS_CLEAN', true, 'Antalya', 'Kepez', 'Akdeniz Yapı', 20900, 3, 9, 'AVAILABLE'],
  [1011, 'Ø16 B420C şantiye artığı', 16, 'B420C', 'STANDARD_12M', 'SURPLUS_CLEAN', true, 'Kocaeli', 'Gebze', 'Körfez Yapı', 20700, 3, 14, 'AVAILABLE'],
  [1012, 'Ø12 B500C kesilmiş boy', 12, 'B500C', 'CUT_PIECES', 'SURPLUS_CLEAN', true, 'Ankara', 'Yenimahalle', 'Başkent Yapı', 19800, 1, 4.5, 'AVAILABLE'],
  [1013, 'Ø28 B500C kalın kesit', 28, 'B500C', 'STANDARD_12M', 'NEW_UNUSED', true, 'Konya', 'Selçuklu', 'Anadolu Yapı Ltd.', 22100, 5, 30, 'AVAILABLE'],
  [1014, 'Ø10 B420C hafif paslı', 10, 'B420C', 'STANDARD_12M', 'LIGHT_SURFACE_RUST', false, 'Adana', 'Seyhan', 'Çukurova İnşaat', 16800, 1, 7, 'AVAILABLE'],
  [1015, 'Ø20 B420C temiz stok', 20, 'B420C', 'STANDARD_12M', 'SURPLUS_CLEAN', true, 'Gaziantep', 'Şehitkamil', 'Güneydoğu Yapı', 20600, 4, 16, 'AVAILABLE'],
  [1016, 'Ø14 B500C proje fazlası', 14, 'B500C', 'STANDARD_12M', 'SURPLUS_CLEAN', true, 'Samsun', 'Atakum', 'Karadeniz İnşaat', 21100, 2, 11, 'AVAILABLE'],
] as Parameters<typeof base>[0][]).map(base);
