package com.example.api

import android.content.Context
import android.net.Uri
import android.util.Base64
import android.util.Log
import com.example.BuildConfig
import com.example.data.Handout
import com.example.data.Question
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.util.concurrent.TimeUnit

object GeminiClient {
    private const val TAG = "GeminiClient"
    private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent"

    private val client = OkHttpClient.Builder()
        .connectTimeout(90, TimeUnit.SECONDS)
        .readTimeout(90, TimeUnit.SECONDS)
        .writeTimeout(90, TimeUnit.SECONDS)
        .build()

    private fun getApiKey(): String {
        return try {
            BuildConfig.GEMINI_API_KEY
        } catch (e: Exception) {
            ""
        }
    }

    /**
     * Read bytes from a Uri
     */
    private fun readBytes(context: Context, uri: Uri): ByteArray? {
        return try {
            val inputStream: InputStream? = context.contentResolver.openInputStream(uri)
            val byteBuffer = ByteArrayOutputStream()
            val bufferSize = 1024
            val buffer = ByteArray(bufferSize)
            var len: Int
            if (inputStream != null) {
                while (inputStream.read(buffer).also { len = it } != -1) {
                    byteBuffer.write(buffer, 0, len)
                }
            }
            byteBuffer.toByteArray()
        } catch (e: Exception) {
            Log.e(TAG, "Error reading bytes from Uri: ${e.message}", e)
            null
        }
    }

    /**
     * Extracts handouts from a text prompt or a PDF document
     */
    suspend fun extractHandouts(
        context: Context,
        fileUri: Uri?,
        plainTextContent: String?,
        overrideSubject: String? = null,
        overrideSubTopic: String? = null
    ): List<Handout> = withContext(Dispatchers.IO) {
        val apiKey = getApiKey()
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            Log.e(TAG, "Gemini API key is not configured.")
            throw IllegalStateException("Gemini API Key is missing. Please add it via the Secrets panel.")
        }

        val requestJson = JSONObject()
        val contentsArray = JSONArray()
        val contentObj = JSONObject()
        val partsArray = JSONArray()

        // 1. Setup the system instruction / prompt text
        val systemPrompt = """
            You are an expert Philippine Criminology licensure exam (CLE) reviewer.
            Extract the key review materials, summaries, and notes from the provided document and format them into one or more structured review handouts.
            ${if (!overrideSubject.isNullOrBlank()) "The user specified that these materials belong to the Subject Area: '$overrideSubject'. Please classify them exactly to '$overrideSubject' or subtopics under it." else ""}
            ${if (!overrideSubTopic.isNullOrBlank()) "The user specified that these materials belong to the Sub Topic: '$overrideSubTopic'. Please structure the content relevant to this subtopic." else ""}
            
            Return a strictly valid JSON array of objects, with each object representing a handout, having EXACTLY the following fields:
            - 'subjectArea': Must be exactly one of: 'Criminal Law', 'Law Enforcement', 'Crime Investigation', 'Forensic Science', 'Corrections', 'Criminology'. (Map closely to the best category).
            - 'subTopic': The subtopic category of this handout. E.g. 'CLJ 1: Intro to PCJS', etc. ${if (!overrideSubTopic.isNullOrBlank()) "Use '$overrideSubTopic' if applicable." else ""}
            - 'title': A short, clear, professional title of the handout.
            - 'content': Detailed, comprehensive, readable study notes/text with bullet points and clear sections. Keep it rich and informational so students can study offline.
            
            Return only the raw JSON array. Do not include markdown formatting or backticks (no ```json or ```). Just raw JSON.
        """.trimIndent()

        // 2. Build the parts based on whether we have a file or plain text
        if (fileUri != null) {
            val bytes = readBytes(context, fileUri)
            if (bytes == null || bytes.isEmpty()) {
                throw IllegalArgumentException("Could not read uploaded file content.")
            }
            val base64Data = Base64.encodeToString(bytes, Base64.NO_WRAP)
            val mimeType = context.contentResolver.getType(fileUri) ?: "application/pdf"

            // Add PDF inline data
            val filePart = JSONObject().apply {
                put("inlineData", JSONObject().apply {
                    put("mimeType", mimeType)
                    put("data", base64Data)
                })
            }
            partsArray.put(filePart)

            // Add Text instruction part
            val instructionPart = JSONObject().apply {
                put("text", systemPrompt + "\n\nProcess the attached document according to the instructions above.")
            }
            partsArray.put(instructionPart)
        } else if (!plainTextContent.isNullOrBlank()) {
            val textPart = JSONObject().apply {
                put("text", systemPrompt + "\n\nSource Content:\n$plainTextContent")
            }
            partsArray.put(textPart)
        } else {
            throw IllegalArgumentException("No content provided for extraction.")
        }

        contentObj.put("parts", partsArray)
        contentsArray.put(contentObj)
        requestJson.put("contents", contentsArray)

        // Request JSON formatting in configuration
        val generationConfig = JSONObject().apply {
            put("responseMimeType", "application/json")
        }
        requestJson.put("generationConfig", generationConfig)

        val requestBody = requestJson.toString().toRequestBody("application/json; charset=utf-8".toMediaType())
        val url = "$BASE_URL?key=$apiKey"

        val request = Request.Builder()
            .url(url)
            .post(requestBody)
            .build()

        try {
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    val errBody = response.body?.string() ?: ""
                    Log.e(TAG, "Gemini API Request failed: ${response.code} $errBody")
                    throw Exception("Gemini API Error: ${response.code} - ${response.message}")
                }

                val responseBody = response.body?.string() ?: throw Exception("Empty response from Gemini API")
                Log.d(TAG, "Gemini Response: $responseBody")

                val rootJson = JSONObject(responseBody)
                val candidates = rootJson.getJSONArray("candidates")
                val firstCandidate = candidates.getJSONObject(0)
                val textResponse = firstCandidate.getJSONObject("content")
                    .getJSONArray("parts")
                    .getJSONObject(0)
                    .getString("text")

                // Clean response in case it still has markdown or conversational text
                val rawClean = textResponse.trim().removePrefix("```json").removePrefix("```").removeSuffix("```").trim()
                val cleanJson = extractJsonArrayString(rawClean)

                val jsonArray = JSONArray(cleanJson)
                val handouts = mutableListOf<Handout>()
                for (i in 0 until jsonArray.length()) {
                    val obj = jsonArray.getJSONObject(i)
                    val sub = if (!overrideSubject.isNullOrBlank()) overrideSubject else obj.optString("subjectArea", "Criminology")
                    val subTop = if (!overrideSubTopic.isNullOrBlank()) overrideSubTopic else obj.optString("subTopic", "General Review")
                    handouts.add(
                        Handout(
                            subjectArea = sub,
                            title = obj.optString("title", "Extracted Handout"),
                            content = obj.optString("content", ""),
                            source = fileUri?.let { getFileName(context, it) } ?: "Manual Paste",
                            subTopic = subTop
                        )
                    )
                }
                return@withContext handouts
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error during handout extraction: ${e.message}", e)
            throw e
        }
    }

    /**
     * Extracts questions from a text prompt or a PDF document
     */
    suspend fun extractQuestions(
        context: Context,
        fileUri: Uri?,
        plainTextContent: String?,
        overrideSubject: String? = null,
        overrideSubTopic: String? = null
    ): List<Question> = withContext(Dispatchers.IO) {
        val apiKey = getApiKey()
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            Log.e(TAG, "Gemini API key is not configured.")
            throw IllegalStateException("Gemini API Key is missing. Please add it via the Secrets panel.")
        }

        val requestJson = JSONObject()
        val contentsArray = JSONArray()
        val contentObj = JSONObject()
        val partsArray = JSONArray()

        val systemPrompt = """
            You are an expert Philippine Criminology board exam reviewer.
            Read the provided exam questions document sequentially. Find each multiple choice question, extract its text, extract the four choices (A, B, C, D), detect which answer is bolded, underlined, or marked as correct, and write a high-quality educational explanation for why that option is correct.
            ${if (!overrideSubject.isNullOrBlank()) "The user specified that these questions belong to the Subject Area: '$overrideSubject'. Please classify them exactly to '$overrideSubject' or subtopics under it." else ""}
            
            Return a strictly valid JSON array of objects, with each object representing a question, having EXACTLY the following fields:
            - 'subjectArea': Must be exactly one of: 'Criminal Law', 'Law Enforcement', 'Crime Investigation', 'Forensic Science', 'Corrections', 'Criminology'. (Map closely to the best category).
            - 'questionText': The text of the question.
            - 'optionA': Choice A text.
            - 'optionB': Choice B text.
            - 'optionC': Choice C text.
            - 'optionD': Choice D text.
            - 'correctOption': Must be exactly 'A', 'B', 'C', or 'D'.
            - 'explanation': Clear explanation explaining the correct answer and why other options might be wrong.
            
            Return only the raw JSON array. Do not include markdown formatting or backticks (no ```json or ```). Just raw JSON.
        """.trimIndent()

        if (fileUri != null) {
            val bytes = readBytes(context, fileUri)
            if (bytes == null || bytes.isEmpty()) {
                throw IllegalArgumentException("Could not read uploaded file content.")
            }
            val base64Data = Base64.encodeToString(bytes, Base64.NO_WRAP)
            val mimeType = context.contentResolver.getType(fileUri) ?: "application/pdf"

            val filePart = JSONObject().apply {
                put("inlineData", JSONObject().apply {
                    put("mimeType", mimeType)
                    put("data", base64Data)
                })
            }
            partsArray.put(filePart)

            val instructionPart = JSONObject().apply {
                put("text", systemPrompt + "\n\nProcess the attached document according to the instructions above.")
            }
            partsArray.put(instructionPart)
        } else if (!plainTextContent.isNullOrBlank()) {
            val textPart = JSONObject().apply {
                put("text", systemPrompt + "\n\nSource Content:\n$plainTextContent")
            }
            partsArray.put(textPart)
        } else {
            throw IllegalArgumentException("No content provided for extraction.")
        }

        contentObj.put("parts", partsArray)
        contentsArray.put(contentObj)
        requestJson.put("contents", contentsArray)

        val generationConfig = JSONObject().apply {
            put("responseMimeType", "application/json")
        }
        requestJson.put("generationConfig", generationConfig)

        val requestBody = requestJson.toString().toRequestBody("application/json; charset=utf-8".toMediaType())
        val url = "$BASE_URL?key=$apiKey"

        val request = Request.Builder()
            .url(url)
            .post(requestBody)
            .build()

        try {
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    val errBody = response.body?.string() ?: ""
                    Log.e(TAG, "Gemini API Request failed: ${response.code} $errBody")
                    throw Exception("Gemini API Error: ${response.code} - ${response.message}")
                }

                val responseBody = response.body?.string() ?: throw Exception("Empty response from Gemini API")
                Log.d(TAG, "Gemini Response: $responseBody")

                val rootJson = JSONObject(responseBody)
                val candidates = rootJson.getJSONArray("candidates")
                val firstCandidate = candidates.getJSONObject(0)
                val textResponse = firstCandidate.getJSONObject("content")
                    .getJSONArray("parts")
                    .getJSONObject(0)
                    .getString("text")

                // Clean response in case it still has markdown or conversational text
                val rawClean = textResponse.trim().removePrefix("```json").removePrefix("```").removeSuffix("```").trim()
                val cleanJson = extractJsonArrayString(rawClean)

                val jsonArray = JSONArray(cleanJson)
                val questions = mutableListOf<Question>()
                for (i in 0 until jsonArray.length()) {
                    val obj = jsonArray.getJSONObject(i)
                    val sub = if (!overrideSubject.isNullOrBlank()) overrideSubject else obj.optString("subjectArea", "Criminology")
                    val originalSource = fileUri?.let { getFileName(context, it) } ?: "Manual Paste"
                    val sourceStr = if (!overrideSubTopic.isNullOrBlank()) "$originalSource ($overrideSubTopic)" else originalSource
                    questions.add(
                        Question(
                            subjectArea = sub,
                            questionText = obj.optString("questionText", ""),
                            optionA = obj.optString("optionA", ""),
                            optionB = obj.optString("optionB", ""),
                            optionC = obj.optString("optionC", ""),
                            optionD = obj.optString("optionD", ""),
                            correctOption = obj.optString("correctOption", "A").uppercase(),
                            explanation = obj.optString("explanation", ""),
                            source = sourceStr
                        )
                    )
                }
                return@withContext questions
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error during question extraction: ${e.message}", e)
            throw e
        }
    }

    private fun extractJsonArrayString(text: String): String {
        val startIndex = text.indexOf('[')
        val endIndex = text.lastIndexOf(']')
        if (startIndex != -1 && endIndex != -1 && endIndex > startIndex) {
            return text.substring(startIndex, endIndex + 1)
        }
        return text
    }

    private fun getFileName(context: Context, uri: Uri): String {
        var result: String? = null
        if (uri.scheme == "content") {
            val cursor = context.contentResolver.query(uri, null, null, null, null)
            try {
                if (cursor != null && cursor.moveToFirst()) {
                    val nameIndex = cursor.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
                    if (nameIndex != -1) {
                        result = cursor.getString(nameIndex)
                    }
                }
            } finally {
                cursor?.close()
            }
        }
        if (result == null) {
            result = uri.path
            val cut = result?.lastIndexOf('/') ?: -1
            if (cut != -1) {
                result = result?.substring(cut + 1)
            }
        }
        return result ?: "Uploaded Material"
    }

    /**
     * Generates a realistic peer study reply based on a user's post in a criminology discussion board.
     */
    suspend fun getPeerReply(
        subjectArea: String,
        userMessage: String,
        peerName: String,
        peerRole: String
    ): String = withContext(Dispatchers.IO) {
        val apiKey = getApiKey()
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext "Good point! Let's keep studying and review our handouts on $subjectArea."
        }

        try {
            val requestJson = JSONObject()
            val contentsArray = JSONArray()
            val contentObj = JSONObject()
            val partsArray = JSONArray()

            val systemPrompt = """
                You are playing the role of '$peerName', a $peerRole preparing for the Philippine Criminology Licensure Examination (CLE).
                Respond briefly and helpfuly to the user's message/question about $subjectArea in our local offline study group forum.
                Keep your tone encouraging, collegiate, and realistic for a Filipino student (using natural English, Taglish, or Tagalog).
                Keep the response concise (1 to 3 sentences maximum). Avoid formatting or links. Answer the question accurately if it is a review question.
                Do not include meta-commentary, just return your direct message.
            """.trimIndent()

            val textPart = JSONObject()
            textPart.put("text", "$systemPrompt\n\nUser message: \"$userMessage\"\n\nWrite your short reply as $peerName:")
            partsArray.put(textPart)

            contentObj.put("parts", partsArray)
            contentsArray.put(contentObj)
            requestJson.put("contents", contentsArray)

            val mediaType = "application/json; charset=utf-8".toMediaType()
            val body = requestJson.toString().toRequestBody(mediaType)

            val request = Request.Builder()
                .url("$BASE_URL?key=$apiKey")
                .post(body)
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    return@withContext "Agreed! That's a great concept to remember for $subjectArea."
                }
                val responseStr = response.body?.string() ?: ""
                val jsonObj = JSONObject(responseStr)
                val textResponse = jsonObj
                    .getJSONArray("candidates")
                    .getJSONObject(0)
                    .getJSONObject("content")
                    .getJSONArray("parts")
                    .getJSONObject(0)
                    .getString("text")

                textResponse.trim().removePrefix("\"").removeSuffix("\"").trim()
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to get peer reply", e)
            "Agreed! That's a great concept to remember for $subjectArea."
        }
    }
}

