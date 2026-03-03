@file:Suppress("DEPRECATION")

package com.cloudtenlabs.helloblue.common

import android.annotation.SuppressLint
import android.app.Activity
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.graphics.RectF
import android.media.ExifInterface
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import androidx.core.app.ActivityCompat.startActivityForResult
import androidx.core.content.FileProvider
import androidx.fragment.app.Fragment
import com.cloudtenlabs.helloblue.BuildConfig
import java.io.*
import java.text.SimpleDateFormat
import java.util.*

@SuppressLint("IntentReset")
object ImageCaptureUtils {
    const val REQUEST_TAKE_VIDEO = 0
    const val REQUEST_GALLERY_VIDEO = 1
    const val REQUEST_IMAGE_CAPTURE = 3
    const val TAKE_PICTURE_REQUEST_CODE = 6
    const val REQUEST_VIDEO_TRIM = 9
    const val POSITION = "position"
    lateinit var pictureFilePath: File
    val EXTENSION_WHITELIST = arrayOf("JPG")


    @Throws(IOException::class)
    fun createImageFile(activity: Activity): File {
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val imageFileName = "IMG_" + timeStamp + "_"
        pictureFilePath =
            File.createTempFile(imageFileName, ".jpg", getImageStorageDirectory(activity))
        return pictureFilePath
    }

    @Throws(IOException::class)
    fun createVideoFile(context: Context): File? {
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val imageFileName = "VIDEO_" + timeStamp + "_"
        val storageDir =
            context.getExternalFilesDir(Environment.DIRECTORY_MOVIES)

        return File.createTempFile(
            imageFileName,  /* prefix */
            ".mp4",  /* suffix */
            storageDir /* directory */
        )
    }

    private fun getImageStorageDirectory(activity: Activity): File? {
        return activity.getExternalFilesDir(Environment.DIRECTORY_PICTURES)
    }

    fun startGallerySelection(activity: Activity) {
        val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        intent.type = "image/*"
        startActivityForResult(activity, intent, REQUEST_IMAGE_CAPTURE, null)
    }

    fun startGallerySelection(fragment: Fragment) {
        val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        intent.type = "image/*"
        fragment.startActivityForResult(intent, REQUEST_IMAGE_CAPTURE)
    }

    fun startGallerySelectionForVideo(fragment: Fragment) {
        val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        intent.type = "video/*"
        fragment.startActivityForResult(intent, REQUEST_GALLERY_VIDEO)
    }

    fun startGallerySelectionForVideo(activity: Activity) {
        val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        intent.type = "video/*"
        activity.startActivityForResult(intent, REQUEST_GALLERY_VIDEO)
    }

    fun sendTakeVideoIntent(activity: Activity):File?{
        val intent = Intent(MediaStore.ACTION_VIDEO_CAPTURE)
        intent.putExtra(MediaStore.EXTRA_DURATION_LIMIT, 30)
        if (intent.resolveActivity(activity.packageManager) != null) {
            var videoFile: File? = null
            try {
                videoFile = createVideoFile(activity)
            } catch (_: IOException) {
            }
            if (videoFile != null) {
                val videoURI = FileProvider.getUriForFile(
                    activity,
                    BuildConfig.APPLICATION_ID + ".FileProvider",
                    videoFile
                )
                intent.putExtra(MediaStore.EXTRA_OUTPUT, videoURI)
                activity.startActivityForResult(intent, REQUEST_TAKE_VIDEO)
                return videoFile
            }
        }
        return null
    }

    fun sendTakeVideoIntent(fragment: Fragment):File?{
        val intent = Intent(MediaStore.ACTION_VIDEO_CAPTURE)
        intent.putExtra(MediaStore.EXTRA_DURATION_LIMIT, 30)
        if (intent.resolveActivity(fragment.requireActivity().packageManager) != null) {
            var videoFile: File? = null
            try {
                videoFile = createVideoFile(fragment.requireActivity())
            } catch (_: IOException) {
            }
            if (videoFile != null) {
                val videoURI = FileProvider.getUriForFile(
                    fragment.requireActivity(),
                    BuildConfig.APPLICATION_ID + ".FileProvider",
                    videoFile
                )
                intent.putExtra(MediaStore.EXTRA_OUTPUT, videoURI)
                fragment.startActivityForResult(intent, REQUEST_TAKE_VIDEO)
                return videoFile
            }
        }
        return null
    }

    fun sendTakePictureIntent(fragment: Fragment, activity: Activity, request: Int):File? {
        val root = getImageStorageDirectory(activity)
        val myDir = File("$root/saved_images")
        myDir.mkdirs()
        val cameraIntent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        cameraIntent.putExtra(MediaStore.EXTRA_FINISH_ON_COMPLETION, true)
        //if (cameraIntent.resolveActivity(activity.packageManager) != null) {
        val pictureFile: File?
        try {
            pictureFile = createImageFile(activity)
            pictureFile.toURI()
        } catch (ex: IOException) {
            Toast.makeText(
                activity,
                "Error Occurred",
                Toast.LENGTH_LONG
            ).show()
            return null
        }

        val photoURI = FileProvider.getUriForFile(
            activity,
            BuildConfig.APPLICATION_ID + ".FileProvider",
            pictureFile
        )
        cameraIntent.putExtra(MediaStore.EXTRA_OUTPUT, photoURI)
        fragment.startActivityForResult(cameraIntent, request)
        return pictureFile
        //}
        //return null
    }

    fun createThumbFromVideo(videoFile: File, activity: Activity):File?{
        val bitmap = retrieveVideoFrameFromVideo(Uri.fromFile(videoFile), activity) ?: return null
        return createTempFile(activity,bitmap)
    }

    private fun createTempFile(activity: Activity, bitmap: Bitmap): File? {
        val file = File(activity.filesDir,"temp.jpg")
        val bos = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 100 /*ignored for PNG*/, bos)
        val bitmapdata = bos.toByteArray()
        try {
            val fos = FileOutputStream(file)
            fos.write(bitmapdata)
            fos.flush()
            fos.close()
        } catch (e: IOException) {
            e.printStackTrace()
            return null
        }
        return file
    }

    private fun retrieveVideoFrameFromVideo(uri: Uri?, activity: Activity): Bitmap? {
        val bitmap: Bitmap?
        var mediaMetadataRetriever: MediaMetadataRetriever? = null
        try {
            mediaMetadataRetriever = MediaMetadataRetriever()
            mediaMetadataRetriever.setDataSource(activity, uri)
            bitmap = mediaMetadataRetriever.getFrameAtTime(
                1,
                MediaMetadataRetriever.OPTION_CLOSEST
            )
        } catch (e: Exception) {
            e.printStackTrace()
            return null
        } finally {
            mediaMetadataRetriever?.release()
        }
        return bitmap
    }

    fun sendTakePictureIntent(activity: Activity, request: Int):File? {
        val root = getImageStorageDirectory(activity)
        val myDir = File("$root/saved_images")
        myDir.mkdirs()
        val cameraIntent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        cameraIntent.putExtra(MediaStore.EXTRA_FINISH_ON_COMPLETION, true)
//        if (cameraIntent.resolveActivity(activity.packageManager) != null) {
        val pictureFile: File?
        try {
            pictureFile = createImageFile(activity)
            pictureFile.toURI()
        } catch (ex: IOException) {
            Toast.makeText(
                activity,
                "Error Occurred",
                Toast.LENGTH_LONG
            ).show()
            return null
        }

        val photoURI = FileProvider.getUriForFile(
            activity,
            BuildConfig.APPLICATION_ID + ".FileProvider",
            pictureFile
        )
        cameraIntent.putExtra(MediaStore.EXTRA_OUTPUT, photoURI)
        startActivityForResult(activity, cameraIntent, request, null)
        return pictureFile
//        }
//        return null
    }

    fun getFileFromContentUri(context: Context, uri: Uri):File?{
        val filePath = File(context.cacheDir,"temp.jpg")
        context.contentResolver.openInputStream(uri)?.use {stream->
            FileOutputStream(filePath).use { out ->
                val buf = ByteArray(1024)
                var len: Int
                while (stream.read(buf).also { len = it } > 0) {
                    out.write(buf, 0, len)
                }
            }
        }?:return null
        return filePath
//        val parcelFileDescriptor: ParcelFileDescriptor? = context.contentResolver.openFileDescriptor(uri, "r")
//        parcelFileDescriptor?.let {
//            val fileDescriptor: FileDescriptor = it.fileDescriptor
//            val image = BitmapFactory.decodeFileDescriptor(fileDescriptor)
//            val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
//            val imageFileName = "IMG_" + timeStamp + "_"
//            val filePath = File.createTempFile(imageFileName, ".jpg", context.cacheDir)
//            val bos = ByteArrayOutputStream()
//            image.compress(Bitmap.CompressFormat.JPEG, 80 /*ignored for PNG*/, bos)
//            val bitMapData = bos.toByteArray()
//
//            //write the bytes in file
//            var fos: FileOutputStream? = null
//            try {
//                fos = FileOutputStream(filePath)
//            } catch (e: FileNotFoundException) {
//                e.printStackTrace()
//                return null
//            }
//            try {
//                fos.write(bitMapData)
//                fos.flush()
//                fos.close()
//            } catch (e: IOException) {
//                e.printStackTrace()
//                return null
//            }
//            return filePath
//        }?:parcelFileDescriptor?.close()
//        return null

//        val cursor = context.contentResolver.query(
//                uri,
//                arrayOf(MediaStore.Images.ImageColumns.DATA),
//                null,
//                null, null
//        )
//        if (cursor != null && cursor.moveToFirst()) {
//            val name = cursor.getString(0)
//            cursor.close()
//            return File(name)
//        }
//        return null
    }

    @SuppressLint("Range")
    private fun getImageContentUri(context: Context, imageFile: File): Uri? {
        val filePath = imageFile.absolutePath
        val cursor = context.contentResolver.query(
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            arrayOf(MediaStore.Images.Media._ID),
            MediaStore.Images.Media.DATA + "=? ",
            arrayOf(filePath), null
        )
        if (cursor != null && cursor.moveToFirst()) {
            val id = cursor.getInt(cursor.getColumnIndex(MediaStore.MediaColumns._ID))
            cursor.close()
            return Uri.withAppendedPath(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, "" + id)
        } else {
            if (imageFile.exists()) {
                val values = ContentValues()
                values.put(MediaStore.Images.Media.DATA, filePath)
                return context.contentResolver.insert(
                    MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values
                )
            }
        }
        return null
    }

    private fun convertBitmapToByteArray(rotatedImageBitmap: Bitmap): ByteArray? {
        val stream = ByteArrayOutputStream()
        val resized =
            Bitmap.createScaledBitmap(
                rotatedImageBitmap,
                (rotatedImageBitmap.width * 0.20).toInt(),
                (rotatedImageBitmap.height * 0.20).toInt(),
                true
            )
        resized.compress(Bitmap.CompressFormat.JPEG, 100, stream)

        return stream.toByteArray()
    }

//    fun convertFileToBase64(context: Context, file: File): String {
//        if (file.exists()) {
//            val fileUri = getImageContentUri(context, file)
//            val bmp = BitmapFactory.decodeStream(context.contentResolver.openInputStream(fileUri))
//            val rotatedImageBitmap =
//                rotateImageIfRequired(bmp, com.blockwatch.common.Application.instance, Uri.fromFile(file))
//            val byteArray = convertBitmapToByteArray(rotatedImageBitmap)
//            return Base64.encodeToString(byteArray, Base64.DEFAULT).replace("\n", "")
//        }
//        return ""
//    }

    @Throws(IOException::class)
    fun copy(src: File?, dst: File?) {
        FileInputStream(src).use { `in` ->
            FileOutputStream(dst).use { out ->
                // Transfer bytes from in to out
                val buf = ByteArray(1024)
                var len: Int
                while (`in`.read(buf).also { len = it } > 0) {
                    out.write(buf, 0, len)
                }
            }
        }
    }

    fun scaleBitmapAndKeepRation(
        targetBmp: Bitmap,
        reqHeightInPixels: Int,
        reqWidthInPixels: Int
    ): Bitmap {
        val matrix = Matrix()
        matrix.setRectToRect(
            RectF(0.0f, 0.0f, targetBmp.width.toFloat(), targetBmp.height.toFloat()),
            RectF(0.0f, 0.0f, reqWidthInPixels.toFloat(), reqHeightInPixels.toFloat()),
            Matrix.ScaleToFit.CENTER
        )
        return Bitmap.createBitmap(targetBmp, 0, 0, targetBmp.width, targetBmp.height, matrix, true)
    }

    fun rotateImageIfRequired(file:File):Bitmap{
        val ei = androidx.exifinterface.media.ExifInterface(file.path)
        val orientation = ei.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
        return when (orientation) {
            ExifInterface.ORIENTATION_UNDEFINED -> scaleBitmapAndKeepRation(BitmapFactory.decodeFile(file.path),200,200)
            ExifInterface.ORIENTATION_ROTATE_90 -> scaleBitmapAndKeepRation(rotateImage(BitmapFactory.decodeFile(file.path), 90),200,200)
            ExifInterface.ORIENTATION_ROTATE_180 -> scaleBitmapAndKeepRation(rotateImage(BitmapFactory.decodeFile(file.path), 180),200,200)
            ExifInterface.ORIENTATION_ROTATE_270 -> scaleBitmapAndKeepRation(rotateImage(BitmapFactory.decodeFile(file.path), 270),200,200)
            else -> scaleBitmapAndKeepRation(BitmapFactory.decodeFile(file.path),200,200)
        }
    }

    @Throws(IOException::class)
    fun rotateImageIfRequired(img: Bitmap, context: Context, selectedImage: Uri): Bitmap {
        if (selectedImage.scheme == "content") {
            val projection = arrayOf(MediaStore.Images.ImageColumns.ORIENTATION)
            val c = context.contentResolver.query(selectedImage, projection, null, null, null)
            if (c!!.moveToFirst()) {
                val rotation = c.getInt(0)
                c.close()
                return rotateImage(img, rotation)
            }
            return img
        } else {
            val ei = ExifInterface(selectedImage.path ?:"")
            val orientation =
                ei.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
            return when (orientation) {
                ExifInterface.ORIENTATION_UNDEFINED -> img
                ExifInterface.ORIENTATION_ROTATE_90 -> rotateImage(img, 90)
                ExifInterface.ORIENTATION_ROTATE_180 -> rotateImage(img, 180)
                ExifInterface.ORIENTATION_ROTATE_270 -> rotateImage(img, 270)
                else -> img
            }
        }
    }

    private fun rotateImage(img: Bitmap, degree: Int): Bitmap {
        val matrix = Matrix()
        matrix.postRotate(degree.toFloat())
        return Bitmap.createBitmap(img, 0, 0, img.width, img.height, matrix, true)
    }
}