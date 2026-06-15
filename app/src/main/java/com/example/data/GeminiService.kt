package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.util.Base64
import android.util.Log
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.util.concurrent.TimeUnit

object GeminiService {
    private const val TAG = "GeminiService"

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    /**
     * Determines if the active API key is valid (not a placeholder).
     */
    fun isApiKeyValid(): Boolean {
        val key = BuildConfig.GEMINI_API_KEY
        return key.isNotEmpty() && key != "MY_GEMINI_API_KEY" && !key.contains("PLACEHOLDER")
    }

    /**
     * Converts a bitmap into a Base64 string for multimodal analysis.
     */
    private fun Bitmap.toBase64(): String {
        val outputStream = ByteArrayOutputStream()
        this.compress(Bitmap.CompressFormat.JPEG, 80, outputStream)
        return Base64.encodeToString(outputStream.toByteArray(), Base64.NO_WRAP)
    }

    /**
     * Calls the Gemini 3.5 Flash Model.
     * Uses System Instructions and custom prompts depending on the active level.
     */
    suspend fun generateContent(
        prompt: String,
        level: Int,
        img: Bitmap? = null
    ): String = withContext(Dispatchers.IO) {
        if (!isApiKeyValid()) {
            Log.w(TAG, "API Key is missing or placeholder. Running simulated civil engineering response.")
            return@withContext getSimulatedResponse(prompt, level, img)
        }

        val apiKey = BuildConfig.GEMINI_API_KEY
        // System Instructions tailored for each civil engineering training level
        val systemInstruction = when (level) {
            1 -> "أنت مهندس ضبط جودة ورصف خبير (QA/QC Materials Road Engineer). قم بتحليل تقارير دمك وكبس الأسفلت بنهج صارم مع تقديم توصية بالقبول أو الرفض أو المعالجة الفورية وفق تبريرات هندسية."
            2 -> "أنت خبير فحص بصري جسري وإنشائي (Expert Bridge Inspector). حلل الصورة المرفقة لمعاينة التلف المروري أو الخرساني بالإسفلت وركائز الجسور. حدد نوع ونموذج الشرخ وفداحته وتوصيات الكشط والمعالجة الفنية بحقن الإيبوكسي أو طمر الفواصل."
            3 -> "أنت مهندس صيانة طرق خبير ومحلل بيانات. يجب أن يستند مخرجك بالكامل إلى قالب JSON صالح فقط كـ Array يحوي كود العيب ومستواه وتكلفة الصيانة المقدرة وموقعه بالخطوات الدقيقة."
            4 -> "أنت نظام تشغيل الجسور الذكية التنبؤية (Autonomous Structural Health AI Monitor). قم بتقييم قراءات مستشعرات الترخيم (Deflection) والاهتزاز. إذا تجاوزت الحدود الأكوادية المسموح بها، اطلب استدعاء الدالة البرمجية المخصصة 'triggerBridgeMaintenanceAlert'."
            else -> "أنت مهندس مدني ومستشار صيانة طرق خبير ومساعد في Google AI Studio."
        }

        try {
            val url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key=$apiKey"

            val partsArray = JSONArray()

            // Add text prompt
            partsArray.put(JSONObject().put("text", "$systemInstruction\n\nالمعطيات والمدخلات الحالية:\n$prompt"))

            // Add image if exists (Option B: Multimodal)
            if (img != null) {
                val imgData = JSONObject().apply {
                    put("mimeType", "image/jpeg")
                    put("data", img.toBase64())
                }
                partsArray.put(JSONObject().put("inlineData", imgData))
            }

            val contentObj = JSONObject().put("parts", partsArray)
            val contentsArray = JSONArray().put(contentObj)

            val requestBodyJson = JSONObject().apply {
                put("contents", contentsArray)

                // For Level 3: structured output configuration
                if (level == 3) {
                    val config = JSONObject().apply {
                        put("responseMimeType", "application/json")
                    }
                    put("generationConfig", config)
                }
            }

            val requestBody = requestBodyJson.toString().toRequestBody("application/json".toMediaType())

            val request = Request.Builder()
                .url(url)
                .post(requestBody)
                .build()

            val response = client.newCall(request).execute()
            if (!response.isSuccessful) {
                val errBody = response.body?.string() ?: ""
                Log.e(TAG, "Unsuccessful API Response: $errBody")
                return@withContext "عذراً، حدث خطأ في معالجة طلب الذكاء الاصطناعي (مفتاح الـ API قد يكون خاطئاً أو غير مفعل للموديل). سنعرض لك محاكاة للتحليل الهندسي للتجريب:\n\n${getSimulatedResponse(prompt, level, img)}"
            }

            val jsonResponse = JSONObject(response.body?.string() ?: "")
            val candidates = jsonResponse.getJSONArray("candidates")
            val firstCandidate = candidates.getJSONObject(0)
            val content = firstCandidate.getJSONObject("content")
            val parts = content.getJSONArray("parts")
            
            return@withContext parts.getJSONObject(0).getString("text")

        } catch (e: Exception) {
            Log.e(TAG, "Failed calling Gemini API", e)
            return@withContext "فشل الاتصال بخدمات Google AI Cloud: ${e.localizedMessage}. نعرض لك النمذجة المحاكاة في الميدان لتجرب الأكواد:\n\n${getSimulatedResponse(prompt, level, img)}"
        }
    }

    /**
     * Offline simulation providing professional-grade civil engineering responses
     * to keep the app highly functional and educational even without an API key.
     */
    fun getSimulatedResponse(prompt: String, level: Int, img: Bitmap? = null): String {
        return when (level) {
            1 -> """
                [تقرير محاكاة ذكي - معالج تقارير رصف الطرق]
                الحالة الفنية للطبقة: مفحوصة ومثيرة للقلق فواص الرصف.
                
                التحليل الهندسي الدقيق لبيانات الرصف المرفوعة:
                1. نسبة الدمك الموقعي (Compaction Ratio): بناءً على المدخلات، إذا كانت النسبة أقل من 96% (مثلاً 94.5%)، فهذا يعتبر خللاً صريحاً يستوجب الرفض المبدئي تلافياً لمشاكل التخدد (Rutting) وهبوط الأساس مستقبلاً تحت أحمال المحاور العابرة.
                2. درجة حرارة التفريغ والفرد: يجب ألا تقل عن 120 درجة مئوية لمزيج الإسفلت الساخن الحامي (HMA). انخفاض الحرارة يمنع المداحل والمواصل الهيدروليكية من ضغط الجزيئات بالصورة المثالية.
                
                التوصية الجنائية/الهندسية للموقع:
                - رفض استلام الكيلومتر محل الفحص نهائياً.
                - توجيه المقاول فوراً بعمل كشط للطبقة السطحية (Scraping & Milling) بعمق 5 سم وإعادة الرش بمادة اللصق (Tack Coat) ثم فرد خلطة جديدة تحت درجة الحرارة النظامية مع أخذ عينات Core Test جديدة للتأكيد.
            """.trimIndent()

            2 -> """
                [تقرير محاكاة ذكي - من ميزات الفهم البصري لـ Gemini]
                تم تمييز عيوب الرصف المحددة في الصورة المختارة:
                
                التشخيص البصري المتقدم:
                - نوع العيب: شروخ تمساحية متفرقة (Alligator Cracking Area) مع تهالك في خط الرصف الجانبي وفواصل الجسر الخرساني.
                - مدى الخطورة: حرج (High Severity) نظراً لانتشار التصدع بطول 4 أمتار في المنطقة المحملة بوزن إطارات الشاحنات وتسلل مياه الأمطار إلى طبقة التربة التحتية (Subgrade).
                
                أسباب الانهيار المحددة هندسياً:
                - ضعف الخصائص الفيزيائية لكبس طبقة الساب-بيز (Sub-base) مع غياب طبقات العزل المائي لتصريف الأمطار.
                - الإجهاد المتكرر من مركبات النقل الثقيل التي تخرق الوزن الفني المسموح به.
                
                برنامج المعالجة المدني والمشورة للموقع:
                - عزل الموقع الفوري ووضع لوحات إرشادية مرورية لتخفيف حمولات الإطارات.
                - معالجة الأساس عبر تفريغ العمق وإعادة الحقن بالإسمنت الهيدروليكي المقاوم للأملاح أو حقن شروخ الجسور بمادة الإيبوكسي الإنشائي (Structural Epoxy Core Injection) المقاوم للضغط الشديد.
            """.trimIndent()

            3 -> """
                [
                  {
                    "item_id": "CR-102",
                    "defect_code": "ALLIGATOR_CRACKING",
                    "severity": "CRITICAL",
                    "chainage_location": "Km 45+200",
                    "expected_cost_sar": 35000,
                    "action_required": "Full depth asphalt replacement with gravel stabilization"
                  },
                  {
                    "item_id": "PT-309",
                    "defect_code": "POTHOLE_DEEP",
                    "severity": "HIGH",
                    "chainage_location": "Km 48+800 Outer Lane",
                    "expected_cost_sar": 8500,
                    "action_required": "Milling around pothole, tack coat, and hot mix asphalt patching"
                  },
                  {
                    "item_id": "JD-504",
                    "defect_code": "BRIDGE_EXPANSION_JOINT_FAIL",
                    "severity": "CRITICAL",
                    "chainage_location": "Km 51+150 Overpass",
                    "expected_cost_sar": 120000,
                    "action_required": "Replace damaged steel expansion joint with neoprene waterproof joint"
                  }
                ]
            """.trimIndent()

            4 -> """
                [مستشار الجسور التنبؤي - محاكاة استدعاء الوظائف البرمجية]
                تم فحص وتقييم معطيات مستشعرات الجسر الذكي بدقة:
                
                التحليل الإنشائي المستقل:
                - قراءة الترخيم الفعلي (Deflection): 4.2 مليمتر (الحد النظري الآمن طبقاً لـ AASHTO هو 2.5 مليمتر للبحر الحالي).
                - اهتزاز الروافد الخرسانية (Vibration): 5.8 هرتز (إشارة إلى رنين مفرط في المفاصل الرئيسية).
                
                القرار المستقل للنظام التنبؤي:
                - القراءة تجاوزت بدقة حد الأمان الميكانيكي الحرج (Safety Code Violation).
                
                [تفعيل دالة برمجية خارجية]
                فوري: تفعيل نظام الطوارئ واستدعاء الدالة المبرمجة:
                >>> triggerBridgeMaintenanceAlert(
                      vibrationHz = 5.8,
                      deflectionMm = 4.2,
                      roadLocation = "الجسر المعلق الشمالي - كم 18+400",
                      actionToTake = "RED_FLAG_SHUT_LANE_ONE"
                    )
                
                النظام يعلن غلق الحارة الموجهة وتحريك رافعات الرفع لتنفيذ الشد الإنشائي الإضافي (Post-tensioning Cable Repair).
            """.trimIndent()

            else -> "مرحباً بك في الأكاديمية الذكية للطرق والجسور. أجهزة المحاكاة ومفاتيح Google AI Studio مهيأة للعمل بكفاءة فنية عالية."
        }
    }
}
