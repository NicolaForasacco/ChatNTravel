package brickteamdevelopment.chatntravel.helper;

import android.app.Activity;
import android.app.NotificationManager;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.media.ExifInterface;
import android.media.Ringtone;
import android.media.RingtoneManager;
import android.media.ThumbnailUtils;
import android.net.Uri;
import android.util.Base64;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

import brickteamdevelopment.chatntravel.R;


public class Utility {

    public static Bitmap getBitmap(String image){

        byte[] byte_arr             =   Base64.decode(image, Base64.DEFAULT);
        ByteArrayInputStream stream =   new ByteArrayInputStream(byte_arr);
        Bitmap bitmap               =   BitmapFactory.decodeStream(stream);
        return bitmap;
    }

    public static String getThumbnailStringFromScaledBitmap(Bitmap scaledBitmap){
    
        Bitmap resized                  =   ThumbnailUtils.extractThumbnail(scaledBitmap, 200, 200);
        ByteArrayOutputStream stream    =   new ByteArrayOutputStream();

        resized.compress(Bitmap.CompressFormat.PNG, 
                         100,
                         stream);

        byte[] byte_arr     =   stream.toByteArray();
        String thumbNail    =   new String();
        thumbNail           =   Base64.encodeToString(byte_arr, Base64.DEFAULT);
        return thumbNail;
    }

    public static String getImageStringFromScaledBitmap(Bitmap scaledBitmap){

        ByteArrayOutputStream stream = new ByteArrayOutputStream();

        scaledBitmap.compress(Bitmap.CompressFormat.PNG, 
                              100,
                              stream);

        byte[] byte_arr     =   stream.toByteArray();
        String image        =   new String();
        image               =   Base64.encodeToString(byte_arr, Base64.DEFAULT);
        return image;
    }

    public static Bitmap createScaledBitmap(String imageUri,Context context,Uri path) {

        String filePath                 =   imageUri;
        Bitmap scaledBitmap             =   null;
        BitmapFactory.Options options   =   new BitmapFactory.Options();
        options.inJustDecodeBounds      =   true;
        Bitmap bmp                      =   BitmapFactory.decodeFile(filePath, options);

        try {
            InputStream in  =   context.getContentResolver().openInputStream(path);
            bmp             =   BitmapFactory.decodeStream(in,
                                                            null,
                                                            options);
        } catch (FileNotFoundException e) {}

        int actualHeight    =   options.outHeight;
        int actualWidth     =   options.outWidth;
        float maxHeight     =   816.0f;
        float maxWidth      =   612.0f;
        float imgRatio      =   actualWidth / actualHeight;
        float maxRatio      =   maxWidth / maxHeight;

//      width and height values are set maintaining the aspect ratio of the image

        if (actualHeight > maxHeight || actualWidth > maxWidth) {
            if (imgRatio < maxRatio) {

                imgRatio        =   maxHeight / actualHeight;
                actualWidth     =   (int) (imgRatio * actualWidth);
                actualHeight    =   (int) maxHeight;
            } else if (imgRatio > maxRatio) {
                imgRatio        =   maxWidth / actualWidth;
                actualHeight    =   (int) (imgRatio * actualHeight);
                actualWidth     =   (int) maxWidth;
            } else {
                actualHeight    =   (int) maxHeight;
                actualWidth     =   (int) maxWidth;
            }
        }

//      setting inSampleSize value allows to load a scaled down version of the original image

        options.inSampleSize        =   calculateInSampleSize(options,
                                                             actualWidth,
                                                             actualHeight);

//      inJustDecodeBounds set to false to load the actual bitmap
        options.inJustDecodeBounds  =   false;

//      this options allow android to claim the bitmap memory if it runs low on memory
        options.inPurgeable         =   true;
        options.inInputShareable    =   true;
        options.inTempStorage       =   new byte[16 * 1024];

        try {
//          load the bitmap from its path
            InputStream in  =   context.getContentResolver().openInputStream(path);
            bmp             =   BitmapFactory.decodeStream(in,
                                                            null,
                                                            options);
        } catch (Exception exception) {
            exception.printStackTrace();
        }

        try {
            scaledBitmap = Bitmap.createBitmap(actualWidth, 
                                               actualHeight,
                                               Bitmap.Config.ARGB_8888);
        } catch (OutOfMemoryError exception) {
            exception.printStackTrace();
        }

        float ratioX    =   actualWidth / (float) options.outWidth;
        float ratioY    =   actualHeight / (float) options.outHeight;
        float middleX   =   actualWidth / 2.0f;
        float middleY   =   actualHeight / 2.0f;

        Matrix scaleMatrix = new Matrix();
        scaleMatrix.setScale(ratioX, 
                             ratioY, 
                             middleX, 
                             middleY);

        Canvas canvas = new Canvas(scaledBitmap);
        canvas.setMatrix(scaleMatrix);
        canvas.drawBitmap(bmp, 
                          middleX - bmp.getWidth() / 2, 
                          middleY - bmp.getHeight() / 2, 
                          new Paint(Paint.FILTER_BITMAP_FLAG));

//      check the rotation of the image and display it properly
        ExifInterface exif;
        try {
            exif                =   new ExifInterface(filePath);
            int orientation     =   exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, 0);
            Matrix matrix       =   new Matrix();

            if (orientation == 6)
                matrix.postRotate(90);
            else if (orientation == 3)
                matrix.postRotate(180);
            else if (orientation == 8)
                matrix.postRotate(270);

            scaledBitmap = Bitmap.createBitmap(scaledBitmap, 
                                               0, 
                                               0,
                                               scaledBitmap.getWidth(), 
                                               scaledBitmap.getHeight(), 
                                               matrix,
                                               true);
        } catch (IOException e) {
            e.printStackTrace();
        };
        
        return scaledBitmap;
    }

    private static int calculateInSampleSize(BitmapFactory.Options options, int reqWidth, int reqHeight) {
    
        final int height    =   options.outHeight;
        final int width     =   options.outWidth;
        int inSampleSize    =   1;

        if (height > reqHeight || width > reqWidth) {
            final int heightRatio       =   Math.round((float) height / (float) reqHeight);
            final int widthRatio        =   Math.round((float) width / (float) reqWidth);
            inSampleSize                =   heightRatio < widthRatio ? heightRatio : widthRatio;
        }

        final float totalPixels         =   width * height;
        final float totalReqPixelsCap   =   reqWidth * reqHeight * 2;

        while (totalPixels / (inSampleSize * inSampleSize) > totalReqPixelsCap)
            inSampleSize++;

        return inSampleSize;
    }
    
    /*
     * Funzione che imposta la transizione delle activity;le animazioni sono differenti nel caso in cui si stia aprendo o chiudendo un'activity
     */
    public static void startActivityTransition(Activity activity,boolean isNewActivityOpening){
        if(isNewActivityOpening)
            activity.overridePendingTransition(R.animator.slide_in_right, 
                                               R.animator.slide_out_left);
        else
            activity.overridePendingTransition(R.animator.slide_in_left,
                                               R.animator.slide_out_right);
    }
   
   
   /*
    * Funzione che produce una stringa diversa in base alla data passata come parametro
    */
    public static String getTimeStamp(String dateStr) {

        Calendar calendar           =   Calendar.getInstance();
        String today                =   String.valueOf(calendar.get(Calendar.DAY_OF_MONTH));
        SimpleDateFormat format     =   new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String timestamp            =   "";
        today                       =   today.length() < 2 ? "0" + today : today;

        try {
            Date date                       =   format.parse(dateStr);
            SimpleDateFormat todayFormat    =   new SimpleDateFormat("dd");
            String dateToday                =   todayFormat.format(date);
            format                          =   dateToday.equals(today) ? new SimpleDateFormat("HH:mm") : new SimpleDateFormat("dd LLL HH:mm");
            String date1                    =   format.format(date);
            timestamp                       =   date1.toString();
        } catch (ParseException e) {
            e.printStackTrace();
        }

        return timestamp;
    }

    public static void cancelNotification(Context context){
        NotificationManager notifManager = (NotificationManager)context.getSystemService(Context.NOTIFICATION_SERVICE);
        notifManager.cancelAll();
    }

    public static void playNotificationSound(Context context){
        try {
            Uri notification = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);
            Ringtone r = RingtoneManager.getRingtone(context, notification);
            r.play();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
