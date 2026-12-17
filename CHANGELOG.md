# Changelog

## [2026-12-17 13:50]

- **Files Modified:** `app/proguard-rules.pro`, `app/build.gradle.kts`, `.github/workflows/ci.yml`, `.github/workflows/release-apk.yml`, `Theme.kt`, `SettingsScreen.kt`, `SettingsPresetMapper.kt`, `PresetRepository.kt`, `PresetViewModel.kt`, `PresetPickerDialog.kt`, `DashboardScreen.kt`, `WatermarkHistoryDao.kt`, `HistoryFilter.kt`, `HistoryExportManager.kt`, `WatermarkHistoryViewModel.kt`, `WatermarkHistoryScreen.kt`, `file_paths.xml`, `locales_config.xml`, `themes.xml`, `AndroidManifest.xml`, `MainActivity.kt`, `WatermarkNavGraph.kt`, `WorkActivityTracker.kt`, `WatermarkMonitorService.kt`, `BatchWatermarkViewModel.kt`, `PlayUpdateManager.kt`, `OtaUpdateManager.kt`, `values*/strings.xml`, `docs/`, `app/src/test/...`, `app/src/androidTest/...`
- **Changes:**
  - อัปเกรดเวอร์ชันแอปเป็น **3.8.0** (`versionCode = 380`)
  - **Phase 1 (Stability & Tech Debt):** สร้าง `app/proguard-rules.pro`, อัปเกรด `actions/setup-java@v5`, ย้าย `kotlinOptions` เป็น Kotlin 2.0 `compilerOptions`, เปลี่ยน `statusBarColor`/`navigationBarColor` ใน `Theme.kt` เป็น `enableEdgeToEdge` + `SystemBarStyle`, และอัปเดตลิงก์ Privacy Policy เป็น `eemeemmeex.github.io`
  - **Phase 2 (User Features):** เพิ่มระบบ **Presets & Profiles** (reuse `WatermarkTemplateEntity` ไม่ต้อง migrate DB) บน `DashboardScreen` และ `SettingsScreen`, เพิ่มค้นหา/กรอง/เลือกหลายรายการลบ/ส่งออก **PDF & ZIP** ใน `WatermarkHistoryScreen`, รองรับ **Share-to-Verify** (`ACTION_SEND` `image/*`), และเพิ่มตัว **สลับภาษา EN/TH/System** ผ่าน `AppCompatDelegate.setApplicationLocales`
  - **Phase 3 (Update Safety, Tests & Pages):** เพิ่ม `WorkActivityTracker` หน่วงการติดตั้ง/รีสตาร์ต OTA และ Play อัตโนมัติขณะ `WatermarkMonitorService` หรือ `Batch` ทำงาน, เพิ่ม Unit Tests และ Compose UI Test (`AppUpdateCardTest`), และสร้างหน้า **GitHub Pages** (`docs/index.html`) ที่ดึง APK ล่าสุดจาก GitHub Releases อัตโนมัติ
- **Reason:** ดำเนินการตามแผนพัฒนา Phase 1–3 ที่ได้รับอนุมัติครบถ้วน

## [2026-12-17 10:25]

- **Files Modified:** `app/build.gradle.kts`, `AndroidManifest.xml`, `res/xml/file_paths.xml`, `updater/OtaUpdateManager.kt`, `updater/PlayUpdateManager.kt`, `updater/OtaInstallReceiver.kt`, `updater/OtaPackageReplacedReceiver.kt`, `ui/components/AppUpdateCard.kt`, `MainActivity.kt`, `SettingsScreen.kt`, `values/strings.xml`, `values-th/strings.xml`, `app/src/test/.../updater/`
- **Changes:**
  - อัปเกรดเวอร์ชันแอปเป็น **3.7.0** (`versionCode = 370`)
  - เพิ่มระบบ **GitHub OTA Update** (`OtaUpdateManager`) เช็ก `/releases/latest`, โหลด APK ลง cache, ตรวจขนาด + SHA-256 + `packageName` + `versionCode` + signing certificate, ติดตั้งผ่าน `PackageInstaller.Session`, และลบไฟล์/relaunch อัตโนมัติหลัง `MY_PACKAGE_REPLACED`
  - เพิ่มระบบ **Google Play In-App Update** (`PlayUpdateManager` รองรับ Flexible/Immediate) แยกแหล่งติดตั้งด้วย `com.android.vending` และซ่อน UI ของ Play เมื่อติดตั้งแบบ sideload
  - เพิ่ม **Soft Update Dialog** แบบกด "ไว้ภายหลัง" ได้เมื่อเปิดแอป พร้อมการ์ด `AppUpdateCard` บนหน้า `SettingsScreen` (EN/TH) และ Unit Tests สำหรับทั้ง `OtaUpdateManager` และ `PlayUpdateManager`
- **Reason:** เพิ่มระบบอัปเดตในแอปแบบครบวงจรทั้งสำหรับผู้ใช้ที่ติดตั้งจาก GitHub Release (sideload) และ Google Play

## [2026-12-16 21:40]

- **Files Modified:** `values/strings.xml`, `values-th/strings.xml`, `WatermarkNavGraph.kt`, `BatchWatermarkScreen.kt`, `VerifyPhotoScreen.kt`, `WatermarkHistoryScreen.kt`, `SettingsScreen.kt`, `StyleSettingsScreen.kt`, `app/build.gradle.kts`, `.github/workflows/release-apk.yml`
- **Changes:**
  - อัปเกรดเวอร์ชันแอปเป็น **3.6.0** (`versionCode = 360`)
  - รวมภาษา EN/TH เข้า `strings.xml` สำหรับหน้า `Batch`, `Verify`, `History`, `Settings`, และ `StyleSettings`
  - ปรับปรุงหน้า `History` เพิ่ม Empty State พร้อมปุ่มลัดไปยัง `Batch`, เพิ่มขนาดปุ่มตรวจสอบลายเซ็นเป็น `36.dp`, และเพิ่มไอคอน `Settings` บน `TopAppBar` ของทุกแท็บหลัก
  - ปรับโฉม `SettingsScreen` จัดกลุ่มรายการใน `ProCard` ด้วย Material typography และเพิ่ม `LivePreviewCard` แบบปักหมุดด้านบนใน `StyleSettingsScreen` ให้เห็นลายน้ำเปลี่ยนทันทีขณะปรับแต่ง
  - เปลี่ยนตัวอย่าง tag ใน `release-apk.yml` เป็น `vX.Y.Z` เพื่อไม่ให้ค่าตัวอย่างค้างกับเวอร์ชันเก่า
- **Reason:** ยกระดับประสบการณ์การใช้งานข้ามหน้า ความสม่ำเสมอของภาษา และการปรับแต่งสไตล์แบบเห็นผลทันที

## [2026-12-16 21:28]

- **Files Modified:** `WatermarkNavGraph.kt`, `DashboardScreen.kt`, `BatchWatermarkScreen.kt`, `VerifyPhotoScreen.kt`, `WatermarkHistoryScreen.kt`, `values/strings.xml`, `values-th/strings.xml`, `app/build.gradle.kts`
- **Changes:**
  - อัปเกรดเวอร์ชันแอปเป็น **3.5.0** (`versionCode = 350`)
  - เพิ่ม Material 3 `NavigationBar` 4 แท็บหลัก (`Home` / `Batch` / `Verify` / `History`) ใน `WatermarkNavGraph.kt` พร้อมบันทึกสถานะแท็บ (`saveState`/`restoreState`) และซ่อนแถบล่างอัตโนมัติในหน้า `Settings` หรือเมื่อเปิดตรวจภาพจาก `History`
  - ถอดปุ่มนำทาง 3 ปุ่มด้านล่างออกจาก `DashboardScreen` เพื่อให้หน้าแรกโฟกัสเฉพาะสวิตช์บริการและ `LivePreviewCard` และซ่อนปุ่มย้อนกลับบน `TopAppBar` ของหน้าแท็บหลัก
- **Reason:** ปรับโครงสร้างการนำทางให้สลับข้าม 4 หน้าหลักได้ในแตะเดียวตามมาตรฐาน mobile navigation

## [2026-12-16 21:15]

- **Files Modified:** `VerifyPhotoScreen.kt`, `NoteManagementDialog.kt`, `ReorderTextDialog.kt`, `SettingsComponents.kt`, `app/build.gradle.kts`
- **Changes:**
  - อัปเดตเวอร์ชันแอปเป็น **3.4.2** (`versionCode = 342`)
  - เปลี่ยนสีฮาร์ดโค้ดใน `VerifyPhotoScreen` (`LEGACY_V1`), `NoteManagementDialog` (`DarkGray`/`WhiteColor`/`OrangeAccent`/`Color.Red`), และ `ReorderTextDialog` (`#EEEEEE`/`White`/`Black`/`Gray`) ให้ใช้ `MaterialTheme.colorScheme` แบบ semantic ทั้งหมดเพื่อให้รองรับทั้ง Light และ Dark Mode
  - ยกเลิก `.copy(alpha = 0.5f)` บน placeholder ใน `SettingsComponents.kt` เพื่อรักษาค่า contrast ≥4.5:1 ใน Light Mode
- **Reason:** ตรวจและแก้ไขปัญหาสีฮาร์ดโค้ดทั่วทั้งแอปหลังเปิดใช้งาน Light Mode

## [2026-12-16 10:00]

- **Files Modified:** `DashboardScreen.kt`, `ProComponents.kt`, `app/build.gradle.kts`
- **Changes:**
  - อัปเดตเวอร์ชันแอปเป็น **3.4.1** (`versionCode = 341`)
  - เปลี่ยนการแจ้งเตือนเมื่อไม่ได้อนุญาตสิทธิ์บน `DashboardScreen` จาก `Snackbar` ที่หายเอง เป็นแบนเนอร์ค้างในการ์ดสถานะ (`errorContainer`) พร้อมปุ่มเปิดหน้าตั้งค่าแอป และซ่อนอัตโนมัติเมื่อกลับเข้าแอปพร้อมสิทธิ์ครบ (`ON_RESUME`)
  - เพิ่มการตรวจสอบ `Settings.Global.ANIMATOR_DURATION_SCALE` ใน `ProComponents.kt` เพื่อปิดแอนิเมชันย่อขนาดเมื่อผู้ใช้ปิดแอนิเมชันในระบบ
- **Reason:** ปิดงานประเด็น Medium ที่เหลือทั้งหมดของ `DashboardScreen` ด้าน Cognitive accessibility และ Reduced Motion ตาม Apple HIG

## [2026-12-16 09:40]

- **Files Modified:** `Color.kt`, `Theme.kt`, `DashboardScreen.kt`, `LivePreviewCard.kt`, `app/build.gradle.kts`
- **Changes:**
  - อัปเกรดเวอร์ชันแอปเป็น **3.4.0** (`versionCode = 340`)
  - เพิ่ม Light theme (`UniversalWatermarkLightColorScheme`) พร้อมรองรับ `isSystemInDarkTheme()` และปรับสีไอคอน Status/Navigation Bar อัตโนมัติ โดยทุกคู่สีผ่าน WCAG AA (≥4.5:1) ทั้งโหมดสว่างและมืด เหมาะสำหรับใช้งานภาคสนามกลางแจ้ง
  - ปรับ `LivePreviewCard` จากพื้นสีเทาเรียบเป็นกรอบ camera viewfinder พร้อมพื้นหลังไล่เฉด เส้นกริด 3×3 (rule-of-thirds) และมุมกรอบกล้องทั้ง 4 ด้าน
- **Reason:** เพิ่มความสามารถในการใช้งานกลางแจ้ง (Light Mode) และยกระดับเอกลักษณ์งานออกแบบของหน้าหลักตาม Apple HIG รอบ 3

## [2026-12-16 09:36]

- **Files Modified:** `values/strings.xml`, `values-th/strings.xml`, `DashboardScreen.kt`, `LivePreviewCard.kt`, `app/build.gradle.kts`
- **Changes:**
  - อัปเดตเวอร์ชันแอปเป็น **3.3.3** (`versionCode = 333`)
  - จัดลำดับความสำคัญของปุ่มบน `DashboardScreen`: ยก `Batch watermark` เป็นปุ่มหลักเต็มความกว้าง (`ProButton`) และจัด `Verify` กับ `History` เป็นปุ่มรอง (`OutlinedButton`) คู่กันด้านล่าง
  - ย้ายข้อความทั้งหมดบน `DashboardScreen` และคำอธิบายกริด 3×3 ใน `LivePreviewCard` เข้า `res/values/strings.xml` (EN) และ `res/values-th/strings.xml` (TH) เพื่อไม่ให้ปนภาษาบนหน้าเดียว
- **Reason:** ปรับปรุงลำดับความสำคัญของ Action และความสม่ำเสมอของภาษาตาม Apple HIG รอบ 2

## [2026-12-16 09:33]

- **Files Modified:** `Color.kt`, `DashboardScreen.kt`, `LivePreviewCard.kt`, `app/build.gradle.kts`
- **Changes:**
  - อัปเดตเวอร์ชันแอปเป็น **3.3.2** (`versionCode = 332`)
  - แก้ค่า contrast บน `DashboardScreen` ให้ผ่าน WCAG AA (≥4.5:1): ปรับ `OnPrimaryOrange` เป็นสีดำ (7.44:1), ใช้ `StoppedStatusText` (`#E2E8F0`, 8.40:1) และ `onSurface` บนการ์ดสถานะ `Stopped`, และยกเลิกการลด alpha 0.6 บนข้อความ hint (6.96:1)
  - เพิ่ม `verticalScroll` และ `FlowRow` บน `DashboardScreen` เพื่อป้องกันการตัดปุ่มในแนวนอนและเมื่อขยายฟอนต์ระบบ
  - เพิ่ม `semantics` (`contentDescription`, `Role.Button`, `selected`) และไฮไลต์ตำแหน่งที่เลือกในกริด 3×3 ของ `LivePreviewCard` พร้อมนำ padding 16.dp ซ้ำซ้อนออกให้ชิดแนวเดียวกับการ์ดอื่น
- **Reason:** แก้ไขประเด็น Critical ด้าน Accessibility และ Layout alignment จากการตรวจประเมินตาม Apple HIG

## [2026-12-15 11:25]

- **Files Modified:** `.github/workflows/ci.yml`, `.github/workflows/release-apk.yml`, `app/build.gradle.kts`, `local.properties.example`
- **Changes:**
  - อัปเดตเวอร์ชันแอปเป็น **3.3.1** (`versionCode = 331`)
  - เพิ่ม `signingConfigs.create("release")` ใน `app/build.gradle.kts` อ่านค่า keystore นอก VCS ผ่าน `local.properties` หรือ CI environment variables พร้อม fallback เป็น debug signing เมื่อไม่ได้ตั้งค่า และสร้าง `local.properties.example`
  - เพิ่ม GitHub Actions workflows `ci.yml` (รัน unit tests, lint, debug build บน `main`) และ `release-apk.yml` (ตรวจ tag ตรง `versionName`, ถอดรหัส keystore จาก GitHub Secrets, build signed release APK + `.sha256` ขึ้น GitHub Release)
- **Reason:** นำแพตเทิร์น CI/CD และการเซ็น Release APK อย่างปลอดภัยจาก `drive-test-lte-5g` มาใช้กับ Universal Watermark

## [2026-12-15 11:05]

- **Files Modified:**
  - `app/build.gradle.kts`, `.gitignore`, `SettingsRepository.kt`, `CameraSettings.kt`, `BootReceiver.kt`, `FloatingWidgetService.kt`, `FloatingWidgetView.kt`, `MetadataCollector.kt`, `DashboardViewModel.kt`, `SettingsScreen.kt`, `SettingsComponents.kt`
  - `PhotoDetectionFilter.kt`, `PhotoContentObserver.kt`, `WatermarkMonitorService.kt`, `WatermarkWorker.kt`, `WatermarkRenderer.kt`, `FileNameGenerator.kt`, `ExifWriter.kt`, `OverlayUtils.kt`
  - `JpegPayloadHasher.kt`, `CryptoManager.kt`, `PhotoVerifier.kt`, `VerifyPhotoViewModel.kt`, `VerifyPhotoScreen.kt`
  - `SystemSettingsScreen.kt`, `SettingsViewModel.kt`, `BatchWatermarkViewModel.kt`, `BatchWatermarkScreen.kt`, `DashboardScreen.kt`, `WatermarkHistoryScreen.kt`, `WatermarkNavGraph.kt`, `FileNameFormatDialog.kt`
  - `app/src/test/...` (JUnit4 unit tests)
- **Changes:**
  - อัปเกรดเวอร์ชันแอปเป็น **3.3.0** (`versionCode = 330`)
  - **Foundation & Tech Debt:** รวมระบบตั้งค่าเหลือ `SettingsRepository` เพียงจุดเดียวพร้อม migration จาก `SettingsDataStore` เดิม, แก้ `BootReceiver` ให้ใช้ `goAsync()` + Hilt DI, ถอด CameraX และ ZXing ที่ไม่ได้ใช้งาน, ลบไฟล์ซ้ำซ้อน (`util/WatermarkDrawer.kt`, `VideoWatermarkUtils.kt`, `SettingsBottomSheet.kt`, `TemplateEditor*`), และแสดงเวอร์ชันจาก `BuildConfig.VERSION_NAME`
  - **Photo Detection & Rendering:** ปรับ `PhotoContentObserver` ให้รองรับ Burst Mode ด้วย query แบบ `Mutex` + `_ID > lastSeenId` + ติดตาม `IS_PENDING` พร้อมกรองโฟลเดอร์ต้นทางผ่าน `PhotoDetectionFilter`, เชื่อม `FileNameFormat`, `ImageFormat` (`JPEG`/`PNG`/`WEBP`) และ `CompressionQuality` เข้ากับ `WatermarkWorker`/`WatermarkRenderer`
  - **Anti-Tampering v2 & Verify UI:** เปลี่ยนแฮชภาพ JPEG เป็นแบบ streaming non-APP1 (`JpegPayloadHasher`) เพื่อลด RAM และตรวจย้อนหลังได้จริงหลังเขียน EXIF, เพิ่ม `PhotoVerifier` และหน้า `VerifyPhotoScreen`
  - **UX & Automated Tests:** เพิ่มหน้า `BatchWatermarkScreen`, ตัวเลือกกรองโฟลเดอร์/รูปแบบไฟล์ใน `SystemSettingsScreen`, แจ้งเตือนสิทธิ์ด้วย Snackbar บน `DashboardScreen`, และชุด Unit Tests ครอบคลุม Crypto/Filter/FileNameGenerator
- **Reason:** ยกระดับความเสถียรของระบบจับภาพและการประมวลผล ปิดช่องโหว่การตรวจสอบลายเซ็นดิจิทัล ลดขนาดและหนี้เทคนิคของโค้ดเบส และเพิ่มเครื่องมือให้ผู้ใช้ใช้งานได้ครบวงจร

## [2026-09-06 16:41]

- **Files Modified:** `awesome-copilot/` (clone repository), `C:/Users/WATCHARA MANADEE/.codex/skills/refactor/SKILL.md` (ติดตั้งนอกโปรเจกต์)
- **Changes:** Clone `github/awesome-copilot` ที่ commit `7b1ebe6333397841ca918dec904d24d4695fe953` และติดตั้ง skill `refactor` สำหรับ Codex ตรวจสอบ SHA256 ของไฟล์ที่ติดตั้งตรงกับต้นฉบับแล้ว
- **Reason:** ผู้ใช้ต้องการให้ refactor skill พร้อมใช้งานใน AI Agent workflow

## [2026-07-08 12:42]

- **Files Modified:** `docs/wiki/Home.md`
- **Changes:**
  - นำข้อมูลหัวข้อ "จุดเด่นที่เหนือกว่าแอป Timestamp ทั่วไป (Why Universal Watermark?)" จากหน้า README มาอัปเดตลงใน Wiki (ภาษาไทย) ให้สอดคล้องกัน
- **Reason:** ผู้ใช้ต้องการให้ข้อมูลเอกสารในโปรเจกต์ (docs) มีความสอดคล้องและอัปเดตตรงกันกับ README เสมอ

## [2026-07-08 12:40]

- **Files Modified:** `README.md`
- **Changes:**
  - เพิ่มหัวข้อ **"Why Universal Watermark?"** เพื่ออธิบายจุดเด่นและเหตุผลที่แอปพลิเคชันนี้ดีกว่าแอปกล้อง Timestamp ทั่วไปในท้องตลาด
- **Reason:** ผู้ใช้ต้องการเน้นย้ำจุดแข็งของแอปพลิเคชัน เช่น ระบบลายเซ็นดิจิทัล (Anti-Tampering), การรักษาคุณภาพรูป 100MP+, และ Widget ช่วยเหลือ เพื่อใช้ในการนำเสนอ

## [2026-07-08 12:25]

- **Files Modified:** `app/build.gradle.kts`
- **Changes:**
  - อัปเดตหมายเลขเวอร์ชันของแอปพลิเคชันเป็นเวอร์ชัน 3.2.2 (`versionName = "3.2.2"`) และ `versionCode = 322`
- **Reason:** ออก Release ย่อยเพื่ออัปเดตการแก้ไขบั๊กระบบการจัดการแท็ก (Tags) ให้กับผู้ใช้งาน

## [2026-07-08 12:21]

- **Files Modified:** `app/src/main/java/com/universalwatermark/ui/TagManagementDialog.kt`
- **Changes:**
  - ยกเลิกการใส่เครื่องหมาย `#` (Hashtag) อัตโนมัติเมื่อกดเลือกแท็ก (Tags) เพื่อให้ข้อความแสดงผลตามที่ผู้ใช้พิมพ์มาตรงๆ
  - เพิ่มปุ่มกากบาท (X) หรือปุ่มลบ (Close Icon) ท้ายแท็กแต่ละอันในหน้าต่างจัดการแท็ก เพื่อให้ผู้ใช้สามารถกดลบแท็กเก่าหรือแท็กที่ไม่ต้องการออกจากระบบได้อย่างอิสระ
- **Reason:** ผู้ใช้แจ้งปัญหาว่าระบบแท็กไม่ยอมให้ลบแท็กเก่าออกได้ และไม่ต้องการให้ระบบเติมเครื่องหมาย `#` นำหน้าข้อความเอง

## [2026-07-08 11:56]

- **Files Modified:** `app/build.gradle.kts`
- **Changes:**
  - ปรับปรุงหมายเลขเวอร์ชันของแอปพลิเคชันเป็นเวอร์ชัน 3.2.1 (`versionName = "3.2.1"`) และอัปเดต `versionCode` เป็น 321
- **Reason:** เตรียมความพร้อมสำหรับการออก Release ย่อย (Patch Release) เพื่ออัปเดตการแก้ไขบั๊กและฟีเจอร์ย่อย (การตั้งค่าฟอนต์และเปิดปิด Drop Shadow)

## [2026-07-08 09:47]

- **Files Modified:**
  - `app/src/main/java/com/universalwatermark/ui/components/LivePreviewCard.kt`
  - `app/src/main/java/com/universalwatermark/engine/renderer/WatermarkRenderer.kt`
  - `app/src/main/java/com/universalwatermark/ui/screen/settings/StyleSettingsScreen.kt`
- **Changes:**
  - เพิ่มตัวเลือกฟอนต์ `"Noto Sans Thai Looped"` เข้าไปในเมนู "การปรับแต่งข้อความ -> ฟอนต์ (Font)" ในหน้าจอการตั้งค่าดีไซน์ เพื่อให้ผู้ใช้เลือกได้เอง
  - ยกเลิกการบังคับใช้ฟอนต์ Noto Sans Thai Looped กับทุกลายน้ำ โดยปรับให้ทำงานเฉพาะเมื่อผู้ใช้เลือกฟอนต์นี้จากการตั้งค่าเท่านั้น
- **Reason:** ผู้ใช้ต้องการย้ายฟอนต์ภาษาไทย Noto Sans Thai Looped ไปเป็นตัวเลือกในหน้าการตั้งค่า เพื่อให้สามารถสลับไปใช้ฟอนต์อื่นๆ ได้ตามต้องการ

## [2026-07-08 09:12]

- **Files Modified:**
  - `app/src/main/java/com/universalwatermark/engine/renderer/WatermarkDrawer.kt`
  - `app/src/main/java/com/universalwatermark/ui/screen/settings/StyleSettingsScreen.kt`
- **Changes:**
  - เพิ่มสวิตช์เปิด-ปิด **"เงาตกกระทบ (Drop Shadow)"** ในหน้าต่างการตั้งค่าดีไซน์ (Style & Theme) เพื่อให้ผู้ใช้สามารถควบคุมการแสดงผลเงาของตัวอักษรได้ด้วยตัวเอง
  - ปรับปรุงการวาดเงา (Soft Black Drop Shadow) ในระบบเรนเดอร์ลายน้ำให้ทำงานสอดคล้องกับค่าการตั้งค่าจากผู้ใช้ (เดิมถูกตั้งค่าให้แสดงผลตลอดเวลาโดยไม่มีสวิตช์เปิดปิดใน UI)
- **Reason:** ผู้ใช้แจ้งว่าฟีเจอร์เงาตกกระทบตามที่ระบุในแพตช์ก่อนหน้าไม่สามารถใช้งานหรือมองเห็นได้ชัดเจน จึงเพิ่มตัวควบคุมเพื่อให้ปรับแต่งได้ตามความต้องการ

## [2026-07-08 08:34]

- **Files Modified:** `app/src/main/java/com/universalwatermark/ui/screen/settings/SettingsScreen.kt`
- **Changes:**
  - อัปเดตไอคอนที่เลิกใช้งาน (Deprecated) อย่าง `Icons.Default.ArrowBack` และ `Icons.Default.KeyboardArrowRight` ไปใช้เวอร์ชัน `AutoMirrored` (`Icons.AutoMirrored.Filled.*`) แทน
  - เปลี่ยนการเรียกใช้คอมโพเนนต์ `Divider()` ที่ถูกยกเลิกไปเป็น `HorizontalDivider()` เพื่อให้เป็นไปตามมาตรฐานล่าสุดของ Jetpack Compose Material 3
- **Reason:** แก้ไขข้อความแจ้งเตือน (Deprecation Warnings) จากคอมไพเลอร์เพื่อรักษามาตรฐานของโค้ด

## [2026-07-08 08:33]

- **Files Modified:** `app/src/main/java/com/universalwatermark/ui/screen/settings/SettingsScreen.kt`
- **Changes:**
  - แก้ไขข้อผิดพลาดทางไวยากรณ์ (Syntax Error) โดยการเพิ่มบล็อก `item { ... }` ที่หายไปครอบส่วน `SettingsCategoryItem` ของ "ระบบ (System & Output)"
- **Reason:** เพื่อแก้ปัญหา Build ล้มเหลวที่ Task `kspReleaseKotlin` (Expecting a top level declaration)

## [2026-07-03 17:35]

- **Files Modified:**
  - `app/src/main/java/com/universalwatermark/engine/renderer/OverlayConfig.kt`
  - `app/src/main/java/com/universalwatermark/engine/renderer/WatermarkDrawer.kt`
  - `app/src/main/java/com/universalwatermark/engine/renderer/WatermarkRenderer.kt`
  - `app/src/main/java/com/universalwatermark/ui/components/LivePreviewCard.kt`
- **Changes:**
  - ปรับปรุง Watermark Canvas ให้รองรับฟอนต์ `Noto Sans Thai Looped` โดยการโหลดฟอนต์ผ่าน `ResourcesCompat` แล้วส่งต่อเข้าไปในระบบวาดลายน้ำ
  - บังคับใช้เงาตกกระทบ (Soft Black Drop Shadow) ให้กับลายน้ำเพื่อสร้างมิติให้ตัวอักษรลอยเด่นขึ้นจากภาพพื้นหลัง ตามแนวทางของ Design System อย่างเคร่งครัด
  - ซิงค์ระบบการวาดภาพลายน้ำ (WatermarkDrawer) ให้แสดงผลตรงกันเป๊ะแบบ WYSIWYG ระหว่าง Live Preview บนแอปและรูปภาพผลลัพธ์สุดท้าย
- **Reason:** ผู้ใช้ต้องการเปลี่ยนฟอนต์ของลายน้ำเพื่อให้อ่านภาษาไทยได้ชัดเจนและดูเป็นทางการ พร้อมกับทำลายน้ำให้ดูมีมิติมากขึ้น

## [2026-07-02 14:15]

- **Files Modified:**
  - `docs/privacy_policy.md` (New File)
  - `app/src/main/java/com/universalwatermark/ui/screen/settings/SettingsScreen.kt`
- **Changes:**
  - สร้างไฟล์นโยบายความเป็นส่วนตัว (Privacy Policy) เป็นภาษาอังกฤษไว้ที่ `docs/privacy_policy.md` เพื่อเตรียมเผยแพร่ผ่าน GitHub Pages
  - เพิ่มปุ่มเมนู **"📜 นโยบายความเป็นส่วนตัว (Privacy Policy)"** ลงในหน้าต่างตั้งค่า (Settings) ซึ่งเมื่อกดแล้วจะเปิดเบราว์เซอร์พาไปยังลิงก์ `https://bearnannan.github.io/Universal-Watermark/privacy_policy` โดยอัตโนมัติ
- **Reason:** ผู้ใช้ต้องการเพิ่มหน้า Privacy Policy ให้รองรับการเผยแพร่แอปบนช่องทางที่ต้องการข้อตกลงความเป็นส่วนตัว

## [2026-07-02 12:30]

- **Files Modified:**
  - `app/src/main/java/com/universalwatermark/ui/screen/dashboard/DashboardScreen.kt`
  - `app/src/main/java/com/universalwatermark/ui/screen/dashboard/DashboardViewModel.kt`
  - `app/src/main/java/com/universalwatermark/data/SettingsRepository.kt`
- **Changes:**
  - ลบระบบจัดเก็บ "โปรไฟล์งาน (Workflow Profiles)" ออกจากแอปพลิเคชันทั้งหมด
  - ถอดถอนโค้ด UI ในหน้า Dashboard ที่ใช้เลือกและบันทึกโปรไฟล์
  - ลบ Data Class `WorkflowProfile` และตรรกะที่เกี่ยวข้องใน DataStore/ViewModel
  - ลบส่วนแสดงสถานะปัจจุบัน (Summary Card) ออกจากหน้า Dashboard เพื่อความมินิมอลตามหลัก Dark Tech UI Pro Max
- **Reason:** ผู้ใช้แจ้งว่าไม่มีความจำเป็นต้องใช้งานฟีเจอร์การบันทึกโปรไฟล์อีกต่อไป จึงทำการลบออกเพื่อลดความซับซ้อนของระบบและ UI

## [2026-07-02 12:15]

- **Files Modified:**
  - `app/src/main/java/com/universalwatermark/ui/components/FloatingWidgetView.kt`
  - `app/src/main/java/com/universalwatermark/service/FloatingWidgetService.kt`
- **Changes:**
  - ย้ายตรรกะการคำนวณพิกัดการลาก (Drag) จากภายใน Compose ไปยัง `WindowManager` ของเซอร์วิส เพื่อป้องกันวิดเจ็ตถูกตัดขอบ (Clipping)
  - เพิ่มระบบ Edge Snapping ให้วิดเจ็ตดีดตัวเข้าขอบจออัตโนมัติเมื่อปล่อยนิ้ว
  - เพิ่มระบบ Auto-Dimming โดยจะลดแสง (Opacity) ของปุ่มเหลือ 40% อัตโนมัติเมื่อไม่มีการใช้งานเป็นเวลา 3 วินาที
  - อัปเกรดดีไซน์ของปุ่มให้เป็นสไตล์ Glassmorphism ตามมาตรฐาน Dark Tech UI Pro Max พร้อมเปลี่ยนไปใช้ไอคอนการตั้งค่า (Settings) แทนตัวอักษร
- **Reason:** ผู้ใช้แจ้งปัญหาการใช้งาน Assistive Touch (ทำงานไม่ดี) จึงได้ทำการออกแบบสถาปัตยกรรมระดับ Window และ UX ใหม่ทั้งหมด

## [2026-07-02 12:00]

- **Files Modified:** `app/src/main/java/com/universalwatermark/ui/components/LivePreviewCard.kt`
- **Changes:**
  - เพิ่มการ Import `androidx.compose.foundation.clickable`
  - ลบการเรียกใช้งาน Namespace แบบเต็ม (`androidx.compose.foundation.clickable(...)`) บน `Modifier` ออก เพื่อให้ใช้งาน Extension Function ได้ถูกต้อง
- **Reason:** แก้ปัญหา Compile Error (`Unresolved reference 'androidx'`) ที่เกิดจากการเรียกใช้คำสั่ง `clickable` ผิดวิธีบน Jetpack Compose `Modifier`

## [2026-07-02 11:57]

- **Files Modified:** `app/src/main/java/com/universalwatermark/ui/components/LivePreviewCard.kt`
- **Changes:**
  - เพิ่มการ Import `androidx.compose.foundation.layout.fillMaxHeight` ให้กับไฟล์
- **Reason:** แก้บั๊ก Compile Error (`Unresolved reference 'fillMaxHeight'`) เนื่องจากไม่ได้ทำการ Import ฟังก์ชันสำหรับควบคุม Layout ให้ถูกต้อง

## [2026-07-02 11:50]

- **Files Modified:**
  - `app/src/main/java/com/universalwatermark/ui/components/LivePreviewCard.kt`
  - `app/src/main/java/com/universalwatermark/ui/screen/dashboard/DashboardScreen.kt`
  - `app/src/main/java/com/universalwatermark/ui/screen/dashboard/DashboardViewModel.kt`
  - `app/src/main/java/com/universalwatermark/ui/screen/settings/StyleSettingsScreen.kt`
- **Changes:**
  - สร้างระบบ Interactive 3x3 Grid ล่องหนทับบนภาพ Live Preview โดยตรง ผู้ใช้สามารถแตะที่มุมต่างๆ ของภาพเพื่อเปลี่ยนตำแหน่งลายน้ำได้ทันที (พร้อม UI Feedback เอฟเฟกต์ Ripple เมื่อแตะ)
  - เพิ่ม Hint แนะนำการใช้งาน "แตะเพื่อเปลี่ยนตำแหน่ง" บนหน้า Dashboard ให้ดูพรีเมียมตามหลัก Dark Tech UI Pro Max
  - ลบเมนูการตั้งค่าตำแหน่งในหน้า Style Settings ออก เพื่อหลีกเลี่ยงความซ้ำซ้อน
- **Reason:** ยกระดับประสบการณ์ผู้ใช้ (UX) ให้เป็นธรรมชาติและตอบสนองได้ทันทีโดยไม่ต้องเข้าไปค้นหาในหน้าการตั้งค่า

## [2026-07-02 11:35]

- **Files Modified:** `app/build.gradle.kts`
- **Changes:**
  - ปรับปรุงหมายเลขเวอร์ชันของแอปพลิเคชันเป็นเวอร์ชัน 3.0 (`versionName = "3.0"`) และปรับ `versionCode` เป็น 300
- **Reason:** อัปเดตเวอร์ชันของแอปพลิเคชันให้ตรงกับ Release v.3.0 บน GitHub ที่เพิ่งปล่อยออกไป

## [2026-07-02 11:09]

- **Files Modified:** `app/src/main/java/com/universalwatermark/ui/components/ProComponents.kt`
- **Changes:**
  - เพิ่มพารามิเตอร์ `enabled` ให้กับคอมโพเนนต์ `ProButton` เพื่อให้รองรับการเปิด-ปิดสถานะการกดได้เหมือนกับ `Button` มาตรฐาน
- **Reason:** แก้ปัญหา Compile Error (`No parameter with name 'enabled' found`) ที่เกิดขึ้นในหน้า `WorkflowSettingsScreen` หลังจากเปลี่ยนมาใช้งาน `ProButton`

## [2026-07-02 11:05]

- **Files Modified:**
  - `app/src/main/java/com/universalwatermark/ui/screen/dashboard/DashboardScreen.kt`
  - `app/src/main/java/com/universalwatermark/ui/screen/settings/StyleSettingsScreen.kt`
  - `app/src/main/java/com/universalwatermark/ui/screen/settings/WorkflowSettingsScreen.kt`
  - `app/src/main/java/com/universalwatermark/ui/screen/history/WatermarkHistoryScreen.kt`
  - `app/src/main/java/com/universalwatermark/ui/components/FloatingWidgetView.kt`
  - `app/src/main/java/com/universalwatermark/ui/components/ProComponents.kt`
- **Changes:**
  - ไล่เปลี่ยนการใช้งาน `Button` และ `Card` แบบมาตรฐาน ให้กลายเป็น `ProButton` และ `ProCard` เพื่อให้ครอบคลุมหน้าจอหลักทั้งหมด (ได้แก่ หน้าแดชบอร์ด, การตั้งค่าการออกแบบ, ข้อมูลงาน, หน้าประวัติ และวิดเจ็ตลอย)
  - ปรับปรุง `ProCard` ให้รองรับพารามิเตอร์ `elevation` สำหรับจัดการแสงเงาเพิ่มเติม
- **Reason:** ผู้ใช้ต้องการให้แอปมีความเป็นเนื้อเดียวกันทั้ง 100% ในด้านของ Design System (Dark Tech UI Pro Max)

## [2026-07-02 10:49]

- **Files Modified:** `app/build.gradle.kts`
- **Changes:**
  - ลบ Dependency `br.com.devsrsouza.compose.icons:lucide:1.1.1` ออกจากโปรเจกต์เนื่องจากไม่มีแพ็กเกจนี้อยู่จริงในไลบรารี (ไม่มีการเรียกใช้งานในโค้ด)
- **Reason:** แก้ปัญหา Gradle Build Failed (`Could not find br.com.devsrsouza.compose.icons:lucide:1.1.1`) ที่บล็อกการทำงานของแอปพลิเคชัน

## [2026-07-02 10:45]

- **Files Modified:**
  - `app/build.gradle.kts`
  - `app/src/main/res/values/font_certs.xml` [NEW]
  - `app/src/main/java/com/universalwatermark/ui/theme/Color.kt`
  - `app/src/main/java/com/universalwatermark/ui/theme/Theme.kt`
  - `app/src/main/java/com/universalwatermark/ui/theme/Type.kt` [NEW]
  - `app/src/main/java/com/universalwatermark/ui/components/ProComponents.kt` [NEW]
  - `app/src/main/java/com/universalwatermark/ui/screen/settings/SystemSettingsScreen.kt`
- **Changes:**
  - อัปเกรด Design System ทั้งแอปพลิเคชันเป็นรูปแบบ **Dark Tech UI Pro Max**
  - เปลี่ยนชุดสี Color Palette เป็น Tinted Dark (Slate/Zinc) เช่น พื้นหลัง `#0F172A` และการ์ด `#1E293B`
  - อัปเดต Typography โดยดึงฟอนต์ `Inter` และ `Outfit` ผ่าน Google Fonts API (`ui-text-google-fonts`)
  - สร้าง Custom Components (`ProButton`, `ProCard`) พร้อมระบบ Tactile Feedback (Ripple + Scale Down) เมื่อถูกกด
  - นำ Design System แบบใหม่ไปประยุกต์ใช้กับหน้าจอตั้งค่าระบบ (`SystemSettingsScreen`) เป็นอันดับแรก
- **Reason:** ผู้ใช้ต้องการยกระดับ UI/UX ของแอปพลิเคชันให้เป็นเครื่องมือระดับโปร (Premium Tech) ตามมาตรฐานความสวยงามและการใช้งานขั้นสูง

## [2026-07-02 10:05]

- **Files Modified:**
  - `.github/ISSUE_TEMPLATE/bug_report.md` [NEW]
  - `.github/ISSUE_TEMPLATE/feature_request.md` [NEW]
  - `.github/pull_request_template.md` [NEW]
  - `docs/wiki/Home.md` [NEW]
- **Changes:**
  - สร้างเทมเพลตสำหรับใช้งานบน GitHub (Issue Templates สำหรับรายงานบั๊ก/ขอฟีเจอร์ใหม่ และ Pull Request Template)
  - สร้างไฟล์ตัวอย่างหน้า Wiki หน้าแรกสำหรับใช้อ้างอิงการทำงานของระบบ
- **Reason:** ผู้ใช้ต้องการตั้งค่าระบบโครงสร้างพื้นฐานสำหรับ Issue, Pull Request และ Wiki บน GitHub ของโปรเจกต์ Universal Watermark

## [2026-07-02 10:00]

- **Files Modified:** `.gitignore`
- **Changes:**
  - ปรับการตั้งค่าละเว้นไฟล์ (Ignore) ให้ครอบคลุมโฟลเดอร์ IDE ได้แก่ `/.idea/` และ `/.vscode/` แบบเต็มรูปแบบ
- **Reason:** เพื่อเตรียมความพร้อมในการเคลียร์ไฟล์ที่ไม่จำเป็นออกจาก Repository บน GitHub อย่างสมบูรณ์

## [2026-07-02 09:49]

- **Files Modified:** `README.md`
- **Changes:**
  - อัปเดตเนื้อหาในส่วนของ **Smart File Organization** โดยเพิ่มฟีเจอร์ **Auto-Cleanup** ที่ช่วยให้ลบรูปต้นฉบับอัตโนมัติ
  - เพิ่มข้อมูลสิทธิ์ `MANAGE_EXTERNAL_STORAGE` ลงในหัวข้อ **Required Permissions** สำหรับอุปกรณ์ Android 11+
- **Reason:** เพื่อให้เอกสารคู่มือครอบคลุมฟีเจอร์ล่าสุดที่เพิ่งถูกเพิ่มเข้าไปในโปรเจกต์

## [2026-07-02 09:46]

- **Files Modified:** `.gitignore`
- **Changes:**
  - อัปเดตไฟล์ `.gitignore` เพื่อยกเว้นการติดตามไฟล์นามสกุล `.md` (ยกเว้น `README.md` และ `CHANGELOG.md`), ไฟล์สคริปต์ `.py` รวมถึงไฟล์ขยะและไฟล์ชั่วคราวอื่นๆ (เช่น `.log`, `.tmp`)
- **Reason:** ผู้ใช้ต้องการตั้งค่าการละเว้นไฟล์ที่ไม่จำเป็นในการอัปโหลดขึ้น Repository อย่างถูกต้อง

## [2026-07-01 16:44]

- **Files Modified:**
  - `app/src/main/AndroidManifest.xml`
  - `app/src/main/java/com/universalwatermark/ui/screen/settings/SystemSettingsScreen.kt`
  - `app/src/main/java/com/universalwatermark/worker/WatermarkWorker.kt`
- **Changes:**
  - เพิ่มสิทธิ์ `MANAGE_EXTERNAL_STORAGE` (All Files Access) ใน Manifest เพื่อให้สามารถลบรูปถ่ายจากแอปกล้องหลักได้โดยไม่โดนบล็อก
  - เพิ่มเงื่อนไขตรวจสอบสิทธิ์และพาไปยังหน้าตั้งค่าของระบบ (Settings) อัตโนมัติหากผู้ใช้เปิดสวิตช์แต่ยังไม่เคยให้สิทธิ์นี้
  - `WatermarkWorker.kt`: แก้ไขข้อผิดพลาด (Crash) บนระบบปฏิบัติการ ColorOS (OPPO) ที่เกิดจาก `SystemUI` แสดงผลแจ้งเตือนไม่ได้ โดยเปลี่ยนไปใช้ไอคอนหลักของแอป (`R.mipmap.ic_launcher`) และนำ `bigLargeIcon(null)` ออก
- **Reason:** แก้ปัญหาระบบไม่สามารถลบไฟล์ภาพ (เกิด RecoverableSecurityException) บน Android 10+ และแก้ปัญหา SystemUI Crash ตอนแสดงผล Notification

## [2026-07-01 16:38]

- **Files Modified:**
  - `app/src/main/java/com/universalwatermark/engine/renderer/WatermarkRenderer.kt`
  - `app/src/main/java/com/universalwatermark/service/WatermarkMonitorService.kt`
- **Changes:**
  - `WatermarkRenderer.kt`: เปลี่ยนไปใช้ `ImageDecoder` สำหรับ Android 9 ขึ้นไป และเพิ่มการจัดการ EXIF Orientation เพื่อแก้ปัญหารูปหมุนผิดทิศทาง และปรับ JPEG Compression เป็น 100%
  - `WatermarkMonitorService.kt`: เพิ่มการหน่วงเวลา (Initial Delay) เป็น 5 วินาที เพื่อให้เวลากล้องทำการประมวลผล HDR เสร็จสมบูรณ์ก่อนใส่ลายน้ำ
- **Reason:** ผู้ใช้แจ้งปัญหาภาพที่ได้มีความคมชัดลดลง ภาพซอฟต์และเบลอกว่าต้นฉบับ เนื่องจากแอปดึงภาพพรีวิวความละเอียดต่ำมาประมวลผลก่อนที่กล้องจะประมวลผลภาพจริงเสร็จ

## [2026-07-01 16:30]

- **Files Modified:**
  - `app/src/main/java/com/universalwatermark/data/SettingsRepository.kt`
  - `app/src/main/java/com/universalwatermark/ui/screen/settings/SettingsViewModel.kt`
  - `app/src/main/java/com/universalwatermark/ui/screen/settings/SystemSettingsScreen.kt`
  - `app/src/main/java/com/universalwatermark/worker/WatermarkWorker.kt`
- **Changes:**
  - เพิ่มฟีเจอร์ตัวเลือกการลบรูปภาพต้นฉบับในหน้าต่างการตั้งค่า
  - เพิ่ม `deleteOriginalPhoto` ลงใน `SettingsRepository` และ DataStore
  - ทำการตรวจสอบตัวเลือกก่อนสั่งลบไฟล์ภาพต้นฉบับผ่าน ContentResolver ภายใน `WatermarkWorker.kt`
- **Reason:** ผู้ใช้ต้องการปุ่มเปิด-ปิดเพื่อให้แอปพลิเคชันลบรูปถ่ายต้นฉบับโดยอัตโนมัติเมื่อทำการใส่ลายน้ำเสร็จสิ้น
