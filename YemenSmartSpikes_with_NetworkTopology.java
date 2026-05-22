package project_Yemen_Smart_Spikes;

/**
 * Yemen Smart Spikes - CloudSim Simulation
 * محاكاة سنابل اليمن باستخدام CloudSim
 * 
 * Smart Agriculture Platform for Al-Jawf Governorate, Yemen
 * منصة الزراعة الذكية لمحافظة الجوف - اليمن
 * 
 * Dual Datacenter Architecture: Sana'a (60%) + Aden (40%)
 * بنية مركزي بيانات: صنعاء (60%) + عدن (40%)
 * 
 * Project: سنابل اليمن - Yemen Smart Spikes
 * Author: Walid Mohsen Al-Ansi
 * Author: Mohammed Al-Sharif
 * Supervisor: Dr. Al-Anoud Fawaz
 */

// استيراد مكتبات CloudSim الأساسية
import org.cloudbus.cloudsim.*;                    // المكتبة الرئيسية للمحاكاة السحابية
import org.cloudbus.cloudsim.core.CloudSim;        // نواة المحاكاة
import org.cloudbus.cloudsim.provisioners.*;       // موفرات الموارد (RAM, CPU, BW)
import org.cloudbus.cloudsim.NetworkTopology;      // ★ إضافة جديدة: طوبولوجيا الشبكة

// استيراد مكتبات Java القياسية
import java.io.*;                                   // للتعامل مع الملفات (CSV)
import java.text.DecimalFormat;                     // لتنسيق الأرقام العشرية
import java.util.*;                                 // للقوائم والمجموعات

// ==================== الكلاس الرئيسي ====================
public class YemenSmartSpikes {
    
    // دالة مساعدة لتكرار نص (بديل عن String.repeat لـ Java 8)
    private static String repeat(String str, int times) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < times; i++) {
            sb.append(str);
        }
        return sb.toString();
    }
    
    // ==================== الثوابت ====================
    // اسم المشروع
    private static final String PROJECT_NAME = "Yemen Smart Spikes - سنابل اليمن";
    
    // نسب توزيع مراكز البيانات (60-40)
    private static final double DC1_RATIO = 0.60;   // نسبة صنعاء 60%
    private static final double DC2_RATIO = 0.40;   // نسبة عدن 40%
    
    // إجمالي الموارد
    private static final int TOTAL_HOSTS = 6;       // إجمالي الخوادم: 4 صنعاء + 2 عدن
    private static final int TOTAL_VMS = 12;        // إجمالي الآلات الافتراضية: 7 صنعاء + 5 عدن
    private static final int TOTAL_CLOUDLETS = 1200; // إجمالي المهام: 720 صنعاء + 480 عدن
    
    // معاملات التكلفة (بالدولار)
    private static final double COST_PER_MEMORY = 0.05;    // تكلفة الذاكرة: $/GB
    private static final double COST_PER_STORAGE = 0.001;  // تكلفة التخزين: $/GB
    private static final double COST_PER_BW = 0.02;        // تكلفة النطاق: $/GB
    private static final double COST_PER_SEC = 0.01;       // تكلفة الثانية: $/second
    
    // قوائم لتخزين الكيانات
    private static List<Datacenter> datacenterList;        // قائمة مراكز البيانات
    private static List<Vm> vmList;                        // قائمة الآلات الافتراضية
    private static List<Cloudlet> cloudletList;            // قائمة المهام السحابية
    private static DatacenterBroker broker;                // الوسيط (Broker)
    
    // قائمة لتخزين النتائج
    private static List<String[]> simulationResults = new ArrayList<>();
    
    // ==================== الدالة الرئيسية ====================
    public static void main(String[] args) {
        // طباعة عنوان المشروع
        Log.printLine(repeat("=", 70));                                          // خط فاصل
        Log.printLine("        " + PROJECT_NAME);                               // اسم المشروع
        Log.printLine("        Smart Agriculture Platform - Al-Jawf, Yemen");   // وصف المنصة
        Log.printLine("        Dual Datacenter: Sana'a (60%) + Aden (40%)");    // توزيع المراكز
        Log.printLine(repeat("=", 70));                                          // خط فاصل
        
        try {
            // ========== الخطوة 1: تهيئة CloudSim ==========
            int numUsers = 1;                              // عدد المستخدمين (وسيط واحد)
            Calendar calendar = Calendar.getInstance();    // الحصول على التقويم الحالي
            boolean traceFlag = false;                     // إيقاف التتبع (للأداء)
            CloudSim.init(numUsers, calendar, traceFlag);  // تهيئة المحاكاة
            Log.printLine("\n[1] CloudSim initialized successfully");  // رسالة نجاح التهيئة
            
            // ========== الخطوة 2: إنشاء مركز البيانات ==========
            datacenterList = new ArrayList<>();                                    // إنشاء قائمة فارغة
            datacenterList.add(createDatacenter("Yemen_SmartSpikes_DC", true));    // إنشاء مركز بيانات موحد
            Log.printLine("[2] Datacenter created: Yemen_SmartSpikes (6 Hosts)");  // رسالة تأكيد
            Log.printLine("    - Logical DC1 Sana'a: VMs 0-6 (60%)");              // صنعاء منطقي
            Log.printLine("    - Logical DC2 Aden: VMs 7-11 (40%)");               // عدن منطقي
            
            // ========== الخطوة 3: إنشاء الوسيط (Broker) ==========
            broker = createBroker("YemenSmartSpikes_Broker");  // إنشاء الوسيط
            int brokerId = broker.getId();                      // الحصول على معرف الوسيط
            Log.printLine("[3] Broker created: " + broker.getName());  // طباعة اسم الوسيط
            
            // ========== ★ الخطوة 3.5: إعداد Network Topology ★ ==========
            setupNetworkTopology(datacenterList.get(0), broker);
            Log.printLine("[3.5] Network Topology configured");
            
            // ========== الخطوة 4: إنشاء الآلات الافتراضية ==========
            vmList = createVMs(brokerId);                  // إنشاء قائمة VMs
            broker.submitVmList(vmList);                   // إرسال VMs للوسيط
            Log.printLine("[4] VMs created and submitted: " + vmList.size() + " VMs");  // عدد VMs
            Log.printLine("    - Sana'a: 7 VMs | Aden: 5 VMs");  // توزيع VMs
            
            // ========== الخطوة 5: إنشاء المهام السحابية (Cloudlets) ==========
            cloudletList = createCloudlets(brokerId);      // إنشاء قائمة المهام
            broker.submitCloudletList(cloudletList);       // إرسال المهام للوسيط
            Log.printLine("[5] Cloudlets created and submitted: " + cloudletList.size() + " tasks");  // عدد المهام
            Log.printLine("    - Sana'a: 720 tasks | Aden: 480 tasks");  // توزيع المهام
            
            // ========== الخطوة 6: بدء المحاكاة ==========
            Log.printLine("\n[6] Starting simulation...");     // رسالة بدء المحاكاة
            Log.printLine(repeat("-", 70));                     // خط فاصل
            double startTime = System.currentTimeMillis();     // تسجيل وقت البداية
            
            CloudSim.startSimulation();                        // بدء المحاكاة فعلياً
            
            // ========== الخطوة 7: الحصول على النتائج ==========
            List<Cloudlet> finishedCloudlets = broker.getCloudletReceivedList();  // قائمة المهام المنتهية
            CloudSim.stopSimulation();                         // إيقاف المحاكاة
            
            double endTime = System.currentTimeMillis();                  // تسجيل وقت النهاية
            double simulationTime = (endTime - startTime) / 1000.0;       // حساب مدة المحاكاة بالثواني
            
            // ========== الخطوة 8: طباعة وتصدير النتائج ==========
            Log.printLine(repeat("-", 70));                                         // خط فاصل
            Log.printLine("[7] Simulation completed in " + simulationTime + " seconds");  // مدة المحاكاة
            Log.printLine("\n");
            
            printResults(finishedCloudlets);                                       // طباعة النتائج
            exportResultsToCSV(finishedCloudlets, "E:\\د. العنود فواز  الحوسبه\\المحاضرات\\1\\cloudsim-3.0.3\\examples\\project_Yemen_Smart_Spikes_results.csv"); // تصدير CSV
            printStatistics(finishedCloudlets);                                    // طباعة الإحصائيات
            
            // رسالة الختام
            Log.printLine("\n" + repeat("=", 70));
            Log.printLine("        Simulation Finished Successfully!");            // نجاح المحاكاة
            Log.printLine("        Results exported to: E:\\د. العنود فواز  الحوسبه\\المحاضرات\\1\\cloudsim-3.0.3\\examples\\project_Yemen_Smart_Spikes_results.csv");  // ملف النتائج
            Log.printLine(repeat("=", 70));
            
        } catch (Exception e) {
            // معالجة الأخطاء
            e.printStackTrace();                           // طباعة تفاصيل الخطأ
            Log.printLine("Error: " + e.getMessage());     // رسالة الخطأ
        }
    }
    
    // ==================== ★ إعداد طوبولوجيا الشبكة (جديد) ★ ====================
    /**
     * دالة إعداد طوبولوجيا الشبكة
     * Network Topology Setup
     * تربط مركز البيانات بالوسيط مع تحديد النطاق الترددي ووقت التأخير
     * 
     * @param datacenter مركز البيانات
     * @param broker الوسيط
     */
    private static void setupNetworkTopology(Datacenter datacenter, DatacenterBroker broker) {
        // ===== معاملات الشبكة =====
        double bandwidth = 1000.0;    // النطاق الترددي: 1000 Mbps (1 Gbps)
        double latency = 10.0;        // وقت التأخير: 10 ميلي ثانية
        
        // ===== ربط مركز البيانات بالوسيط =====
        // هذا يحدد سرعة نقل البيانات بين المكونات
        NetworkTopology.addLink(
            datacenter.getId(),       // معرف مركز البيانات
            broker.getId(),           // معرف الوسيط
            bandwidth,                // النطاق الترددي (Mbps)
            latency                   // وقت التأخير (ms)
        );
        
        // ===== طباعة معلومات الشبكة =====
        Log.printLine("    Network Topology Details:");
        Log.printLine("      - Datacenter ID: " + datacenter.getId());
        Log.printLine("      - Broker ID: " + broker.getId());
        Log.printLine("      - Bandwidth: " + bandwidth + " Mbps");
        Log.printLine("      - Latency: " + latency + " ms");
    }
    
    // ==================== إنشاء مركز البيانات ====================
    /**
     * دالة إنشاء مركز بيانات
     * @param name اسم المركز
     * @param isPrimary هل هو المركز الرئيسي (صنعاء)؟
     * @return مركز البيانات
     */
    private static Datacenter createDatacenter(String name, boolean isPrimary) throws Exception {
        List<Host> hostList = new ArrayList<>();   // قائمة الخوادم الفيزيائية
        
        // ===== إنشاء جميع الـ 6 خوادم في مركز بيانات واحد =====
        // Host 0: استقبال بيانات IoT (صنعاء) - 64GB RAM, 50000 MIPS
        hostList.add(createHost(0, 65536, 50000, 2000000, 20000, "IoT_Receiver_Sanaa"));
        // Host 1: المعالجة والتحليل (صنعاء) - 128GB RAM, 100000 MIPS (الأقوى)
        hostList.add(createHost(1, 131072, 100000, 4000000, 20000, "Processing_Analysis_Sanaa"));
        // Host 2: التخزين والتقارير (صنعاء) - 64GB RAM, 50000 MIPS
        hostList.add(createHost(2, 65536, 50000, 2000000, 20000, "Storage_Reports_Sanaa"));
        // Host 3: التنبيهات (صنعاء) - 32GB RAM, 30000 MIPS
        hostList.add(createHost(3, 32768, 30000, 1000000, 20000, "Alerts_Sanaa"));
        // Host 4: المعالجة المحلية (عدن) - 64GB RAM, 50000 MIPS
        hostList.add(createHost(4, 65536, 50000, 2000000, 20000, "Local_Processing_Aden"));
        // Host 5: النسخ الاحتياطي (عدن) - 32GB RAM, 30000 MIPS
        hostList.add(createHost(5, 32768, 30000, 1000000, 20000, "Backup_Alerts_Aden"));
        
        // ===== خصائص مركز البيانات =====
        String arch = "x86";                                   // معمارية المعالج
        String os = "Linux";                                   // نظام التشغيل
        String vmm = "Xen";                                    // مدير الآلات الافتراضية
        double timeZone = 3.0;                                 // المنطقة الزمنية: UTC+3 (اليمن)
        double costPerSec = isPrimary ? 0.03 : 0.02;          // تكلفة الثانية (صنعاء أعلى)
        double costPerMem = COST_PER_MEMORY;                   // تكلفة الذاكرة
        double costPerStorage = COST_PER_STORAGE;              // تكلفة التخزين
        double costPerBw = isPrimary ? 0.01 : 0.005;          // تكلفة النطاق الترددي
        
        // إنشاء كائن خصائص مركز البيانات
        DatacenterCharacteristics characteristics = new DatacenterCharacteristics(
            arch,           // المعمارية
            os,             // نظام التشغيل
            vmm,            // مدير VMs
            hostList,       // قائمة الخوادم
            timeZone,       // المنطقة الزمنية
            costPerSec,     // تكلفة المعالجة
            costPerMem,     // تكلفة الذاكرة
            costPerStorage, // تكلفة التخزين
            costPerBw       // تكلفة النطاق
        );
        
        // إنشاء وإرجاع مركز البيانات مع سياسة تخصيص VM بسيطة
        return new Datacenter(
            name,                                      // اسم المركز
            characteristics,                           // الخصائص
            new VmAllocationPolicySimple(hostList),   // سياسة تخصيص VMs (Best Fit)
            new LinkedList<>(),                        // قائمة التخزين (فارغة)
            0                                          // زمن الجدولة
        );
    }
    
    // ==================== إنشاء خادم فيزيائي (Host) ====================
    /**
     * دالة إنشاء خادم فيزيائي
     * @param id معرف الخادم
     * @param ram الذاكرة بالـ MB
     * @param mips قوة المعالجة
     * @param storage التخزين بالـ MB
     * @param bw النطاق الترددي
     * @param purpose الغرض من الخادم
     * @return الخادم
     */
    private static Host createHost(int id, int ram, int mips, long storage, int bw, String purpose) {
        List<Pe> peList = new ArrayList<>();                              // قائمة وحدات المعالجة (PEs)
        
        // حساب عدد المعالجات بناءً على قوة MIPS
        int numPes = (mips >= 40000) ? 16 : (mips >= 20000) ? 8 : 4;      // 16 أو 8 أو 4 معالجات
        int mipsPerPe = mips / numPes;                                    // MIPS لكل معالج
        
        // إنشاء المعالجات (Processing Elements)
        for (int i = 0; i < numPes; i++) {
            peList.add(new Pe(i, new PeProvisionerSimple(mipsPerPe)));    // إضافة معالج جديد
        }
        
        // إنشاء وإرجاع الخادم
        return new Host(
            id,                                    // معرف الخادم
            new RamProvisionerSimple(ram),         // موفر الذاكرة
            new BwProvisionerSimple(bw),           // موفر النطاق الترددي
            storage,                               // سعة التخزين
            peList,                                // قائمة المعالجات
            new VmSchedulerTimeShared(peList)      // جدولة VMs بالمشاركة الزمنية
        );
    }
    
    // ==================== إنشاء الوسيط (Broker) ====================
    /**
     * دالة إنشاء وسيط مركز البيانات
     * الوسيط مسؤول عن إدارة VMs و Cloudlets
     */
    private static DatacenterBroker createBroker(String name) throws Exception {
        return new DatacenterBroker(name);         // إنشاء وسيط جديد
    }
    
    // ==================== إنشاء الآلات الافتراضية (VMs) ====================
    /**
     * دالة إنشاء جميع الآلات الافتراضية
     * @param brokerId معرف الوسيط
     * @return قائمة VMs
     */
    private static List<Vm> createVMs(int brokerId) {
        List<Vm> vms = new ArrayList<>();          // قائمة فارغة للـ VMs
        
        // ===== DC1 - صنعاء: 7 آلات افتراضية (60%) =====
        // VM 0: وسيط MQTT لاستقبال بيانات المستشعرات
        vms.add(createVM(0, brokerId, 4096, 2500, 50000, 1000, "MQTT_Broker"));
        // VM 1: استقبال البيانات من أجهزة IoT
        vms.add(createVM(1, brokerId, 4096, 2500, 50000, 1000, "Data_Receiver"));
        // VM 2: المعالجة الرئيسية للبيانات
        vms.add(createVM(2, brokerId, 8192, 6000, 100000, 2000, "Main_Processing"));
        // VM 3: تحليل البيانات بالذكاء الاصطناعي
        vms.add(createVM(3, brokerId, 8192, 6000, 100000, 2000, "AI_Analysis"));
        // VM 4: قاعدة البيانات
        vms.add(createVM(4, brokerId, 4096, 2500, 200000, 1000, "Database"));
        // VM 5: إنشاء التقارير
        vms.add(createVM(5, brokerId, 4096, 2500, 100000, 1000, "Reports"));
        // VM 6: إرسال التنبيهات
        vms.add(createVM(6, brokerId, 2048, 1500, 30000, 500, "Alerts"));
        
        // ===== DC2 - عدن: 5 آلات افتراضية (40%) =====
        // VM 7: استقبال البيانات المحلية
        vms.add(createVM(7, brokerId, 4096, 3000, 100000, 1000, "Local_Receiver"));
        // VM 8: المعالجة المحلية
        vms.add(createVM(8, brokerId, 4096, 3000, 100000, 1000, "Local_Processing"));
        // VM 9: التحليل المحلي
        vms.add(createVM(9, brokerId, 4096, 3000, 100000, 1000, "Local_Analysis"));
        // VM 10: التخزين الاحتياطي
        vms.add(createVM(10, brokerId, 2048, 1500, 50000, 500, "Backup_Storage"));
        // VM 11: التنبيهات المحلية
        vms.add(createVM(11, brokerId, 2048, 1500, 50000, 500, "Local_Alerts"));
        
        return vms;                                // إرجاع القائمة
    }
    
    // ==================== إنشاء آلة افتراضية واحدة ====================
    /**
     * دالة إنشاء VM واحدة
     * @param id معرف VM
     * @param brokerId معرف الوسيط
     * @param ram الذاكرة بالـ MB
     * @param mips قوة المعالجة
     * @param size حجم التخزين بالـ MB
     * @param bw النطاق الترددي
     * @param name اسم/وظيفة VM
     */
    private static Vm createVM(int id, int brokerId, int ram, int mips, long size, int bw, String name) {
        // حساب عدد المعالجات بناءً على MIPS
        int numPes = (mips >= 6000) ? 4 : (mips >= 3000) ? 2 : 1;  // 4 أو 2 أو 1 معالج
        
        // إنشاء وإرجاع VM مع جدولة Cloudlets بالمشاركة الزمنية
        return new Vm(
            id,                                // معرف VM
            brokerId,                          // معرف الوسيط المالك
            mips,                              // قوة المعالجة
            numPes,                            // عدد المعالجات
            ram,                               // الذاكرة
            bw,                                // النطاق الترددي
            size,                              // حجم التخزين
            "Xen",                             // مدير VM
            new CloudletSchedulerSpaceShared()  // جدولة المهام بالمشاركة الزمنية
        );
    }
    
    // ==================== إنشاء المهام السحابية (Cloudlets) ====================
    /**
     * دالة إنشاء جميع المهام السحابية
     * إجمالي 1200 مهمة: 720 صنعاء + 480 عدن
     */
    private static List<Cloudlet> createCloudlets(int brokerId) {
        List<Cloudlet> cloudlets = new ArrayList<>();  // قائمة فارغة للمهام
        int cloudletId = 0;                            // عداد معرفات المهام
        
        // ===== DC1 - صنعاء: 720 مهمة (60%) =====
        
        // ----- قراءة درجة الحرارة: 300 مهمة -----
        // 100 MI (خفيفة)، 0.1 MB إدخال، 0.05 MB إخراج
        for (int i = 0; i < 300; i++) {
            cloudlets.add(createCloudlet(
                cloudletId++,                  // معرف المهمة (يزيد تلقائياً)
                brokerId,                      // معرف الوسيط
                100,                           // طول المهمة: 100 MI (خفيفة)
                102400,                        // حجم الملف: ~100 KB
                51200,                         // حجم الإخراج: ~50 KB
                "Temperature_Reading",         // نوع المهمة: قراءة حرارة
                i % 7                          // تعيين لـ VMs صنعاء (0-6)
            ));
        }
        
        // ----- قراءة الرطوبة: 300 مهمة -----
        // 100 MI (خفيفة)، 0.1 MB إدخال، 0.05 MB إخراج
        for (int i = 0; i < 300; i++) {
            cloudlets.add(createCloudlet(
                cloudletId++,                  // معرف المهمة
                brokerId,                      // معرف الوسيط
                100,                           // طول المهمة: 100 MI
                102400,                        // حجم الملف: ~100 KB
                51200,                         // حجم الإخراج: ~50 KB
                "Humidity_Reading",            // نوع المهمة: قراءة رطوبة
                i % 7                          // تعيين لـ VMs صنعاء
            ));
        }
        
        // ----- التحكم بالري: 60 مهمة -----
        // 500 MI (متوسطة)، 0.5 MB إدخال، 0.25 MB إخراج
        for (int i = 0; i < 60; i++) {
            cloudlets.add(createCloudlet(
                cloudletId++,                  // معرف المهمة
                brokerId,                      // معرف الوسيط
                500,                           // طول المهمة: 500 MI (متوسطة)
                512000,                        // حجم الملف: ~500 KB
                256000,                        // حجم الإخراج: ~250 KB
                "Irrigation_Control",          // نوع المهمة: تحكم بالري
                i % 7                          // تعيين لـ VMs صنعاء
            ));
        }
        
        // ----- إنشاء التقارير: 30 مهمة -----
        // 2000 MI (ثقيلة)، 2 MB إدخال، 1 MB إخراج
        for (int i = 0; i < 30; i++) {
            cloudlets.add(createCloudlet(
                cloudletId++,                  // معرف المهمة
                brokerId,                      // معرف الوسيط
                2000,                          // طول المهمة: 2000 MI (ثقيلة)
                2097152,                       // حجم الملف: 2 MB
                1048576,                       // حجم الإخراج: 1 MB
                "Report_Generation",           // نوع المهمة: إنشاء تقرير
                5                              // تعيين لـ VM التقارير (ID=5)
            ));
        }
        
        // ----- إرسال التنبيهات: 30 مهمة -----
        // 300 MI (متوسطة)، 0.2 MB إدخال، 0.1 MB إخراج
        for (int i = 0; i < 30; i++) {
            cloudlets.add(createCloudlet(
                cloudletId++,                  // معرف المهمة
                brokerId,                      // معرف الوسيط
                300,                           // طول المهمة: 300 MI
                204800,                        // حجم الملف: ~200 KB
                102400,                        // حجم الإخراج: ~100 KB
                "Alert_Sending",               // نوع المهمة: إرسال تنبيه
                6                              // تعيين لـ VM التنبيهات (ID=6)
            ));
        }
        
        // ===== DC2 - عدن: 480 مهمة (40%) =====
        // ----- المعالجة المحلية: 480 مهمة -----
        // 200 MI (خفيفة-متوسطة)، 0.3 MB إدخال، 0.15 MB إخراج
        for (int i = 0; i < 480; i++) {
            cloudlets.add(createCloudlet(
                cloudletId++,                  // معرف المهمة
                brokerId,                      // معرف الوسيط
                200,                           // طول المهمة: 200 MI
                307200,                        // حجم الملف: ~300 KB
                153600,                        // حجم الإخراج: ~150 KB
                "Local_Processing",            // نوع المهمة: معالجة محلية
                7 + (i % 5)                    // تعيين لـ VMs عدن (7-11)
            ));
        }
        
        return cloudlets;                      // إرجاع قائمة المهام
    }
    
    // ==================== إنشاء مهمة سحابية واحدة ====================
    /**
     * دالة إنشاء Cloudlet واحد
     * @param id معرف المهمة
     * @param brokerId معرف الوسيط
     * @param length طول المهمة بالـ MI
     * @param fileSize حجم ملف الإدخال
     * @param outputSize حجم الإخراج
     * @param type نوع المهمة
     * @param vmId معرف VM المستهدفة
     */
    private static Cloudlet createCloudlet(int id, int brokerId, long length, long fileSize, 
                                           long outputSize, String type, int vmId) {
        // تحديد عدد المعالجات المطلوبة (2 للمهام الثقيلة، 1 للباقي)
        int numPes = (length >= 2000) ? 2 : 1;
        
        // نموذج استخدام الموارد (100% استخدام)
        UtilizationModel utilizationModel = new UtilizationModelFull();
        
        // إنشاء المهمة السحابية
        Cloudlet cloudlet = new Cloudlet(
            id,                     // معرف المهمة
            length,                 // طول المهمة (MI)
            numPes,                 // عدد المعالجات المطلوبة
            fileSize,               // حجم ملف الإدخال
            outputSize,             // حجم الإخراج
            utilizationModel,       // نموذج استخدام CPU
            utilizationModel,       // نموذج استخدام RAM
            utilizationModel        // نموذج استخدام BW
        );
        
        cloudlet.setUserId(brokerId);  // تعيين المالك (الوسيط)
        cloudlet.setVmId(vmId);        // تعيين VM المستهدفة
        
        return cloudlet;               // إرجاع المهمة
    }
    
    // ==================== طباعة النتائج ====================
    /**
     * دالة طباعة نتائج المحاكاة
     * تعرض أول 50 نتيجة وآخر 10
     */
    private static void printResults(List<Cloudlet> cloudlets) {
        DecimalFormat df = new DecimalFormat("###.##");  // تنسيق رقمين عشريين
        
        // طباعة رأس الجدول
        Log.printLine(repeat("=", 120));
        Log.printLine(String.format("%-12s %-8s %-15s %-10s %-12s %-12s %-12s %-12s %-10s",
            "Cloudlet ID",    // معرف المهمة
            "Status",         // الحالة
            "Datacenter",     // مركز البيانات
            "VM ID",          // معرف VM
            "Time (s)",       // وقت التنفيذ
            "Start",          // وقت البداية
            "Finish",         // وقت النهاية
            "Length",         // طول المهمة
            "Cost ($)"        // التكلفة
        ));
        Log.printLine(repeat("=", 120));
        
        // عدادات النجاح والفشل
        int successCount = 0;                  // عداد المهام الناجحة
        int failCount = 0;                     // عداد المهام الفاشلة
        double totalTime = 0;                  // إجمالي وقت التنفيذ
        double totalCost = 0;                  // إجمالي التكلفة
        
        // ترتيب المهام حسب المعرف
        cloudlets.sort(Comparator.comparingInt(Cloudlet::getCloudletId));
        
        // طباعة أول 50 وآخر 10 نتائج (لتجنب الإخراج الطويل)
        int count = 0;
        for (Cloudlet cloudlet : cloudlets) {
            count++;
            // تخطي المهام من 51 إلى (الإجمالي - 10)
            if (count > 50 && count <= cloudlets.size() - 10) {
                if (count == 51) {
                    Log.printLine("... [" + (cloudlets.size() - 60) + " more cloudlets] ...");
                }
                continue;
            }
            
            String status;
            if (cloudlet.getStatus() == Cloudlet.SUCCESS) {
                status = "SUCCESS";                        // نجحت
                successCount++;
                double execTime = cloudlet.getActualCPUTime();  // وقت التنفيذ الفعلي
                totalTime += execTime;
                double cost = calculateCloudletCost(cloudlet);  // حساب التكلفة
                totalCost += cost;
                
                // تحديد مركز البيانات (صنعاء إذا VM < 7، عدن إذا >= 7)
                String dcName = cloudlet.getVmId() < 7 ? "DC1_Sanaa" : "DC2_Aden";
                
                // طباعة صف النتيجة
                Log.printLine(String.format("%-12d %-8s %-15s %-10d %-12s %-12s %-12s %-12d %-10s",
                    cloudlet.getCloudletId(),              // معرف المهمة
                    status,                                 // الحالة
                    dcName,                                 // مركز البيانات
                    cloudlet.getVmId(),                     // معرف VM
                    df.format(execTime),                    // وقت التنفيذ
                    df.format(cloudlet.getExecStartTime()), // وقت البداية
                    df.format(cloudlet.getFinishTime()),    // وقت النهاية
                    cloudlet.getCloudletLength(),           // طول المهمة
                    df.format(cost)                         // التكلفة
                ));
            } else {
                status = "FAILED";                         // فشلت
                failCount++;
            }
        }
        
        // طباعة ملخص النتائج
        Log.printLine(repeat("=", 120));
        Log.printLine("\nTotal Cloudlets: " + cloudlets.size() + 
                     " | Success: " + successCount + 
                     " | Failed: " + failCount);
    }
    
    // ==================== حساب تكلفة المهمة ====================
    /**
     * دالة حساب تكلفة تنفيذ مهمة واحدة
     * التكلفة = (وقت التنفيذ × تكلفة الثانية) + (حجم البيانات × تكلفة النطاق)
     */
    private static double calculateCloudletCost(Cloudlet cloudlet) {
        // تكلفة وقت المعالجة
        double timeCost = cloudlet.getActualCPUTime() * COST_PER_SEC;
        // تكلفة نقل البيانات (إدخال + إخراج) بالـ MB
        double bwCost = (cloudlet.getCloudletFileSize() + cloudlet.getCloudletOutputSize()) / 1048576.0 * COST_PER_BW;
        return timeCost + bwCost;                  // إجمالي التكلفة
    }
    
    // ==================== طباعة الإحصائيات ====================
    /**
     * دالة طباعة إحصائيات الأداء التفصيلية
     */
    private static void printStatistics(List<Cloudlet> cloudlets) {
        DecimalFormat df = new DecimalFormat("###.##");  // تنسيق الأرقام
        
        // متغيرات الإحصائيات
        double totalExecTime = 0;              // إجمالي وقت التنفيذ
        double totalWaitTime = 0;              // إجمالي وقت الانتظار
        double minTime = Double.MAX_VALUE;     // أقل وقت تنفيذ
        double maxTime = 0;                    // أعلى وقت تنفيذ
        double totalCost = 0;                  // إجمالي التكلفة
        
        // إحصائيات كل مركز بيانات
        int dc1Count = 0, dc2Count = 0;        // عدد المهام لكل مركز
        double dc1Time = 0, dc2Time = 0;       // وقت التنفيذ لكل مركز
        
        // حساب الإحصائيات
        for (Cloudlet cloudlet : cloudlets) {
            if (cloudlet.getStatus() == Cloudlet.SUCCESS) {
                double execTime = cloudlet.getActualCPUTime();
                totalExecTime += execTime;
                totalWaitTime += cloudlet.getWaitingTime();    // وقت الانتظار في الطابور
                minTime = Math.min(minTime, execTime);         // تحديث الحد الأدنى
                maxTime = Math.max(maxTime, execTime);         // تحديث الحد الأعلى
                totalCost += calculateCloudletCost(cloudlet);
                
                // تصنيف حسب مركز البيانات
                if (cloudlet.getVmId() < 7) {
                    dc1Count++;                                // صنعاء
                    dc1Time += execTime;
                } else {
                    dc2Count++;                                // عدن
                    dc2Time += execTime;
                }
            }
        }
        
        // حساب المتوسطات
        int totalSuccess = dc1Count + dc2Count;
        double avgExecTime = totalExecTime / totalSuccess;     // متوسط وقت التنفيذ
        double avgWaitTime = totalWaitTime / totalSuccess;     // متوسط وقت الانتظار
        
        // ===== طباعة الإحصائيات =====
        Log.printLine("\n" + repeat("=", 70));
        Log.printLine("                    PERFORMANCE STATISTICS");
        Log.printLine("                    إحصائيات الأداء");
        Log.printLine(repeat("=", 70));
        
        // مقاييس التنفيذ
        Log.printLine("\n--- Execution Metrics | مقاييس التنفيذ ---");
        Log.printLine("Total Execution Time:     " + df.format(totalExecTime) + " seconds");      // إجمالي الوقت
        Log.printLine("Average Execution Time:   " + df.format(avgExecTime) + " seconds");        // متوسط الوقت
        Log.printLine("Minimum Execution Time:   " + df.format(minTime) + " seconds");            // أقل وقت
        Log.printLine("Maximum Execution Time:   " + df.format(maxTime) + " seconds");            // أعلى وقت
        Log.printLine("Average Waiting Time:     " + df.format(avgWaitTime) + " seconds");        // متوسط الانتظار
        
        // توزيع مراكز البيانات
        Log.printLine("\n--- Datacenter Distribution | توزيع مراكز البيانات ---");
        Log.printLine("DC1 Sana'a (60%):  " + dc1Count + " tasks (" + 
                     df.format((dc1Count * 100.0 / totalSuccess)) + "%)");   // صنعاء
        Log.printLine("DC2 Aden (40%):    " + dc2Count + " tasks (" + 
                     df.format((dc2Count * 100.0 / totalSuccess)) + "%)");   // عدن
        Log.printLine("DC1 Total Time:    " + df.format(dc1Time) + " seconds");   // وقت صنعاء
        Log.printLine("DC2 Total Time:    " + df.format(dc2Time) + " seconds");   // وقت عدن
        
        // تحليل التكاليف
        Log.printLine("\n--- Cost Analysis | تحليل التكاليف ---");
        Log.printLine("Total Cost:           $" + df.format(totalCost));                       // إجمالي التكلفة
        Log.printLine("Average Cost/Task:    $" + df.format(totalCost / totalSuccess));        // متوسط التكلفة
        Log.printLine("DC1 Estimated Cost:   $" + df.format(totalCost * 0.6));                 // تكلفة صنعاء
        Log.printLine("DC2 Estimated Cost:   $" + df.format(totalCost * 0.4));                 // تكلفة عدن
        
        // معدل النجاح
        Log.printLine("\n--- Success Rate | معدل النجاح ---");
        Log.printLine("Success Rate: " + df.format((totalSuccess * 100.0 / cloudlets.size())) + "%");
        
        Log.printLine(repeat("=", 70));
    }
    
    // ==================== تصدير النتائج إلى CSV ====================
    /**
     * دالة تصدير نتائج المحاكاة إلى ملف CSV
     * يمكن فتحه في Excel لتحليل البيانات
     */
    private static void exportResultsToCSV(List<Cloudlet> cloudlets, String filename) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filename))) {
            // كتابة رأس الملف (أسماء الأعمدة)
            writer.println("CloudletID,Status,Datacenter,VMID,ExecTime,StartTime,FinishTime,WaitTime,Length,FileSize,OutputSize,Cost");
            
            DecimalFormat df = new DecimalFormat("###.####");  // تنسيق 4 أرقام عشرية
            
            // كتابة بيانات كل مهمة
            for (Cloudlet cloudlet : cloudlets) {
                String status = cloudlet.getStatus() == Cloudlet.SUCCESS ? "SUCCESS" : "FAILED";
                String dcName = cloudlet.getVmId() < 7 ? "DC1_Sanaa" : "DC2_Aden";
                double cost = calculateCloudletCost(cloudlet);
                
                // كتابة صف البيانات
                writer.println(String.format("%d,%s,%s,%d,%s,%s,%s,%s,%d,%d,%d,%s",
                    cloudlet.getCloudletId(),                      // معرف المهمة
                    status,                                         // الحالة
                    dcName,                                         // مركز البيانات
                    cloudlet.getVmId(),                             // معرف VM
                    df.format(cloudlet.getActualCPUTime()),         // وقت التنفيذ
                    df.format(cloudlet.getExecStartTime()),         // وقت البداية
                    df.format(cloudlet.getFinishTime()),            // وقت النهاية
                    df.format(cloudlet.getWaitingTime()),           // وقت الانتظار
                    cloudlet.getCloudletLength(),                   // طول المهمة (MI)
                    cloudlet.getCloudletFileSize(),                 // حجم الملف
                    cloudlet.getCloudletOutputSize(),               // حجم الإخراج
                    df.format(cost)                                 // التكلفة
                ));
            }
            
            // كتابة ملخص الإحصائيات في نهاية الملف
            // حساب عدد المهام لكل مركز بيانات
            int dc1Tasks = 0, dc2Tasks = 0;
            for (Cloudlet c : cloudlets) {
                if (c.getVmId() < 7) dc1Tasks++;
                else dc2Tasks++;
            }
            
            writer.println();
            writer.println("# Summary Statistics | ملخص الإحصائيات");
            writer.println("# Total Cloudlets," + cloudlets.size());           // إجمالي المهام
            writer.println("# DC1 Sana'a Tasks," + dc1Tasks);                  // مهام صنعاء (محسوبة)
            writer.println("# DC2 Aden Tasks," + dc2Tasks);                    // مهام عدن (محسوبة)
            writer.println("# Distribution Ratio,60-40");                      // نسبة التوزيع
            
            // رسالة تأكيد التصدير
            Log.printLine("\n[CSV] Results exported to: " + filename);
            
        } catch (IOException e) {
            // معالجة خطأ الكتابة
            Log.printLine("Error exporting CSV: " + e.getMessage());
        }
    }
}
