package com.example.bluromatic.workers

import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.example.bluromatic.DELAY_TIME_MILLIS
import com.example.bluromatic.KEY_BLUR_LEVEL
import com.example.bluromatic.KEY_IMAGE_URI
import com.example.bluromatic.R
//import com.example.bluromatic.workers.WorkerUtils.blurBitmap
//import com.example.bluromatic.workers.WorkerUtils.makeStatusNotification
//import com.example.bluromatic.workers.WorkerUtils.writeBitmapToFile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

private const val TAG = "BlurWorker"

class BlurWorker(ctx: Context, params: WorkerParameters) : CoroutineWorker(ctx, params) {

    override suspend fun doWork(): Result {
        return withContext(Dispatchers.IO) {

            // Mô phỏng công việc chậm hơn
            delay(DELAY_TIME_MILLIS)

            makeStatusNotification(
                applicationContext.resources.getString(R.string.blurring_image),
                applicationContext
            )

            return@withContext try {
                // Lấy dữ liệu đầu vào
                val resourceUri = inputData.getString(KEY_IMAGE_URI)
                val blurLevel = inputData.getInt(KEY_BLUR_LEVEL, 1)

                // Kiểm tra hợp lệ
                require(!resourceUri.isNullOrBlank()) {
                    val errorMessage =
                        applicationContext.resources.getString(R.string.invalid_input_uri)
                    Log.e(TAG, errorMessage)
                    errorMessage
                }

                // Đọc ảnh từ URI
                val resolver = applicationContext.contentResolver
                val picture = BitmapFactory.decodeStream(
                    resolver.openInputStream(Uri.parse(resourceUri))
                )

                // Làm mờ ảnh với blurLevel
                val output = blurBitmap(picture, blurLevel)

                // Ghi ảnh ra file tạm
                val outputUri = writeBitmapToFile(applicationContext, output)

                // Tạo dữ liệu đầu ra
                val outputData = workDataOf(KEY_IMAGE_URI to outputUri.toString())

                Result.success(outputData)
            } catch (throwable: Throwable) {
                Log.e(
                    TAG,
                    applicationContext.resources.getString(R.string.error_applying_blur),
                    throwable
                )
                Result.failure()
            }
        }
    }
}
