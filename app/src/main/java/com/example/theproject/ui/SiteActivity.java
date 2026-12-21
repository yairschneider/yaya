package com.example.theproject.ui;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.theproject.R;
import com.example.theproject.adapter.ContactAdapter;
import com.example.theproject.adapter.DocumentAdapter;
import com.example.theproject.model.Project;
import com.example.theproject.model.SiteDocument;
import com.example.theproject.model.User;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.firebase.firestore.FieldPath;

import java.util.ArrayList;

// [AI] נכתב בעזרת Claude
/**
 * מיקום ופרטי אתר: מפת Google בתוך Fragment, המיקום שלי (GPS) והמרחק מהאתר,
 * ניווט לאתר, חיוג מהיר לצוות ומסמכים חשובים.
 */
public class SiteActivity extends BaseActivity implements OnMapReadyCallback, LocationListener {
    private GoogleMap map;
    private Project project;
    private Location myLocation;
    private TextView textAddress, textDistance, textNoDocuments;

    private final ArrayList<User> contacts = new ArrayList<>();
    private ContactAdapter contactAdapter;
    private final ArrayList<SiteDocument> documents = new ArrayList<>();
    private DocumentAdapter documentAdapter;

    // בקשת הרשאת מיקום מהמשתמש
    private final ActivityResultLauncher<String[]> locationPermission =
            registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), result -> {
                if (hasLocationPermission()) {
                    startLocation();
                } else {
                    toast("בלי הרשאת מיקום אי אפשר לחשב את המרחק מהאתר");
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_site);
        setTitle("מיקום ופרטי אתר");
        showBackButton();

        textAddress = findViewById(R.id.textAddress);
        textDistance = findViewById(R.id.textDistance);
        textNoDocuments = findViewById(R.id.textNoDocuments);

        // המפה נטענת ברקע, ו-onMapReady נקרא כשהיא מוכנה
        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.map);
        mapFragment.getMapAsync(this);

        RecyclerView recyclerContacts = findViewById(R.id.recyclerContacts);
        recyclerContacts.setLayoutManager(new LinearLayoutManager(this));
        contactAdapter = new ContactAdapter(contacts, contact -> dial(contact));
        recyclerContacts.setAdapter(contactAdapter);

        RecyclerView recyclerDocuments = findViewById(R.id.recyclerDocuments);
        recyclerDocuments.setLayoutManager(new LinearLayoutManager(this));
        documentAdapter = new DocumentAdapter(documents, new DocumentAdapter.OnDocumentClickListener() {
            @Override
            public void onDocumentClick(SiteDocument document) {
                openDocument(document);
            }

            @Override
            public void onDocumentLongClick(SiteDocument document) {
                confirmDeleteDocument(document);
            }
        });
        recyclerDocuments.setAdapter(documentAdapter);

        findViewById(R.id.buttonNavigate).setOnClickListener(v -> navigateToSite());
        findViewById(R.id.buttonMyLocation).setOnClickListener(v -> askForLocation());
        findViewById(R.id.buttonAddDocument).setOnClickListener(v -> showAddDocumentDialog());

        // רק קבלן ומהנדס משנים את מיקום האתר ומוסיפים מסמכים
        if (!user.canEditSite()) {
            findViewById(R.id.textMapHint).setVisibility(View.GONE);
            findViewById(R.id.buttonAddDocument).setVisibility(View.GONE);
        }
    }

    @Override
    protected void onStart() {
        super.onStart();
        project().addSnapshotListener(this, (doc, error) -> {
            if (doc == null || !doc.exists()) {
                return;
            }
            project = doc.toObject(Project.class);
            textAddress.setText(project.getAddress());
            drawMarkers();
            showDistance();
            loadContacts();
        });

        project().collection("documents").addSnapshotListener(this, (value, error) -> {
            if (value == null) {
                return;
            }
            documents.clear();
            documents.addAll(value.toObjects(SiteDocument.class));
            documentAdapter.notifyDataSetChanged();
            if (documents.isEmpty()) {
                textNoDocuments.setVisibility(View.VISIBLE);
            } else {
                textNoDocuments.setVisibility(View.GONE);
            }
        });
    }

    // ---------------- המפה ----------------

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        map = googleMap;
        map.getUiSettings().setZoomControlsEnabled(true);

        // לחיצה ארוכה על המפה = קביעת מיקום האתר
        map.setOnMapLongClickListener(point -> {
            if (!user.canEditSite()) {
                return;
            }
            project().update("latitude", point.latitude, "longitude", point.longitude);
            sendMessage("📍 מיקום האתר עודכן במפה");
            toast("מיקום האתר נשמר");
        });
        drawMarkers();
    }

    /** מצייר על המפה את האתר (אדום) ואת המיקום שלי (כחול). */
    private void drawMarkers() {
        if (map == null || project == null) {
            return;
        }
        map.clear();
        if (project.getLatitude() != 0) {
            LatLng site = new LatLng(project.getLatitude(), project.getLongitude());
            map.addMarker(new MarkerOptions().position(site).title(project.getName()));
            map.moveCamera(CameraUpdateFactory.newLatLngZoom(site, 15));
        }
        if (myLocation != null) {
            LatLng me = new LatLng(myLocation.getLatitude(), myLocation.getLongitude());
            map.addMarker(new MarkerOptions().position(me).title("המיקום שלי")
                    .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_AZURE)));
        }
    }

    private void navigateToSite() {
        if (project == null) {
            return;
        }
        // geo: פותח את אפליקציית הניווט (Google Maps / Waze)
        Uri uri;
        if (project.getLatitude() != 0) {
            uri = Uri.parse("geo:0,0?q=" + project.getLatitude() + "," + project.getLongitude());
        } else {
            uri = Uri.parse("geo:0,0?q=" + Uri.encode(project.getAddress()));
        }
        startActivity(new Intent(Intent.ACTION_VIEW, uri));
    }

    // ---------------- המיקום שלי (GPS) ----------------

    private boolean hasLocationPermission() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED
                || ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)
                == PackageManager.PERMISSION_GRANTED;
    }

    private void askForLocation() {
        if (hasLocationPermission()) {
            startLocation();
        } else {
            locationPermission.launch(new String[]{
                    Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION});
        }
    }

    /** מתחילים לקבל עדכוני מיקום: כל 5 שניות או כל 10 מטר. */
    private void startLocation() {
        LocationManager locationManager = (LocationManager) getSystemService(LOCATION_SERVICE);
        try {
            locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 5000, 10, this);
            Location last = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER);
            if (last != null) {
                onLocationChanged(last);
            }
            toast("מחפש את המיקום שלך...");
        } catch (SecurityException e) {
            toast("אין הרשאת מיקום");
        }
    }

    /** נקרא בכל פעם שהמיקום שלי משתנה. */
    @Override
    public void onLocationChanged(@NonNull Location location) {
        myLocation = location;
        drawMarkers();
        showDistance();
    }

    // בגרסאות Android ישנות חובה לממש גם את שלוש הפעולות האלה
    @Override
    public void onStatusChanged(String provider, int status, Bundle extras) {
    }

    @Override
    public void onProviderEnabled(@NonNull String provider) {
    }

    @Override
    public void onProviderDisabled(@NonNull String provider) {
        toast("ה-GPS כבוי");
    }

    private void showDistance() {
        if (project == null || project.getLatitude() == 0) {
            textDistance.setText("מיקום האתר עוד לא נקבע במפה");
            return;
        }
        if (myLocation == null) {
            textDistance.setText("לחצו על \"המיקום שלי\" כדי לראות את המרחק מהאתר");
            return;
        }
        float[] result = new float[1];
        Location.distanceBetween(myLocation.getLatitude(), myLocation.getLongitude(),
                project.getLatitude(), project.getLongitude(), result);
        int meters = Math.round(result[0]);
        if (meters < 150) {
            textDistance.setText("📍 אתה נמצא באתר");
        } else {
            textDistance.setText("המרחק מהאתר: " + meters + " מטר");
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        // מפסיקים את ה-GPS כשיוצאים מהמסך, כדי לחסוך בסוללה
        LocationManager locationManager = (LocationManager) getSystemService(LOCATION_SERVICE);
        locationManager.removeUpdates(this);
    }

    // ---------------- אנשי קשר ----------------

    /** טוען את כל חברי הצוות (חוץ ממני) לפי רשימת המזהים בפרויקט. */
    private void loadContacts() {
        db.collection("users")
                .whereIn(FieldPath.documentId(), project.getMemberIds())
                .get()
                .addOnSuccessListener(result -> {
                    contacts.clear();
                    for (User member : result.toObjects(User.class)) {
                        if (!member.getId().equals(user.getId())) {
                            contacts.add(member);
                        }
                    }
                    contactAdapter.notifyDataSetChanged();
                });
    }

    private void dial(User contact) {
        // ACTION_DIAL פותח את החייגן עם המספר (לא צריך הרשאה)
        startActivity(new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + contact.getPhone())));
    }

    // ---------------- מסמכים ----------------

    private void showAddDocumentDialog() {
        View form = getLayoutInflater().inflate(R.layout.dialog_add_document, null);
        EditText editName = form.findViewById(R.id.editDocName);
        EditText editLink = form.findViewById(R.id.editDocLink);

        new AlertDialog.Builder(this)
                .setTitle("מסמך חדש")
                .setView(form)
                .setPositiveButton("שמירה", (dialog, which) -> {
                    String name = editName.getText().toString().trim();
                    String link = editLink.getText().toString().trim();
                    if (name.isEmpty() || link.isEmpty()) {
                        toast("חובה למלא שם וקישור");
                        return;
                    }
                    if (!link.startsWith("http")) {
                        link = "https://" + link;
                    }
                    project().collection("documents").add(new SiteDocument(name, link, user.getName()));
                    sendMessage("📄 נוסף מסמך: " + name);
                })
                .setNegativeButton("ביטול", null)
                .show();
    }

    private void openDocument(SiteDocument document) {
        startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(document.getLink())));
    }

    private void confirmDeleteDocument(SiteDocument document) {
        if (!user.canEditSite()) {
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle("מחיקת מסמך")
                .setMessage("למחוק את \"" + document.getName() + "\"?")
                .setPositiveButton("מחיקה", (dialog, which) ->
                        project().collection("documents").document(document.getId()).delete())
                .setNegativeButton("ביטול", null)
                .show();
    }
}
