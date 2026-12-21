package com.example.theproject.ui;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.media.ExifInterface;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.FileProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.theproject.R;
import com.example.theproject.Utils;
import com.example.theproject.adapter.PhotoAdapter;
import com.example.theproject.model.Photo;
import com.google.firebase.firestore.Query;

import java.io.File;
import java.io.InputStream;
import java.util.ArrayList;

// [AI] נכתב בעזרת Claude
/** גלריית תמונות מהאתר: צילום במצלמה או בחירה מהגלריה, ושיתוף עם כל הצוות. */
public class PhotosActivity extends BaseActivity {
    private final ArrayList<Photo> photos = new ArrayList<>();
    private PhotoAdapter adapter;
    private TextView textEmpty;
    private Uri cameraUri; // הקובץ שהמצלמה שומרת אליו את הצילום

    // צילום: פותח את אפליקציית המצלמה, ומחזיר true אם צולמה תמונה
    private final ActivityResultLauncher<Uri> takePicture =
            registerForActivityResult(new ActivityResultContracts.TakePicture(), success -> {
                if (success) {
                    askCaption(cameraUri);
                }
            });

    // גלריה: פותח את בורר התמונות, ומחזיר את התמונה שנבחרה (או null)
    private final ActivityResultLauncher<String> pickImage =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    askCaption(uri);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_photos);
        setTitle("תיעוד וצילומים");
        showBackButton();

        textEmpty = findViewById(R.id.textEmpty);
        RecyclerView recycler = findViewById(R.id.recyclerPhotos);
        recycler.setLayoutManager(new GridLayoutManager(this, 2)); // שתי עמודות
        adapter = new PhotoAdapter(photos, photo -> showPhoto(photo));
        recycler.setAdapter(adapter);

        findViewById(R.id.buttonCamera).setOnClickListener(v -> openCamera());
        findViewById(R.id.buttonGallery).setOnClickListener(v -> pickImage.launch("image/*"));
    }

    @Override
    protected void onStart() {
        super.onStart();
        project().collection("photos")
                .orderBy("time", Query.Direction.DESCENDING)
                .addSnapshotListener(this, (value, error) -> {
                    if (value == null) {
                        return;
                    }
                    photos.clear();
                    photos.addAll(value.toObjects(Photo.class));
                    adapter.notifyDataSetChanged();
                    if (photos.isEmpty()) {
                        textEmpty.setVisibility(View.VISIBLE);
                    } else {
                        textEmpty.setVisibility(View.GONE);
                    }
                });
    }

    private void openCamera() {
        // המצלמה שומרת את התמונה בקובץ בתיקייה הזמנית של האפליקציה (מוגדר ב-res/xml/file_paths.xml)
        File folder = new File(getCacheDir(), "camera");
        folder.mkdirs();
        File file = new File(folder, "photo.jpg");
        cameraUri = FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", file);
        takePicture.launch(cameraUri);
    }

    private void askCaption(Uri uri) {
        EditText input = new EditText(this);
        input.setHint("מה רואים בתמונה?");

        new AlertDialog.Builder(this)
                .setTitle("תיאור התמונה")
                .setView(input)
                .setPositiveButton("שמירה", (dialog, which) -> savePhoto(uri, input.getText().toString().trim()))
                .setNegativeButton("ביטול", null)
                .show();
    }

    private void savePhoto(Uri uri, String caption) {
        Bitmap bitmap = loadBitmap(uri);
        if (bitmap == null) {
            toast("לא ניתן לקרוא את התמונה");
            return;
        }
        Photo photo = new Photo(caption, Utils.bitmapToBase64(bitmap), user.getId(), user.getName());
        project().collection("photos").add(photo);
        sendMessage("📷 תמונה חדשה מהאתר: " + caption);
        toast("התמונה נשמרה ונשלחה לצוות");
    }

    /** קורא תמונה מהטלפון, מוקטנת כדי לא למלא את הזיכרון, ומסובבת לכיוון הנכון. */
    private Bitmap loadBitmap(Uri uri) {
        try {
            // שלב 1: קוראים רק את הגודל של התמונה
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inJustDecodeBounds = true;
            InputStream in = getContentResolver().openInputStream(uri);
            BitmapFactory.decodeStream(in, null, options);
            in.close();

            // שלב 2: קוראים את התמונה מוקטנת (למשל inSampleSize=4 = רבע מהרוחב והגובה)
            options.inSampleSize = 1;
            while (options.outWidth / (options.inSampleSize * 2) >= 800
                    && options.outHeight / (options.inSampleSize * 2) >= 800) {
                options.inSampleSize = options.inSampleSize * 2;
            }
            options.inJustDecodeBounds = false;
            in = getContentResolver().openInputStream(uri);
            Bitmap bitmap = BitmapFactory.decodeStream(in, null, options);
            in.close();

            // שלב 3: הרבה מצלמות שומרות תמונה "שוכבת" ורושמות בקובץ כמה לסובב אותה
            in = getContentResolver().openInputStream(uri);
            int orientation = new ExifInterface(in).getAttributeInt(
                    ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL);
            in.close();
            int degrees = 0;
            if (orientation == ExifInterface.ORIENTATION_ROTATE_90) {
                degrees = 90;
            } else if (orientation == ExifInterface.ORIENTATION_ROTATE_180) {
                degrees = 180;
            } else if (orientation == ExifInterface.ORIENTATION_ROTATE_270) {
                degrees = 270;
            }
            if (degrees != 0) {
                Matrix matrix = new Matrix();
                matrix.postRotate(degrees);
                bitmap = Bitmap.createBitmap(bitmap, 0, 0, bitmap.getWidth(), bitmap.getHeight(), matrix, true);
            }
            return bitmap;
        } catch (Exception e) {
            return null;
        }
    }

    /** תמונה בגדול, עם אפשרות מחיקה למי שהעלה אותה. */
    private void showPhoto(Photo photo) {
        ImageView image = new ImageView(this);
        image.setImageBitmap(Utils.base64ToBitmap(photo.getImage()));
        image.setAdjustViewBounds(true);

        AlertDialog.Builder builder = new AlertDialog.Builder(this)
                .setTitle(photo.getCaption())
                .setMessage(photo.getUploaderName() + " · " + Utils.dateTime(photo.getTime()))
                .setView(image)
                .setPositiveButton("סגירה", null);
        if (user.getId().equals(photo.getUploaderId())) {
            builder.setNegativeButton("מחיקה", (dialog, which) ->
                    project().collection("photos").document(photo.getId()).delete());
        }
        builder.show();
    }
}
